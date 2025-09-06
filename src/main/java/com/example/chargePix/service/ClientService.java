package com.example.chargePix.service;

import com.example.chargePix.dto.client.ClientRequestDTO;
import com.example.chargePix.dto.client.UpdatedClientDTO;
import com.example.chargePix.model.client.Client;
import com.example.chargePix.model.client.CpfCnpj;
import com.example.chargePix.repository.ClientRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Transactional
    public Client createClient(ClientRequestDTO dto) {
        if (clientRepository.existsByDocumentNumber(dto.documentNumber())) {
            throw new IllegalArgumentException("Já existe um cliente com esse número de documento!");
        }

        if (clientRepository.existsByEmail(dto.email())) {
            throw new IllegalArgumentException("Já existe um cliente com esse endereço de e-mail");
        }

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
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado com ID: " + dto.id()));

        if (dto.name() != null) {
            client.setName(dto.name());
        }
        if (dto.email() != null) {
            client.setEmail(dto.email());
        }
        if (dto.telephoneNumber() != null) {
            client.setTelephoneNumber(dto.telephoneNumber());
        }

        return clientRepository.save(client);
    }

    @Transactional
    public void deleteClient(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado com ID: " + id));

        client.delete();

        clientRepository.save(client);
    }

    public Optional<Client> getClientById(Long id) {
        return clientRepository.findById(id);
    }

    public Page<Client> getAllActiveClients(Pageable pageable) {
        return clientRepository.findAllByActiveTrue(pageable);
    }

    public Page<Client> getClientsByName(String name, Pageable pageable) {
        if (name == null || name.isBlank()) {
            return getAllActiveClients(pageable);
        }
        return clientRepository.findAllByNameContainingIgnoreCase(name, pageable);
    }

    public Optional<Client> findByDocumentNumber(String documentNumber) {
        return clientRepository.findByDocumentNumber(documentNumber);
    }

    public Optional<Client> findByEmail(String email) {
        return clientRepository.findByEmail(email);
    }

    public long countByActiveTrue() {
        return clientRepository.countByActiveTrue();
    }

}