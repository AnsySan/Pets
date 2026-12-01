package com.Ansysan.Pets.conventor;

import com.Ansysan.Pets.dto.PetDto;
import com.Ansysan.Pets.model.Pet;
import org.springframework.stereotype.Component;

@Component
public class PetConverter {

    public PetDto toDto(Pet pet) {
        return new PetDto(
                pet.getId(),
                pet.getName(),
                pet.getUserId()
        );
    }

    public Pet toPet(PetDto dto) {
        return new Pet(
                dto.id(),
                dto.name(),
                dto.userId()
        );
    }
}
