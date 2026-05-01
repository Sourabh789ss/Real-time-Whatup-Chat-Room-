package com.example.WhatsUpChatRoom.service;

import com.example.WhatsUpChatRoom.Dto.GroupDTO;
import com.example.WhatsUpChatRoom.Dto.PaginatedMessageResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface GroupService {

    // Create group
    GroupDTO createGroup(String groupName, String createdBy, String description);

    // Get group by ID
    GroupDTO getGroupById(String groupId);

    // Get all groups
    List<GroupDTO> getAllGroups();

    // Get groups by user (user is member)
    List<GroupDTO> getGroupsByUser(String userId);

    // Add member to group
    GroupDTO addMember(String groupId, String userId);

    // Remove member from group
    GroupDTO removeMember(String groupId, String userId);

    // Get group messages with pagination
    PaginatedMessageResponse getGroupMessages(String groupId, int page, int size);

    // Update group info
    GroupDTO updateGroup(String groupId, String name, String description);

    // Delete group
    void deleteGroup(String groupId);
}
