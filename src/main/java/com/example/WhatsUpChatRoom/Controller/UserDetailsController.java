package com.example.WhatsUpChatRoom.Controller;

import com.example.WhatsUpChatRoom.Dto.UserResponseDTO;
import com.example.WhatsUpChatRoom.Dto.UserStatusResponse;
import com.example.WhatsUpChatRoom.Model.UserStatus;
import com.example.WhatsUpChatRoom.repository.UserRepository;
import com.example.WhatsUpChatRoom.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserDetailsController {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserService userService;

    @GetMapping("/by-status")
    public ResponseEntity<List<UserStatusResponse>> getUsersByStatus(
            @RequestParam("status") List<UserStatus> statuses) {

        List<UserStatusResponse> users = userRepository.findAllByStatusIn(statuses);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable String id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> searchUsers(@RequestParam(required = false) String query) {
        return ResponseEntity.ok(userService.searchUsers(query));
    }
}