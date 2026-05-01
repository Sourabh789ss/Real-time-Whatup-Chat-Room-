package com.example.WhatsUpChatRoom.Dto;

public record AuthResponse(
        String token,
        String userId,
        String name,
        String email
) {}