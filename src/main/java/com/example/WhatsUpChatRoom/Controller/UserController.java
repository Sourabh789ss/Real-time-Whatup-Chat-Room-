//package com.example.WhatsUpChatRoom.Controller;
//
//import com.example.WhatsUpChatRoom.Dto.UserResponseDTO;
//import com.example.WhatsUpChatRoom.service.impl.UserService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/users")
//public class UserController {
//
//    @Autowired
//    private UserService userService;
//
//    @GetMapping("/{id}")
//    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable String userId) {
//        return ResponseEntity.ok(userService.findById(userId));
//    }
//
//    @GetMapping
//    public ResponseEntity<List<UserResponseDTO>> searchUsers(@RequestParam(required = false) String query) {
//        return ResponseEntity.ok(userService.searchUsers(query));
//    }
//}
