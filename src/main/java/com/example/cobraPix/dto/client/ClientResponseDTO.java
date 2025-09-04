package com.example.cobraPix.dto.client;

import com.example.cobraPix.model.client.Client;
import com.example.cobraPix.model.client.CpfCnpj;

public record ClientResponseDTO(
        Long id,
        String name,
        String email,
        String telephoneNumber,
        String documentNumber,
        CpfCnpj documentType,
        boolean active
) {
    public ClientResponseDTO(Client client) {
        this(
                client.getId(),
                client.getName(),
                client.getEmail(),
                client.getTelephoneNumber(),
                client.getDocumentNumber(),
                client.getDocumentType(),
                client.isActive()
        );
    }
}
