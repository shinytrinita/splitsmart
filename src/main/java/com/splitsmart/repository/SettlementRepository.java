package com.splitsmart.repository;

import com.splitsmart.config.DatabaseConnection;
import com.splitsmart.model.Settlement;
import com.splitsmart.enums.PaymentMethod;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SettlementRepository {

    public void save(Settlement settlement) {

        String sql = """
                INSERT INTO settlements
                (settlement_id, group_id, from_user_id,
                 to_user_id, amount, payment_method,
                 notes, settlement_date)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1,
                    settlement.getSettlementId());

            ps.setString(2,
                    settlement.getGroupId());

            ps.setString(3,
                    settlement.getFromUserId());

            ps.setString(4,
                    settlement.getToUserId());

            ps.setBigDecimal(5,
                    settlement.getAmount());

            ps.setString(6,
                    settlement.getPaymentMethod().name());

            ps.setString(7,
                    settlement.getNotes());

            ps.setDate(8, Date.valueOf(
                    settlement.getSettlementDate()));

            ps.executeUpdate();

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to save settlement.", e);
        }
    }

    public List<Settlement> findByUser(
            String userId) {

        String sql = """
                SELECT * FROM settlements
                WHERE from_user_id = ?
                   OR to_user_id = ?
                ORDER BY created_at DESC
                """;

        return findSettlements(sql, userId, userId);
    }

    public List<Settlement> findByGroup(
            String groupId) {

        String sql = """
                SELECT * FROM settlements
                WHERE group_id = ?
                ORDER BY created_at DESC
                """;

        return findSettlements(sql, groupId);
    }

    private List<Settlement> findSettlements(
            String sql, String... values) {

        List<Settlement> settlements = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 0; i < values.length; i++) {
                ps.setString(i + 1, values[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    settlements.add(new Settlement(
                            rs.getString("settlement_id"),
                            rs.getString("group_id"),
                            rs.getString("from_user_id"),
                            rs.getString("to_user_id"),
                            rs.getBigDecimal("amount"),
                            PaymentMethod.valueOf(
                                    rs.getString("payment_method")),
                            rs.getString("notes"),
                            rs.getDate("settlement_date")
                                    .toLocalDate()));
                }
            }

            return settlements;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to retrieve settlements.", e);
        }
    }
}