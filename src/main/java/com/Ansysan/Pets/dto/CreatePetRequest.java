package com.Ansysan.Pets.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreatePetRequest(

        @NotBlank
        String name,

        @NotNull
        @Positive
        Long userId

) {
}
