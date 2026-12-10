package ru.kraser.job_parser.validation.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import ru.kraser.job_parser.validation.validator.PasswordsMatchValidator;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PasswordsMatchValidator.class)
@Documented
public @interface PasswordsMatch {
    String message() default "Пароли не совпадают.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
