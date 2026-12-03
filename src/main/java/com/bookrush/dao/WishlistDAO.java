package com.bookrush.dao;

import com.bookrush.database.DBConnection;
import com.bookrush.model.Book;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WishlistDAO {

    // Add a book to wishlist
    public boolean addToWishlist(int userId, int bookId) {

        String sql = """
                INSERT INTO wishlist (user_id, book_id)
                VALUES (?, ?)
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

    // Get wishlist books
    public List<Book> getWishlist(int userId) {

        List<Book> books = new ArrayList<>();

        String sql = """
                SELECT b.book_id, b.title, b.author,
                       b.isbn, b.category_id,
                       c.category_name, b.description,
                       b.price, b.stock
                FROM wishlist w
                JOIN books b ON w.book_id = b.book_id
                LEFT JOIN categories c
                    ON b.category_id = c.category_id
                WHERE w.user_id = ?
                ORDER BY w.added_at DESC
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Book book = new Book();

                    book.setBookId(rs.getInt("book_id"));
                    book.setTitle(rs.getString("title"));
                    book.setAuthor(rs.getString("author"));
                    book.setIsbn(rs.getString("isbn"));
                    book.setCategoryId(rs.getInt("category_id"));
                    book.setCategoryName(rs.getString("category_name"));
                    book.setDescription(rs.getString("description"));
                    book.setPrice(rs.getDouble("price"));
                    book.setStock(rs.getInt("stock"));

                    books.add(book);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return books;
    }

    // Remove a book from wishlist
    public boolean removeFromWishlist(int userId, int bookId) {

        String sql = """
                DELETE FROM wishlist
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
}