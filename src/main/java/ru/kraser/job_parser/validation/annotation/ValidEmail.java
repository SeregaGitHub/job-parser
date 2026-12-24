package ru.kraser.job_parser.validation.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@NotBlank(message = "Email пользователя - обязателен для заполнения.")
@Size(max = 254, message = "Email пользователя - не может быть длиннее 254 символов.")
@Email(message = "Email пользователя - имеет неверный формат.")
@Constraint(validatedBy = {})
public @interface ValidEmail {
    String message() default "";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
