package com.splitsmart.model;

import com.splitsmart.enums.GroupRole;
import java.time.LocalDateTime;

public class GroupMember {

    private final String groupId;
    private final String userId;
    private GroupRole role;
    private final LocalDateTime joinedAt;

    public GroupMember(String groupId,
            String userId,
            GroupRole role) {

        this(groupId, userId, role, LocalDateTime.now());
    }

    public GroupMember(String groupId,
            String userId,
            GroupRole role,
            LocalDateTime joinedAt) {

        this.groupId = groupId;
        this.userId = userId;
        this.role = role;
        this.joinedAt = joinedAt;
    }

    public String getGroupId() {
        return groupId;
    }

    public String getUserId() {
        return userId;
    }

    public GroupRole getRole() {
        return role;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setRole(GroupRole role) {
        this.role = role;
    }
}
