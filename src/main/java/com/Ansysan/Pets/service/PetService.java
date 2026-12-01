package com.Ansysan.Pets.service;

import com.Ansysan.Pets.model.Pet;
import com.Ansysan.Pets.model.User;
import com.Ansysan.Pets.storage.Database;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Service
public class PetService {

    private final Database database;

    public PetService(Database database) {
        this.database = database;
    }

    public Pet createPet(Pet pet){
        User owner = database.getUsers().get(pet.getUserId());

        if (owner == null) {
            throw new NoSuchElementException("User with id " + pet.getUserId() + " not found");
        }

        long id = database.nextPetId();

        pet.setId(id);
        database.getPets().put(id, pet);
        owner.getPets().add(pet);

        return pet;
    }

    public Pet getPetById(Long id){
        Pet pet = database.getPets().get(id);

        if (pet == null) {
            throw new NoSuchElementException("Pet with id " + id + " not found");
        }
        return pet;
    }

    public Pet updatePet(Long id, String name) {
        Pet pet = getPetById(id);
        pet.setName(name);
        return pet;
    }

    public void deletePet(Long id) {
        Pet pet = getPetById(id);

        User owner = database.getUsers().get(pet.getUserId());

        if (owner != null) {
            owner.getPets().removeIf(existingPet -> existingPet.getId().equals(id));
        }
        database.getPets().remove(id);
    }
}
