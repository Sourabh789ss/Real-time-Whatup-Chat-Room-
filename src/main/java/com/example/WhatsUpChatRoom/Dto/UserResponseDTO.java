package com.example.WhatsUpChatRoom.Dto;

import com.example.WhatsUpChatRoom.Model.UserStatus;

import java.time.LocalDateTime;

public record UserResponseDTO(
        String userId,
        String name,
        String email,
        UserStatus status,
        LocalDateTime lastSeen
) {}