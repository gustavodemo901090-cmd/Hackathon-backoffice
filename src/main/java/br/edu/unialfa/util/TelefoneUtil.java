package br.edu.unialfa.util;

/**
 * Padroniza o telefone como SOMENTE dígitos (mesmo padrão do portal PHP e da API Node),
 * e oferece formatação amigável apenas para exibição.
 */
public final class TelefoneUtil {

    private TelefoneUtil() {}

    /** Remove qualquer máscara, mantendo apenas os números. Retorna null se vazio. */
    public static String apenasDigitos(String valor) {
        if (valor == null) return null;
        String digitos = valor.replaceAll("\\D", "");
        return digitos.isEmpty() ? null : digitos;
    }

    /** Formata para exibição: (44) 99999-9999 ou (44) 9999-9999. Sem dígitos suficientes, devolve o original. */
    public static String formatar(String valor) {
        String d = valor == null ? "" : valor.replaceAll("\\D", "");
        if (d.length() == 11) {
            return String.format("(%s) %s-%s", d.substring(0, 2), d.substring(2, 7), d.substring(7));
        }
        if (d.length() == 10) {
            return String.format("(%s) %s-%s", d.substring(0, 2), d.substring(2, 6), d.substring(6));
        }
        return valor != null ? valor : "";
    }
}
