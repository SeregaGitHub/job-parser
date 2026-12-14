package ru.kraser.job_parser.mapper;

import com.github.f4b6a3.uuid.UuidCreator;
import lombok.experimental.UtilityClass;
import ru.kraser.job_parser.dto.CreateUserDto;
import ru.kraser.job_parser.dto.UserDto;
import ru.kraser.job_parser.dto.UserFullDto;
import ru.kraser.job_parser.model.User;

@UtilityClass
public class UserMapper {

    public User toUser(CreateUserDto createUserDto) {
        return User.builder()
                .id(UuidCreator.getTimeOrderedEpoch())
                .username(createUserDto.username())
                .password(createUserDto.password())
                .email(createUserDto.email())
                .build();
    }

    public UserDto toUserDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .enabled(user.isEnabled())
                .createdAt(user.getCreatedAt())
                .build();
    }

    public UserFullDto toUserFullDto(User user) {
        return UserFullDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .lastLoginAt(user.getLastLoginAt())
                .build();
    }
}
