package com.example.WhatsUpChatRoom.Controller;

import com.example.WhatsUpChatRoom.Model.User;
import com.example.WhatsUpChatRoom.Model.UserStatus;
import com.example.WhatsUpChatRoom.repository.UserRepository;
import com.example.WhatsUpChatRoom.Dto.RegisterRequest;
import com.example.WhatsUpChatRoom.Dto.LoginRequest;
import com.example.WhatsUpChatRoom.Security.JwtUtils;
import com.example.WhatsUpChatRoom.Dto.AuthResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class UserAuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    @Lazy
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        // Validation: Check if email already exists
        if (userRepository.existsByEmail(request.email())) {
            return ResponseEntity.badRequest().body("Error: Email already exists.");
        }

        // Create new User object
        User newUser = new User();
        newUser.setName(request.name());
        newUser.setEmail(request.email());

        // Securely hash the password
        newUser.setPassword(passwordEncoder.encode(request.password()));
        newUser.setStatus(UserStatus.OFFLINE);

        userRepository.save(newUser);
        return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully.");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            // 1. Authenticate user credentials
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password())
            );

            // 2. Set context
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 3. Generate the JWT
            String jwt = jwtUtils.generateJwtToken(authentication);

            // 4. Retrieve user details safely
            Optional<User> userOptional = userRepository.findByEmail(request.email());
            if (userOptional.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User data not found.");
            }

            User user = userOptional.get();

            // 5. Return professional response
            return ResponseEntity.ok(new AuthResponse(
                    jwt,
                    user.getId(),
                    user.getName(),
                    user.getEmail()
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid email or password.");
        }
    }
}