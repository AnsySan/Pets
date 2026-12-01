package com.Ansysan.Pets.controller;

import com.Ansysan.Pets.conventor.UserConverter;
import com.Ansysan.Pets.dto.UserDto;
import com.Ansysan.Pets.dto.UserRequest;
import com.Ansysan.Pets.model.User;
import com.Ansysan.Pets.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.NoSuchElementException;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper objectMapper;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserConverter userConverter;

    @Test
    void createUserAndUserDto() throws Exception{
        UserRequest request = new UserRequest("Evgenij", "Evgenij@gmail.com", 21);
        User model = new User(null, "Evgenij", "Evgenij@gmail.com", 21, List.of());
        User saved = new User(1L, "Evgenij", "Evgenij@gmail.com", 21, List.of());
        UserDto userDto = new UserDto(1L, "Evgenij", "Evgenij@gmail.com", 21, List.of());

        when(userConverter.toUser(request)).thenReturn(model);
        when(userService.createUser(model)).thenReturn(saved);
        when(userConverter.toDto(saved)).thenReturn(userDto);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Evgenij"))
                .andExpect(jsonPath("$.email").value("Evgenij@gmail.com"))
                .andExpect(jsonPath("$.age").value(21))
                .andExpect(jsonPath("$.pets", hasSize(0)))
                .andReturn();
    }

    @Test
    void getUserByIdAndDto() throws Exception {
        User found = new User(1L, "Evgenij", "Evgenij@gmail.com", 21, List.of());
        UserDto dto = new UserDto(1L, "Evgenij", "Evgenij@gmail.com", 21, List.of());

        when(userService.getUserById(1L)).thenReturn(found);
        when(userConverter.toDto(found)).thenReturn(dto);

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.email").value("Evgenij@gmail.com"))
                .andExpect(jsonPath("$.pets", hasSize(0)));
    }

    @Test
    void updateUserAndDto() throws Exception {
        var req = new UserRequest("Evgenij Updated", "Evgenij.new@gmail.com", 21);
        var model = new User(null, "Evgenij Updated", "Evgenij.new@gmail.com", 21, List.of());
        var updated = new User(1L, "Evgenij Updated", "Evgenij.new@gmail.com", 21, List.of());
        var dto = new UserDto(1L, "Evgenij Updated", "Evgenij.new@gmail.com", 21, List.of());

        when(userConverter.toUser(req)).thenReturn(model);
        when(userService.updateUser(eq(1L), any())).thenReturn(updated);
        when(userConverter.toDto(updated)).thenReturn(dto);

        mockMvc.perform(put("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Evgenij Updated"))
                .andExpect(jsonPath("$.age").value(21));
    }

    @Test
    void deleteUser_returns204() throws Exception {
        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(1L);
    }

    @Test
    void createUser_invalidFields_returns400() throws Exception {
        var invalidJson = """
                {
                  "name": "",
                  "email": "not-email",
                  "age": -1
                }
                """;

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", notNullValue()))
                .andExpect(jsonPath("$.detailedMessage", notNullValue()))
                .andExpect(jsonPath("$.errorTime", notNullValue()));
    }

    @Test
    void getUserById_notFound_returns404() throws Exception {
        when(userService.getUserById(99L))
                .thenThrow(new NoSuchElementException("User not found: 99"));

        mockMvc.perform(get("/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", notNullValue()))
                .andExpect(jsonPath("$.detailedMessage", notNullValue()))
                .andExpect(jsonPath("$.errorTime", notNullValue()));
    }

    @Test
    void deleteUser_notFound_returns404() throws Exception {
        doThrow(new NoSuchElementException("User not found: 99"))
                .when(userService).deleteUser(99L);

        mockMvc.perform(delete("/users/99"))
                .andExpect(status().isNotFound());
    }
}
