package com.Ansysan.Pets.conventor;

import com.Ansysan.Pets.dto.PetDto;
import com.Ansysan.Pets.dto.UserDto;
import com.Ansysan.Pets.dto.UserRequest;
import com.Ansysan.Pets.model.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserConverter {

    private final PetConverter petConverter;

    public UserConverter(PetConverter petConverter) {
        this.petConverter = petConverter;
    }

    public User toUser(UserRequest request) {
        return new User(
                null,
                request.name(),
                request.email(),
                request.age(),
                List.of()
        );
    }

    public UserDto toDto(User user) {
        List<PetDto> pets = user.getPets()
                .stream()
                .map(petConverter::toDto)
                .toList();

        return new UserDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAge(),
                pets
        );
    }
}
