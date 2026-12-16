package com.splitsmart.repository;

import com.splitsmart.config.DatabaseConnection;
import com.splitsmart.model.Friendship;
import com.splitsmart.enums.FriendshipStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FriendshipRepository {

    public void save(Friendship friendship) {

        String sql = "INSERT INTO friendships " +
                "(friendship_id, user_id, friend_id, status, created_at) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, friendship.getFriendshipId());
            ps.setString(2, friendship.getUserId());
            ps.setString(3, friendship.getFriendId());
            ps.setString(4, friendship.getStatus().name());
            ps.setTimestamp(5,
                    Timestamp.valueOf(friendship.getCreatedAt()));

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to send friend request.", e);
        }
    }

    public boolean exists(String userId, String friendId) {

        String sql = "SELECT 1 FROM friendships WHERE " +
                "(user_id = ? AND friend_id = ?) OR " +
                "(user_id = ? AND friend_id = ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, userId);
            ps.setString(2, friendId);
            ps.setString(3, friendId);
            ps.setString(4, userId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to check friendship.", e);
        }
    }

    public List<Friendship> findIncomingRequests(String userId) {

        return findByQuery(
                "SELECT * FROM friendships WHERE friend_id = ? " +
                        "AND status = 'PENDING'",
                userId);
    }

    public List<Friendship> findOutgoingRequests(String userId) {

        return findByQuery(
                "SELECT * FROM friendships WHERE user_id = ? " +
                        "AND status = 'PENDING'",
                userId);
    }

    public List<Friendship> findFriends(String userId) {

        String sql = "SELECT * FROM friendships WHERE " +
                "(user_id = ? OR friend_id = ?) " +
                "AND status = 'ACCEPTED'";

        return findByQuery(sql, userId, userId);
    }

    public boolean updateStatus(String friendshipId,
            String receiverId,
            FriendshipStatus status) {

        if (status == FriendshipStatus.PENDING) {
            throw new IllegalArgumentException("Invalid status.");
        }

        String sql = "UPDATE friendships SET status = ? " +
                "WHERE friendship_id = ? AND friend_id = ? " +
                "AND status = 'PENDING'";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setString(2, friendshipId);
            ps.setString(3, receiverId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to update request.", e);
        }
    }

    private List<Friendship> findByQuery(
            String sql, String... values) {

        List<Friendship> friendships = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 0; i < values.length; i++) {
                ps.setString(i + 1, values[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    friendships.add(new Friendship(
                            rs.getString("friendship_id"),
                            rs.getString("user_id"),
                            rs.getString("friend_id"),
                            FriendshipStatus.valueOf(
                                    rs.getString("status")),
                            rs.getTimestamp("created_at")
                                    .toLocalDateTime()));
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to retrieve friendships.", e);
        }

        return friendships;
    }
}