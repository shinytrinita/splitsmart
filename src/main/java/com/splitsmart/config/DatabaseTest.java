package com.splitsmart.config;

import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseTest {

    public static void main(String[] args) {

        try (Connection conn =
                DatabaseConnection.getConnection()) {

            System.out.println("Database connected successfully!");
            System.out.println("Connected to: " + conn.getCatalog());

        } catch (SQLException e) {
            System.out.println("Connection failed!");
            System.out.println(e.getMessage());
        }
    }
}
