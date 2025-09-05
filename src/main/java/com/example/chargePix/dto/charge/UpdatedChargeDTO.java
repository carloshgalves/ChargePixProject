package com.example.chargePix.dto.charge;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdatedChargeDTO(

        @NotNull(message = "ID da cobrança é obrigatório")
        Long id,

        @NotNull(message = "O valor é obrigatório")
        @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero")
        Double value,

        @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
        String description,

        @NotNull(message = "A data de vencimento é obrigatória")
        @FutureOrPresent(message = "A data de vencimento deve ser hoje ou no futuro")
        LocalDate dueDate,

        @NotNull(message = "O cliente da cobrança é obrigatório")
        Long clientId

) {}
