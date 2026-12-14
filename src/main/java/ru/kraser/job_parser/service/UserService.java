package ru.kraser.job_parser.service;

import reactor.core.publisher.Mono;
import ru.kraser.job_parser.dto.CreateUserDto;
import ru.kraser.job_parser.dto.UserDto;

import java.util.UUID;

public interface UserService {

    Mono<UserDto> createUser(CreateUserDto createUserDto);

    Mono<Void> updateLastLoginAt(UUID userId);
}
