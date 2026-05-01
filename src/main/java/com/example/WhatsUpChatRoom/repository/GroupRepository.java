package com.example.WhatsUpChatRoom.repository;

import com.example.WhatsUpChatRoom.Model.GroupModel;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupRepository extends MongoRepository<GroupModel, ObjectId> {

    // Find groups by name
    Optional<GroupModel> findByName(String name);

    // Find groups created by a user
    List<GroupModel> findByCreatedBy(String userId);

    // Find groups where a user is a member
    List<GroupModel> findByMembersContaining(String userId);

    // Find all groups
    List<GroupModel> findAll();
}
