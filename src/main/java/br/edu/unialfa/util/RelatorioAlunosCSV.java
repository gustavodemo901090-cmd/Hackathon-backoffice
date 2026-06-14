package br.edu.unialfa.util;

import br.edu.unialfa.model.Aluno;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class RelatorioAlunosCSV extends RelatorioBaseCSV {

    private final List<Aluno> dados;

    public RelatorioAlunosCSV(List<Aluno> dados) {
        this.dados = dados;
    }

    @Override
    public File gerar(File destino) throws IOException {
        try (BufferedWriter bw = criarWriter(destino)) {
            escreverLinha(bw, "ID", "Nome", "E-mail", "Telefone", "Curso", "Periodo", "Apto para Estagio");
            for (Aluno a : dados) {
                escreverLinha(bw,
                        String.valueOf(a.getId()),
                        a.getNome(),
                        a.getEmail(),
                        a.getTelefone() != null ? a.getTelefone() : "",
                        a.getCurso(),
                        String.valueOf(a.getPeriodo()),
                        a.isAptoEstagio() ? "Sim" : "Nao"
                );
            }
        }
        return destino;
    }
}
