package com.example.WhatsUpChatRoom.Model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.bson.types.ObjectId;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "groups")
public class GroupModel {

    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId groupId;

    private String name;
    private List<String> members;
    private String createdBy;
    private LocalDateTime createdAt;
    private String description;

    public GroupModel() {
        this.members = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
    }

    public GroupModel(String name, String createdBy) {
        this.name = name;
        this.createdBy = createdBy;
        this.members = new ArrayList<>();
        this.members.add(createdBy);
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public ObjectId getGroupId() {
        return groupId;
    }

    public void setGroupId(ObjectId groupId) {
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

    public void addMember(String userId) {
        if (!this.members.contains(userId)) {
            this.members.add(userId);
        }
    }

    public void removeMember(String userId) {
        this.members.remove(userId);
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
