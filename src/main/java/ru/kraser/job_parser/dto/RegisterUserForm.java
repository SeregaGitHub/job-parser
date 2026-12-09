package ru.kraser.job_parser.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterUserForm(

        @NotBlank(message = "Имя пользователя - обязательно для заполнения.")
        @Size(min = 4, max = 50, message = "Имя пользователя - не может быть короче 4 и длиннее 50 символов.")
        String username,

        @NotBlank(message = "Пароль пользователя - обязателен для заполнения.")
        @Size(min = 4, max = 30, message = "Пароль пользователя - не может быть короче 4 и длиннее 30 символов.")
        String password,

        @NotBlank(message = "Подтверждение пароля - обязательно для заполнения.")
        String passwordConfirmation,

        @NotBlank(message = "Email пользователя - обязателен для заполнения.")
        @Size(max = 254, message = "Email пользователя - не может быть длиннее 254 символов.")
        @Email(message = "Email пользователя - имеет неверный формат.")
        String email
) {
    public CreateUserDto toCreateUserDto() {
        return new CreateUserDto(username, password, email);
    }
}