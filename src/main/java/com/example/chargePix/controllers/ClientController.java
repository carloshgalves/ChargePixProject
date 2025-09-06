package com.example.chargePix.controllers;

import com.example.chargePix.dto.client.ClientRequestDTO;
import com.example.chargePix.dto.client.UpdatedClientDTO;
import com.example.chargePix.dto.client.ClientResponseDTO;
import com.example.chargePix.model.client.Client;
import com.example.chargePix.service.ClientService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<ClientResponseDTO> registerClient(
            @Valid @RequestBody ClientRequestDTO dto,
            UriComponentsBuilder uriBuilder
    ) {
        Client client = clientService.createClient(dto);

        var uri = uriBuilder.path("/clients/{id}")
                .buildAndExpand(client.getId())
                .toUri();

        return ResponseEntity.created(uri).body(new ClientResponseDTO(client));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClientResponseDTO> getClientById(@PathVariable Long id) {
        return clientService.getClientById(id)
                .map(ClientResponseDTO::new)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<Page<ClientResponseDTO>> getAllActiveClients(
            @RequestParam(required = false) String name,
            @PageableDefault(size = 10, sort = "name") Pageable pageable
    ) {
        Page<Client> clients = clientService.getClientsByName(name, pageable);
        Page<ClientResponseDTO> dtoPage = clients.map(ClientResponseDTO::new);
        return ResponseEntity.ok(dtoPage);
    }

    @PutMapping
    @Transactional
    public ResponseEntity<ClientResponseDTO> updateClient(
            @Valid @RequestBody UpdatedClientDTO dto
    ) {
        Client updatedClient = clientService.updateClient(dto);
        return ResponseEntity.ok(new ClientResponseDTO(updatedClient));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
        clientService.deleteClient(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/documento/{documentNumber}")
    public ResponseEntity<ClientResponseDTO> getClientByDocumentNumber(@PathVariable String documentNumber) {
        return clientService.findByDocumentNumber(documentNumber)
                .map(ClientResponseDTO::new)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/email/{userEmail}")
    public ResponseEntity<ClientResponseDTO> getClientByEmail(@PathVariable String userEmail) {
        return clientService.findByEmail(userEmail)
                .map(ClientResponseDTO::new)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/contagem")
    public ResponseEntity<Long> countActiveClients() {
        long count = clientService.countByActiveTrue();
        return ResponseEntity.ok(count);
    }
}
