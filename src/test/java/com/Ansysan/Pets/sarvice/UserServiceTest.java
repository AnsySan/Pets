package com.Ansysan.Pets.sarvice;

import com.Ansysan.Pets.model.Pet;
import com.Ansysan.Pets.model.User;
import com.Ansysan.Pets.service.PetService;
import com.Ansysan.Pets.service.UserService;
import com.Ansysan.Pets.storage.Database;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class UserServiceTest {

    private UserService userService;
    private PetService petService;

    @BeforeEach
    void setUp() {
        Database database = new Database();
        userService = new UserService(database);
        petService = new PetService(database);
    }

    @Test
    void createAndGetUserSuccess() {
        User created = userService.createUser(new User(null, "Evgenij", "Evgenij@gmail.com", 21, List.of()));

        assertNotNull(created.getId());
        User found = userService.getUserById(created.getId());
        assertEquals("Evgenij", found.getName());
        assertEquals("Evgenij@gmail.com", found.getEmail());
        assertEquals(21, found.getAge());
        assertTrue(found.getPets().isEmpty());
    }

    @Test
    void getUserByIdUnknownIdThrowsNotFound() {
        assertThrows(NoSuchElementException.class, () -> userService.getUserById(999L));
    }

    @Test
    void updateUserUpdatesFieldsAndPreservesExistingPets() {
        User owner = userService.createUser(new User(null, "Anna", "anna@example.com", 30, List.of()));
        Pet pet = petService.createPet(new Pet(null, "Murka", owner.getId()));

        User updated = userService.updateUser(owner.getId(), new User(null, "Anna Updated", "anna.new@example.com", 31, List.of()));

        assertEquals("Anna Updated", updated.getName());
        assertEquals("anna.new@example.com", updated.getEmail());
        assertEquals(31, updated.getAge());
        assertEquals(1, updated.getPets().size());
        assertEquals(pet.getId(), updated.getPets().getFirst().getId());
        assertEquals("Murka", updated.getPets().getFirst().getName());
    }

    @Test
    void updateUserUnknownIdThrowsNotFound() {
        assertThrows(NoSuchElementException.class, () -> userService.updateUser(999L, new User(null, "Ghost", "ghost@example.com", 20, List.of())));
    }

    @Test
    void deleteUserRemovesUserAndTheirPets() {
        User owner = userService.createUser(new User(null, "Olga", "olga@example.com", 22, List.of()));
        Pet pet = petService.createPet(new Pet(null, "Rex", owner.getId()));

        userService.deleteUser(owner.getId());

        assertThrows(NoSuchElementException.class, () -> userService.getUserById(owner.getId()));
        assertThrows(NoSuchElementException.class, () -> petService.getPetById(pet.getId()));
    }

    @Test
    void deleteUserUnknownIdThrowsNotFound() {
        assertThrows(NoSuchElementException.class, () -> userService.deleteUser(999L));
    }
}
