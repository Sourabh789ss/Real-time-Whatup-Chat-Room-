//package com.example.WhatsUpChatRoom.service.impl;
//
//import com.example.WhatsUpChatRoom.Dto.UserResponseDTO;
//import com.example.WhatsUpChatRoom.Model.User;
//import com.example.WhatsUpChatRoom.repository.UserRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//import java.util.stream.Collectors;
//
//@Service
//public class UserServiceImpl implements UserService {
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Override
//    public UserResponseDTO getUserById(String userId) {
//        User user = userRepository.findById(userId)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//        return mapToDTO(user);
//    }
//
//    @Override
//    public List<UserResponseDTO> searchUsers(String query) {
//        List<User> users;
//        if (query == null || query.isEmpty()) {
//            users = userRepository.findAll();
//        } else {
//            users = userRepository.findByNameOrEmailRegex(query);
//        }
//        return users.stream().map(this::mapToDTO).collect(Collectors.toList());
//    }
//
//    // Helper method to convert Entity to DTO (No password leaked!)
//    private UserResponseDTO mapToDTO(User user) {
//        return new UserResponseDTO(
//                user.getUserId(),
//                user.getName(),
//                user.getEmail(),
//                user.getStatus(),
//                user.getLastSeen()
//        );
//    }
//}
