package com.splitsmart.ui;

import com.splitsmart.model.*;
import com.splitsmart.service.PersonalDebtService;
import com.splitsmart.enums.PaymentMethod;

import java.math.BigDecimal;
import java.util.*;

public class PersonalDebtMenu {

    private final Scanner scanner;

    private final PersonalDebtService service = new PersonalDebtService();

    public PersonalDebtMenu(Scanner scanner) {

        this.scanner = scanner;
    }

    public void show(User user) {

        while (true) {

            System.out.println(
                    "\n===== PERSONAL DEBTS =====");

            System.out.println("1. View Friend Balances");
            System.out.println("2. Settle Personal Debt");
            System.out.println("0. Back");
            System.out.print("Enter choice: ");

            try {

                switch (scanner.nextLine().trim()) {

                    case "1":
                        showDebts(user);
                        break;

                    case "2":
                        settleDebt(user);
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

    private void showDebts(User user) {

        List<Debt> debts = service.getPersonalDebts(user.getUserId());

        BigDecimal payable = BigDecimal.ZERO;
        BigDecimal receivable = BigDecimal.ZERO;

        if (debts.isEmpty()) {

            System.out.println("No personal debts.");
            return;
        }

        for (Debt debt : debts) {

            if (debt.getFromUserId()
                    .equals(user.getUserId())) {

                System.out.println(
                        "You owe "
                                + service.getUserName(
                                        debt.getToUserId())
                                + " Rs." + debt.getAmount());

                payable = payable.add(debt.getAmount());

            } else {

                System.out.println(
                        service.getUserName(
                                debt.getFromUserId())
                                + " owes you Rs."
                                + debt.getAmount());

                receivable = receivable.add(
                        debt.getAmount());
            }
        }

        System.out.println(
                "\nTotal payable: Rs." + payable);

        System.out.println(
                "Total receivable: Rs." + receivable);
    }

    private void settleDebt(User user) {

        List<Debt> debts = service.getPersonalDebts(user.getUserId())
                .stream()
                .filter(d -> d.getFromUserId()
                        .equals(user.getUserId()))
                .toList();

        if (debts.isEmpty()) {

            System.out.println(
                    "You have no personal debts to settle.");
            return;
        }

        for (int i = 0; i < debts.size(); i++) {

            Debt debt = debts.get(i);

            System.out.println(
                    (i + 1) + ". "
                            + service.getUserName(
                                    debt.getToUserId())
                            + " | Rs." + debt.getAmount());
        }

        System.out.print("Select debt: ");

        Debt debt = debts.get(readIndex(debts.size()));

        System.out.print("Enter amount or FULL: ");

        String input = scanner.nextLine().trim();

        BigDecimal amount = input.equalsIgnoreCase("FULL")
                ? debt.getAmount()
                : new BigDecimal(input);

        PaymentMethod[] methods = PaymentMethod.values();

        for (int i = 0; i < methods.length; i++) {

            System.out.println(
                    (i + 1) + ". " + methods[i]);
        }

        System.out.print("Select payment method: ");

        PaymentMethod method = methods[readIndex(methods.length)];

        System.out.print("Notes: ");
        String notes = scanner.nextLine();

        System.out.print(
                "Confirm payment already made? (yes/no): ");

        if (!scanner.nextLine().trim()
                .equalsIgnoreCase("yes")) {

            System.out.println("Payment cancelled.");
            return;
        }

        service.recordPayment(
                user.getUserId(),
                debt.getToUserId(),
                amount,
                method,
                notes);

        System.out.println(
                "Personal settlement recorded successfully!");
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
