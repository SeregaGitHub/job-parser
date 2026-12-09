package ru.kraser.job_parser.service;

import reactor.core.publisher.Mono;
import ru.kraser.job_parser.dto.RegisterUserDto;
import ru.kraser.job_parser.dto.UserDto;

public interface UserService {

    Mono<UserDto> createUser(RegisterUserDto registerUserDto);
}
