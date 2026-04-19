package com.project.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = NipValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface Nip {
    String message() default "invalid NIP";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
