package com.example.cobraPix.service;

import com.example.cobraPix.dto.client.ClientRequestDTO;
import com.example.cobraPix.dto.client.UpdatedClientDTO;
import com.example.cobraPix.model.client.Client;
import com.example.cobraPix.model.client.CpfCnpj;
import com.example.cobraPix.repository.ClientRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public Optional<Client> getClientById(Long id) {
        return clientRepository.findById(id);
    }

    public Page<Client> getAllActiveClients(Pageable pageable) {
        return clientRepository.findAllByActiveTrue(pageable);
    }

    public Page<Client> getClientsByName(String name, Pageable pageable) {
        if (name == null || name.isBlank()) {
            return getAllActiveClients(pageable); //// if no name is provided, returns all active ones
        }
        return clientRepository.findAllByNameContainingIgnoreCase(name, pageable);
    }

    @Transactional
    public Client createClient(ClientRequestDTO dto) {
       CpfCnpj documentType = dto.documentNumber().length() == 11 ? CpfCnpj.CPF : CpfCnpj.CNPJ;

       Client client = Client.builder()
                .name(dto.name())
                .email(dto.email())
                .telephoneNumber(dto.telephoneNumber())
                .documentNumber(dto.documentNumber())
                .documentType(documentType)
                .active(true)
                .build();

        return clientRepository.save(client);
    }

    @Transactional
    public Client updateClient(@Valid UpdatedClientDTO dto) {
        Client client = clientRepository.findById(dto.id())
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado com ID: " + dto.id()));

        client.updateData(dto);

        return clientRepository.save(client);
    }

    @Transactional
    public void deleteClient(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado com ID: " + id));

        client.delete();

        clientRepository.save(client);
    }

}