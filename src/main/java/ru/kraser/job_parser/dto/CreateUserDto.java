package ru.kraser.job_parser.dto;

import lombok.Builder;
import org.jspecify.annotations.Nullable;
import ru.kraser.job_parser.validation.annotation.*;

@PasswordsMatch
@Builder
public record CreateUserDto(
        @Nullable
        @ValidUsername
        String username,

        @Nullable
        @ValidPassword
        String password,

        @Nullable
        @ValidPasswordConfirmation
        String passwordConfirmation,

        @Nullable
        @ValidEmail
        String email
) {
}
