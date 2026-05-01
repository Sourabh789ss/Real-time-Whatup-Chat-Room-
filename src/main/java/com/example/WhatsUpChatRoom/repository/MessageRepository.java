package com.example.WhatsUpChatRoom.repository;

import com.example.WhatsUpChatRoom.Model.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends MongoRepository<Message, String> {

    // One-to-one chat history - messages between two users
    @Query("{ '$or': [ { 'senderId': ?0, 'receiverId': ?1 }, { 'senderId': ?1, 'receiverId': ?0 } ] }")
    Page<Message> findBySenderIdAndReceiverIdOrReceiverIdAndSenderId(String senderId, String receiverId, Pageable pageable);

    // One-to-one chat history - sorted by timestamp descending
    @Query("{ '$or': [ { 'senderId': ?0, 'receiverId': ?1 }, { 'senderId': ?1, 'receiverId': ?0 } ] }")
    List<Message> findConversation(String userId1, String userId2);

    // Group chat history
    Page<Message> findByGroupIdOrderByTimestampDesc(String groupId, Pageable pageable);

    // All messages by sender
    List<Message> findBySenderId(String senderId);

    // Unread messages for a user
    List<Message> findByReceiverIdAndStatus(String receiverId, String status);

    // Undelivered messages
    List<Message> findByReceiverIdAndStatusOrderByTimestampAsc(String receiverId, String status);

    // Total message count between two users
    long countByReceiverIdAndSenderId(String receiverId, String senderId);

    // Get recent one-to-one conversations
    List<Message> findByReceiverIdOrderByTimestampDesc(String receiverId);
}
