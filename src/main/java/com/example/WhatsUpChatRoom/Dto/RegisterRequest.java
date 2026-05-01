package com.example.WhatsUpChatRoom.Dto;

public record RegisterRequest(
        String name,
        String email,
        String password
) {}