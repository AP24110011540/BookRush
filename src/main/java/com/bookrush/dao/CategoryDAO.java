
package com.bookrush.dao;

import com.bookrush.database.DBConnection;
import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class CategoryDAO {

    public Map<Integer, String> getAllCategories() {

        Map<Integer, String> categories = new LinkedHashMap<>();

        String sql = "SELECT category_id, category_name FROM categories ORDER BY category_name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                categories.put(
                    rs.getInt("category_id"),
                    rs.getString("category_name")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return categories;
    }
}
