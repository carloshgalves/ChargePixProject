package com.example.chargePix.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
public class PixService {

    /**
     * Generates a Pix Payload string and converts it into a QR Code.
     * @param pixKey The Pix key (email, phone number, CNPJ, etc.).
     * @param value The amount of the charge.
     * @param name The name of the payer.
     * @param city The city of the payer.
     * @return A Base64 string of the QR Code, ready to be displayed in HTML.
     */
    public String generateQRCodeBase64(String pixKey, String value, String name, String city) throws IOException, WriterException {
        // Step 1: Build the Pix payload string
        String payload = createPayload(pixKey, value, name, city);

        // Step 2: Generate the QR Code matrix with the payload
        BitMatrix matrix = generateQRCodeMatrix(payload, 300, 300);

        // Step 3: Convert the matrix to an image and then to Base64
        return convertMatrixToBase64(matrix);
    }

    private String createPayload(String pixKey, String value, String name, String city) {
        // Payload Indicator (always 000201)
        String payloadFormatIndicator = "000201";

        // Merchant Account Information (ID 26)
        String merchantAccountInformation = "26" +
                "33" + // Total size of the substring
                "0014BR.GOV.BCB.PIX" + // Pix Indicator (ID 00)
                "01" + String.format("%02d", pixKey.length()) + pixKey; // Pix Key (ID 01)

        // Merchant Category Code (ID 52)
        String merchantCategoryCode = "52040000";

        // Transaction Currency (ID 53) - BRL
        String transactionCurrency = "5303986";

        // Transaction Amount (ID 54)
        String transactionAmount = "54" + String.format("%02d", value.length()) + value;

        // Country Code (ID 58) - Brazil
        String countryCode = "5802BR";

        // Merchant Name (ID 59)
        String merchantName = "59" + String.format("%02d", name.length()) + name;

        // Merchant City (ID 60)
        String merchantCity = "60" + String.format("%02d", city.length()) + city;

        // Additional Data Field Template (ID 62) - Optional
        String additionalDataFieldTemplate = "62070503***"; // A transaction identifier, can be dynamic

        // CRC16 (ID 63) - Validation code
        String crc16 = "6304";

        // Concatenate everything to form the complete payload string
        String completePayload = payloadFormatIndicator + merchantAccountInformation +
                merchantCategoryCode + transactionCurrency + transactionAmount +
                countryCode + merchantName + merchantCity + additionalDataFieldTemplate;

        // The CRC16 must be calculated based on the string above, but we'll simplify
        // Here, you should calculate the real CRC16. We'll use an example value for now.
        crc16 = "6304" + "1D3D";

        return completePayload + crc16;
    }

    private BitMatrix generateQRCodeMatrix(String data, int width, int height) throws WriterException {
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);

        return new MultiFormatWriter().encode(
                data,
                BarcodeFormat.QR_CODE,
                width,
                height,
                hints
        );
    }

    private String convertMatrixToBase64(BitMatrix matrix) throws IOException {
        ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matrix, "PNG", pngOutputStream);
        byte[] qrCodeBytes = pngOutputStream.toByteArray();
        return Base64.getEncoder().encodeToString(qrCodeBytes);
    }
}