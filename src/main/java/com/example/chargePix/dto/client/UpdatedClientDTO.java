package com.example.chargePix.dto.client;

import com.example.chargePix.validators.EmailValidator;
import com.example.chargePix.validators.NameValidator;
import com.example.chargePix.validators.TelephoneNumberValidator;
import jakarta.validation.constraints.NotNull;

public record UpdatedClientDTO(
        @NotNull(message = "ID do cliente é obrigatório")
        Long id,

        @NameValidator
        String name,

        @EmailValidator
        String email,

        @TelephoneNumberValidator
        String telephoneNumber
) {}