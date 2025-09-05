package com.example.chargePix.model.client;

import com.example.chargePix.dto.client.UpdatedClientDTO;
import jakarta.persistence.*;
import lombok.*;

@Table(name = "clientes")
@Entity(name = "Client")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String email;
    private String telephoneNumber;
    private String documentNumber;

    @Enumerated(EnumType.STRING)
    private CpfCnpj documentType;
    private boolean active;

    public void updateData(UpdatedClientDTO dto) {
        if (dto.name() != null) this.name = dto.name();
        if (dto.email() != null) this.email = dto.email();
        if (dto.telephoneNumber() != null) this.telephoneNumber = dto.telephoneNumber();
    }

    public void delete() {
        this.active = false;
    }

}
