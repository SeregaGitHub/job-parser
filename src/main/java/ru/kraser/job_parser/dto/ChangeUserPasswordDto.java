package ru.kraser.job_parser.dto;

import lombok.Builder;
import org.jspecify.annotations.Nullable;
import ru.kraser.job_parser.validation.annotation.PasswordsMatch;
import ru.kraser.job_parser.validation.annotation.ValidPassword;
import ru.kraser.job_parser.validation.annotation.ValidPasswordConfirmation;
import ru.kraser.job_parser.validation.validator.PasswordConfirmable;

@PasswordsMatch
@Builder
public record ChangeUserPasswordDto(
        @Nullable
        @ValidPassword
        String password,

        @Nullable
        @ValidPasswordConfirmation
        String passwordConfirmation
) implements PasswordConfirmable {
}
