package ru.kraser.job_parser.service;

import org.springframework.data.domain.Page;
import reactor.core.publisher.Mono;
import ru.kraser.job_parser.dto.*;
import ru.kraser.job_parser.enums.Role;

import java.util.UUID;

public interface UserService {

    Mono<UserDto> registerUser(CreateUserDto createUserDto);

    Mono<UserDto> createUserByAdmin(CreateUserDto dto, Role role);

    Mono<UserDto> updateUser(UpdateUserDto dto);

    Mono<UserDto> changeUserPassword(ChangeUserPasswordDto dto);

    Mono<Void> updateLastLoginAt(UUID userId);

    Mono<UserDto> getCurrentUser();

    Mono<Page<UserFullDto>> getAllUsers(int page, int limit, String sortBy, String direction);

    Mono<Void> disableUser(UUID userId);
}
