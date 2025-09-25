package com.example.chargePix.service;

import com.example.chargePix.dto.charge.ChargeRequestDTO;
import com.example.chargePix.dto.charge.UpdatedChargeDTO;
import com.example.chargePix.model.charge.Charge;
import com.example.chargePix.model.charge.PaymentStatus;
import com.example.chargePix.model.client.Client;
import com.example.chargePix.dto.pix.PixData;
import com.example.chargePix.repository.ChargeRepository;
import com.example.chargePix.repository.ClientRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ChargeService {
    private final ChargeRepository chargeRepository;
    private final ClientRepository clientRepository;
    private final PixService pixService;

    @Transactional
    public Charge createCharge(ChargeRequestDTO dto) {
        // 1. Encontra o cliente e cria a entidade Charge
        Client client = clientRepository.findById(dto.clientId())
                .orElseThrow(() -> new EntityNotFoundException("Cliente com ID: " + dto.clientId() + " não encontrado."));

        Charge charge = Charge.builder()
                .value(dto.value())
                .description(dto.description())
                .dueDate(dto.dueDate())
                .active(true)
                .paymentStatus(PaymentStatus.PENDENTE)
                .client(client)
                .build();

        // 2. Salva a cobrança no banco para obter o ID
        Charge savedCharge = chargeRepository.save(charge);

        // 3. Chama o PixService para gerar o payload e o QR Code usando o ID
        PixData pixData = pixService.generateStaticPix(
                BigDecimal.valueOf(savedCharge.getValue()),
                savedCharge.getDescription(),
                savedCharge.getId()
        );

        // 4. Adiciona os dados do Pix à cobrança e salva novamente
        savedCharge.setPixPayLoad(pixData.payload());
        savedCharge.setQrCodeBase64(pixData.qrCodeBase64());

        return chargeRepository.save(savedCharge);
    }

    @Transactional
    public Charge updateCharge(Long id, UpdatedChargeDTO dto) {
        Charge existingCharge = chargeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cobrança com ID: " + id + " não encontrada."));

        if (dto.value() != null) {
            existingCharge.setValue(dto.value());
        }
        if (dto.description() != null) {
            existingCharge.setDescription(dto.description());
        }
        if (dto.dueDate() != null) {
            existingCharge.setDueDate(dto.dueDate());
        }
        if (dto.clientId() != null) {
            Client newClient = clientRepository.findById(dto.clientId())
                    .orElseThrow(() -> new EntityNotFoundException("Cliente com ID: " + dto.clientId() + " não encontrado."));
            existingCharge.setClient(newClient);
        }

        return chargeRepository.save(existingCharge);
    }

    @Transactional
    public void deleteCharge(Long id) {
        Charge existingCharge = chargeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cobrança com ID " + id + " não encontrada"));

        existingCharge.setActive(false);
        chargeRepository.save(existingCharge);
    }

    public Optional<Charge> findById(Long id) {
        return chargeRepository.findById(id);
    }

    public Page<Charge> findAllActive(Pageable pageable) {
        return chargeRepository.findAllByActiveTrue(pageable);
    }

    public Page<Charge> findByPaymentStatus(PaymentStatus status, Pageable pageable) {
        return chargeRepository.findByPaymentStatus(status, pageable);
    }

    public Page<Charge> findByDueDate(LocalDate dueDate, Pageable pageable) {
        return chargeRepository.findByDueDate(dueDate, pageable);
    }

    public Page<Charge> findByDueDateBetween(LocalDate startDate, LocalDate endDate, Pageable pageable) {
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("A data de início não pode ser posterior à data de fim.");
        }
        return chargeRepository.findByDueDateBetween(startDate, endDate, pageable);
    }

    public Page<Charge> findByClientId(Long clientId, Pageable pageable) {
        clientRepository.findById(clientId)
                .orElseThrow(() -> new EntityNotFoundException("Cliente com ID: " + clientId + " não encontrado."));

        return chargeRepository.findByClientId(clientId, pageable);
    }

    public Page<Charge> findByClientIdAndPaymentStatus(Long clientId, PaymentStatus status, Pageable pageable) {
        clientRepository.findById(clientId)
                .orElseThrow(() -> new EntityNotFoundException("Cliente com ID: " + clientId + " não encontrado."));

        return chargeRepository.findByClientIdAndPaymentStatus(clientId, status, pageable);
    }

    public Page<Charge> findByValue(Double value, Pageable pageable) {
        return chargeRepository.findByValue(value, pageable);
    }

    public Page<Charge> findByValueGreaterThanEqual(Double value, Pageable pageable) {
        return chargeRepository.findByValueGreaterThanEqual(value, pageable);
    }

    public Page<Charge> findByValueLessThanEqual(Double value, Pageable pageable) {
        return chargeRepository.findByValueLessThanEqual(value, pageable);
    }
}
