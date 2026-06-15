package br.edu.unialfa.util;

import br.edu.unialfa.model.Vaga;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.pdf.PdfPTable;

import java.util.List;

public class RelatorioVagasPDF extends RelatorioBasePDF {

    private final List<Vaga> dados;

    public RelatorioVagasPDF(List<Vaga> dados) {
        this.dados = dados;
    }

    @Override
    protected String getTitulo() { return "RELATORIO DE VAGAS DISPONIVEIS"; }

    @Override
    protected int[] getLarguraColunas() { return new int[]{5, 25, 22, 18, 13, 12, 10}; }

    @Override
    protected void preencherTabela(PdfPTable tabela) throws DocumentException {
        // Cabeçalho
        for (String h : new String[]{"ID", "Titulo", "Empresa", "Bolsa", "Modalidade", "Area", "Status"}) {
            tabela.addCell(celulaHeader(h));
        }

        // Dados
        boolean impar = true;
        for (Vaga v : dados) {
            String empresa = v.getEmpresa() != null ? v.getEmpresa().getRazaoSocial() : "";
            String bolsa   = v.getBolsa()   != null
                             ? String.format("R$ %.2f", v.getBolsa()) : "-";
            tabela.addCell(celulaData(String.valueOf(v.getId()), impar, Element.ALIGN_CENTER));
            tabela.addCell(celulaData(v.getTitulo(), impar));
            tabela.addCell(celulaData(empresa, impar));
            tabela.addCell(celulaData(bolsa, impar, Element.ALIGN_RIGHT));
            tabela.addCell(celulaData(v.getModalidade().getDescricao(), impar, Element.ALIGN_CENTER));
            tabela.addCell(celulaData(v.getArea() != null ? v.getArea() : "", impar));
            tabela.addCell(celulaData(v.getStatus().getDescricao(), impar, Element.ALIGN_CENTER));
            impar = !impar;
        }

        tabela.addCell(celulaRodape("Total: " + dados.size() + " vaga(s)", getLarguraColunas().length));
    }
}
