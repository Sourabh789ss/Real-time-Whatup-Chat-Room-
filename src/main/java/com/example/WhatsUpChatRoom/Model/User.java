package com.example.WhatsUpChatRoom.Model;

import lombok.*;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Document(collection = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter @Setter
public class User implements UserDetails {

    @Id
    private String id;
    private String name;
    private String email;
    private String password; // Bcrypt encoded
    private UserStatus status; // ONLINE, OFFLINE
    private LocalDateTime lastSeen;

    // --- UserDetails Interface Implementation ---

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Assigns a default role. In a chat app, you can expand this to ROLE_ADMIN etc.
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public String getUsername() {
        // Spring Security uses 'username' as the unique identifier. We use email.
        return this.email;
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // Set to true so login doesn't fail
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // Set to true so login doesn't fail
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // Set to true so login doesn't fail
    }

    @Override
    public boolean isEnabled() {
        return true; // Set to true so login doesn't fail
    }
}