package br.edu.unialfa.util;

import br.edu.unialfa.model.Empresa;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class RelatorioEmpresasCSV extends RelatorioBaseCSV {

    private final List<Empresa> dados;

    public RelatorioEmpresasCSV(List<Empresa> dados) {
        this.dados = dados;
    }

    @Override
    public File gerar(File destino) throws IOException {
        try (BufferedWriter bw = criarWriter(destino)) {
            escreverLinha(bw, "ID", "Razao Social", "Nome Fantasia", "CNPJ", "E-mail", "Telefone", "Status");
            for (Empresa e : dados) {
                escreverLinha(bw,
                        String.valueOf(e.getId()),
                        e.getRazaoSocial(),
                        e.getNomeFantasia() != null ? e.getNomeFantasia() : "",
                        e.getCnpj(),
                        e.getEmail(),
                        e.getTelefone() != null ? e.getTelefone() : "",
                        e.getStatus().getDescricao()
                );
            }
        }
        return destino;
    }
}
