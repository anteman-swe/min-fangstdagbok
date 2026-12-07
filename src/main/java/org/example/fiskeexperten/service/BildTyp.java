package org.example.fiskeexperten.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;

/**
 * Tar reda på vilken sorts bild en fil <em>faktiskt</em> är genom att läsa de första byten
 * ("magiska signaturen"). Webbläsarens Content-Type går inte att lita på – vem som helst kan
 * skicka en textfil märkt image/png.
 *
 * Godkända format: JPEG, PNG, GIF, WebP, HEIC/HEIF. Allt annat (t.ex. SVG, som kan innehålla skript) nekas.
 */
public final class BildTyp {

    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
    private static final Set<String> HEIC_MARKEN = Set.of("heic", "heix", "hevc", "hevx", "heim", "heis");
    private static final Set<String> HEIF_MARKEN = Set.of("mif1", "msf1", "heif");

    private BildTyp() {
    }

    /** Läser början av filen och returnerar MIME-typen, eller tomt om det inte är ett godkänt bildformat. */
    public static Optional<String> identifiera(MultipartFile fil) throws IOException {
        try (InputStream in = fil.getInputStream()) {
            return identifiera(in.readNBytes(12));
        }
    }

    /** Samma sak för de första (minst 12) byten i en fil. */
    public static Optional<String> identifiera(byte[] b) {
        if (borjarMed(b, JPEG)) return Optional.of("image/jpeg");
        if (borjarMed(b, PNG)) return Optional.of("image/png");
        if (ascii(b, 0, 6).equals("GIF87a") || ascii(b, 0, 6).equals("GIF89a")) return Optional.of("image/gif");
        if (ascii(b, 0, 4).equals("RIFF") && ascii(b, 8, 4).equals("WEBP")) return Optional.of("image/webp");
        if (ascii(b, 4, 4).equals("ftyp")) {
            String marke = ascii(b, 8, 4);
            if (HEIC_MARKEN.contains(marke)) return Optional.of("image/heic");
            if (HEIF_MARKEN.contains(marke)) return Optional.of("image/heif");
        }
        return Optional.empty();
    }

    private static boolean borjarMed(byte[] b, byte[] signatur) {
        return b.length >= signatur.length && Arrays.equals(b, 0, signatur.length, signatur, 0, signatur.length);
    }

    private static String ascii(byte[] b, int fran, int langd) {
        if (b.length < fran + langd) return "";
        return new String(b, fran, langd, StandardCharsets.US_ASCII);
    }
}
