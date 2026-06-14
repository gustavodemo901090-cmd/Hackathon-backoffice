package br.edu.unialfa.util;

import br.edu.unialfa.model.Empresa;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class RelatorioEmpresas extends RelatorioBase {

    private final List<Empresa> dados;

    public RelatorioEmpresas(List<Empresa> dados) {
        this.dados = dados;
    }

    @Override
    public File gerar(File destino) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(destino), StandardCharsets.UTF_8))) {
            cabecalho(bw, "RELATORIO DE EMPRESAS");
            bw.write(String.format("%-5s %-40s %-20s %-20s %-12s%n",
                    "ID", "Razao Social", "Nome Fantasia", "CNPJ", "Status"));
            separador(bw, 100);
            for (Empresa e : dados) {
                bw.write(String.format("%-5d %-40s %-20s %-20s %-12s%n",
                        e.getId(),
                        truncar(e.getRazaoSocial(), 39),
                        truncar(e.getNomeFantasia() != null ? e.getNomeFantasia() : "", 19),
                        truncar(e.getCnpj(), 19),
                        e.getStatus().getDescricao()));
            }
            rodape(bw, dados.size());
        }
        return destino;
    }
}
