
package com.bookrush.dao;

import com.bookrush.database.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderHistoryDAO {

    // Existing method: order summary
    public List<String[]> getOrderHistory(int userId) {

        List<String[]> orders = new ArrayList<>();

        String sql = """
                SELECT order_id, order_date,
                       total_amount, status
                FROM orders
                WHERE user_id = ?
                ORDER BY order_date DESC
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    orders.add(new String[]{
                            String.valueOf(rs.getInt("order_id")),
                            String.valueOf(rs.getTimestamp("order_date")),
                            String.valueOf(rs.getDouble("total_amount")),
                            rs.getString("status")
                    });
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return orders;
    }

    // New method: order details with actual books
    public List<String[]> getOrderHistoryDetails(int userId) {

        List<String[]> details = new ArrayList<>();

        String sql = """
                SELECT
                    o.order_id,
                    o.order_date,
                    o.total_amount,
                    o.status,
                    oi.book_id,
                    b.title,
                    b.author,
                    oi.quantity,
                    oi.price,
                    b.cover_image
                FROM orders o
                LEFT JOIN order_items oi
                    ON o.order_id = oi.order_id
                LEFT JOIN books b
                    ON oi.book_id = b.book_id
                WHERE o.user_id = ?
                ORDER BY o.order_date DESC, oi.book_id
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    details.add(new String[]{
                            String.valueOf(rs.getInt("order_id")),
                            String.valueOf(rs.getTimestamp("order_date")),
                            String.valueOf(rs.getDouble("total_amount")),
                            rs.getString("status"),

                            String.valueOf(rs.getInt("book_id")),
                            rs.getString("title"),
                            rs.getString("author"),
                            String.valueOf(rs.getInt("quantity")),
                            String.valueOf(rs.getDouble("price")),
                            rs.getString("cover_image")
                    });
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return details;
    }
}
