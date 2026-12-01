package com.Ansysan.Pets.controller;

import com.Ansysan.Pets.conventor.PetConverter;
import com.Ansysan.Pets.dto.CreatePetRequest;
import com.Ansysan.Pets.dto.PetDto;
import com.Ansysan.Pets.dto.UpdatePetRequest;
import com.Ansysan.Pets.model.Pet;
import com.Ansysan.Pets.service.PetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pets")
public class PetController {

    private final PetService petService;
    private final PetConverter petConverter;

    public PetController(PetService petService, PetConverter petConverter) {
        this.petService = petService;
        this.petConverter = petConverter;
    }

    @PostMapping
    public ResponseEntity<PetDto> createPet(@RequestBody @Valid CreatePetRequest request){
        Pet pet = new Pet(
                null,
                request.name(),
                request.userId()
        );

        Pet savedPet = petService.createPet(pet);
        PetDto response = petConverter.toDto(savedPet);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PetDto> getPetById(@PathVariable Long id) {
        Pet pet = petService.getPetById(id);
        PetDto response = petConverter.toDto(pet);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PetDto> updatePet(@PathVariable Long id, @RequestBody @Valid UpdatePetRequest request) {
        Pet updatedPet = petService.updatePet(
                id,
                request.name()
        );
        PetDto response = petConverter.toDto(updatedPet);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePet(@PathVariable Long id) {
        petService.deletePet(id);
        return ResponseEntity.noContent().build();
    }
}