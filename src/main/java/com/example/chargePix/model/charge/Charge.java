package com.example.chargePix.model.charge;

import com.example.chargePix.model.client.Client;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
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

    private BigDecimal value;
    private String description;
    private LocalDate dueDate;
    private Boolean active;

    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private Client client;

    private String pixPayLoad; //Store generated QRCode
    private String qrCodeBase64; // Payload Pix String
}