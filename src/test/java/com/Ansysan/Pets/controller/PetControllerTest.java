package com.Ansysan.Pets.controller;

import com.Ansysan.Pets.conventor.PetConverter;
import com.Ansysan.Pets.dto.CreatePetRequest;
import com.Ansysan.Pets.dto.PetDto;
import com.Ansysan.Pets.dto.UpdatePetRequest;
import com.Ansysan.Pets.model.Pet;
import com.Ansysan.Pets.service.PetService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import java.util.NoSuchElementException;

import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class PetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper objectMapper;

    @MockitoBean
    private PetService petService;

    @MockitoBean
    private PetConverter petConverter;

    @Test
    void createPetAndDto() throws Exception {
        CreatePetRequest createPetRequest = new CreatePetRequest("Barsik", 1L);
        Pet model = new Pet(null, "Barsik", 1L);
        Pet pet = new Pet(10L, "Barsik", 1L);
        PetDto petDto = new PetDto(10L, "Barsik", 1L);


        when(petConverter.toPet(any(PetDto.class))).thenReturn(model);
        when(petService.createPet(any(Pet.class))).thenReturn(pet);
        when(petConverter.toDto(any(Pet.class))).thenReturn(petDto);

        mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createPetRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.name").value("Barsik"))
                .andExpect(jsonPath("$.userId").value(1L));
    }

    @Test
    void getPetByIdAndDto() throws Exception {
        Pet petFound = new Pet(10L, "Barsik", 1L);
        PetDto petDto = new PetDto(10L, "Barsik", 1L);

        when(petService.getPetById(10L)).thenReturn(petFound);
        when(petConverter.toDto(petFound)).thenReturn(petDto);

        mockMvc.perform(get("/pets/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.name").value("Barsik"))
                .andExpect(jsonPath("$.userId").value(1L));
    }

    @Test
    void updatePetAndDto() throws Exception {
        UpdatePetRequest updatePetRequest = new UpdatePetRequest("Pushok");
        Pet petUpdated = new Pet(10L, "Pushok", 1L);
        PetDto petDto = new PetDto(10L, "Pushok", 1L);

        when(petService.updatePet(eq(10L), any())).thenReturn(petUpdated);
        when(petConverter.toDto(petUpdated)).thenReturn(petDto);

        mockMvc.perform(put("/pets/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatePetRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.name").value("Pushok"))
                .andExpect(jsonPath("$.userId").value(1L));
    }

    @Test
    void deletePet() throws Exception {
        mockMvc.perform(delete("/pets/10"))
                .andExpect(status().isNoContent());
        verify(petService).deletePet(10L);
    }

    @Test
    void createPetInvalidFields() throws Exception {
        String invalidJson = """
                {
                  "name": "",
                  "userId": 0
                }
                """;

        mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", notNullValue()))
                .andExpect(jsonPath("$.detailedMessage", notNullValue()))
                .andExpect(jsonPath("$.errorTime", notNullValue()));
    }

    @Test
    void createPetOwnerNotFound() throws Exception {
        CreatePetRequest createPetRequest = new CreatePetRequest("Barsik", 999L);
        Pet pet = new Pet(null, "Barsik", 999L);
        PetDto petDto = new PetDto(10L, "Barsik", 999L);

        when(petConverter.toPet(petDto)).thenReturn(pet);
        when(petService.createPet(any()))
                .thenThrow(new NoSuchElementException("Owner not found: 999"));

        mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createPetRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", notNullValue()))
                .andExpect(jsonPath("$.detailedMessage", notNullValue()))
                .andExpect(jsonPath("$.errorTime", notNullValue()));
    }

    @Test
    void getPetByIdNotFound() throws Exception {
        when(petService.getPetById(404L))
                .thenThrow(new NoSuchElementException("Pet not found: 404"));

        mockMvc.perform(get("/pets/404"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deletePetNotFound() throws Exception {
        doThrow(new NoSuchElementException("Pet not found: 404"))
                .when(petService).deletePet(404L);

        mockMvc.perform(delete("/pets/404"))
                .andExpect(status().isNotFound());
    }
}
