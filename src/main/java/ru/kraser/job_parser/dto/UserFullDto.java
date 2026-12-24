package ru.kraser.job_parser.dto;

import lombok.Builder;
import ru.kraser.job_parser.enums.Role;

import java.time.Instant;
import java.util.UUID;

@Builder
public record UserFullDto(
        UUID id,
        String username,
        String email,
        Role role,
        Instant createdAt,
        Instant updatedAt,
        Instant lastLoginAt
) {
}
