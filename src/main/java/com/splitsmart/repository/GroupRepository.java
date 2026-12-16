package com.splitsmart.repository;

import com.splitsmart.config.DatabaseConnection;
import com.splitsmart.model.ExpenseGroup;
import com.splitsmart.model.GroupMember;
import com.splitsmart.enums.GroupType;
import com.splitsmart.enums.GroupRole;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GroupRepository {

    // CREATE GROUP
    public void createGroup(ExpenseGroup group) {

        String groupSql = """
                INSERT INTO expense_groups
                (group_id, group_name, description,
                 group_type, created_by, created_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        String memberSql = """
                INSERT INTO group_members
                (group_id, user_id, role)
                VALUES (?, ?, 'ADMIN')
                """;

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement g = con.prepareStatement(groupSql);
                    PreparedStatement m = con.prepareStatement(memberSql)) {

                g.setString(1, group.getGroupId());
                g.setString(2, group.getGroupName());
                g.setString(3, group.getDescription());
                g.setString(4, group.getGroupType().name());
                g.setString(5, group.getCreatedBy());
                g.setTimestamp(6,
                        Timestamp.valueOf(group.getCreatedAt()));

                g.executeUpdate();

                m.setString(1, group.getGroupId());
                m.setString(2, group.getCreatedBy());

                m.executeUpdate();

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to create group.", e);
        }
    }

    // ADD GROUP MEMBER
    public void addMember(GroupMember member) {

        String sql = """
                INSERT INTO group_members
                (group_id, user_id, role, joined_at)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, member.getGroupId());
            ps.setString(2, member.getUserId());
            ps.setString(3, member.getRole().name());
            ps.setTimestamp(4,
                    Timestamp.valueOf(member.getJoinedAt()));

            ps.executeUpdate();

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to add group member.", e);
        }
    }

    // FIND USER'S GROUPS
    public List<ExpenseGroup> findGroupsByUser(String userId) {

        String sql = """
                SELECT g.* FROM expense_groups g
                JOIN group_members m
                ON g.group_id = m.group_id
                WHERE m.user_id = ?
                ORDER BY g.created_at DESC
                """;

        List<ExpenseGroup> groups = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    groups.add(mapGroup(rs));
                }
            }

            return groups;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to retrieve groups.", e);
        }
    }

    // FIND GROUP BY ID
    public ExpenseGroup findById(String groupId) {

        String sql = """
                SELECT * FROM expense_groups
                WHERE group_id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, groupId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapGroup(rs);
                }
            }

            return null;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to find group.", e);
        }
    }

    // FIND GROUP MEMBERS
    public List<GroupMember> findMembers(String groupId) {

        String sql = """
                SELECT * FROM group_members
                WHERE group_id = ?
                ORDER BY joined_at
                """;

        List<GroupMember> members = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, groupId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    members.add(new GroupMember(
                            rs.getString("group_id"),
                            rs.getString("user_id"),
                            GroupRole.valueOf(rs.getString("role")),
                            rs.getTimestamp("joined_at")
                                    .toLocalDateTime()));
                }
            }

            return members;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to retrieve group members.", e);
        }
    }

    // GET MEMBER ROLE
    public GroupRole getRole(String groupId, String userId) {

        String sql = """
                SELECT role FROM group_members
                WHERE group_id = ? AND user_id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, groupId);
            ps.setString(2, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return GroupRole.valueOf(
                            rs.getString("role"));
                }
            }

            return null;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to check member role.", e);
        }
    }

    // CHECK MEMBERSHIP
    public boolean isMember(String groupId, String userId) {

        return getRole(groupId, userId) != null;
    }

    // CHECK ADMIN
    public boolean isAdmin(String groupId, String userId) {

        return getRole(groupId, userId) == GroupRole.ADMIN;
    }

    // REMOVE MEMBER
    public boolean removeMember(String groupId, String userId) {

        String sql = """
                DELETE FROM group_members
                WHERE group_id = ? AND user_id = ?
                AND role = 'MEMBER'
                """;

        return executeUpdate(sql, groupId, userId);
    }

    // UPDATE GROUP
    public boolean updateGroup(ExpenseGroup group) {

        String sql = """
                UPDATE expense_groups
                SET group_name = ?, description = ?,
                    group_type = ?
                WHERE group_id = ?
                """;

        return executeUpdate(
                sql,
                group.getGroupName(),
                group.getDescription(),
                group.getGroupType().name(),
                group.getGroupId());
    }

    // DELETE GROUP
    public boolean deleteGroup(String groupId) {

        String sql = """
                DELETE FROM expense_groups
                WHERE group_id = ?
                """;

        return executeUpdate(sql, groupId);
    }

    // CHECK WHETHER GROUP CONTAINS EXPENSES
    public boolean hasExpenses(String groupId) {

        String sql = """
                SELECT 1 FROM expenses
                WHERE group_id = ?
                LIMIT 1
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, groupId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to check group expenses.", e);
        }
    }

    // COMMON UPDATE METHOD
    private boolean executeUpdate(
            String sql, String... values) {

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 0; i < values.length; i++) {
                ps.setString(i + 1, values[i]);
            }

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to perform group operation.", e);
        }
    }

    // MAP DATABASE RECORD TO JAVA OBJECT
    private ExpenseGroup mapGroup(ResultSet rs)
            throws SQLException {

        return new ExpenseGroup(
                rs.getString("group_id"),
                rs.getString("group_name"),
                rs.getString("description"),
                GroupType.valueOf(rs.getString("group_type")),
                rs.getString("created_by"),
                rs.getTimestamp("created_at").toLocalDateTime());
    }
}