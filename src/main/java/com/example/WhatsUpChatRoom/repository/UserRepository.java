package com.example.WhatsUpChatRoom.repository;

import com.example.WhatsUpChatRoom.Dto.UserStatusResponse;
import com.example.WhatsUpChatRoom.Model.User;
import com.example.WhatsUpChatRoom.Model.UserStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByEmail(String email);
    Boolean existsByEmail(String email);
    List<UserStatusResponse> findAllByStatusIn(List<UserStatus> statuses);
    // Finds users where name or email contains the search query (case-insensitive)
    @Query("{ '$or': [ { 'name': { '$regex': ?0, '$options': 'i' } }, { 'email': { '$regex': ?0, '$options': 'i' } } ] }")
    List<User> findByNameOrEmailRegex(String query);
    Optional<User> getUserById(String userId);
    Optional<User> findById(String userId);
}