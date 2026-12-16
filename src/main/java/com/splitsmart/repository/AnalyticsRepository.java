package com.splitsmart.repository;

import com.splitsmart.config.DatabaseConnection;
import java.sql.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public class AnalyticsRepository {

    public Map<String, BigDecimal> getCategorySpending(
            String userId) {

        String sql = """
                SELECT e.category,
                       SUM(s.owed_amount) AS amount
                FROM expenses e
                JOIN expense_splits s
                ON e.expense_id = s.expense_id
                WHERE s.user_id = ?
                GROUP BY e.category
                ORDER BY amount DESC
                """;

        return getReport(sql, userId);
    }

    public Map<String, BigDecimal> getMonthlySpending(
            String userId) {

        String sql = """
                SELECT DATE_FORMAT(e.expense_date, '%Y-%m'),
                       SUM(s.owed_amount)
                FROM expenses e
                JOIN expense_splits s
                ON e.expense_id = s.expense_id
                WHERE s.user_id = ?
                GROUP BY DATE_FORMAT(e.expense_date, '%Y-%m')
                ORDER BY 1 DESC
                """;

        return getReport(sql, userId);
    }

    public Map<String, BigDecimal> getGroupSpending(
            String groupId) {

        String sql = """
                SELECT category, SUM(total_amount)
                FROM expenses
                WHERE group_id = ?
                GROUP BY category
                ORDER BY 2 DESC
                """;

        return getReport(sql, groupId);
    }

    public Map<String, BigDecimal> getPersonalSummary(
            String userId) {

        String sql = """
                SELECT 'Total expenses paid',
                       COALESCE(SUM(paid_amount), 0)
                FROM expense_payers
                WHERE user_id = ?

                UNION ALL

                SELECT 'Total personal spending',
                       COALESCE(SUM(owed_amount), 0)
                FROM expense_splits
                WHERE user_id = ?

                UNION ALL

                SELECT 'Highest personal expense share',
                       COALESCE(MAX(owed_amount), 0)
                FROM expense_splits
                WHERE user_id = ?

                UNION ALL

                SELECT 'Average expense share',
                       COALESCE(AVG(owed_amount), 0)
                FROM expense_splits
                WHERE user_id = ?

                UNION ALL

                SELECT 'Settlements paid',
                       COALESCE(SUM(amount), 0)
                FROM settlements
                WHERE from_user_id = ?

                UNION ALL

                SELECT 'Settlements received',
                       COALESCE(SUM(amount), 0)
                FROM settlements
                WHERE to_user_id = ?
                """;

        return getReport(sql,
                userId, userId, userId,
                userId, userId, userId);
    }

    public List<String> getExpenseHistory(
            String userId,
            LocalDate from,
            LocalDate to) {

        String sql = """
                SELECT e.description,
                       e.category,
                       e.expense_date,
                       s.owed_amount
                FROM expenses e
                JOIN expense_splits s
                ON e.expense_id = s.expense_id
                WHERE s.user_id = ?
                AND e.expense_date BETWEEN ? AND ?
                ORDER BY e.expense_date DESC
                """;

        List<String> history = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, userId);
            ps.setDate(2, java.sql.Date.valueOf(from));
            ps.setDate(3, java.sql.Date.valueOf(to));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    history.add(
                            rs.getDate("expense_date")
                                    + " | "
                                    + rs.getString("description")
                                    + " | "
                                    + rs.getString("category")
                                    + " | Rs."
                                    + rs.getBigDecimal("owed_amount"));
                }
            }

            return history;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to retrieve expense history.", e);
        }
    }

    private Map<String, BigDecimal> getReport(
            String sql, String... values) {

        Map<String, BigDecimal> report = new LinkedHashMap<>();

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 0; i < values.length; i++) {
                ps.setString(i + 1, values[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    report.put(
                            rs.getString(1),
                            rs.getBigDecimal(2));
                }
            }

            return report;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to generate report.", e);
        }
    }
}