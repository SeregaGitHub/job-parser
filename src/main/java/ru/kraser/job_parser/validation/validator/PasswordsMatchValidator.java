package ru.kraser.job_parser.validation.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ru.kraser.job_parser.dto.CreateUserDto;
import ru.kraser.job_parser.validation.annotation.PasswordsMatch;

import java.util.Objects;

public class PasswordsMatchValidator implements ConstraintValidator<PasswordsMatch, CreateUserDto> {

    @Override
    public boolean isValid(CreateUserDto dto, ConstraintValidatorContext context) {
        if (dto == null) return true;
        if (dto.password() == null || dto.passwordConfirmation() == null) {
            return true;
        }
        return Objects.equals(dto.password(), dto.passwordConfirmation());
    }
}
