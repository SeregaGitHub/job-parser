package ru.kraser.job_parser.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import org.jspecify.annotations.Nullable;
import ru.kraser.job_parser.validation.annotation.PasswordsMatch;

@PasswordsMatch
@Builder
public record CreateUserDto(
        @Nullable
        @NotBlank(message = "Имя пользователя - обязательно для заполнения.")
        @Size(min = 4, max = 50, message = "Имя пользователя - не может быть короче 4 и длиннее 50 символов.")
        String username,

        @Nullable
        @NotBlank(message = "Пароль пользователя - обязателен для заполнения.")
        @Size(min = 4, max = 30, message = "Пароль пользователя - не может быть короче 4 и длиннее 30 символов.")
        String password,

        @Nullable
        @NotBlank(message = "Подтверждение пароля - обязательно для заполнения.")
        String passwordConfirmation,

        @Nullable
        @NotBlank(message = "Email пользователя - обязателен для заполнения.")
        @Size(max = 254, message = "Email пользователя - не может быть длиннее 254 символов.")
        @Email(message = "Email пользователя - имеет неверный формат.")
        String email
) {
}
