package com.example.WhatsUpChatRoom.Controller;

import com.example.WhatsUpChatRoom.Dto.GroupDTO;
import com.example.WhatsUpChatRoom.Dto.GroupMemberRequest;
import com.example.WhatsUpChatRoom.Dto.MessageDTO;
import com.example.WhatsUpChatRoom.Dto.PaginatedMessageResponse;
import com.example.WhatsUpChatRoom.Model.Message;
import com.example.WhatsUpChatRoom.Model.User;
import com.example.WhatsUpChatRoom.service.ChatService;
import com.example.WhatsUpChatRoom.service.GroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api"})
public class ChatController {
    @Autowired
    private ChatService chatService;

    @Autowired
    private GroupService groupService;

    // ============= ONE-TO-ONE CHAT ENDPOINTS =============

    /**
     * GET /api/chats/{userId}?page=0&size=20
     * Get chat history between current user and target user
     */
    @GetMapping({"/chats/{userId}"})
    public ResponseEntity<PaginatedMessageResponse> getHistory(
            @AuthenticationPrincipal User currentUser,
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PaginatedMessageResponse history = chatService.getChatHistoryPaginated(currentUser.getId(), userId, page, size);
        return ResponseEntity.ok(history);
    }

    /**
     * GET /api/chats/{userId}/unread
     * Get unread messages from a specific user
     */
    @GetMapping({"/chats/{userId}/unread"})
    public ResponseEntity<List<MessageDTO>> getUnreadMessages(
            @AuthenticationPrincipal User currentUser) {
        List<MessageDTO> unreadMessages = chatService.getUnreadMessages(currentUser.getId());
        return ResponseEntity.ok(unreadMessages);
    }

    /**
     * GET /api/chats/recent/conversations
     * Get recent conversations
     */
    @GetMapping({"/chats/recent/conversations"})
    public ResponseEntity<List<MessageDTO>> getRecentConversations(
            @AuthenticationPrincipal User currentUser) {
        List<MessageDTO> recentConversations = chatService.getRecentConversations(currentUser.getId());
        return ResponseEntity.ok(recentConversations);
    }

    /**
     * POST /api/chats/send
     * Send a one-to-one message
     */
    @PostMapping({"/chats/send"})
    public ResponseEntity<MessageDTO> sendMessage(
            @AuthenticationPrincipal User currentUser,
            @RequestBody Map<String, String> request) {
        String receiverId = request.get("receiverId");
        String content = request.get("content");

        if (receiverId == null || content == null) {
            return ResponseEntity.badRequest().build();
        }

        MessageDTO message = chatService.sendMessage(currentUser.getId(), receiverId, content);
        return ResponseEntity.status(HttpStatus.CREATED).body(message);
    }

    /**
     * PUT /api/chats/{messageId}/status
     * Update message status
     */
    @PutMapping({"/chats/{messageId}/status"})
    public ResponseEntity<MessageDTO> updateMessageStatus(
            @PathVariable String messageId,
            @RequestBody Map<String, String> request) {
        String status = request.get("status");

        if (status == null) {
            return ResponseEntity.badRequest().build();
        }

        MessageDTO updatedMessage = chatService.updateMessageStatus(messageId, status);
        if (updatedMessage != null) {
            return ResponseEntity.ok(updatedMessage);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * PUT /api/chats/{userId}/mark-as-read
     * Mark all messages from a sender as read
     */
    @PutMapping({"/chats/{senderId}/mark-as-read"})
    public ResponseEntity<String> markConversationAsRead(
            @AuthenticationPrincipal User currentUser,
            @PathVariable String senderId) {
        chatService.markConversationAsRead(currentUser.getId(), senderId);
        return ResponseEntity.ok("Conversation marked as read");
    }

    // ============= GROUP CHAT ENDPOINTS =============

    /**
     * POST /api/groups
     * Create a new group
     */
    @PostMapping({"/groups"})
    public ResponseEntity<GroupDTO> createGroup(
            @AuthenticationPrincipal User currentUser,
            @RequestBody Map<String, String> request) {
        String groupName = request.get("name");
        String description = request.get("description");

        if (groupName == null || groupName.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        GroupDTO group = groupService.createGroup(groupName, currentUser.getId(), description);
        return ResponseEntity.status(HttpStatus.CREATED).body(group);
    }

    /**
     * GET /api/groups
     * Get all groups
     */
    @GetMapping({"/groups"})
    public ResponseEntity<List<GroupDTO>> getAllGroups() {
        List<GroupDTO> groups = groupService.getAllGroups();
        return ResponseEntity.ok(groups);
    }

    /**
     * GET /api/groups/user/my-groups
     * Get groups where current user is a member
     */
    @GetMapping({"/groups/user/my-groups"})
    public ResponseEntity<List<GroupDTO>> getUserGroups(
            @AuthenticationPrincipal User currentUser) {
        List<GroupDTO> groups = groupService.getGroupsByUser(currentUser.getId());
        return ResponseEntity.ok(groups);
    }

    /**
     * GET /api/groups/{groupId}
     * Get group details
     */
    @GetMapping({"/groups/{groupId}"})
    public ResponseEntity<GroupDTO> getGroup(@PathVariable String groupId) {
        GroupDTO group = groupService.getGroupById(groupId);
        if (group != null) {
            return ResponseEntity.ok(group);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * GET /api/groups/{groupId}/messages?page=0&size=20
     * Get group chat history with pagination
     */
    @GetMapping({"/groups/{groupId}/messages"})
    public ResponseEntity<PaginatedMessageResponse> getGroupMessages(
            @PathVariable String groupId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PaginatedMessageResponse messages = groupService.getGroupMessages(groupId, page, size);
        return ResponseEntity.ok(messages);
    }

    /**
     * POST /api/groups/{groupId}/members
     * Add a member to group
     */
    @PostMapping({"/groups/{groupId}/members"})
    public ResponseEntity<GroupDTO> addMember(
            @AuthenticationPrincipal User currentUser,
            @PathVariable String groupId,
            @RequestBody GroupMemberRequest request) {
        String userId = request.getUserId();

        if (userId == null || userId.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        GroupDTO updatedGroup = groupService.addMember(groupId, userId);
        if (updatedGroup != null) {
            return ResponseEntity.ok(updatedGroup);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * DELETE /api/groups/{groupId}/members/{userId}
     * Remove a member from group
     */
    @DeleteMapping({"/groups/{groupId}/members/{userId}"})
    public ResponseEntity<GroupDTO> removeMember(
            @AuthenticationPrincipal User currentUser,
            @PathVariable String groupId,
            @PathVariable String userId) {
        GroupDTO updatedGroup = groupService.removeMember(groupId, userId);
        if (updatedGroup != null) {
            return ResponseEntity.ok(updatedGroup);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * PUT /api/groups/{groupId}
     * Update group information
     */
    @PutMapping({"/groups/{groupId}"})
    public ResponseEntity<GroupDTO> updateGroup(
            @AuthenticationPrincipal User currentUser,
            @PathVariable String groupId,
            @RequestBody Map<String, String> request) {
        String name = request.get("name");
        String description = request.get("description");

        GroupDTO updatedGroup = groupService.updateGroup(groupId, name, description);
        if (updatedGroup != null) {
            return ResponseEntity.ok(updatedGroup);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * DELETE /api/groups/{groupId}
     * Delete a group
     */
    @DeleteMapping({"/groups/{groupId}"})
    public ResponseEntity<String> deleteGroup(
            @AuthenticationPrincipal User currentUser,
            @PathVariable String groupId) {
        groupService.deleteGroup(groupId);
        return ResponseEntity.ok("Group deleted successfully");
    }
}
