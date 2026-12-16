package com.splitsmart.ui;

import com.splitsmart.model.*;
import com.splitsmart.enums.PaymentMethod;
import com.splitsmart.service.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class SettlementMenu {

    private final Scanner scanner;
    private final SettlementService settlementService;
    private final GroupService groupService;

    public SettlementMenu(
            Scanner scanner,
            SettlementService settlementService,
            GroupService groupService) {

        this.scanner = scanner;
        this.settlementService = settlementService;
        this.groupService = groupService;
    }

    public void show(User user) {

        while (true) {

            System.out.println("\n===== SETTLEMENTS =====");
            System.out.println("1. Record Payment");
            System.out.println("2. My Settlement History");
            System.out.println("3. Group Settlement History");
            System.out.println("0. Back");
            System.out.print("Enter choice: ");

            try {

                switch (scanner.nextLine().trim()) {

                    case "1":
                        recordPayment(user);
                        break;

                    case "2":
                        showHistory(
                                settlementService.getMySettlements(
                                        user.getUserId()));
                        break;

                    case "3":
                        ExpenseGroup group = selectGroup(user);

                        showHistory(
                                settlementService.getGroupSettlements(
                                        group.getGroupId(),
                                        user.getUserId()));
                        break;

                    case "0":
                        return;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (IllegalArgumentException | IllegalStateException e) {

                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void recordPayment(User user) {

        ExpenseGroup group = selectGroup(user);

        List<Debt> debts = settlementService.getMyDebts(
                group.getGroupId(), user.getUserId());

        if (debts.isEmpty()) {

            System.out.println("You have no outstanding debts.");
            return;
        }

        System.out.println("\n===== YOUR OUTSTANDING DEBTS =====");

        for (int i = 0; i < debts.size(); i++) {

            Debt debt = debts.get(i);

            System.out.println((i + 1) + ". Pay "
                    + settlementService.getUserName(
                            debt.getToUserId())
                    + " Rs." + debt.getAmount());
        }

        System.out.print("Select debt: ");

        Debt debt = debts.get(readIndex(debts.size()));

        System.out.print(
                "Enter amount or type FULL: ");

        String input = scanner.nextLine().trim();

        BigDecimal amount = input.equalsIgnoreCase("FULL")
                ? debt.getAmount()
                : new BigDecimal(input);

        PaymentMethod[] methods = PaymentMethod.values();

        System.out.println("\nSelect payment method:");

        for (int i = 0; i < methods.length; i++) {

            System.out.println(
                    (i + 1) + ". " + methods[i]);
        }

        System.out.print("Enter number: ");

        PaymentMethod method = methods[readIndex(methods.length)];

        System.out.print("Notes (optional): ");
        String notes = scanner.nextLine();

        System.out.print(
                "Confirm payment already made? (yes/no): ");

        if (!scanner.nextLine().trim()
                .equalsIgnoreCase("yes")) {

            System.out.println("Settlement cancelled.");
            return;
        }

        settlementService.recordSettlement(
                group.getGroupId(),
                user.getUserId(),
                debt.getToUserId(),
                amount,
                method,
                notes);

        System.out.println(
                "Settlement recorded successfully!");

        System.out.println(
                "Your balances have been updated.");
    }

    private void showHistory(
            List<Settlement> settlements) {

        System.out.println("\n===== SETTLEMENT HISTORY =====");

        if (settlements.isEmpty()) {

            System.out.println("No settlements found.");
            return;
        }

        for (Settlement s : settlements) {

            System.out.println("------------------------");

            System.out.println(
                    settlementService.getUserName(
                            s.getFromUserId())
                            + " paid "
                            + settlementService.getUserName(
                                    s.getToUserId()));

            System.out.println(
                    "Amount: Rs." + s.getAmount());

            System.out.println(
                    "Method: " + s.getPaymentMethod());

            System.out.println(
                    "Date: " + s.getSettlementDate());

            System.out.println(
                    "Notes: " + s.getNotes());
        }
    }

    private ExpenseGroup selectGroup(User user) {

        List<ExpenseGroup> groups = groupService.getMyGroups(user.getUserId());

        if (groups.isEmpty()) {

            throw new IllegalArgumentException(
                    "You have no groups.");
        }

        System.out.println("\n===== SELECT GROUP =====");

        for (int i = 0; i < groups.size(); i++) {

            System.out.println((i + 1) + ". "
                    + groups.get(i).getGroupName());
        }

        System.out.print("Enter number: ");

        return groups.get(readIndex(groups.size()));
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
}