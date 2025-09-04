package com.example.cobraPix.dto.client;

import com.example.cobraPix.validators.EmailValidator;
import com.example.cobraPix.validators.NameValidator;
import com.example.cobraPix.validators.TelephoneNumberValidator;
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
