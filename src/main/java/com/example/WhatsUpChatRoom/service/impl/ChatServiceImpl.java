package com.example.WhatsUpChatRoom.service.impl;

import com.example.WhatsUpChatRoom.Dto.MessageDTO;
import com.example.WhatsUpChatRoom.Dto.PaginatedMessageResponse;
import com.example.WhatsUpChatRoom.Model.Message;
import com.example.WhatsUpChatRoom.Model.MessageStatus;
import com.example.WhatsUpChatRoom.repository.MessageRepository;
import com.example.WhatsUpChatRoom.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatServiceImpl implements ChatService {
    @Autowired
    private MessageRepository messageRepository;

    // Original method
    public Page<Message> getChatHistory(String currentUserId, String targetUserId, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(new String[]{"timestamp"}).descending());
        return this.messageRepository.findBySenderIdAndReceiverIdOrReceiverIdAndSenderId(currentUserId, targetUserId, pageable);
    }

    /**
     * Send one-to-one message
     */
    public MessageDTO sendMessage(String senderId, String receiverId, String content) {
        Message message = new Message();
        message.setMessageId(null);
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContent(content);
        message.setTimestamp(LocalDateTime.now());
        message.setStatus(MessageStatus.SENT);

        Message savedMessage = messageRepository.save(message);
        return convertToDTO(savedMessage);
    }

    /**
     * Send group message
     */
    public MessageDTO sendGroupMessage(String senderId, String groupId, String content) {
        Message message = new Message();
        message.setMessageId(null);
        message.setSenderId(senderId);
        message.setGroupId(groupId);
        message.setContent(content);
        message.setTimestamp(LocalDateTime.now());
        message.setStatus(MessageStatus.SENT);

        Message savedMessage = messageRepository.save(message);
        return convertToDTO(savedMessage);
    }

    /**
     * Update message status (SENT -> DELIVERED -> READ)
     */
    public MessageDTO updateMessageStatus(String messageId, String status) {
        Message message = messageRepository.findById(messageId).orElse(null);
        if (message != null) {
            try {
                message.setStatus(MessageStatus.valueOf(status));
                Message updatedMessage = messageRepository.save(message);
                return convertToDTO(updatedMessage);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid message status: " + status);
            }
        }
        return null;
    }

    /**
     * Get paginated chat history between two users
     */
    public PaginatedMessageResponse getChatHistoryPaginated(String userId1, String userId2, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        Page<Message> messages = messageRepository.findBySenderIdAndReceiverIdOrReceiverIdAndSenderId(
                userId1, userId2, pageable);

        PaginatedMessageResponse response = new PaginatedMessageResponse();
        response.setMessages(messages.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList()));
        response.setTotalMessages(messages.getTotalElements());
        response.setCurrentPage(page);
        response.setPageSize(size);
        response.setTotalPages(messages.getTotalPages());

        return response;
    }

    /**
     * Get all unread messages for a user
     */
    public List<MessageDTO> getUnreadMessages(String userId) {
        List<Message> unreadMessages = messageRepository.findByReceiverIdAndStatus(
                userId, MessageStatus.SENT.toString());
        return unreadMessages.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Mark all messages as delivered
     */
    public void markAllMessagesAsDelivered(String userId) {
        List<Message> undeliveredMessages = messageRepository.findByReceiverIdAndStatus(
                userId, MessageStatus.SENT.toString());
        for (Message message : undeliveredMessages) {
            message.setStatus(MessageStatus.DELIVERED);
            messageRepository.save(message);
        }
    }

    /**
     * Mark all messages from a sender as read
     */
    public void markConversationAsRead(String userId, String senderId) {
        List<Message> messages = messageRepository.findConversation(userId, senderId);
        for (Message message : messages) {
            if (message.getReceiverId().equals(userId) && message.getStatus() != MessageStatus.READ) {
                message.setStatus(MessageStatus.READ);
                messageRepository.save(message);
            }
        }
    }

    /**
     * Get recent conversations for a user
     */
    public List<MessageDTO> getRecentConversations(String userId) {
        List<Message> recentMessages = messageRepository.findByReceiverIdOrderByTimestampDesc(userId);
        return recentMessages.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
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
