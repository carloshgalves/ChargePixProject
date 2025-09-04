package com.example.cobraPix.repository;

import com.example.cobraPix.model.client.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    @Override
    Optional<Client> findById(Long aLong);

    Page<Client> findAllByActiveTrue(Pageable pageable);

    Page<Client> findAllByNameContainingIgnoreCase(String name, Pageable pageable);
}
