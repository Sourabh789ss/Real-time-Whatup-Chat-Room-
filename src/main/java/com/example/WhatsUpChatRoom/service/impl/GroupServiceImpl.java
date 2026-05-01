package com.example.WhatsUpChatRoom.service.impl;

import com.example.WhatsUpChatRoom.Dto.GroupDTO;
import com.example.WhatsUpChatRoom.Dto.MessageDTO;
import com.example.WhatsUpChatRoom.Dto.PaginatedMessageResponse;
import com.example.WhatsUpChatRoom.Model.GroupModel;
import com.example.WhatsUpChatRoom.Model.Message;
import com.example.WhatsUpChatRoom.repository.GroupRepository;
import com.example.WhatsUpChatRoom.repository.MessageRepository;
import com.example.WhatsUpChatRoom.service.GroupService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class GroupServiceImpl implements GroupService {

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Override
    public GroupDTO createGroup(String groupName, String createdBy, String description) {
        GroupModel group = new GroupModel(groupName, createdBy);
        group.setDescription(description);
        GroupModel savedGroup = groupRepository.save(group);
        return convertToDTO(savedGroup);
    }

    @Override
    public GroupDTO getGroupById(String groupId) {
        try {
            ObjectId objectId = new ObjectId(groupId);
            GroupModel group = groupRepository.findById(objectId).orElse(null);
            if (group != null) {
                return convertToDTO(group);
            }
        } catch (IllegalArgumentException e) {
            return null;
        }
        return null;
    }

    @Override
    public List<GroupDTO> getAllGroups() {
        return groupRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<GroupDTO> getGroupsByUser(String userId) {
        return groupRepository.findByMembersContaining(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public GroupDTO addMember(String groupId, String userId) {
        try {
            ObjectId objectId = new ObjectId(groupId);
            GroupModel group = groupRepository.findById(objectId).orElse(null);
            if (group != null) {
                group.addMember(userId);
                GroupModel updatedGroup = groupRepository.save(group);
                return convertToDTO(updatedGroup);
            }
        } catch (IllegalArgumentException e) {
            return null;
        }
        return null;
    }

    @Override
    public GroupDTO removeMember(String groupId, String userId) {
        try {
            ObjectId objectId = new ObjectId(groupId);
            GroupModel group = groupRepository.findById(objectId).orElse(null);
            if (group != null) {
                group.removeMember(userId);
                GroupModel updatedGroup = groupRepository.save(group);
                return convertToDTO(updatedGroup);
            }
        } catch (IllegalArgumentException e) {
            return null;
        }
        return null;
    }

    @Override
    public PaginatedMessageResponse getGroupMessages(String groupId, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        Page<Message> messages = messageRepository.findByGroupIdOrderByTimestampDesc(groupId, pageable);

        PaginatedMessageResponse response = new PaginatedMessageResponse();
        response.setMessages(messages.getContent().stream()
                .map(this::convertMessageToDTO)
                .collect(Collectors.toList()));
        response.setTotalMessages(messages.getTotalElements());
        response.setCurrentPage(page);
        response.setPageSize(size);
        response.setTotalPages(messages.getTotalPages());

        return response;
    }

    @Override
    public GroupDTO updateGroup(String groupId, String name, String description) {
        try {
            ObjectId objectId = new ObjectId(groupId);
            GroupModel group = groupRepository.findById(objectId).orElse(null);
            if (group != null) {
                if (name != null && !name.isEmpty()) {
                    group.setName(name);
                }
                if (description != null && !description.isEmpty()) {
                    group.setDescription(description);
                }
                GroupModel updatedGroup = groupRepository.save(group);
                return convertToDTO(updatedGroup);
            }
        } catch (IllegalArgumentException e) {
            return null;
        }
        return null;
    }

    @Override
    public void deleteGroup(String groupId) {
        try {
            ObjectId objectId = new ObjectId(groupId);
            groupRepository.deleteById(objectId);
        } catch (IllegalArgumentException e) {
            // Invalid ObjectId format
        }
    }

    private GroupDTO convertToDTO(GroupModel group) {
        GroupDTO dto = new GroupDTO();
        dto.setGroupId(group.getGroupId().toString());
        dto.setName(group.getName());
        dto.setMembers(group.getMembers());
        dto.setCreatedBy(group.getCreatedBy());
        dto.setDescription(group.getDescription());
        return dto;
    }

    private MessageDTO convertMessageToDTO(Message message) {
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
