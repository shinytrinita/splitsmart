package com.splitsmart.ui;

import com.splitsmart.model.*;
import com.splitsmart.service.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.DateTimeException;
import java.util.*;

public class AnalyticsMenu {

    private final Scanner scanner;
    private final AnalyticsService analyticsService;
    private final GroupService groupService;

    public AnalyticsMenu(
            Scanner scanner,
            AnalyticsService analyticsService,
            GroupService groupService) {

        this.scanner = scanner;
        this.analyticsService = analyticsService;
        this.groupService = groupService;
    }

    public void show(User user) {

        String userId = user.getUserId();

        while (true) {

            System.out.println(
                    "\n===== ANALYTICS & REPORTS =====");

            System.out.println("1. Personal Spending Summary");
            System.out.println("2. Category-wise Spending");
            System.out.println("3. Monthly Spending");
            System.out.println("4. Group Spending Report");
            System.out.println("5. Filter Expense History");
            System.out.println("0. Back");
            System.out.print("Enter choice: ");

            try {

                switch (scanner.nextLine().trim()) {

                    case "1":
                        printSummary(
                                analyticsService
                                        .getPersonalSummary(userId));
                        break;

                    case "2":
                        printChart(
                                "CATEGORY-WISE SPENDING",
                                analyticsService
                                        .getCategorySpending(userId));
                        break;

                    case "3":
                        printChart(
                                "MONTHLY SPENDING",
                                analyticsService
                                        .getMonthlySpending(userId));
                        break;

                    case "4":
                        showGroupReport(user);
                        break;

                    case "5":
                        showFilteredHistory(user);
                        break;

                    case "0":
                        return;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (IllegalArgumentException | IllegalStateException | DateTimeException e) {

                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printSummary(
            Map<String, BigDecimal> report) {

        System.out.println(
                "\n===== PERSONAL SPENDING SUMMARY =====");

        report.forEach((name, amount) -> System.out.printf(
                "%-35s Rs.%.2f%n", name, amount));
    }

    private void printChart(
            String title,
            Map<String, BigDecimal> report) {

        System.out.println("\n===== " + title + " =====");

        if (report.isEmpty()) {

            System.out.println("No expenses found.");
            return;
        }

        BigDecimal total = report.values()
                .stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        for (Map.Entry<String, BigDecimal> entry : report.entrySet()) {

            BigDecimal percentage = total.signum() == 0
                    ? BigDecimal.ZERO
                    : entry.getValue()
                            .multiply(BigDecimal.valueOf(100))
                            .divide(total, 2, RoundingMode.HALF_UP);

            int bars = (int) Math.round(
                    percentage.doubleValue() / 5);

            System.out.printf(
                    "%-15s Rs.%10.2f | %s %.2f%%%n",
                    entry.getKey(),
                    entry.getValue(),
                    "#".repeat(bars),
                    percentage);
        }

        System.out.printf(
                "%nTotal spending: Rs.%.2f%n", total);
    }

    private void showGroupReport(User user) {

        List<ExpenseGroup> groups = groupService.getMyGroups(user.getUserId());

        if (groups.isEmpty()) {

            System.out.println("You have no groups.");
            return;
        }

        for (int i = 0; i < groups.size(); i++) {

            System.out.println((i + 1) + ". "
                    + groups.get(i).getGroupName());
        }

        System.out.print("Select group: ");

        int index = Integer.parseInt(
                scanner.nextLine().trim()) - 1;

        if (index < 0 || index >= groups.size()) {

            throw new IllegalArgumentException(
                    "Invalid group selection.");
        }

        ExpenseGroup group = groups.get(index);

        printChart(
                group.getGroupName() + " SPENDING",
                analyticsService.getGroupSpending(
                        group.getGroupId(),
                        user.getUserId()));
    }

    private void showFilteredHistory(User user) {

        System.out.print("From date (YYYY-MM-DD): ");

        LocalDate from = LocalDate.parse(
                scanner.nextLine().trim());

        System.out.print("To date (YYYY-MM-DD): ");

        LocalDate to = LocalDate.parse(
                scanner.nextLine().trim());

        List<String> history = analyticsService.getExpenseHistory(
                user.getUserId(), from, to);

        System.out.println("\n===== EXPENSE HISTORY =====");

        if (history.isEmpty()) {

            System.out.println(
                    "No expenses in this date range.");
            return;
        }

        history.forEach(System.out::println);

        System.out.println(
                "\nTotal records: " + history.size());
    }
}