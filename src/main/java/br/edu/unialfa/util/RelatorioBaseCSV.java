package br.edu.unialfa.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

public abstract class RelatorioBaseCSV implements Relatorio {

    // BOM UTF-8 garante abertura correta no Excel (que usa ANSI por padrão)
    private static final byte[] UTF8_BOM = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};

    protected BufferedWriter criarWriter(File destino) throws IOException {
        FileOutputStream fos = new FileOutputStream(destino);
        fos.write(UTF8_BOM);
        return new BufferedWriter(new OutputStreamWriter(fos, StandardCharsets.UTF_8));
    }

    protected void escreverLinha(BufferedWriter bw, String... campos) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) sb.append(';');
            sb.append(escapar(campos[i] != null ? campos[i] : ""));
        }
        bw.write(sb.toString());
        bw.newLine();
    }

    // RFC 4180: encapsula em aspas se o campo contiver separador, aspas ou quebra de linha
    private String escapar(String valor) {
        if (valor.contains(";") || valor.contains("\"") || valor.contains("\n") || valor.contains("\r")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }
}
