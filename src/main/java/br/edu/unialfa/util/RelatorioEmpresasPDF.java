package br.edu.unialfa.util;

import br.edu.unialfa.model.Empresa;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.pdf.PdfPTable;

import java.util.List;

public class RelatorioEmpresasPDF extends RelatorioBasePDF {

    private final List<Empresa> dados;

    public RelatorioEmpresasPDF(List<Empresa> dados) {
        this.dados = dados;
    }

    @Override
    protected String getTitulo() { return "RELATORIO DE EMPRESAS"; }

    @Override
    protected int[] getLarguraColunas() { return new int[]{5, 28, 18, 17, 20, 12, 10}; }

    @Override
    protected void preencherTabela(PdfPTable tabela) throws DocumentException {
        // Cabeçalho
        for (String h : new String[]{"ID", "Razao Social", "Nome Fantasia", "CNPJ", "E-mail", "Telefone", "Status"}) {
            tabela.addCell(celulaHeader(h));
        }

        // Dados
        boolean impar = true;
        for (Empresa e : dados) {
            tabela.addCell(celulaData(String.valueOf(e.getId()), impar, Element.ALIGN_CENTER));
            tabela.addCell(celulaData(e.getRazaoSocial(), impar));
            tabela.addCell(celulaData(e.getNomeFantasia() != null ? e.getNomeFantasia() : "", impar));
            tabela.addCell(celulaData(e.getCnpj(), impar, Element.ALIGN_CENTER));
            tabela.addCell(celulaData(e.getEmail(), impar));
            tabela.addCell(celulaData(e.getTelefone() != null ? e.getTelefone() : "", impar, Element.ALIGN_CENTER));
            tabela.addCell(celulaData(e.getStatus().getDescricao(), impar, Element.ALIGN_CENTER));
            impar = !impar;
        }

        tabela.addCell(celulaRodape("Total: " + dados.size() + " empresa(s)", getLarguraColunas().length));
    }
}
