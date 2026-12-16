package com.splitsmart.ui;

import com.splitsmart.model.User;
import com.splitsmart.model.ExpenseGroup;
import com.splitsmart.model.GroupMember;
import com.splitsmart.enums.GroupType;
import com.splitsmart.service.GroupService;

import java.util.List;
import java.util.Scanner;

public class GroupMenu {

    private final Scanner scanner;
    private final GroupService groupService;

    public GroupMenu(Scanner scanner, GroupService groupService) {
        this.scanner = scanner;
        this.groupService = groupService;
    }

    public void show(User user) {

        String userId = user.getUserId();

        while (true) {

            System.out.println("\n===== GROUP MANAGEMENT =====");
            System.out.println("1. Create Group");
            System.out.println("2. View My Groups");
            System.out.println("3. View Group Details");
            System.out.println("4. Add Group Member");
            System.out.println("5. Remove Group Member");
            System.out.println("6. View Group Members");
            System.out.println("7. Edit Group");
            System.out.println("8. Leave Group");
            System.out.println("9. Delete Group");
            System.out.println("0. Back");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine().trim();

            try {

                switch (choice) {

                    case "1":
                        createGroup(userId);
                        break;

                    case "2":
                        showGroups(userId);
                        break;

                    case "3":
                        showDetails(userId);
                        break;

                    case "4":
                        addMember(userId);
                        break;

                    case "5":
                        removeMember(userId);
                        break;

                    case "6":
                        viewMembers(userId);
                        break;

                    case "7":
                        editGroup(userId);
                        break;

                    case "8":
                        leaveGroup(userId);
                        break;

                    case "9":
                        deleteGroup(userId);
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

    private void createGroup(String userId) {

        System.out.print("Group name: ");
        String name = scanner.nextLine();

        System.out.print("Description: ");
        String description = scanner.nextLine();

        GroupType type = selectType();

        ExpenseGroup group = groupService.createGroup(
                userId, name, description, type);

        System.out.println("Group created successfully!");
        System.out.println("Group: " + group.getGroupName());
    }

    private GroupType selectType() {

        GroupType[] types = GroupType.values();

        System.out.println("\nSelect group type:");

        for (int i = 0; i < types.length; i++) {
            System.out.println((i + 1) + ". " + types[i]);
        }

        int index = readIndex(types.length);

        return types[index];
    }

    private List<ExpenseGroup> showGroups(String userId) {

        List<ExpenseGroup> groups = groupService.getMyGroups(userId);

        if (groups.isEmpty()) {
            System.out.println("You have no groups yet.");
            return groups;
        }

        System.out.println("\n===== MY GROUPS =====");

        for (int i = 0; i < groups.size(); i++) {

            ExpenseGroup group = groups.get(i);

            System.out.println((i + 1) + ". "
                    + group.getGroupName()
                    + " [" + group.getGroupType() + "]");
        }

        return groups;
    }

    private ExpenseGroup selectGroup(String userId) {

        List<ExpenseGroup> groups = showGroups(userId);

        if (groups.isEmpty()) {
            throw new IllegalArgumentException(
                    "No groups available.");
        }

        return groups.get(readIndex(groups.size()));
    }

    private void showDetails(String userId) {

        ExpenseGroup selected = selectGroup(userId);

        ExpenseGroup group = groupService.getGroupDetails(
                selected.getGroupId(), userId);

        System.out.println("\n===== GROUP DETAILS =====");
        System.out.println("Name: " + group.getGroupName());
        System.out.println("Description: " + group.getDescription());
        System.out.println("Type: " + group.getGroupType());
        System.out.println("Created: " + group.getCreatedAt());

        User creator = groupService.getUserById(
                group.getCreatedBy());

        if (creator != null) {
            System.out.println("Created by: " + creator.getName());
        }
    }

    private void addMember(String userId) {

        ExpenseGroup group = selectGroup(userId);

        System.out.print("Enter friend's email or phone: ");
        String input = scanner.nextLine();

        groupService.addMember(
                group.getGroupId(), userId, input);

        System.out.println("Member added successfully!");
    }

    private List<GroupMember> showMembers(
            String groupId, String userId) {

        List<GroupMember> members = groupService.getGroupMembers(groupId, userId);

        System.out.println("\n===== GROUP MEMBERS =====");

        for (int i = 0; i < members.size(); i++) {

            GroupMember member = members.get(i);

            User person = groupService.getUserById(
                    member.getUserId());

            String name = person == null
                    ? "Unknown user"
                    : person.getName();

            System.out.println((i + 1) + ". "
                    + name + " [" + member.getRole() + "]");
        }

        System.out.println("Total members: " + members.size());

        return members;
    }

    private void viewMembers(String userId) {

        ExpenseGroup group = selectGroup(userId);

        showMembers(group.getGroupId(), userId);
    }

    private void removeMember(String userId) {

        ExpenseGroup group = selectGroup(userId);

        List<GroupMember> members = showMembers(group.getGroupId(), userId);

        GroupMember member = members.get(readIndex(members.size()));

        groupService.removeMember(
                group.getGroupId(), userId, member.getUserId());

        System.out.println("Member removed successfully!");
    }

    private void editGroup(String userId) {

        ExpenseGroup group = selectGroup(userId);

        System.out.print("New group name: ");
        String name = scanner.nextLine();

        System.out.print("New description: ");
        String description = scanner.nextLine();

        GroupType type = selectType();

        groupService.updateGroup(
                group.getGroupId(), userId,
                name, description, type);

        System.out.println("Group updated successfully!");
    }

    private void leaveGroup(String userId) {

        ExpenseGroup group = selectGroup(userId);

        System.out.print("Confirm leaving group (yes/no): ");

        if (scanner.nextLine().trim().equalsIgnoreCase("yes")) {

            groupService.leaveGroup(
                    group.getGroupId(), userId);

            System.out.println("You left the group.");
        } else {
            System.out.println("Operation cancelled.");
        }
    }

    private void deleteGroup(String userId) {

        ExpenseGroup group = selectGroup(userId);

        System.out.print("Confirm deleting group (yes/no): ");

        if (scanner.nextLine().trim().equalsIgnoreCase("yes")) {

            groupService.deleteGroup(
                    group.getGroupId(), userId);

            System.out.println("Group deleted successfully!");
        } else {
            System.out.println("Operation cancelled.");
        }
    }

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
}