package com.splitsmart.service;

import com.splitsmart.model.User;
import com.splitsmart.model.Friendship;
import com.splitsmart.enums.FriendshipStatus;
import com.splitsmart.repository.UserRepository;
import com.splitsmart.repository.FriendshipRepository;

import java.util.ArrayList;
import java.util.List;

public class FriendshipService {

    private final UserRepository userRepository;
    private final FriendshipRepository friendshipRepository;

    public FriendshipService(
            UserRepository userRepository,
            FriendshipRepository friendshipRepository) {

        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
    }

    public User searchUser(String input) {

        input = input.trim();

        if (input.contains("@")) {
            return userRepository.findByEmail(input);
        }

        return userRepository.findByPhone(input);
    }

    public void sendRequest(String userId, String input) {

        User friend = searchUser(input);

        if (friend == null) {
            throw new IllegalArgumentException("User not found.");
        }

        if (userId.equals(friend.getUserId())) {
            throw new IllegalArgumentException(
                    "You cannot add yourself.");
        }

        if (friendshipRepository.exists(
                userId, friend.getUserId())) {

            throw new IllegalArgumentException(
                    "Friendship or request already exists.");
        }

        Friendship friendship = new Friendship(
                userId, friend.getUserId());

        friendshipRepository.save(friendship);
    }

    public List<Friendship> getIncomingRequests(String userId) {
        return friendshipRepository.findIncomingRequests(userId);
    }

    public List<Friendship> getOutgoingRequests(String userId) {
        return friendshipRepository.findOutgoingRequests(userId);
    }

    public void acceptRequest(String friendshipId, String userId) {

        boolean updated = friendshipRepository.updateStatus(
                friendshipId, userId, FriendshipStatus.ACCEPTED);

        if (!updated) {
            throw new IllegalArgumentException(
                    "Invalid or already processed request.");
        }
    }

    public void rejectRequest(String friendshipId, String userId) {

        boolean updated = friendshipRepository.updateStatus(
                friendshipId, userId, FriendshipStatus.REJECTED);

        if (!updated) {
            throw new IllegalArgumentException(
                    "Invalid or already processed request.");
        }
    }

    public List<User> getFriends(String userId) {

        List<User> friends = new ArrayList<>();

        for (Friendship friendship : friendshipRepository.findFriends(userId)) {

            String friendId;

            if (friendship.getUserId().equals(userId)) {
                friendId = friendship.getFriendId();
            } else {
                friendId = friendship.getUserId();
            }

            User friend = userRepository.findById(friendId);

            if (friend != null) {
                friends.add(friend);
            }
        }

        return friends;
    }

    public User getUserById(String userId) {
        return userRepository.findById(userId);
    }
}
