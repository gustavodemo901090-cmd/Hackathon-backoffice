package br.edu.unialfa.util;

import br.edu.unialfa.model.Vaga;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class RelatorioVagasCSV extends RelatorioBaseCSV {

    private final List<Vaga> dados;

    public RelatorioVagasCSV(List<Vaga> dados) {
        this.dados = dados;
    }

    @Override
    public File gerar(File destino) throws IOException {
        try (BufferedWriter bw = criarWriter(destino)) {
            escreverLinha(bw, "ID", "Titulo", "Empresa", "Bolsa (R$)", "Modalidade", "Area", "Local", "Carga Horaria", "Status");
            for (Vaga v : dados) {
                String empresa  = v.getEmpresa() != null ? v.getEmpresa().getRazaoSocial() : "";
                String bolsa    = v.getBolsa()   != null ? v.getBolsa().toPlainString()     : "";
                escreverLinha(bw,
                        String.valueOf(v.getId()),
                        v.getTitulo(),
                        empresa,
                        bolsa,
                        v.getModalidade().getDescricao(),
                        v.getArea()         != null ? v.getArea()         : "",
                        v.getLocal()        != null ? v.getLocal()        : "",
                        v.getCargaHoraria() != null ? v.getCargaHoraria() : "",
                        v.getStatus().getDescricao()
                );
            }
        }
        return destino;
    }
}
