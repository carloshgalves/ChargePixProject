package com.example.cobraPix.model.charge;

import com.example.cobraPix.model.client.Client;
import jakarta.persistence.*;

import java.time.LocalDate;

@Table(name = "cobranças")
@Entity(name = "Charge")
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

    private String qrCodeBase64; //Store generated QRCode
    private String pixPayLoad; //Payload Pix String

}
