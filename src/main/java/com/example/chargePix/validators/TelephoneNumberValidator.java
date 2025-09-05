package com.example.chargePix.validators;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotBlank;
import java.lang.annotation.*;

@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {})
@NotBlank(message = "O telefone é obrigatório")
@Pattern(regexp = "\\d{10,11}", message = "O telefone deve conter apenas dígitos (10 ou 11 dígitos)")
@Documented
public @interface TelephoneNumberValidator {
    String message() default "Telefone inválido";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
