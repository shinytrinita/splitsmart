package com.splitsmart.repository;

import com.splitsmart.config.DatabaseConnection;
import com.splitsmart.model.Balance;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BalanceRepository {

    public Balance findUserBalance(String userId) {

        String sql = """
                SELECT
                    COALESCE((
                        SELECT SUM(paid_amount)
                        FROM expense_payers
                        WHERE user_id = ?
                    ), 0) AS total_paid,

                    COALESCE((
                        SELECT SUM(owed_amount)
                        FROM expense_splits
                        WHERE user_id = ?
                    ), 0) AS total_owed,

                    COALESCE((
                        SELECT SUM(amount)
                        FROM settlements
                        WHERE from_user_id = ?
                    ), 0) AS settlement_paid,

                    COALESCE((
                        SELECT SUM(amount)
                        FROM settlements
                        WHERE to_user_id = ?
                    ), 0) AS settlement_received
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 1; i <= 4; i++) {
                ps.setString(i, userId);
            }

            try (ResultSet rs = ps.executeQuery()) {

                rs.next();

                return mapBalance(rs, userId);
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to retrieve balance.", e);
        }
    }

    public List<Balance> findGroupBalances(
            String groupId) {

        String sql = """
                SELECT gm.user_id,

                    COALESCE((
                        SELECT SUM(ep.paid_amount)
                        FROM expense_payers ep
                        JOIN expenses e
                        ON ep.expense_id = e.expense_id
                        WHERE e.group_id = gm.group_id
                        AND ep.user_id = gm.user_id
                    ), 0) AS total_paid,

                    COALESCE((
                        SELECT SUM(es.owed_amount)
                        FROM expense_splits es
                        JOIN expenses e
                        ON es.expense_id = e.expense_id
                        WHERE e.group_id = gm.group_id
                        AND es.user_id = gm.user_id
                    ), 0) AS total_owed,

                    COALESCE((
                        SELECT SUM(s.amount)
                        FROM settlements s
                        WHERE s.group_id = gm.group_id
                        AND s.from_user_id = gm.user_id
                    ), 0) AS settlement_paid,

                    COALESCE((
                        SELECT SUM(s.amount)
                        FROM settlements s
                        WHERE s.group_id = gm.group_id
                        AND s.to_user_id = gm.user_id
                    ), 0) AS settlement_received

                FROM group_members gm
                WHERE gm.group_id = ?
                ORDER BY gm.user_id
                """;

        List<Balance> balances = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, groupId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    balances.add(mapBalance(
                            rs, rs.getString("user_id")));
                }
            }

            return balances;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to retrieve group balances.", e);
        }
    }

    private Balance mapBalance(
            ResultSet rs, String userId)
            throws SQLException {

        return new Balance(
                userId,
                rs.getBigDecimal("total_paid"),
                rs.getBigDecimal("total_owed"),
                rs.getBigDecimal("settlement_paid"),
                rs.getBigDecimal("settlement_received"));
    }
}