package ru.kraser.job_parser.security.dto;

import lombok.Builder;
import ru.kraser.job_parser.enums.Role;

@Builder
public record AuthenticationResponse(
        String username,
        Role role
) {
}
