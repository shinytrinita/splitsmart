package com.splitsmart.model;

import com.splitsmart.enums.FriendshipStatus;
import java.time.LocalDateTime;
import java.util.UUID;

public class Friendship {

    private final String friendshipId;
    private final String userId;
    private final String friendId;
    private FriendshipStatus status;
    private final LocalDateTime createdAt;

    public Friendship(String userId, String friendId) {
        this(UUID.randomUUID().toString(),
                userId, friendId,
                FriendshipStatus.PENDING,
                LocalDateTime.now());
    }

    public Friendship(String friendshipId,
            String userId,
            String friendId,
            FriendshipStatus status,
            LocalDateTime createdAt) {

        this.friendshipId = friendshipId;
        this.userId = userId;
        this.friendId = friendId;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getFriendshipId() {
        return friendshipId;
    }

    public String getUserId() {
        return userId;
    }

    public String getFriendId() {
        return friendId;
    }

    public FriendshipStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setStatus(FriendshipStatus status) {
        this.status = status;
    }
}