package com.ticketflow.billetterie.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;

/** Genere l'image PNG du QR code (bibliotheque ZXing). */
@Service
public class QrCodeService {

    private static final int TAILLE = 250;

    public byte[] genererPng(String contenu) {
        try {
            BitMatrix matrice = new QRCodeWriter().encode(contenu, BarcodeFormat.QR_CODE, TAILLE, TAILLE);
            ByteArrayOutputStream sortie = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrice, "PNG", sortie);
            return sortie.toByteArray();
        } catch (WriterException | IOException e) {
            throw new IllegalStateException("Generation du QR code impossible", e);
        }
    }

    public String genererBase64(String contenu) {
        return "data:image/png;base64," + Base64.getEncoder().encodeToString(genererPng(contenu));
    }
}
