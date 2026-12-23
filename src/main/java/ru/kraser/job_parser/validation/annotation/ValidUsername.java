package ru.kraser.job_parser.validation.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@NotBlank(message = "Имя пользователя - обязательно для заполнения.")
@Size(min = 4, max = 50, message = "Имя пользователя - не может быть короче 4 и длиннее 50 символов.")
@Constraint(validatedBy = {})
public @interface ValidUsername {
    String message() default "";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
