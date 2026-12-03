package com.bookrush.dao;

import com.bookrush.database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {

    // Add a review for a book
    public boolean addReview(int userId, int bookId,
                             int rating, String comment) {

        String sql = """
                INSERT INTO reviews
                (user_id, book_id, rating, comment)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, bookId);
            ps.setInt(3, rating);
            ps.setString(4, comment);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Retrieve reviews for a particular book
    public List<String[]> getReviews(int bookId) {

        List<String[]> reviews = new ArrayList<>();

        String sql = """
                SELECT u.name, r.rating, r.comment, r.review_date
                FROM reviews r
                JOIN users u ON r.user_id = u.user_id
                WHERE r.book_id = ?
                ORDER BY r.review_date DESC
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    reviews.add(new String[]{
                            rs.getString("name"),
                            String.valueOf(rs.getInt("rating")),
                            rs.getString("comment"),
                            String.valueOf(rs.getTimestamp("review_date"))
                    });
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return reviews;
    }

    // Calculate average rating for a book
    public double getAverageRating(int bookId) {

        String sql = """
                SELECT AVG(rating)
                FROM reviews
                WHERE book_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }
}