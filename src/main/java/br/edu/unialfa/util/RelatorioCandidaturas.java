package br.edu.unialfa.util;

import br.edu.unialfa.model.Candidatura;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class RelatorioCandidaturas extends RelatorioBase {

    private final List<Candidatura> dados;

    public RelatorioCandidaturas(List<Candidatura> dados) {
        this.dados = dados;
    }

    @Override
    public File gerar(File destino) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(destino), StandardCharsets.UTF_8))) {
            cabecalho(bw, "RELATORIO DE CANDIDATURAS");
            bw.write(String.format("%-5s %-30s %-30s %-12s %-12s%n",
                    "ID", "Aluno", "Vaga", "Data", "Status"));
            separador(bw, 92);
            for (Candidatura c : dados) {
                String aluno = c.getAluno() != null ? c.getAluno().getNome() : "N/A";
                String vaga  = c.getVaga()  != null ? c.getVaga().getTitulo()  : "N/A";
                bw.write(String.format("%-5d %-30s %-30s %-12s %-12s%n",
                        c.getId(),
                        truncar(aluno, 29),
                        truncar(vaga, 29),
                        c.getDataCandidatura(),
                        c.getStatus().getDescricao()));
            }
            rodape(bw, dados.size());
        }
        return destino;
    }
}
