package com.example.WhatsUpChatRoom.service.impl;

import com.example.WhatsUpChatRoom.service.UserService;
import com.example.WhatsUpChatRoom.Dto.UserResponseDTO;
import com.example.WhatsUpChatRoom.Model.User;
import com.example.WhatsUpChatRoom.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserDetailsServiceImpl implements UserDetailsService, UserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // We return the custom User object directly because it implements UserDetails
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User Not Found with email: " + email));
    }

    @Override
    public UserResponseDTO findById(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return mapToDTO(user);
    }
    @Override
    public List<UserResponseDTO> searchUsers(String query) {
        List<User> users;
        if (query == null || query.isEmpty()) {
            users = userRepository.findAll();
        } else {
            users = userRepository.findByNameOrEmailRegex(query);
        }
        return users.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    private UserResponseDTO mapToDTO(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getStatus(),
                user.getLastSeen()
        );
    }
}