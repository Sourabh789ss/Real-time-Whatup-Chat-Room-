package com.example.WhatsUpChatRoom.Model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.bson.types.ObjectId;
import java.time.LocalDateTime;

@Document(collection = "messages")
public class MessageModel {

    @Id
    @JsonSerialize(using = ToStringSerializer.class)
    private ObjectId messageId;

    private String senderId;
    private String receiverId;  // For one-to-one chat; null for group chat
    private String groupId;      // For group chat; null for one-to-one chat
    private String content;
    private LocalDateTime timestamp;
    private String status;       // SENT, DELIVERED, READ

    public MessageModel() {
        this.timestamp = LocalDateTime.now();
        this.status = "SENT";
    }

    public MessageModel(String senderId, String receiverId, String content) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.content = content;
        this.timestamp = LocalDateTime.now();
        this.status = "SENT";
    }

    public MessageModel(String senderId, String groupId, String content, boolean isGroup) {
        this.senderId = senderId;
        this.groupId = groupId;
        this.content = content;
        this.timestamp = LocalDateTime.now();
        this.status = "SENT";
    }

    // Getters and Setters
    public ObjectId getMessageId() {
        return messageId;
    }

    public void setMessageId(ObjectId messageId) {
        this.messageId = messageId;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
