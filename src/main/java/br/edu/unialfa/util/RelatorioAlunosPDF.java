package br.edu.unialfa.util;

import br.edu.unialfa.model.Aluno;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.pdf.PdfPTable;

import java.util.List;

public class RelatorioAlunosPDF extends RelatorioBasePDF {

    private final List<Aluno> dados;

    public RelatorioAlunosPDF(List<Aluno> dados) {
        this.dados = dados;
    }

    @Override
    protected String getTitulo() { return "RELATORIO DE ALUNOS"; }

    @Override
    protected int[] getLarguraColunas() { return new int[]{5, 25, 30, 20, 8, 8}; }

    @Override
    protected void preencherTabela(PdfPTable tabela) throws DocumentException {
        // Cabeçalho
        for (String h : new String[]{"ID", "Nome", "E-mail", "Curso", "Per.", "Apto"}) {
            tabela.addCell(celulaHeader(h));
        }

        // Dados
        boolean impar = true;
        for (Aluno a : dados) {
            tabela.addCell(celulaData(String.valueOf(a.getId()), impar, Element.ALIGN_CENTER));
            tabela.addCell(celulaData(a.getNome(), impar));
            tabela.addCell(celulaData(a.getEmail(), impar));
            tabela.addCell(celulaData(a.getCurso(), impar));
            tabela.addCell(celulaData(String.valueOf(a.getPeriodo()), impar, Element.ALIGN_CENTER));
            tabela.addCell(celulaData(a.isAptoEstagio() ? "Sim" : "Nao", impar, Element.ALIGN_CENTER));
            impar = !impar;
        }

        // Rodapé com total
        tabela.addCell(celulaRodape("Total: " + dados.size() + " aluno(s)", getLarguraColunas().length));
    }
}
