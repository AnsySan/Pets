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

public class PetServiceTest {

        private UserService userService;
        private PetService petService;

        @BeforeEach
        void setUp() {
            Database database = new Database();
            userService = new UserService(database);
            petService = new PetService(database);
        }

        @Test
        void createPetAddsPetAndReflectsInOwnerList() {
            User owner = userService.createUser(new User(null, "Igor", "igor@example.com", 28, List.of()));

            Pet created = petService.createPet(new Pet(null, "Barsik", owner.getId()));

            assertNotNull(created.getId());
            assertEquals("Barsik", created.getName());
            assertEquals(owner.getId(), created.getUserId());

            User ownerAfter = userService.getUserById(owner.getId());
            assertEquals(1, ownerAfter.getPets().size());
            assertEquals(created.getId(), ownerAfter.getPets().getFirst().getId());
            assertEquals("Barsik", ownerAfter.getPets().getFirst().getName());
        }

        @Test
        void createPetUnknownOwnerThrowsNotFound() {
            assertThrows(NoSuchElementException.class, () -> petService.createPet(new Pet(null, "Ghost", 999L)));
        }

        @Test
        void getPetById() {
            User owner = userService.createUser(new User(null, "Igor", "igor@example.com", 28, List.of()));
            Pet created = petService.createPet(new Pet(null, "Barsik", owner.getId()));

            Pet found = petService.getPetById(created.getId());
            assertEquals(created.getId(), found.getId());
            assertEquals("Barsik", found.getName());
            assertEquals(owner.getId(), found.getUserId());
        }

        @Test
        void getPetByIdUnknownIdThrowsNotFound() {
            assertThrows(NoSuchElementException.class, () -> petService.getPetById(999L));
        }

        @Test
        void updatePetRenamesPetPreservesOwnerAndReflectsInOwnerList() {
            User owner = userService.createUser(new User(null, "Igor", "igor@example.com", 28, List.of()));
            Pet created = petService.createPet(new Pet(null, "Barsik", owner.getId()));

            Pet updated = petService.updatePet(created.getId(), "Barsik Jr");

            assertEquals("Barsik Jr", updated.getName());
            assertEquals(owner.getId(), updated.getUserId());

            User ownerAfter = userService.getUserById(owner.getId());
            assertEquals(1, ownerAfter.getPets().size());
            assertEquals("Barsik Jr", ownerAfter.getPets().getFirst().getName());
        }

        @Test
        void updatePetUnknownIdThrowsNotFound() {
            assertThrows(NoSuchElementException.class, () -> petService.updatePet(999L, "Barsik Jr"));
        }

        @Test
        void deletePet() {
            User owner = userService.createUser(new User(null, "Igor", "igor@example.com", 28, List.of()));
            Pet created = petService.createPet(new Pet(null, "Barsik", owner.getId()));

            petService.deletePet(created.getId());

            assertThrows(NoSuchElementException.class, () -> petService.getPetById(created.getId()));
            assertTrue(userService.getUserById(owner.getId()).getPets().isEmpty());
        }

        @Test
        void deletePetUnknownIdThrowsNotFound() {
            assertThrows(NoSuchElementException.class, () -> petService.deletePet(999L));
        }
    }
