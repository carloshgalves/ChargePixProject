package com.example.cobraPix.dto.client;

import com.example.cobraPix.validators.DocumentValidator;
import com.example.cobraPix.validators.EmailValidator;
import com.example.cobraPix.validators.NameValidator;
import com.example.cobraPix.validators.TelephoneNumberValidator;
import jakarta.validation.constraints.Size;

public record ClientRequestDTO(

        @NameValidator
        String name,

        @EmailValidator
        String email,

        @TelephoneNumberValidator
        String telephoneNumber,

        @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
        String description,

        @DocumentValidator
        String documentNumber

) {}
