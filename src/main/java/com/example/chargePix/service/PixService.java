package com.example.chargePix.service;

import com.example.chargePix.dto.pix.PixData;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
public class PixService {

    @Value("${pix.recebedor.chave}")
    private String chavePix;

    @Value("${pix.recebedor.nome}")
    private String nomeRecebedor;

    @Value("${pix.recebedor.cidade}")
    private String cidadeRecebedor;

    /**
     * Generates a static Pix QR Code payload and its Base64 representation.
     * @param valor The amount of the charge.
     * @param descricao A brief description of the charge.
     * @param chargeId The unique ID of the charge, used as txid.
     * @return A PixData object containing the payload and Base64 image.
     */
    public PixData generateStaticPix(BigDecimal valor, String descricao, Long chargeId) {
        // 1. Build the Pix Payload string according to the EMV/BR Code spec
        String payload = buildBrCodePayload(valor, descricao, chargeId);

        // 2. Convert the payload string to a QR Code image in Base64
        String qrCodeBase64 = generateQrCodeBase64(payload);

        return new PixData(payload, qrCodeBase64);
    }

    // --- Core Logic for Payload Generation (EMV/BR Code) ---

    private String buildBrCodePayload(BigDecimal valor, String descricao, Long chargeId) {
        // IDs are defined in the Pix EMV specification.
        String payloadFormatIndicator = "000201";
        String merchantAccountInformation = getMerchantAccountInformation();
        String merchantCategoryCode = "52040000";
        String transactionCurrency = "5303986"; // 986 is the currency code for BRL
        String transactionAmount = getAmount(valor);
        String countryCode = "5802BR";
        String merchantName = getMerchantName();
        String merchantCity = getMerchantCity();
        String additionalDataFieldTemplate = getAdditionalDataFieldTemplate(chargeId);
        String crc16 = getCrc16(payloadFormatIndicator + merchantAccountInformation +
                merchantCategoryCode + transactionCurrency + transactionAmount +
                countryCode + merchantName + merchantCity + additionalDataFieldTemplate);

        return payloadFormatIndicator + merchantAccountInformation +
                merchantCategoryCode + transactionCurrency + transactionAmount +
                countryCode + merchantName + merchantCity + additionalDataFieldTemplate + crc16;
    }

    private String getMerchantAccountInformation() {
        String pixKeyField = "01" + String.format("%02d", chavePix.length()) + chavePix;
        String brGovBcbPixField = "0014br.gov.bcb.pix";
        String merchantAccountInfo = brGovBcbPixField + pixKeyField;
        return "26" + String.format("%02d", merchantAccountInfo.length()) + merchantAccountInfo;
    }

    private String getAmount(BigDecimal valor) {
        String valorStr = valor.setScale(2, BigDecimal.ROUND_HALF_UP).toString();
        return "54" + String.format("%02d", valorStr.length()) + valorStr;
    }

    private String getMerchantName() {
        String nome = nomeRecebedor.toUpperCase().substring(0, Math.min(nomeRecebedor.length(), 25));
        return "59" + String.format("%02d", nome.length()) + nome;
    }

    private String getMerchantCity() {
        String cidade = cidadeRecebedor.toUpperCase().substring(0, Math.min(cidadeRecebedor.length(), 15));
        return "60" + String.format("%02d", cidade.length()) + cidade;
    }

    private String getAdditionalDataFieldTemplate(Long chargeId) {
        // A simple txid is enough for static Pix, but we use the chargeId for manual tracking.
        String txid = String.valueOf(chargeId);
        String txidField = "05" + String.format("%02d", txid.length()) + txid;
        String additionalData = "01" + String.format("%02d", txidField.length()) + txidField;
        return "62" + String.format("%02d", additionalData.length()) + additionalData;
    }

    // --- Essential CRC16 Calculation for Pix ---
    private String getCrc16(String payload) {
        int polynomial = 0x1021;
        int result = 0xFFFF;
        byte[] bytes = payload.getBytes();

        for (byte b : bytes) {
            result ^= (b << 8);
            for (int i = 0; i < 8; i++) {
                result <<= 1;
                if ((result & 0x10000) > 0) {
                    result ^= polynomial;
                }
            }
        }
        return "6304" + String.format("%04X", result & 0xFFFF);
    }

    // --- QR Code Generation (Using ZXing) ---

    private String generateQrCodeBase64(String payload) {
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);

            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            var bitMatrix = qrCodeWriter.encode(payload, BarcodeFormat.QR_CODE, 300, 300, hints);

            ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);

            return Base64.getEncoder().encodeToString(pngOutputStream.toByteArray());
        } catch (WriterException | IOException e) {
            throw new RuntimeException("Erro ao gerar QR Code: " + e.getMessage(), e);
        }
    }
}
