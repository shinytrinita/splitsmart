package com.splitsmart.ui;

import com.splitsmart.model.*;
import com.splitsmart.service.*;

import java.util.List;
import java.util.Scanner;

public class DashboardMenu {

    private final Scanner scanner;
    private final FriendshipService friendshipService;
    private final GroupMenu groupMenu;
    private final ExpenseMenu expenseMenu;
    private final BalanceMenu balanceMenu;
    private final SettlementMenu settlementMenu;
    private final AnalyticsMenu analyticsMenu;
    private final ExpenseManagementMenu expenseManagementMenu;

    public DashboardMenu(
            Scanner scanner,
            FriendshipService friendshipService,
            GroupService groupService,
            ExpenseService expenseService,
            BalanceService balanceService,
            SettlementService settlementService,
            AnalyticsService analyticsService) {

        this.scanner = scanner;
        this.friendshipService = friendshipService;

        this.groupMenu = new GroupMenu(
                scanner, groupService);

        this.expenseMenu = new ExpenseMenu(
                scanner, expenseService,
                groupService, friendshipService);

        this.balanceMenu = new BalanceMenu(
                scanner, balanceService, groupService);

        this.settlementMenu = new SettlementMenu(
                scanner, settlementService, groupService);

        this.analyticsMenu = new AnalyticsMenu(
                scanner, analyticsService, groupService);

        this.expenseManagementMenu = new ExpenseManagementMenu(scanner);
    }

    public void show(User user) {

        while (true) {

            System.out.println(
                    "\n===== SPLITSMART DASHBOARD =====");

            System.out.println(
                    "Welcome, " + user.getName());

            System.out.println("1. My Profile");
            System.out.println("2. Manage Friends");
            System.out.println("3. Manage Groups");
            System.out.println("4. Manage Expenses");
            System.out.println("5. View Balances");
            System.out.println("6. Manage Settlements");
            System.out.println("7. Analytics & Reports");
            System.out.println("8. Modify Expenses");
            System.out.println("0. Logout");
            System.out.print("Enter choice: ");

            switch (scanner.nextLine().trim()) {

                case "1":
                    showProfile(user);
                    break;

                case "2":
                    manageFriends(user);
                    break;

                case "3":
                    groupMenu.show(user);
                    break;

                case "4":
                    expenseMenu.show(user);
                    break;

                case "5":
                    balanceMenu.show(user);
                    break;

                case "6":
                    settlementMenu.show(user);
                    break;

                case "7":
                    analyticsMenu.show(user);
                    break;

                case "8":
                    expenseManagementMenu.show(user);
                    break;

                case "0":
                    System.out.println(
                            "Logged out successfully.");
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void showProfile(User user) {

        System.out.println("\n===== MY PROFILE =====");
        System.out.println("Name: " + user.getName());
        System.out.println("Email: " + user.getEmail());
        System.out.println("Phone: " + user.getPhone());
        System.out.println("Joined: " + user.getCreatedAt());
    }

    private void manageFriends(User user) {

        String userId = user.getUserId();

        while (true) {

            System.out.println(
                    "\n===== FRIEND MANAGEMENT =====");

            System.out.println("1. Search User");
            System.out.println("2. Send Friend Request");
            System.out.println("3. Incoming Requests");
            System.out.println("4. Outgoing Requests");
            System.out.println("5. Accept Request");
            System.out.println("6. Reject Request");
            System.out.println("7. View All Friends");
            System.out.println("0. Back");
            System.out.print("Enter choice: ");

            try {

                switch (scanner.nextLine().trim()) {

                    case "1":
                        searchUser();
                        break;

                    case "2":
                        System.out.print(
                                "Enter email or phone: ");

                        friendshipService.sendRequest(
                                userId, scanner.nextLine().trim());

                        System.out.println(
                                "Friend request sent!");
                        break;

                    case "3":
                        showRequests(
                                friendshipService
                                        .getIncomingRequests(userId),
                                true);
                        break;

                    case "4":
                        showRequests(
                                friendshipService
                                        .getOutgoingRequests(userId),
                                false);
                        break;

                    case "5":
                        processRequest(userId, true);
                        break;

                    case "6":
                        processRequest(userId, false);
                        break;

                    case "7":
                        showFriends(userId);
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

    private void searchUser() {

        System.out.print("Enter email or phone: ");

        User user = friendshipService.searchUser(
                scanner.nextLine().trim());

        if (user == null) {

            System.out.println("User not found.");

        } else {

            System.out.println(
                    "User found: " + user.getName());
        }
    }

    private void showRequests(
            List<Friendship> requests,
            boolean incoming) {

        if (requests.isEmpty()) {
            System.out.println("No requests found.");
            return;
        }

        for (int i = 0; i < requests.size(); i++) {

            Friendship request = requests.get(i);

            String id = incoming
                    ? request.getUserId()
                    : request.getFriendId();

            User person = friendshipService.getUserById(id);

            String name = person == null
                    ? "Unknown user"
                    : person.getName();

            System.out.println(
                    (i + 1) + ". " + name
                            + " | " + request.getStatus());
        }
    }

    private void processRequest(
            String userId, boolean accept) {

        List<Friendship> requests = friendshipService.getIncomingRequests(userId);

        showRequests(requests, true);

        if (requests.isEmpty()) {
            return;
        }

        System.out.print("Select request number: ");

        int index = Integer.parseInt(
                scanner.nextLine().trim()) - 1;

        if (index < 0 || index >= requests.size()) {

            throw new IllegalArgumentException(
                    "Invalid request selection.");
        }

        String requestId = requests.get(index).getFriendshipId();

        if (accept) {

            friendshipService.acceptRequest(
                    requestId, userId);

            System.out.println("Request accepted!");

        } else {

            friendshipService.rejectRequest(
                    requestId, userId);

            System.out.println("Request rejected.");
        }
    }

    private void showFriends(String userId) {

        List<User> friends = friendshipService.getFriends(userId);

        if (friends.isEmpty()) {

            System.out.println("No friends found.");
            return;
        }

        System.out.println("\n===== MY FRIENDS =====");

        for (int i = 0; i < friends.size(); i++) {

            System.out.println(
                    (i + 1) + ". "
                            + friends.get(i).getName());
        }

        System.out.println(
                "Total friends: " + friends.size());
    }
}