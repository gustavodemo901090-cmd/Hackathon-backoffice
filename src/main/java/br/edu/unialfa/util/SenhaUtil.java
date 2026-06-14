package br.edu.unialfa.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public class SenhaUtil {

    private SenhaUtil() {}

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    /**
     * Gera hash com salt no formato "salt:SHA256(salt:senha)".
     * Compatível com o verifyPassword() do módulo Node.js.
     */
    public static String hash(String senha) {
        byte[] saltBytes = new byte[16];
        SECURE_RANDOM.nextBytes(saltBytes);
        String salt = bytesToHex(saltBytes);
        return salt + ":" + hashComSalt(salt, senha);
    }

    /**
     * Verifica senha contra hash armazenado.
     * Suporta dois formatos:
     *   - "salt:hash"  — formato novo com salt (produzido por hash())
     *   - "hash64"     — SHA-256 puro sem salt (seeds do setup_completo.sql)
     */
    public static boolean verificar(String senhaDigitada, String hashArmazenado) {
        if (senhaDigitada == null || hashArmazenado == null) return false;

        if (hashArmazenado.contains(":")) {
            // Formato salted: salt:SHA256(salt:senha)
            int sep = hashArmazenado.indexOf(':');
            String salt  = hashArmazenado.substring(0, sep);
            String stored = hashArmazenado.substring(sep + 1);
            String derived = hashComSalt(salt, senhaDigitada);
            return MessageDigest.isEqual(
                derived.getBytes(StandardCharsets.UTF_8),
                stored.getBytes(StandardCharsets.UTF_8)
            );
        }

        // Formato legado: SHA-256 puro (usuários do setup_completo.sql)
        String derived = hashSemSalt(senhaDigitada);
        return MessageDigest.isEqual(
            derived.getBytes(StandardCharsets.UTF_8),
            hashArmazenado.getBytes(StandardCharsets.UTF_8)
        );
    }

    // ----------------------------------------------------------------
    // Helpers privados
    // ----------------------------------------------------------------

    private static String hashComSalt(String salt, String senha) {
        return sha256((salt + ":" + senha).getBytes(StandardCharsets.UTF_8));
    }

    private static String hashSemSalt(String senha) {
        return sha256(senha.getBytes(StandardCharsets.UTF_8));
    }

    private static String sha256(byte[] input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return bytesToHex(md.digest(input));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Algoritmo SHA-256 nao disponivel.", e);
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
