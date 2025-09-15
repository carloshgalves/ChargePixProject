package com.example.chargePix.controllers;

import com.example.chargePix.service.PixService;
import com.google.zxing.WriterException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
public class PixController {

    @Autowired
    private PixService pixService;

    @GetMapping("/pix/qrcode")
    public ResponseEntity<String> gerarQrCodePix(
            @RequestParam String pixKey,
            @RequestParam String value,
            @RequestParam String name,
            @RequestParam String city) {
        try {
            String qrCodeBase64 = pixService.generateQRCodeBase64(pixKey, value, name, city);
            return new ResponseEntity<>(qrCodeBase64, HttpStatus.OK);
        } catch (IOException | WriterException e) {
            e.printStackTrace();
            return new ResponseEntity<>("Erro ao gerar o QR Code", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}