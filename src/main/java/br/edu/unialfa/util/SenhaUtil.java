package br.edu.unialfa.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class SenhaUtil {

    private SenhaUtil() {}

    public static String hash(String senha) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(senha.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Algoritmo SHA-256 nao disponivel.", e);
        }
    }

    public static boolean verificar(String senhaDigitada, String hashArmazenado) {
        if (senhaDigitada == null || hashArmazenado == null) return false;
        return hash(senhaDigitada).equals(hashArmazenado);
    }
}
