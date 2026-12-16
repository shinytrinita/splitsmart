package com.splitsmart.repository;

import com.splitsmart.config.DatabaseConnection;
import com.splitsmart.model.Expense;
import com.splitsmart.model.ExpensePayer;
import com.splitsmart.model.ExpenseSplit;
import com.splitsmart.enums.ExpenseCategory;
import com.splitsmart.enums.SplitType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExpenseRepository {

    // CREATE EXPENSE
    public void saveExpense(
            Expense expense,
            List<ExpensePayer> payers,
            List<ExpenseSplit> splits) {

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                insertExpense(con, expense);
                insertPayers(con, payers);
                insertSplits(con, splits);

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to save expense.", e);
        }
    }

    // INSERT MAIN EXPENSE
    private void insertExpense(
            Connection con, Expense expense)
            throws SQLException {

        String sql = """
                INSERT INTO expenses
                (expense_id, group_id, description,
                 total_amount, category, split_type,
                 created_by, expense_date, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, expense.getExpenseId());
            ps.setString(2, expense.getGroupId());
            ps.setString(3, expense.getDescription());
            ps.setBigDecimal(4, expense.getTotalAmount());
            ps.setString(5, expense.getCategory().name());
            ps.setString(6, expense.getSplitType().name());
            ps.setString(7, expense.getCreatedBy());

            ps.setDate(8,
                    Date.valueOf(expense.getExpenseDate()));

            ps.setTimestamp(9,
                    Timestamp.valueOf(expense.getCreatedAt()));

            ps.executeUpdate();
        }
    }

    // INSERT ALL PAYERS
    private void insertPayers(
            Connection con, List<ExpensePayer> payers)
            throws SQLException {

        String sql = """
                INSERT INTO expense_payers
                (expense_id, user_id, paid_amount)
                VALUES (?, ?, ?)
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            for (ExpensePayer payer : payers) {

                ps.setString(1, payer.getExpenseId());
                ps.setString(2, payer.getUserId());
                ps.setBigDecimal(3, payer.getPaidAmount());

                ps.addBatch();
            }

            ps.executeBatch();
        }
    }

    // INSERT ALL SPLITS
    private void insertSplits(
            Connection con, List<ExpenseSplit> splits)
            throws SQLException {

        String sql = """
                INSERT INTO expense_splits
                (expense_id, user_id, owed_amount)
                VALUES (?, ?, ?)
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            for (ExpenseSplit split : splits) {

                ps.setString(1, split.getExpenseId());
                ps.setString(2, split.getUserId());
                ps.setBigDecimal(3, split.getOwedAmount());

                ps.addBatch();
            }

            ps.executeBatch();
        }
    }

    // FIND EXPENSE BY ID
    public Expense findById(String expenseId) {

        String sql = """
                SELECT * FROM expenses
                WHERE expense_id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, expenseId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapExpense(rs);
                }
            }

            return null;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to find expense.", e);
        }
    }

    // FIND ALL EXPENSES IN A GROUP
    public List<Expense> findByGroup(String groupId) {

        String sql = """
                SELECT * FROM expenses
                WHERE group_id = ?
                ORDER BY expense_date DESC, created_at DESC
                """;

        List<Expense> expenses = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, groupId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    expenses.add(mapExpense(rs));
                }
            }

            return expenses;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to retrieve group expenses.", e);
        }
    }

    // FIND EXPENSES INVOLVING A USER
    public List<Expense> findByUser(String userId) {

        String sql = """
                SELECT e.* FROM expenses e
                WHERE e.created_by = ?
                OR EXISTS (
                    SELECT 1 FROM expense_payers p
                    WHERE p.expense_id = e.expense_id
                    AND p.user_id = ?
                )
                OR EXISTS (
                    SELECT 1 FROM expense_splits s
                    WHERE s.expense_id = e.expense_id
                    AND s.user_id = ?
                )
                ORDER BY e.expense_date DESC,
                         e.created_at DESC
                """;

        List<Expense> expenses = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, userId);
            ps.setString(2, userId);
            ps.setString(3, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    expenses.add(mapExpense(rs));
                }
            }

            return expenses;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to retrieve user expenses.", e);
        }
    }

    // GET ALL PAYERS OF AN EXPENSE
    public List<ExpensePayer> findPayers(String expenseId) {

        String sql = """
                SELECT * FROM expense_payers
                WHERE expense_id = ?
                """;

        List<ExpensePayer> payers = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, expenseId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    payers.add(new ExpensePayer(
                            rs.getString("expense_id"),
                            rs.getString("user_id"),
                            rs.getBigDecimal("paid_amount")));
                }
            }

            return payers;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to retrieve expense payers.", e);
        }
    }

    // GET ALL SPLITS OF AN EXPENSE
    public List<ExpenseSplit> findSplits(String expenseId) {

        String sql = """
                SELECT * FROM expense_splits
                WHERE expense_id = ?
                """;

        List<ExpenseSplit> splits = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, expenseId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    splits.add(new ExpenseSplit(
                            rs.getString("expense_id"),
                            rs.getString("user_id"),
                            rs.getBigDecimal("owed_amount")));
                }
            }

            return splits;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to retrieve expense splits.", e);
        }
    }

    // UPDATE EXPENSE AND ITS FINANCIAL RECORDS
    public boolean updateExpense(
            Expense expense,
            List<ExpensePayer> payers,
            List<ExpenseSplit> splits) {

        String sql = """
                UPDATE expenses
                SET description = ?, total_amount = ?,
                    category = ?, split_type = ?,
                    expense_date = ?
                WHERE expense_id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, expense.getDescription());
                ps.setBigDecimal(2, expense.getTotalAmount());
                ps.setString(3, expense.getCategory().name());
                ps.setString(4, expense.getSplitType().name());

                ps.setDate(5,
                        Date.valueOf(expense.getExpenseDate()));

                ps.setString(6, expense.getExpenseId());

                if (ps.executeUpdate() == 0) {

                    con.rollback();
                    return false;
                }

                deleteFinancialRecords(
                        con, expense.getExpenseId());

                insertPayers(con, payers);
                insertSplits(con, splits);

                con.commit();

                return true;

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to update expense.", e);
        }
    }

    // REMOVE OLD PAYERS AND SPLITS DURING UPDATE
    private void deleteFinancialRecords(
            Connection con, String expenseId)
            throws SQLException {

        String payerSql = """
                DELETE FROM expense_payers
                WHERE expense_id = ?
                """;

        String splitSql = """
                DELETE FROM expense_splits
                WHERE expense_id = ?
                """;

        try (PreparedStatement p = con.prepareStatement(payerSql);
                PreparedStatement s = con.prepareStatement(splitSql)) {

            p.setString(1, expenseId);
            p.executeUpdate();

            s.setString(1, expenseId);
            s.executeUpdate();
        }
    }

    // DELETE EXPENSE
    public boolean deleteExpense(String expenseId) {

        String sql = """
                DELETE FROM expenses
                WHERE expense_id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, expenseId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to delete expense.", e);
        }
    }

    // CONVERT DATABASE ROW INTO JAVA OBJECT
    private Expense mapExpense(ResultSet rs)
            throws SQLException {

        return new Expense(
                rs.getString("expense_id"),
                rs.getString("group_id"),
                rs.getString("description"),
                rs.getBigDecimal("total_amount"),

                ExpenseCategory.valueOf(
                        rs.getString("category")),

                SplitType.valueOf(
                        rs.getString("split_type")),

                rs.getString("created_by"),

                rs.getDate("expense_date").toLocalDate(),

                rs.getTimestamp("created_at").toLocalDateTime());
    }
}
