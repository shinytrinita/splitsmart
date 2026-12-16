package com.splitsmart.model;

import com.splitsmart.enums.GroupType;
import java.time.LocalDateTime;
import java.util.UUID;

public class ExpenseGroup {

    private final String groupId;
    private String groupName;
    private String description;
    private GroupType groupType;
    private final String createdBy;
    private final LocalDateTime createdAt;

    public ExpenseGroup(String groupName,
            String description,
            GroupType groupType,
            String createdBy) {

        this(UUID.randomUUID().toString(),
                groupName, description, groupType,
                createdBy, LocalDateTime.now());
    }

    public ExpenseGroup(String groupId,
            String groupName,
            String description,
            GroupType groupType,
            String createdBy,
            LocalDateTime createdAt) {

        this.groupId = groupId;
        this.groupName = groupName;
        this.description = description;
        this.groupType = groupType;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    public String getGroupId() {
        return groupId;
    }

    public String getGroupName() {
        return groupName;
    }

    public String getDescription() {
        return description;
    }

    public GroupType getGroupType() {
        return groupType;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setGroupType(GroupType groupType) {
        this.groupType = groupType;
    }
}