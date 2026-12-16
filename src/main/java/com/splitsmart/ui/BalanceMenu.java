package com.splitsmart.ui;

import com.splitsmart.model.*;
import com.splitsmart.service.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class BalanceMenu {

    private final Scanner scanner;
    private final BalanceService balanceService;
    private final GroupService groupService;
    private final PersonalDebtMenu personalDebtMenu;

    public BalanceMenu(
            Scanner scanner,
            BalanceService balanceService,
            GroupService groupService) {

        this.scanner = scanner;
        this.balanceService = balanceService;
        this.groupService = groupService;

        this.personalDebtMenu = new PersonalDebtMenu(scanner);
    }

    public void show(User user) {

        while (true) {

            System.out.println(
                    "\n===== BALANCE MANAGEMENT =====");

            System.out.println("1. My Overall Balance");
            System.out.println("2. View Group Balances");
            System.out.println("3. Simplify Group Debts");
            System.out.println("4. Personal Friend Balances");
            System.out.println("0. Back");
            System.out.print("Enter choice: ");

            try {

                switch (scanner.nextLine().trim()) {

                    case "1":
                        System.out.println(
                                "\n===== MY OVERALL BALANCE =====");

                        printBalance(
                                balanceService.getMyBalance(
                                        user.getUserId()));
                        break;

                    case "2":
                        showGroupBalances(user);
                        break;

                    case "3":
                        showSimplifiedDebts(user);
                        break;

                    case "4":
                        personalDebtMenu.show(user);
                        break;

                    case "0":
                        return;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (IllegalArgumentException | IllegalStateException e) {

                System.out.println(
                        "Error: " + e.getMessage());
            }
        }
    }

    private void showGroupBalances(User user) {

        ExpenseGroup group = selectGroup(user);

        List<Balance> balances = balanceService.getGroupBalances(
                group.getGroupId(),
                user.getUserId());

        System.out.println("\n===== "
                + group.getGroupName() + " BALANCES =====");

        for (Balance balance : balances) {

            System.out.println("\n"
                    + balanceService.getUserName(
                            balance.getUserId()));

            printBalance(balance);
        }
    }

    private void printBalance(Balance balance) {

        System.out.println(
                "Total paid: Rs." + balance.getTotalPaid());

        System.out.println(
                "Expense share: Rs." + balance.getTotalOwed());

        System.out.println(
                "Settlements paid: Rs."
                        + balance.getSettlementPaid());

        System.out.println(
                "Settlements received: Rs."
                        + balance.getSettlementReceived());

        BigDecimal net = balance.getNetBalance();

        if (net.signum() > 0) {

            System.out.println(
                    "Net receivable: Rs." + net);

        } else if (net.signum() < 0) {

            System.out.println(
                    "Net payable: Rs." + net.abs());

        } else {

            System.out.println("Net balance is zero.");
        }
    }

    private void showSimplifiedDebts(User user) {

        ExpenseGroup group = selectGroup(user);

        List<Debt> debts = balanceService.getSimplifiedDebts(
                group.getGroupId(),
                user.getUserId());

        System.out.println(
                "\n===== SIMPLIFIED DEBTS =====");

        if (debts.isEmpty()) {

            System.out.println(
                    "No outstanding group debts.");
            return;
        }

        for (Debt debt : debts) {

            System.out.println(
                    balanceService.getUserName(
                            debt.getFromUserId())
                            + " pays "
                            + balanceService.getUserName(
                                    debt.getToUserId())
                            + " Rs." + debt.getAmount());
        }

        System.out.println(
                "Required transactions: " + debts.size());
    }

    private ExpenseGroup selectGroup(User user) {

        List<ExpenseGroup> groups = groupService.getMyGroups(user.getUserId());

        if (groups.isEmpty()) {

            throw new IllegalArgumentException(
                    "You have no groups.");
        }

        System.out.println("\n===== SELECT GROUP =====");

        for (int i = 0; i < groups.size(); i++) {

            System.out.println(
                    (i + 1) + ". "
                            + groups.get(i).getGroupName());
        }

        System.out.print("Enter number: ");

        int index = Integer.parseInt(
                scanner.nextLine().trim()) - 1;

        if (index < 0 || index >= groups.size()) {

            throw new IllegalArgumentException(
                    "Invalid group selection.");
        }

        return groups.get(index);
    }
}