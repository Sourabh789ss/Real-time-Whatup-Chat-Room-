package com.example.WhatsUpChatRoom.Dto;

import com.example.WhatsUpChatRoom.Model.UserStatus;

public record UserStatusResponse(
        String name,
        String email,
        UserStatus status
) {}