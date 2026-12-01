package com.Ansysan.Pets.controller;

import com.Ansysan.Pets.conventor.UserConverter;
import com.Ansysan.Pets.dto.UserDto;
import com.Ansysan.Pets.dto.UserRequest;
import com.Ansysan.Pets.model.User;
import com.Ansysan.Pets.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final UserConverter userConverter;

    public UserController(UserService userService, UserConverter userConverter) {
        this.userService = userService;
        this.userConverter = userConverter;
    }

    @PostMapping
    public ResponseEntity<UserDto> createUser(@RequestBody @Valid UserRequest userRequest){
        User user = userConverter.toUser(userRequest);
        User savedUser = userService.createUser(user);
        UserDto response = userConverter.toDto(savedUser);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id){
        User user = userService.getUserById(id);
        UserDto response = userConverter.toDto(user);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<UserDto>> getAllUsers() {
        List<User> users = userService.getAllUsers();

        List<UserDto> response = users.stream()
                .map(userConverter::toDto)
                .toList();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDto> updateUser(@PathVariable Long id, @RequestBody @Valid UserRequest request) {
        User updatedUser = userConverter.toUser(request);
        User savedUser = userService.updateUser(id, updatedUser);
        UserDto response = userConverter.toDto(savedUser);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id){
        userService.deleteUser(id);

        return ResponseEntity.noContent().build();
    }
}