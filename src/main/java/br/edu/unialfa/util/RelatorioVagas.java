package br.edu.unialfa.util;

import br.edu.unialfa.model.Vaga;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class RelatorioVagas extends RelatorioBase {

    private final List<Vaga> dados;

    public RelatorioVagas(List<Vaga> dados) {
        this.dados = dados;
    }

    @Override
    public File gerar(File destino) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(destino), StandardCharsets.UTF_8))) {
            cabecalho(bw, "RELATORIO DE VAGAS DISPONIVEIS");
            bw.write("Este relatorio apresenta somente vagas com status ATIVA.");
            bw.newLine();
            bw.newLine();
            bw.write(String.format("%-5s %-30s %-30s %-12s %-12s %-20s %-10s%n",
                    "ID", "Titulo", "Empresa", "Bolsa", "Modalidade", "Area", "Status"));
            separador(bw, 122);
            for (Vaga v : dados) {
                String empresa = v.getEmpresa() != null ? v.getEmpresa().getRazaoSocial() : "N/A";
                String bolsa   = v.getBolsa() != null ? String.format("R$ %.2f", v.getBolsa()) : "-";
                bw.write(String.format("%-5d %-30s %-30s %-12s %-12s %-20s %-10s%n",
                        v.getId(),
                        v.getTitulo(),
                        empresa,
                        bolsa,
                        v.getModalidade().getDescricao(),
                        v.getArea() != null ? v.getArea() : "",
                        v.getStatus().getDescricao()));
            }
            rodape(bw, dados.size());
        }
        return destino;
    }
}