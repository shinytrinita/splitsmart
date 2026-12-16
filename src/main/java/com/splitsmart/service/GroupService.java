package com.splitsmart.service;

import com.splitsmart.model.User;
import com.splitsmart.model.ExpenseGroup;
import com.splitsmart.model.GroupMember;
import com.splitsmart.enums.GroupType;
import com.splitsmart.enums.GroupRole;
import com.splitsmart.repository.GroupRepository;
import com.splitsmart.repository.UserRepository;

import java.util.List;

public class GroupService {

    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    private final FriendshipService friendshipService;

    public GroupService(GroupRepository groupRepository,
            UserRepository userRepository,
            FriendshipService friendshipService) {

        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
        this.friendshipService = friendshipService;
    }

    public ExpenseGroup createGroup(String userId,
            String name,
            String description,
            GroupType type) {

        validateDetails(name, description, type);

        if (userRepository.findById(userId) == null) {
            throw new IllegalArgumentException("User not found.");
        }

        ExpenseGroup group = new ExpenseGroup(
                name.trim(), description.trim(), type, userId);

        groupRepository.createGroup(group);

        return group;
    }

    public List<ExpenseGroup> getMyGroups(String userId) {

        return groupRepository.findGroupsByUser(userId);
    }

    public void addMember(String groupId,
            String adminId,
            String emailOrPhone) {

        requireAdmin(groupId, adminId);

        User friend = friendshipService.searchUser(emailOrPhone);

        if (friend == null) {
            throw new IllegalArgumentException("User not found.");
        }

        if (groupRepository.isMember(groupId, friend.getUserId())) {
            throw new IllegalArgumentException(
                    "User is already a group member.");
        }

        boolean isFriend = false;

        for (User user : friendshipService.getFriends(adminId)) {

            if (user.getUserId().equals(friend.getUserId())) {
                isFriend = true;
                break;
            }
        }

        if (!isFriend) {
            throw new IllegalArgumentException(
                    "You can only add accepted friends.");
        }

        GroupMember member = new GroupMember(
                groupId, friend.getUserId(), GroupRole.MEMBER);

        groupRepository.addMember(member);
    }

    public void removeMember(String groupId,
            String adminId,
            String memberId) {

        requireAdmin(groupId, adminId);

        if (groupRepository.isAdmin(groupId, memberId)) {
            throw new IllegalArgumentException(
                    "Cannot remove a group admin.");
        }

        requireNoExpenses(groupId); // NEW

        if (!groupRepository.removeMember(groupId, memberId)) {
            throw new IllegalArgumentException(
                    "Group member not found.");
        }
    }

    public List<GroupMember> getGroupMembers(String groupId,
            String userId) {

        requireMember(groupId, userId);

        return groupRepository.findMembers(groupId);
    }

    public ExpenseGroup getGroupDetails(String groupId,
            String userId) {

        requireMember(groupId, userId);

        return groupRepository.findById(groupId);
    }

    public void updateGroup(String groupId,
            String adminId,
            String name,
            String description,
            GroupType type) {

        requireAdmin(groupId, adminId);

        validateDetails(name, description, type);

        ExpenseGroup group = groupRepository.findById(groupId);

        if (group == null) {
            throw new IllegalArgumentException("Group not found.");
        }

        group.setGroupName(name.trim());
        group.setDescription(description.trim());
        group.setGroupType(type);

        groupRepository.updateGroup(group);
    }

    public void leaveGroup(String groupId, String userId) {

        requireMember(groupId, userId);

        if (groupRepository.isAdmin(groupId, userId)) {
            throw new IllegalArgumentException(
                    "Group admin cannot leave the group.");
        }

        requireNoExpenses(groupId); // NEW

        if (!groupRepository.removeMember(groupId, userId)) {
            throw new IllegalArgumentException(
                    "Unable to leave group.");
        }
    }

    public void deleteGroup(String groupId, String adminId) {

        requireAdmin(groupId, adminId);

        requireNoExpenses(groupId); // NEW

        if (!groupRepository.deleteGroup(groupId)) {
            throw new IllegalArgumentException("Group not found.");
        }
    }

    public User getUserById(String userId) {

        return userRepository.findById(userId);
    }

    private void requireAdmin(String groupId, String userId) {

        if (!groupRepository.isAdmin(groupId, userId)) {
            throw new IllegalArgumentException(
                    "Only group admins can perform this operation.");
        }
    }

    private void requireNoExpenses(String groupId) {

        if (groupRepository.hasExpenses(groupId)) {

            throw new IllegalArgumentException(
                    "This group contains financial records. "
                            + "This operation is not allowed.");
        }
    }

    private void requireMember(String groupId, String userId) {

        if (!groupRepository.isMember(groupId, userId)) {
            throw new IllegalArgumentException(
                    "You are not a member of this group.");
        }
    }

    private void validateDetails(String name,
            String description,
            GroupType type) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Group name cannot be empty.");
        }

        if (name.trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Group name is too long.");
        }

        if (description == null || description.length() > 255) {
            throw new IllegalArgumentException(
                    "Invalid group description.");
        }

        if (type == null) {
            throw new IllegalArgumentException(
                    "Please select a valid group type.");
        }
    }
}