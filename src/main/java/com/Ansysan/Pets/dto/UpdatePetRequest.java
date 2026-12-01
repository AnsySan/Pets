package com.Ansysan.Pets.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdatePetRequest(

        @NotBlank
        String name

) {
}
