package ru.kraser.job_parser.dto;

import lombok.Builder;

@Builder
public record CreateUserDto(
        String username,
        String password,
        String email
) {
}
