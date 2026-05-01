package com.example.WhatsUpChatRoom.service;

import com.example.WhatsUpChatRoom.Dto.UserResponseDTO;

import java.util.List;

public interface UserService {
    UserResponseDTO findById(String userId);
    List<UserResponseDTO> searchUsers(String query);
}