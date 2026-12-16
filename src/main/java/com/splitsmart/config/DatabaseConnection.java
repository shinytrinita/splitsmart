package com.splitsmart.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
        "jdbc:mysql://localhost:3306/splitsmart";

    private static final String USER = "root";

    public static Connection getConnection()
            throws SQLException {

        String password = System.getenv("DB_PASSWORD");

        if (password == null) {
            throw new SQLException("DB_PASSWORD is not configured.");
        }

        return DriverManager.getConnection(
            URL, USER, password
        );
    }
}