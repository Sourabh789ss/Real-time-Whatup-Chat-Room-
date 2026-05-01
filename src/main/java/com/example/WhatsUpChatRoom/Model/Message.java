package com.example.WhatsUpChatRoom.Model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "messages")

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Data
public class Message {
    @Id
    private String messageId;
    private String senderId;
    private String receiverId; // For 1-to-1
    private String groupId;    // For Group
    private String content;
    private LocalDateTime timestamp;
    private MessageStatus status; // SENT, DELIVERED, READ
}