
package com.bookrush.dao;

import com.bookrush.database.DBConnection;
import com.bookrush.model.User;
import com.bookrush.security.PasswordUtil;

import java.sql.*;

public class UserDAO {

    public boolean registerUser(User user) {

        String sql = """
                INSERT INTO users
                (name, email, password, phone, address, role)
                VALUES (?, ?, ?, ?, ?, 'CUSTOMER')
                """;

        String hashedPassword =
                PasswordUtil.hashPassword(user.getPassword());

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, hashedPassword);
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getAddress());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Registration failed: " + e.getMessage());
            return false;
        }
    }

    public User loginUser(String email, String password) {

        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String storedPassword =
                            rs.getString("password");

                    boolean validPassword;

                    if (storedPassword.contains("$")) {

                        validPassword =
                                PasswordUtil.verifyPassword(
                                        password, storedPassword);

                    } else {

                        // Verify an existing plain-text password.
                        validPassword =
                                storedPassword.equals(password);

                        // Upgrade it to a secure hash after successful login.
                        if (validPassword) {
                            String hashed =
                                    PasswordUtil.hashPassword(password);

                            try (PreparedStatement update =
                                    con.prepareStatement(
                                            "UPDATE users SET password = ? WHERE user_id = ?")) {

                                update.setString(1, hashed);
                                update.setInt(2, rs.getInt("user_id"));
                                update.executeUpdate();
                            }
                        }
                    }

                    if (validPassword) {
                        return new User(
                                rs.getInt("user_id"),
                                rs.getString("name"),
                                rs.getString("email"),
                                "PROTECTED",
                                rs.getString("phone"),
                                rs.getString("address"),
                                rs.getString("role")
                        );
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Login failed: " + e.getMessage());
        }

        return null;
    }
}
