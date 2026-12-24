package ru.kraser.job_parser.dto;

import lombok.Builder;
import org.jspecify.annotations.Nullable;
import ru.kraser.job_parser.validation.annotation.ValidEmail;
import ru.kraser.job_parser.validation.annotation.ValidUsername;

@Builder
public record UpdateUserDto(
        @Nullable
        @ValidUsername
        String username,

        @Nullable
        @ValidEmail
        String email
) {
}
