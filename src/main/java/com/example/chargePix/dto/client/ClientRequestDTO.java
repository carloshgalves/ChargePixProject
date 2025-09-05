package com.example.chargePix.dto.client;

import com.example.chargePix.validators.DocumentValidator;
import com.example.chargePix.validators.EmailValidator;
import com.example.chargePix.validators.NameValidator;
import com.example.chargePix.validators.TelephoneNumberValidator;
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
