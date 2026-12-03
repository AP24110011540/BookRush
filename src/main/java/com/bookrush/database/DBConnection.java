
package com.bookrush.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/bookrush";

    private static final String USER = "root";

    // Enter the MySQL root password you created during installation
    private static final String PASSWORD = "ASMITHA123";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
