package com.splitsmart.ui;

import com.splitsmart.model.*;
import com.splitsmart.enums.*;
import com.splitsmart.service.ExpenseManagementService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.DateTimeException;
import java.util.*;

public class ExpenseManagementMenu {

    private final Scanner scanner;

    private final ExpenseManagementService service = new ExpenseManagementService();

    public ExpenseManagementMenu(Scanner scanner) {

        this.scanner = scanner;
    }

    public void show(User user) {

        while (true) {

            System.out.println(
                    "\n===== MODIFY EXPENSES =====");

            System.out.println("1. View Created Expenses");
            System.out.println("2. Edit Expense Description");
            System.out.println("3. Delete Expense");
            System.out.println("4. Edit Category and Date");
            System.out.println("5. Edit Amount and Split");
            System.out.println("0. Back");
            System.out.print("Enter choice: ");

            try {

                switch (scanner.nextLine().trim()) {

                    case "1":
                        showExpenses(user);
                        break;

                    case "2":
                        editDescription(user);
                        break;

                    case "3":
                        deleteExpense(user);
                        break;

                    case "4":
                        editDetails(user);
                        break;

                    case "5":
                        editFinancialDetails(user);
                        break;

                    case "0":
                        return;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (IllegalArgumentException | IllegalStateException | ArithmeticException | DateTimeException e) {

                System.out.println(
                        "Error: " + e.getMessage());
            }
        }
    }

    private List<Expense> showExpenses(User user) {

        List<Expense> expenses = service.getCreatedExpenses(user.getUserId());

        if (expenses.isEmpty()) {

            System.out.println("No expenses created.");
            return expenses;
        }

        for (int i = 0; i < expenses.size(); i++) {

            Expense e = expenses.get(i);

            System.out.println(
                    (i + 1) + ". "
                            + e.getDescription()
                            + " | Rs." + e.getTotalAmount()
                            + " | " + e.getExpenseDate());
        }

        return expenses;
    }

    private Expense selectExpense(User user) {

        List<Expense> expenses = showExpenses(user);

        if (expenses.isEmpty()) {
            return null;
        }

        System.out.print("Select expense: ");

        return expenses.get(readIndex(expenses.size()));
    }

    private void editDescription(User user) {

        Expense expense = selectExpense(user);

        if (expense == null)
            return;

        System.out.print("Enter new description: ");

        service.editExpense(
                expense.getExpenseId(),
                user.getUserId(),
                scanner.nextLine());

        System.out.println("Expense updated successfully!");
    }

    private void editDetails(User user) {

        Expense expense = selectExpense(user);

        if (expense == null)
            return;

        ExpenseCategory category = selectEnum(ExpenseCategory.values());

        System.out.print("New date (YYYY-MM-DD): ");

        LocalDate date = LocalDate.parse(
                scanner.nextLine().trim());

        service.editDetails(
                expense.getExpenseId(),
                user.getUserId(),
                expense.getDescription(),
                category,
                date);

        System.out.println("Expense details updated!");
    }

    private void editFinancialDetails(User user) {

        Expense expense = selectExpense(user);

        if (expense == null)
            return;

        String id = expense.getExpenseId();
        String userId = user.getUserId();

        service.validateFinancialEdit(id, userId);

        System.out.println(
                "Current amount: Rs."
                        + expense.getTotalAmount());

        System.out.print("Enter new total amount: ");

        BigDecimal total = readAmount();

        List<ExpensePayer> payers = service.getPayers(id, userId);

        List<BigDecimal> payerAmounts = new ArrayList<>();

        if (payers.size() == 1) {

            payerAmounts.add(total);

        } else {

            for (ExpensePayer payer : payers) {

                System.out.print("Amount paid by "
                        + service.getUserName(payer.getUserId())
                        + ": ");

                payerAmounts.add(readAmount());
            }
        }

        System.out.println("Select new split type:");

        SplitType type = selectEnum(SplitType.values());

        List<BigDecimal> splitValues = new ArrayList<>();

        if (type != SplitType.EQUAL) {

            for (ExpenseSplit split : service.getSplits(id, userId)) {

                System.out.print(type + " value for "
                        + service.getUserName(split.getUserId())
                        + ": ");

                splitValues.add(readAmount());
            }
        }

        System.out.print(
                "Confirm financial changes? (yes/no): ");

        if (!scanner.nextLine().trim()
                .equalsIgnoreCase("yes")) {

            System.out.println("Update cancelled.");
            return;
        }

        service.editFinancialDetails(
                id,
                userId,
                total,
                type,
                payerAmounts,
                splitValues);

        System.out.println("Expense updated successfully!");
        System.out.println("Balances recalculated.");
    }

    private void deleteExpense(User user) {

        Expense expense = selectExpense(user);

        if (expense == null)
            return;

        System.out.println(
                "Deleting: " + expense.getDescription());

        System.out.print("Confirm deletion? (yes/no): ");

        if (!scanner.nextLine().trim()
                .equalsIgnoreCase("yes")) {

            System.out.println("Deletion cancelled.");
            return;
        }

        service.deleteExpense(
                expense.getExpenseId(),
                user.getUserId());

        System.out.println("Expense deleted successfully!");
    }

    private BigDecimal readAmount() {

        return new BigDecimal(scanner.nextLine().trim());
    }

    private int readIndex(int size) {

        int index = Integer.parseInt(
                scanner.nextLine().trim()) - 1;

        if (index < 0 || index >= size) {

            throw new IllegalArgumentException(
                    "Invalid selection.");
        }

        return index;
    }

    private <T extends Enum<T>> T selectEnum(T[] values) {

        for (int i = 0; i < values.length; i++) {

            System.out.println(
                    (i + 1) + ". " + values[i]);
        }

        System.out.print("Enter choice: ");

        return values[readIndex(values.length)];
    }
}