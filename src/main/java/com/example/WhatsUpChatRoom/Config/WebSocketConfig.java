package com.example.WhatsUpChatRoom.Config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Prefix for messages the server sends TO the client
        config.enableSimpleBroker(new String[]{"/topic", "/queue"});
        // Prefix for messages the client sends TO the server
        config.setApplicationDestinationPrefixes(new String[]{"/app"});
        // Required for one-to-one messaging
        config.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws-chat").setAllowedOriginPatterns("*").withSockJS();
//        registry.addEndpoint("/ws-chat").setAllowedOrigins("*");
    }
}