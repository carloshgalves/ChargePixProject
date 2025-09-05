package com.example.chargePix.model.charge;

import com.example.chargePix.model.client.Client;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Table(name = "cobranças")
@Entity(name = "Charge")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class Charge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double value;
    private String description;
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;

    @ManyToOne
    private Client client;
    private boolean active;

    private String qrCodeBase64; //Store generated QRCode
    private String pixPayLoad; //Payload Pix String

}
