package com.splitsmart.ui;

import com.splitsmart.model.*;
import com.splitsmart.enums.*;
import com.splitsmart.service.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.DateTimeException;
import java.util.*;

public class ExpenseMenu {

    private final Scanner scanner;
    private final ExpenseService expenseService;
    private final GroupService groupService;
    private final FriendshipService friendshipService;

    public ExpenseMenu(
            Scanner scanner,
            ExpenseService expenseService,
            GroupService groupService,
            FriendshipService friendshipService) {

        this.scanner = scanner;
        this.expenseService = expenseService;
        this.groupService = groupService;
        this.friendshipService = friendshipService;
    }

    public void show(User user) {

        while (true) {

            System.out.println("\n===== EXPENSE MANAGEMENT =====");
            System.out.println("1. Add Group Expense");
            System.out.println("2. Add Expense with Friends");
            System.out.println("3. View My Expenses");
            System.out.println("4. View Group Expenses");
            System.out.println("5. View Expense Details");
            System.out.println("0. Back");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine().trim();

            try {

                switch (choice) {

                    case "1":
                        addExpense(user, true);
                        break;

                    case "2":
                        addExpense(user, false);
                        break;

                    case "3":
                        showExpenses(
                                expenseService.getMyExpenses(
                                        user.getUserId()));
                        break;

                    case "4":
                        viewGroupExpenses(user);
                        break;

                    case "5":
                        viewExpenseDetails(user);
                        break;

                    case "0":
                        return;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (IllegalArgumentException | IllegalStateException | ArithmeticException | DateTimeException e) {

                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // ADD GROUP OR INDIVIDUAL EXPENSE
    private void addExpense(User user, boolean isGroup) {

        String userId = user.getUserId();
        String groupId = null;

        List<User> availableUsers = new ArrayList<>();

        if (isGroup) {

            ExpenseGroup group = selectGroup(userId);

            groupId = group.getGroupId();

            List<GroupMember> members = groupService.getGroupMembers(groupId, userId);

            for (GroupMember member : members) {

                User person = expenseService.getUserById(
                        member.getUserId());

                if (person != null) {
                    availableUsers.add(person);
                }
            }

        } else {

            availableUsers.add(user);

            availableUsers.addAll(
                    friendshipService.getFriends(userId));
        }

        System.out.print("Expense description: ");
        String description = scanner.nextLine();

        System.out.print("Total amount (Rs): ");
        BigDecimal total = readAmount();

        ExpenseCategory category = selectEnum(
                ExpenseCategory.values(), "Select category");

        System.out.print(
                "Expense date (YYYY-MM-DD or Enter for today): ");

        String dateInput = scanner.nextLine().trim();

        LocalDate date = dateInput.isEmpty()
                ? LocalDate.now()
                : LocalDate.parse(dateInput);

        // SELECT PAYERS
        System.out.println("\nSelect who paid:");

        List<User> selectedPayers = selectUsers(availableUsers);

        Map<String, BigDecimal> payerAmounts = new LinkedHashMap<>();

        if (selectedPayers.size() == 1) {

            payerAmounts.put(
                    selectedPayers.get(0).getUserId(), total);

        } else {

            for (User payer : selectedPayers) {

                System.out.print(
                        "Amount paid by " + payer.getName() + ": ");

                payerAmounts.put(
                        payer.getUserId(), readAmount());
            }
        }

        // SELECT PARTICIPANTS
        System.out.println("\nSelect expense participants:");

        List<User> selectedParticipants = selectUsers(availableUsers);

        List<String> participantIds = new ArrayList<>();

        for (User participant : selectedParticipants) {
            participantIds.add(participant.getUserId());
        }

        // SELECT SPLIT METHOD
        SplitType splitType = selectEnum(
                SplitType.values(), "Select split method");

        List<BigDecimal> splitValues = new ArrayList<>();

        if (splitType != SplitType.EQUAL) {

            for (User participant : selectedParticipants) {

                String label;

                switch (splitType) {

                    case EXACT:
                        label = "Amount";
                        break;

                    case PERCENTAGE:
                        label = "Percentage";
                        break;

                    case SHARES:
                        label = "Number of shares";
                        break;

                    default:
                        label = "Value";
                }

                System.out.print(
                        label + " for "
                                + participant.getName() + ": ");

                splitValues.add(readAmount());
            }
        }

        // CONFIRM EXPENSE
        System.out.println("\n===== CONFIRM EXPENSE =====");
        System.out.println("Description: " + description);
        System.out.println("Total: Rs." + total);
        System.out.println("Category: " + category);
        System.out.println("Split method: " + splitType);
        System.out.println("Payers: " + selectedPayers.size());
        System.out.println(
                "Participants: " + selectedParticipants.size());

        System.out.print("Save expense? (yes/no): ");

        if (!scanner.nextLine().trim()
                .equalsIgnoreCase("yes")) {

            System.out.println("Expense cancelled.");
            return;
        }

        Expense expense = expenseService.createExpense(
                groupId,
                description,
                total,
                category,
                splitType,
                userId,
                date,
                payerAmounts,
                participantIds,
                splitValues);

        System.out.println("Expense added successfully!");

        printExpenseDetails(expense, userId);
    }

    // SELECT A GROUP
    private ExpenseGroup selectGroup(String userId) {

        List<ExpenseGroup> groups = groupService.getMyGroups(userId);

        if (groups.isEmpty()) {

            throw new IllegalArgumentException(
                    "You have no groups.");
        }

        System.out.println("\n===== MY GROUPS =====");

        for (int i = 0; i < groups.size(); i++) {

            System.out.println((i + 1) + ". "
                    + groups.get(i).getGroupName());
        }

        return groups.get(readIndex(groups.size()));
    }

    // SELECT ONE OR MULTIPLE USERS
    private List<User> selectUsers(List<User> users) {

        if (users.isEmpty()) {

            throw new IllegalArgumentException(
                    "No users available.");
        }

        for (int i = 0; i < users.size(); i++) {

            System.out.println((i + 1) + ". "
                    + users.get(i).getName());
        }

        System.out.println(
                "Enter numbers separated by commas or type ALL:");

        String input = scanner.nextLine().trim();

        if (input.equalsIgnoreCase("ALL")) {
            return new ArrayList<>(users);
        }

        Set<Integer> selected = new LinkedHashSet<>();

        for (String part : input.split(",", -1)) {

            int index = Integer.parseInt(part.trim()) - 1;

            if (index < 0 || index >= users.size()) {

                throw new IllegalArgumentException(
                        "Invalid user selection.");
            }

            if (!selected.add(index)) {

                throw new IllegalArgumentException(
                        "Duplicate selection.");
            }
        }

        List<User> result = new ArrayList<>();

        for (int index : selected) {
            result.add(users.get(index));
        }

        return result;
    }

    // VIEW GROUP EXPENSES
    private void viewGroupExpenses(User user) {

        ExpenseGroup group = selectGroup(user.getUserId());

        List<Expense> expenses = expenseService.getGroupExpenses(
                group.getGroupId(), user.getUserId());

        showExpenses(expenses);

        if (!expenses.isEmpty()) {

            System.out.print(
                    "View an expense in detail? (yes/no): ");

            if (scanner.nextLine().trim()
                    .equalsIgnoreCase("yes")) {

                Expense expense = expenses.get(readIndex(expenses.size()));

                printExpenseDetails(
                        expense, user.getUserId());
            }
        }
    }

    // DISPLAY EXPENSE HISTORY
    private void showExpenses(List<Expense> expenses) {

        if (expenses.isEmpty()) {

            System.out.println("No expenses found.");
            return;
        }

        System.out.println("\n===== EXPENSE HISTORY =====");

        for (int i = 0; i < expenses.size(); i++) {

            Expense expense = expenses.get(i);

            System.out.println(
                    (i + 1) + ". "
                            + expense.getDescription()
                            + " | Rs." + expense.getTotalAmount()
                            + " | " + expense.getCategory()
                            + " | " + expense.getExpenseDate());
        }

        System.out.println(
                "Total expenses: " + expenses.size());
    }

    // SELECT EXPENSE TO VIEW DETAILS
    private void viewExpenseDetails(User user) {

        List<Expense> expenses = expenseService.getMyExpenses(user.getUserId());

        showExpenses(expenses);

        if (expenses.isEmpty()) {
            return;
        }

        Expense expense = expenses.get(readIndex(expenses.size()));

        printExpenseDetails(expense, user.getUserId());
    }

    // DISPLAY COMPLETE EXPENSE BREAKDOWN
    private void printExpenseDetails(
            Expense expense, String userId) {

        String expenseId = expense.getExpenseId();

        expense = expenseService.getExpenseDetails(
                expenseId, userId);

        System.out.println("\n===== EXPENSE DETAILS =====");

        System.out.println(
                "Description: " + expense.getDescription());

        System.out.println(
                "Total: Rs." + expense.getTotalAmount());

        System.out.println(
                "Category: " + expense.getCategory());

        System.out.println(
                "Split type: " + expense.getSplitType());

        System.out.println(
                "Date: " + expense.getExpenseDate());

        System.out.println(
                "Created by: " + getName(expense.getCreatedBy()));

        List<ExpensePayer> payers = expenseService.getExpensePayers(expenseId, userId);

        List<ExpenseSplit> splits = expenseService.getExpenseSplits(expenseId, userId);

        Map<String, BigDecimal> balances = new LinkedHashMap<>();

        System.out.println("\n--- PAID BY ---");

        for (ExpensePayer payer : payers) {

            System.out.println(
                    getName(payer.getUserId())
                            + ": Rs." + payer.getPaidAmount());

            balances.merge(
                    payer.getUserId(),
                    payer.getPaidAmount(),
                    BigDecimal::add);
        }

        System.out.println("\n--- SPLIT AMOUNTS ---");

        for (ExpenseSplit split : splits) {

            System.out.println(
                    getName(split.getUserId())
                            + ": Rs." + split.getOwedAmount());

            balances.merge(
                    split.getUserId(),
                    split.getOwedAmount().negate(),
                    BigDecimal::add);
        }

        System.out.println("\n--- NET BALANCES ---");

        for (Map.Entry<String, BigDecimal> entry : balances.entrySet()) {

            BigDecimal balance = entry.getValue();

            String name = getName(entry.getKey());

            if (balance.signum() > 0) {

                System.out.println(name
                        + " should receive Rs." + balance);

            } else if (balance.signum() < 0) {

                System.out.println(name
                        + " owes Rs." + balance.abs());

            } else {

                System.out.println(name + " is balanced.");
            }
        }
    }

    // GET USER NAME
    private String getName(String userId) {

        User user = expenseService.getUserById(userId);

        return user == null
                ? "Unknown user"
                : user.getName();
    }

    // GENERIC ENUM SELECTION
    private <T extends Enum<T>> T selectEnum(
            T[] values, String title) {

        System.out.println("\n" + title + ":");

        for (int i = 0; i < values.length; i++) {

            System.out.println(
                    (i + 1) + ". " + values[i]);
        }

        return values[readIndex(values.length)];
    }

    // READ NUMBERED SELECTION
    private int readIndex(int size) {

        System.out.print("Enter number: ");

        int index = Integer.parseInt(
                scanner.nextLine().trim()) - 1;

        if (index < 0 || index >= size) {

            throw new IllegalArgumentException(
                    "Invalid selection.");
        }

        return index;
    }

    // READ DECIMAL VALUE
    private BigDecimal readAmount() {

        return new BigDecimal(
                scanner.nextLine().trim());
    }
}