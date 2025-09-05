package com.example.chargePix.dto.charge;

import com.example.chargePix.dto.client.ClientSummaryDTO;
import com.example.chargePix.model.charge.Charge;
import com.example.chargePix.model.charge.PaymentStatus;

import java.time.LocalDate;

public record ChargeResponseDTO(
        Long id,
        Double value,
        String description,
        LocalDate dueDate,
        PaymentStatus paymentStatus,
        ClientSummaryDTO client,
        String qrCodeBase64,
        String pixPayLoad
) {

    public ChargeResponseDTO(Charge charge) {
        this(
                charge.getId(),
                charge.getValue(),
                charge.getDescription(),
                charge.getDueDate(),
                charge.getPaymentStatus(),
                new ClientSummaryDTO(charge.getClient()),
                charge.getQrCodeBase64(),
                charge.getPixPayLoad()
        );
    }

}
