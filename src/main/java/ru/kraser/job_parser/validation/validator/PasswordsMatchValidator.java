package ru.kraser.job_parser.validation.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ru.kraser.job_parser.validation.annotation.PasswordsMatch;

import java.util.Objects;

public class PasswordsMatchValidator implements ConstraintValidator<PasswordsMatch, PasswordConfirmable> {

    @Override
    public boolean isValid(PasswordConfirmable dto, ConstraintValidatorContext context) {

        if (dto.password() == null || dto.passwordConfirmation() == null) {
            return true;
        }
        return Objects.equals(dto.password(), dto.passwordConfirmation());
    }
}
