package br.edu.unialfa.util;

import br.edu.unialfa.model.Candidatura;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.pdf.PdfPTable;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RelatorioCandidaturasPDF extends RelatorioBasePDF {

    private static final DateTimeFormatter FMT_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy").withZone(ZoneId.systemDefault());

    private final List<Candidatura> dados;

    public RelatorioCandidaturasPDF(List<Candidatura> dados) {
        this.dados = dados;
    }

    @Override
    protected String getTitulo() { return "RELATORIO DE CANDIDATURAS"; }

    @Override
    protected int[] getLarguraColunas() { return new int[]{5, 25, 28, 14, 14, 14}; }

    @Override
    protected void preencherTabela(PdfPTable tabela) throws DocumentException {
        // Cabeçalho
        for (String h : new String[]{"ID", "Aluno", "Vaga", "Data", "Status", "Observacao"}) {
            tabela.addCell(celulaHeader(h));
        }

        // Dados
        boolean impar = true;
        for (Candidatura c : dados) {
            String aluno = c.getAluno() != null ? c.getAluno().getNome() : "";
            String vaga  = c.getVaga()  != null ? c.getVaga().getTitulo() : "";
            String data  = c.getDataCandidatura() != null
                           ? FMT_DATA.format(c.getDataCandidatura()) : "";
            String obs   = c.getObservacao() != null ? c.getObservacao() : "";

            tabela.addCell(celulaData(String.valueOf(c.getId()), impar, Element.ALIGN_CENTER));
            tabela.addCell(celulaData(aluno, impar));
            tabela.addCell(celulaData(vaga,  impar));
            tabela.addCell(celulaData(data,  impar, Element.ALIGN_CENTER));
            tabela.addCell(celulaData(c.getStatus().getDescricao(), impar, Element.ALIGN_CENTER));
            tabela.addCell(celulaData(obs,   impar));
            impar = !impar;
        }

        tabela.addCell(celulaRodape("Total: " + dados.size() + " candidatura(s)", getLarguraColunas().length));
    }
}
