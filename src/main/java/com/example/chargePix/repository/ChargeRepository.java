package com.example.chargePix.repository;

import com.example.chargePix.model.charge.Charge;
import com.example.chargePix.model.charge.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface ChargeRepository extends JpaRepository<Charge, Long> {

    @Override
    Optional<Charge> findById(Long aLong);

    Page<Charge> findAllByActiveTrue(Pageable pageable);

    Page<Charge> findByPaymentStatus(PaymentStatus status, Pageable pageable);

    Page<Charge> findByDueDate(LocalDate dueDate, Pageable pageable);

    Page<Charge> findByDueDateBetween(LocalDate startDate, LocalDate endDate, Pageable pageable);

    Page<Charge> findByClientId(Long clientId, Pageable pageable);

    Page<Charge> findByClientIdAndPaymentStatus(Long clientId, PaymentStatus status, Pageable pageable);

    Page<Charge> findByValue(Double value, Pageable pageable);

    Page<Charge> findByValueGreaterThanEqual(Double value, Pageable pageable);

    Page<Charge> findByValueLessThanEqual(Double value, Pageable pageable);
}
