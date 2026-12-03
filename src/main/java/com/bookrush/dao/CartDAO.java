
package com.bookrush.dao;

import com.bookrush.database.DBConnection;
import com.bookrush.model.CartItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CartDAO {

    // Add a book to cart after checking available stock
    public boolean addToCart(int userId, int bookId, int quantity) {

        String checkSQL = """
                SELECT b.stock,
                       COALESCE(c.quantity, 0) AS cart_quantity
                FROM books b
                LEFT JOIN cart c
                    ON b.book_id = c.book_id
                    AND c.user_id = ?
                WHERE b.book_id = ?
                FOR UPDATE
                """;

        String insertSQL = """
                INSERT INTO cart (user_id, book_id, quantity)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE quantity = quantity + ?
                """;

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int stock;
                int existingQuantity;

                try (PreparedStatement ps = con.prepareStatement(checkSQL)) {
                    ps.setInt(1, userId);
                    ps.setInt(2, bookId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        stock = rs.getInt("stock");
                        existingQuantity = rs.getInt("cart_quantity");
                    }
                }

                if (quantity <= 0 || existingQuantity + quantity > stock) {
                    con.rollback();
                    return false;
                }

                try (PreparedStatement ps = con.prepareStatement(insertSQL)) {
                    ps.setInt(1, userId);
                    ps.setInt(2, bookId);
                    ps.setInt(3, quantity);
                    ps.setInt(4, quantity);

                    boolean success = ps.executeUpdate() > 0;

                    if (success) {
                        con.commit();
                    } else {
                        con.rollback();
                    }

                    return success;
                }

            } catch (SQLException e) {
                con.rollback();
                e.printStackTrace();
                return false;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get cart quantities for a user
    public Map<Integer, Integer> getCartItems(int userId) {

        Map<Integer, Integer> cartItems = new LinkedHashMap<>();

        String sql = """
                SELECT book_id, quantity
                FROM cart
                WHERE user_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cartItems.put(
                            rs.getInt("book_id"),
                            rs.getInt("quantity")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return cartItems;
    }

    // Get complete cart details using JOIN
    public List<CartItem> getCartBooks(int userId) {

        List<CartItem> items = new ArrayList<>();

        String sql = """
                SELECT b.book_id, b.title, b.author,
                       b.price, c.quantity
                FROM cart c
                JOIN books b ON c.book_id = b.book_id
                WHERE c.user_id = ?
                ORDER BY c.added_at DESC
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(new CartItem(
                            rs.getInt("book_id"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getDouble("price"),
                            rs.getInt("quantity")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return items;
    }

    // Remove one book from cart
    public boolean removeFromCart(int userId, int bookId) {

        String sql = """
                DELETE FROM cart
                WHERE user_id = ? AND book_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, bookId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Clear the complete cart
    public boolean clearCart(int userId) {

        String sql = "DELETE FROM cart WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.executeUpdate();

            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
