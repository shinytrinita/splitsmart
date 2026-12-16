package com.splitsmart.repository;

import com.splitsmart.model.User;
import com.splitsmart.config.DatabaseConnection;

import java.sql.*;
import java.util.Locale;

public class UserRepository {

    public void save(User user) {

        String sql = "INSERT INTO users " +
            "(user_id, name, email, phone, password_hash, created_at) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getUserId());
            ps.setString(2, user.getName());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getPasswordHash());
            ps.setTimestamp(6, Timestamp.valueOf(user.getCreatedAt()));

            ps.executeUpdate();

        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException(
                "Account details are already registered.", e);
        } catch (SQLException e) {
            throw new IllegalStateException(
                "Unable to save user.", e);
        }
    }

    public User findByEmail(String email) {

        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email.toLowerCase(Locale.ROOT));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new User(
                        rs.getString("user_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("password_hash"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                    );
                }
            }

            return null;

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Unable to retrieve user.", e);
        }
    }

    public boolean existsByEmail(String email) {
        return findByEmail(email) != null;
    }

    public boolean existsByPhone(String phone) {

        String sql = "SELECT 1 FROM users WHERE phone = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, phone);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Unable to verify phone number.", e);
        }
    }
    public User findByPhone(String phone) {
    return findUser("SELECT * FROM users WHERE phone = ?", phone);
}

public User findById(String userId) {
    return findUser("SELECT * FROM users WHERE user_id = ?", userId);
}

private User findUser(String sql, String value) {

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, value);

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return new User(
                    rs.getString("user_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("password_hash"),
                    rs.getTimestamp("created_at").toLocalDateTime()
                );
            }
        }

        return null;

    } catch (SQLException e) {
        throw new IllegalStateException("Unable to find user.", e);
    }
}
}