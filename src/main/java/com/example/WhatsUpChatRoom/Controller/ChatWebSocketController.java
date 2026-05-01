package com.example.WhatsUpChatRoom.Controller;

import com.example.WhatsUpChatRoom.Dto.ChatMessageRequest;
import com.example.WhatsUpChatRoom.Dto.MessageDTO;
import com.example.WhatsUpChatRoom.Model.Message;
import com.example.WhatsUpChatRoom.Model.MessageStatus;
import com.example.WhatsUpChatRoom.repository.MessageRepository;
import com.example.WhatsUpChatRoom.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SubscribeMapping;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;
import java.util.Map;

@Controller
public class ChatWebSocketController {
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    @Autowired
    private MessageRepository messageRepository;
    @Autowired
    private ChatService chatService;

    /**
     * Send one-to-one message
     * Client: /app/chat.send
     */
    @MessageMapping("/chat.send")
    public void sendMessage(@Payload ChatMessageRequest chatMessage) {
        // Create and save message
        Message message = new Message();
        message.setSenderId(chatMessage.getSenderId());
        message.setReceiverId(chatMessage.getReceiverId());
        message.setContent(chatMessage.getContent());
        message.setTimestamp(LocalDateTime.now());
        message.setStatus(MessageStatus.SENT);

        Message savedMessage = messageRepository.save(message);

        // Send to receiver via private queue
        messagingTemplate.convertAndSendToUser(
                chatMessage.getReceiverId(),
                "/queue/messages",
                convertToDTO(savedMessage)
        );

        // Send confirmation to sender
        messagingTemplate.convertAndSendToUser(
                chatMessage.getSenderId(),
                "/queue/messages",
                convertToDTO(savedMessage)
        );
    }

    /**
     * Send group message
     * Client: /app/chat.group.send
     */
    @MessageMapping("/chat.group.send")
    public void sendGroupMessage(@Payload ChatMessageRequest chatMessage) {
        // Create and save message
        Message message = new Message();
        message.setSenderId(chatMessage.getSenderId());
        message.setGroupId(chatMessage.getGroupId());
        message.setContent(chatMessage.getContent());
        message.setTimestamp(LocalDateTime.now());
        message.setStatus(MessageStatus.SENT);

        Message savedMessage = messageRepository.save(message);

        // Send to all group members via topic
        messagingTemplate.convertAndSend(
                "/topic/group/" + chatMessage.getGroupId(),
                convertToDTO(savedMessage)
        );
    }

    /**
     * Update message status
     * Client: /app/message.status
     */
    @MessageMapping("/message.status")
    public void updateMessageStatus(@Payload Map<String, String> statusUpdate) {
        String messageId = statusUpdate.get("messageId");
        String status = statusUpdate.get("status");  // SENT, DELIVERED, READ
        String userId = statusUpdate.get("userId");

        MessageDTO updatedMessage = chatService.updateMessageStatus(messageId, status);

        if (updatedMessage != null) {
            // Notify sender about status update
            messagingTemplate.convertAndSendToUser(
                    userId,
                    "/queue/messages",
                    updatedMessage
            );
        }
    }

    /**
     * Mark conversation as read
     * Client: /app/chat.read
     */
    @MessageMapping("/chat.read")
    public void markConversationAsRead(@Payload Map<String, String> readRequest) {
        String userId = readRequest.get("userId");
        String senderId = readRequest.get("senderId");

        chatService.markConversationAsRead(userId, senderId);

        // Notify sender that messages were read
        messagingTemplate.convertAndSendToUser(
                senderId,
                "/queue/messages",
                "Conversation marked as read by " + userId
        );
    }

    /**
     * Notify server about message delivery
     * Client: /app/message.delivered
     */
    @MessageMapping("/message.delivered")
    public void markMessageDelivered(@Payload Map<String, String> deliveryUpdate) {
        String messageId = deliveryUpdate.get("messageId");
        String userId = deliveryUpdate.get("userId");

        chatService.updateMessageStatus(messageId, "DELIVERED");

        messagingTemplate.convertAndSendToUser(
                userId,
                "/queue/status",
                "Message delivered"
        );
    }

    /**
     * Subscribe to personal message queue
     * Client subscribes to: /user/{userId}/queue/messages
     */
    @SubscribeMapping("/queue/messages")
    public String subscribeToMessages() {
        return "Connected to messages queue";
    }

    /**
     * Subscribe to group topic
     * Client subscribes to: /topic/group/{groupId}
     */
    @SubscribeMapping("/topic/group/{groupId}")
    public String subscribeToGroupMessages() {
        return "Connected to group messages";
    }

    /**
     * Convert Message entity to DTO
     */
    private MessageDTO convertToDTO(Message message) {
        MessageDTO dto = new MessageDTO();
        dto.setMessageId(message.getMessageId());
        dto.setSenderId(message.getSenderId());
        dto.setReceiverId(message.getReceiverId());
        dto.setGroupId(message.getGroupId());
        dto.setContent(message.getContent());
        dto.setTimestamp(message.getTimestamp());
        if (message.getStatus() != null) {
            dto.setStatus(message.getStatus().toString());
        }
        return dto;
    }
}


