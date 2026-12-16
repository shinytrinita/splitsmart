package com.splitsmart.ui;

import com.splitsmart.model.User;
import com.splitsmart.service.*;
import java.util.Scanner;

public class AuthMenu {

    private final Scanner scanner = new Scanner(System.in);
    private final AuthService authService;
    private final DashboardMenu dashboardMenu;

    public AuthMenu(
            AuthService authService,
            FriendshipService friendshipService,
            GroupService groupService,
            ExpenseService expenseService,
            BalanceService balanceService,
            SettlementService settlementService,
            AnalyticsService analyticsService) {

        this.authService = authService;

        this.dashboardMenu = new DashboardMenu(
                scanner,
                friendshipService,
                groupService,
                expenseService,
                balanceService,
                settlementService,
                analyticsService);
    }

    public void start() {

        while (true) {

            System.out.println("\n===== SPLITSMART =====");
            System.out.println("1. Create Account");
            System.out.println("2. Login");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");

            switch (scanner.nextLine().trim()) {

                case "1":
                    register();
                    break;

                case "2":
                    login();
                    break;

                case "0":
                    System.out.println(
                            "Thank you for using SplitSmart!");
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void register() {

        System.out.println("\n===== CREATE ACCOUNT =====");

        System.out.print("Enter name: ");
        String name = scanner.nextLine();

        System.out.print("Enter email: ");
        String email = scanner.nextLine();

        System.out.print("Enter phone number: ");
        String phone = scanner.nextLine();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        System.out.print("Confirm password: ");
        String confirmPassword = scanner.nextLine();

        if (!password.equals(confirmPassword)) {
            System.out.println("Passwords do not match.");
            return;
        }

        try {

            authService.register(
                    name, email, phone, password);

            System.out.println(
                    "Account created successfully!");

            System.out.println(
                    "Welcome to SplitSmart, " + name);

        } catch (IllegalArgumentException | IllegalStateException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }

    private void login() {

        System.out.println("\n===== LOGIN =====");

        System.out.print("Enter email: ");
        String email = scanner.nextLine();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        try {

            User user = authService.login(email, password);

            System.out.println("\nLogin successful!");

            dashboardMenu.show(user);

        } catch (IllegalArgumentException | IllegalStateException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }
}