package br.edu.unialfa.util;

import br.edu.unialfa.model.Candidatura;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RelatorioCandidaturasCSV extends RelatorioBaseCSV {

    private static final DateTimeFormatter FMT_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy").withZone(ZoneId.systemDefault());

    private final List<Candidatura> dados;

    public RelatorioCandidaturasCSV(List<Candidatura> dados) {
        this.dados = dados;
    }

    @Override
    public File gerar(File destino) throws IOException {
        try (BufferedWriter bw = criarWriter(destino)) {
            escreverLinha(bw, "ID", "Aluno", "E-mail do Aluno", "Vaga", "Empresa", "Data Candidatura", "Status", "Observacao");
            for (Candidatura c : dados) {
                String aluno    = c.getAluno() != null ? c.getAluno().getNome()            : "";
                String email    = c.getAluno() != null ? c.getAluno().getEmail()           : "";
                String vaga     = c.getVaga()  != null ? c.getVaga().getTitulo()            : "";
                String empresa  = (c.getVaga() != null && c.getVaga().getEmpresa() != null)
                                  ? c.getVaga().getEmpresa().getRazaoSocial() : "";
                String data     = c.getDataCandidatura() != null
                                  ? FMT_DATA.format(c.getDataCandidatura()) : "";
                escreverLinha(bw,
                        String.valueOf(c.getId()),
                        aluno,
                        email,
                        vaga,
                        empresa,
                        data,
                        c.getStatus().getDescricao(),
                        c.getObservacao() != null ? c.getObservacao() : ""
                );
            }
        }
        return destino;
    }
}
