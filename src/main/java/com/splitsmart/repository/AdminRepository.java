package com.splitsmart.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.splitsmart.config.DatabaseConnection;

public class AdminRepository {

    public boolean isAdmin(String userId) {

        String sql = "SELECT role FROM users WHERE user_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() &&
                    "ADMIN".equals(rs.getString("role"));
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Unable to verify administrator.", e);
        }
    }

    public Map<String, Object> getStatistics() {

        String sql = """
            SELECT
            (SELECT COUNT(*) FROM users) AS users,
            (SELECT COUNT(*) FROM expense_groups) AS groups_count,
            (SELECT COUNT(*) FROM expenses) AS expenses,
            (SELECT COUNT(*) FROM settlements) AS settlements,
            (SELECT COALESCE(SUM(total_amount), 0)
             FROM expenses) AS total_amount
            """;

        Map<String, Object> stats = new LinkedHashMap<>();

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                stats.put("users", rs.getInt("users"));
                stats.put("groups", rs.getInt("groups_count"));
                stats.put("expenses", rs.getInt("expenses"));
                stats.put("settlements", rs.getInt("settlements"));
                stats.put("amount", rs.getBigDecimal("total_amount"));
            }

            return stats;

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Unable to retrieve statistics.", e);
        }
    }

    public List<Map<String, Object>> getAllUsers() {

        String sql = """
            SELECT name, email, phone, role, created_at
            FROM users
            ORDER BY created_at DESC
            """;

        List<Map<String, Object>> users = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> user = new LinkedHashMap<>();

                user.put("name", rs.getString("name"));
                user.put("email", rs.getString("email"));
                user.put("phone", rs.getString("phone"));
                user.put("role", rs.getString("role"));
                user.put("joined", rs.getTimestamp("created_at"));

                users.add(user);
            }

            return users;

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Unable to retrieve users.", e);
        }
    }
}