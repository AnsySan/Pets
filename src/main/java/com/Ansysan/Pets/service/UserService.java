package com.Ansysan.Pets.service;

import com.Ansysan.Pets.model.Pet;
import com.Ansysan.Pets.model.User;
import com.Ansysan.Pets.storage.Database;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class UserService {

    private final Database database;


    public UserService(Database database) {
        this.database = database;
    }

    public User createUser(User user) {
        long id = database.nextUserId();

        user.setId(id);
        user.setPets(new ArrayList<>());

        database.getUsers().put(id, user);

        return user;
    }

    public User getUserById(Long id) {
        User user = database.getUsers().get(id);

        if (user == null) {
            throw new NoSuchElementException("User with id " + id + " not found");
        }
        return user;
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(database.getUsers().values());
    }

    public User updateUser(Long id, User updatedUser) {
        User existingUsers = getUserById(id);

        existingUsers.setName(updatedUser.getName());
        existingUsers.setEmail(updatedUser.getEmail());
        existingUsers.setAge(updatedUser.getAge());

        return existingUsers;
    }

    public void deleteUser(Long id){
        User user = getUserById(id);

        List<Pet> pets = new ArrayList<>(user.getPets());

        for (Pet pet : pets){
            database.getPets().remove(pet.getId());
        }

        user.getPets().clear();

        database.getUsers().remove(id);
    }
}