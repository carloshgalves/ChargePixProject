package com.example.chargePix.controllers;

import com.example.chargePix.dto.charge.ChargeRequestDTO;
import com.example.chargePix.dto.charge.ChargeResponseDTO;
import com.example.chargePix.dto.charge.UpdatedChargeDTO;
import com.example.chargePix.model.charge.Charge;
import com.example.chargePix.model.charge.PaymentStatus;
import com.example.chargePix.service.ChargeService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;

@RestController
@RequestMapping("/cobranças")
public class ChargeController {

    @Autowired
    private ChargeService chargeService;

    @PostMapping
    @Transactional
    public ResponseEntity<ChargeResponseDTO> createCharge(@RequestBody @Valid ChargeRequestDTO dto, UriComponentsBuilder uriBuilder) {
        Charge charge = chargeService.createCharge(dto);
        URI uri = uriBuilder.path("/cobranças/{id}").buildAndExpand(charge.getId()).toUri();
        return ResponseEntity.created(uri).body(new ChargeResponseDTO(charge));
    }

    @GetMapping
    public ResponseEntity<Page<ChargeResponseDTO>> findAllActive(@PageableDefault(size = 10, sort = {"dueDate"}) Pageable pageable) {
        Page<Charge> chargesPage = chargeService.findAllActive(pageable);
        return ResponseEntity.ok(chargesPage.map(ChargeResponseDTO::new));
    }

    @GetMapping("{id}")
    public ResponseEntity<ChargeResponseDTO> findById(@PathVariable Long id) {
        Charge charge = chargeService.findById(id)
                .orElseThrow(() -> new RuntimeException("Cobrança Não Encontrada"));
        return ResponseEntity.ok(new ChargeResponseDTO(charge));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<Page<ChargeResponseDTO>> findByPaymentStatus(@PathVariable PaymentStatus status, @PageableDefault(size = 10) Pageable pageable) {
        Page<Charge> chargesPage = chargeService.findByPaymentStatus(status, pageable);
        return ResponseEntity.ok(chargesPage.map(ChargeResponseDTO::new));
    }

    @GetMapping("/cliente/{clientId}")
    public ResponseEntity<Page<ChargeResponseDTO>> findByClientId(@PathVariable Long clientId, @PageableDefault(size = 10, sort = {"dueDate"}) Pageable pageable) {
        Page<Charge> chargesPage = chargeService.findByClientId(clientId, pageable);
        return ResponseEntity.ok(chargesPage.map(ChargeResponseDTO::new));
    }

    @GetMapping("/vencimento/{date}")
    public ResponseEntity<Page<ChargeResponseDTO>> findByDueDate(@PathVariable LocalDate date, @PageableDefault(size = 10) Pageable pageable) {
        Page<Charge> chargesPage = chargeService.findByDueDate(date, pageable);
        return ResponseEntity.ok(chargesPage.map(ChargeResponseDTO::new));
    }

    @GetMapping("/vencimento/entre")
    public ResponseEntity<Page<ChargeResponseDTO>> findByDueDateBetween(@RequestParam LocalDate startDate, @RequestParam LocalDate endDate, @PageableDefault(size = 10) Pageable pageable) {
        Page<Charge> chargesPage = chargeService.findByDueDateBetween(startDate, endDate, pageable);
        return ResponseEntity.ok(chargesPage.map(ChargeResponseDTO::new));
    }


    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<ChargeResponseDTO> update(@PathVariable Long id, @RequestBody @Valid UpdatedChargeDTO dto) {
        Charge updatedCharge = chargeService.updateCharge(id, dto);
        return ResponseEntity.ok(new ChargeResponseDTO(updatedCharge));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deleteCharge(@PathVariable Long id) {
        chargeService.deleteCharge(id);
        return ResponseEntity.noContent().build();
    }

}
