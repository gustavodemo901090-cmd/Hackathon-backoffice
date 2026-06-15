package br.edu.unialfa.util;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class RelatorioBase implements Relatorio {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    protected void cabecalho(BufferedWriter bw, String titulo) throws IOException {
        bw.write("=".repeat(100));
        bw.newLine();
        bw.write("  PORTAL DE ESTAGIOS UNIALFA");
        bw.newLine();
        bw.write("  " + titulo);
        bw.newLine();
        bw.write("  Gerado em: " + LocalDateTime.now().format(FMT));
        bw.newLine();
        bw.write("=".repeat(100));
        bw.newLine();
        bw.newLine();
    }

    protected void separador(BufferedWriter bw, int tamanho) throws IOException {
        bw.write("-".repeat(tamanho));
        bw.newLine();
    }

    protected void rodape(BufferedWriter bw, int total) throws IOException {
        bw.newLine();
        bw.write("-".repeat(50));
        bw.newLine();
        bw.write("Total de registros: " + total);
        bw.newLine();
        bw.write("=".repeat(100));
        bw.newLine();
    }

    protected String truncar(String texto, int max) {
        if (texto == null) return "";
        return texto.length() <= max ? texto : texto.substring(0, max - 1) + "...";
    }
}
