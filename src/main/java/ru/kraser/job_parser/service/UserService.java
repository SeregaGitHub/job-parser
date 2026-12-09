package ru.kraser.job_parser.service;

import reactor.core.publisher.Mono;
import ru.kraser.job_parser.dto.CreateUserDto;
import ru.kraser.job_parser.dto.UserDto;

public interface UserService {

    Mono<UserDto> createUser(CreateUserDto createUserDto);
}
