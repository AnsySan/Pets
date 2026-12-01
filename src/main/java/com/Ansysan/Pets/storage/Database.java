package com.Ansysan.Pets.storage;

import com.Ansysan.Pets.model.Pet;
import com.Ansysan.Pets.model.User;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class Database {

    private final Map<Long, User> usersMap = new HashMap<>();
    private final Map<Long, Pet> petsMap = new HashMap<>();

    private long userIdCounter = 1;
    private long petIdCounter = 1;

    public Map<Long, User> getUsers() {
        return usersMap;
    }

    public Map<Long, Pet> getPets() {
        return petsMap;
    }

    public long nextUserId() {
        return userIdCounter++;
    }

    public long nextPetId() {
        return petIdCounter++;
    }
}
