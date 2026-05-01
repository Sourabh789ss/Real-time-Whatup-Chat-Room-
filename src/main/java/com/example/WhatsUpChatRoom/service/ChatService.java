package com.example.WhatsUpChatRoom.service;

import com.example.WhatsUpChatRoom.Dto.MessageDTO;
import com.example.WhatsUpChatRoom.Dto.PaginatedMessageResponse;
import com.example.WhatsUpChatRoom.Model.Message;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ChatService {
    // Original method
    Page<Message> getChatHistory(String currentUserId, String targetUserId, int page, int size);

    // New methods for one-to-one chat
    MessageDTO sendMessage(String senderId, String receiverId, String content);

    // New methods for group chat
    MessageDTO sendGroupMessage(String senderId, String groupId, String content);

    // Message status tracking
    MessageDTO updateMessageStatus(String messageId, String status);

    // Chat history with pagination
    PaginatedMessageResponse getChatHistoryPaginated(String userId1, String userId2, int page, int size);

    // Unread messages
    List<MessageDTO> getUnreadMessages(String userId);

    // Mark all messages as delivered
    void markAllMessagesAsDelivered(String userId);

    // Mark conversation as read
    void markConversationAsRead(String userId, String senderId);

    // Recent conversations
    List<MessageDTO> getRecentConversations(String userId);
}
