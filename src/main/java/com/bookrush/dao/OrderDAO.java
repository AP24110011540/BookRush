package com.bookrush.dao;

import com.bookrush.database.DBConnection;

import java.sql.*;

public class OrderDAO {

    public boolean placeOrder(int userId, String address,
                              String paymentMethod) {

        String cartSQL = """
                SELECT c.book_id, c.quantity, b.price, b.stock
                FROM cart c
                JOIN books b ON c.book_id = b.book_id
                WHERE c.user_id = ?
                FOR UPDATE
                """;

        String orderSQL = """
                INSERT INTO orders (user_id, total_amount, status)
                VALUES (?, ?, 'CONFIRMED')
                """;

        String itemSQL = """
                INSERT INTO order_items
                (order_id, book_id, quantity, price)
                VALUES (?, ?, ?, ?)
                """;

        String stockSQL = """
                UPDATE books
                SET stock = stock - ?
                WHERE book_id = ? AND stock >= ?
                """;

        String logSQL = """
                INSERT INTO inventory_logs
                (book_id, quantity_changed, operation, remarks)
                VALUES (?, ?, 'SALE', 'Stock reduced after order')
                """;

        String paymentSQL = """
                INSERT INTO payments
                (order_id, payment_method, payment_status, amount)
                VALUES (?, ?, 'PENDING', ?)
                """;

        String deliverySQL = """
                INSERT INTO delivery
                (order_id, delivery_address, delivery_status)
                VALUES (?, ?, 'PROCESSING')
                """;

        String clearCartSQL =
                "DELETE FROM cart WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                double total = 0;

                try (PreparedStatement ps =
                             con.prepareStatement(cartSQL)) {

                    ps.setInt(1, userId);

                    try (ResultSet rs = ps.executeQuery()) {

                        while (rs.next()) {

                            int quantity = rs.getInt("quantity");
                            int stock = rs.getInt("stock");

                            if (quantity > stock) {
                                throw new SQLException(
                                        "Insufficient stock for a book.");
                            }

                            total += rs.getDouble("price") * quantity;
                        }
                    }
                }

                if (total <= 0) {
                    throw new SQLException("Your cart is empty.");
                }

                int orderId;

                try (PreparedStatement ps =
                             con.prepareStatement(
                                     orderSQL,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, userId);
                    ps.setDouble(2, total);
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                    "Order creation failed.");
                        }
                        orderId = rs.getInt(1);
                    }
                }

                try (PreparedStatement cartPS =
                             con.prepareStatement(cartSQL);
                     PreparedStatement itemPS =
                             con.prepareStatement(itemSQL);
                     PreparedStatement stockPS =
                             con.prepareStatement(stockSQL);
                     PreparedStatement logPS =
                             con.prepareStatement(logSQL)) {

                    cartPS.setInt(1, userId);

                    try (ResultSet rs = cartPS.executeQuery()) {

                        while (rs.next()) {

                            int bookId = rs.getInt("book_id");
                            int quantity = rs.getInt("quantity");
                            double price = rs.getDouble("price");

                            itemPS.setInt(1, orderId);
                            itemPS.setInt(2, bookId);
                            itemPS.setInt(3, quantity);
                            itemPS.setDouble(4, price);
                            itemPS.executeUpdate();

                            stockPS.setInt(1, quantity);
                            stockPS.setInt(2, bookId);
                            stockPS.setInt(3, quantity);

                            if (stockPS.executeUpdate() != 1) {
                                throw new SQLException(
                                        "Stock update failed.");
                            }

                            logPS.setInt(1, bookId);
                            logPS.setInt(2, -quantity);
                            logPS.executeUpdate();
                        }
                    }
                }

                try (PreparedStatement ps =
                             con.prepareStatement(paymentSQL)) {

                    ps.setInt(1, orderId);
                    ps.setString(2, paymentMethod);
                    ps.setDouble(3, total);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps =
                             con.prepareStatement(deliverySQL)) {

                    ps.setInt(1, orderId);
                    ps.setString(2, address);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps =
                             con.prepareStatement(clearCartSQL)) {

                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (Exception e) {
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
}