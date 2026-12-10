package com.mendoplant.app.util;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public final class TextoEncodingUtil {

    private static final Charset WINDOWS_1252 = Charset.forName("Windows-1252");
    private static final int MAX_INTENTOS = 4;

    private TextoEncodingUtil() {
    }

    public static String normalizar(String valor) {
        if (valor == null || valor.isEmpty() || !contieneSospechosos(valor)) {
            return valor;
        }
        String actual = valor;
        for (int intento = 0; intento < MAX_INTENTOS; intento++) {
            String candidato = new String(aBytes(actual), StandardCharsets.UTF_8);
            if (candidato.equals(actual) || candidato.indexOf('\uFFFD') >= 0) {
                break;
            }
            if (contarSospechosos(candidato) >= contarSospechosos(actual)) {
                break;
            }
            actual = candidato;
        }
        return actual.replace("\u00AD", "");
    }

    private static byte[] aBytes(String valor) {
        byte[] bytes = new byte[valor.length()];
        for (int i = 0; i < valor.length(); i++) {
            char c = valor.charAt(i);
            if (c <= 0xFF) {
                bytes[i] = (byte) c;
            } else {
                byte[] convertido = String.valueOf(c).getBytes(WINDOWS_1252);
                bytes[i] = convertido.length == 1 ? convertido[0] : (byte) '?';
            }
        }
        return bytes;
    }

    private static boolean contieneSospechosos(String valor) {
        for (int i = 0; i < valor.length(); i++) {
            if (esSospechoso(valor.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private static int contarSospechosos(String valor) {
        int total = 0;
        for (int i = 0; i < valor.length(); i++) {
            if (esSospechoso(valor.charAt(i))) {
                total++;
            }
        }
        return total;
    }

    private static boolean esSospechoso(char c) {
        return c == '\u00C3' || c == '\u00C2'
                || (c >= '\u0080' && c <= '\u009F')
                || c == '\u0192' || c == '\u201A' || c == '\u201E' || c == '\u2026'
                || c == '\u2020' || c == '\u2021' || c == '\u2030' || c == '\u2039'
                || c == '\u203A' || c == '\u20AC';
    }
}
