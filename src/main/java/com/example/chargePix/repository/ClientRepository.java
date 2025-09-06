package com.example.chargePix.repository;

import com.example.chargePix.model.client.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {
    @Override
    Optional<Client> findById(Long aLong);

    Page<Client> findAllByActiveTrue(Pageable pageable);

    Page<Client> findAllByNameContainingIgnoreCase(String name, Pageable pageable);

    Optional<Client> findByDocumentNumber(String documentNumber);

    boolean existsByDocumentNumber(String documentNumber);

    Optional<Client> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByActiveTrue();
}
