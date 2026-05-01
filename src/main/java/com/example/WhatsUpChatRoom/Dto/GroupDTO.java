package com.example.WhatsUpChatRoom.Dto;

import java.util.List;

public class GroupDTO {
    private String groupId;
    private String name;
    private List<String> members;
    private String createdBy;
    private String description;

    public GroupDTO() {
    }

    public GroupDTO(String name, String createdBy) {
        this.name = name;
        this.createdBy = createdBy;
    }

    // Getters and Setters
    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getMembers() {
        return members;
    }

    public void setMembers(List<String> members) {
        this.members = members;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
