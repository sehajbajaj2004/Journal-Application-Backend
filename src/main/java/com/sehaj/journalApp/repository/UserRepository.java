package com.sehaj.journalApp.repository;

import com.sehaj.journalApp.entity.JournalEntry;
import com.sehaj.journalApp.entity.User;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserRepository extends MongoRepository<User, ObjectId> {
    User findByUserName(String username);

    void deleteByUserName(String username);
}
