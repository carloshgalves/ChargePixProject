package com.example.chargePix.dto.client;

import com.example.chargePix.model.client.Client;

public record ClientSummaryDTO(
        Long id,
        String name,
        String email
) {
    public ClientSummaryDTO(Client client) {
        this(client.getId(), client.getName(), client.getEmail());
    }
}
