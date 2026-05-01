package com.example.WhatsUpChatRoom.Model;

public enum MessageStatus {
    SENT,       // Received by the server and saved to DB
    DELIVERED,  // Successfully pushed to the recipient's active WebSocket
    READ        // Recipient has explicitly opened the chat/seen the message
}