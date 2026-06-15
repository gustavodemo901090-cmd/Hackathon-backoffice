package br.edu.unialfa.util;

import br.edu.unialfa.model.Aluno;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class RelatorioAlunos extends RelatorioBase {

    private final List<Aluno> dados;

    public RelatorioAlunos(List<Aluno> dados) {
        this.dados = dados;
    }

    @Override
    public File gerar(File destino) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(destino), StandardCharsets.UTF_8))) {
            cabecalho(bw, "RELATORIO DE ALUNOS");
            bw.write(String.format("%-5s %-35s %-35s %-30s %-5s %-5s%n",
                    "ID", "Nome", "E-mail", "Curso", "Per.", "Apto"));
            separador(bw, 120);
            for (Aluno a : dados) {
                bw.write(String.format("%-5d %-35s %-35s %-30s %-5d %-5s%n",
                        a.getId(),
                        truncar(a.getNome(), 34),
                        truncar(a.getEmail(), 34),
                        truncar(a.getCurso(), 29),
                        a.getPeriodo(),
                        a.isAptoEstagio() ? "Sim" : "Nao"));
            }
            rodape(bw, dados.size());
        }
        return destino;
    }
}
