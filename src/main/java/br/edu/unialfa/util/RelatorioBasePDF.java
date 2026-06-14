package br.edu.unialfa.util;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Classe base para relatórios em PDF usando OpenPDF (fork LGPL do iText 2).
 * Subclasses implementam getTitulo(), getLarguraColunas() e preencherTabela().
 * OCP: novo relatório = nova subclasse; nenhum código existente é alterado.
 */
public abstract class RelatorioBasePDF implements Relatorio {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    // Paleta institucional UniALFA
    protected static final Color COR_HEADER     = new Color(25,  70,  140);
    protected static final Color COR_LINHA_PAR  = new Color(240, 245, 255);
    protected static final Color COR_RODAPE_BG  = new Color(230, 235, 245);
    protected static final Color COR_TEXTO_GRAY = new Color(90,  90,  90);

    protected static final Font FONTE_TITULO    = FontFactory.getFont(FontFactory.HELVETICA_BOLD,  14, Color.WHITE);
    protected static final Font FONTE_SUBTITULO = FontFactory.getFont(FontFactory.HELVETICA,       9,  COR_TEXTO_GRAY);
    protected static final Font FONTE_HEADER    = FontFactory.getFont(FontFactory.HELVETICA_BOLD,  9,  Color.WHITE);
    protected static final Font FONTE_CELULA    = FontFactory.getFont(FontFactory.HELVETICA,       8,  Color.BLACK);
    protected static final Font FONTE_RODAPE    = FontFactory.getFont(FontFactory.HELVETICA_BOLD,  9,  COR_TEXTO_GRAY);

    /** Título exibido no cabeçalho do PDF. */
    protected abstract String getTitulo();

    /** Larguras relativas de cada coluna (soma qualquer valor, ex: 5, 25, 30...). */
    protected abstract int[] getLarguraColunas();

    /**
     * Preenche a tabela: deve adicionar a linha de cabeçalho (via celulaHeader)
     * e as linhas de dados (via celulaData), e por fim a linha de total.
     */
    protected abstract void preencherTabela(PdfPTable tabela) throws DocumentException;

    @Override
    public final File gerar(File destino) throws IOException {
        try {
            // Paisagem para acomodar tabelas largas
            Document doc = new Document(PageSize.A4.rotate(), 30, 30, 30, 30);
            PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(destino));

            // Numeração de páginas no rodapé via evento de página
            writer.setPageEvent(new EventoRodapePagina());

            doc.open();
            adicionarCabecalho(doc);
            adicionarTabela(doc);
            doc.close();
        } catch (DocumentException e) {
            throw new IOException("Erro ao gerar PDF: " + e.getMessage(), e);
        }
        return destino;
    }

    // ----------------------------------------------------------------
    // Montagem interna do documento
    // ----------------------------------------------------------------

    private void adicionarCabecalho(Document doc) throws DocumentException {
        // Barra de título azul
        PdfPTable barraTitulo = new PdfPTable(1);
        barraTitulo.setWidthPercentage(100);
        PdfPCell celTitulo = new PdfPCell(new Phrase("PORTAL DE ESTAGIOS UNIALFA  —  " + getTitulo(), FONTE_TITULO));
        celTitulo.setBackgroundColor(COR_HEADER);
        celTitulo.setPadding(10);
        celTitulo.setHorizontalAlignment(Element.ALIGN_CENTER);
        celTitulo.setBorder(Rectangle.NO_BORDER);
        barraTitulo.addCell(celTitulo);
        doc.add(barraTitulo);

        // Linha de data/hora (alinhada à direita)
        Paragraph dataHora = new Paragraph("Gerado em: " + LocalDateTime.now().format(FMT), FONTE_SUBTITULO);
        dataHora.setAlignment(Element.ALIGN_RIGHT);
        dataHora.setSpacingBefore(4);
        dataHora.setSpacingAfter(10);
        doc.add(dataHora);
    }

    private void adicionarTabela(Document doc) throws DocumentException {
        int[] larguras = getLarguraColunas();
        PdfPTable tabela = new PdfPTable(larguras.length);
        tabela.setWidthPercentage(100);
        tabela.setWidths(larguras);
        tabela.setHeaderRows(1);  // repete a 1ª linha (cabeçalho) em cada página
        preencherTabela(tabela);
        doc.add(tabela);
    }

    // ----------------------------------------------------------------
    // Helpers de célula para uso nas subclasses
    // ----------------------------------------------------------------

    protected PdfPCell celulaHeader(String texto) {
        PdfPCell cell = new PdfPCell(new Phrase(texto, FONTE_HEADER));
        cell.setBackgroundColor(COR_HEADER);
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        return cell;
    }

    protected PdfPCell celulaData(String texto, boolean linhaImpar) {
        return celulaData(texto, linhaImpar, Element.ALIGN_LEFT);
    }

    protected PdfPCell celulaData(String texto, boolean linhaImpar, int alinhamento) {
        PdfPCell cell = new PdfPCell(new Phrase(texto != null ? texto : "", FONTE_CELULA));
        cell.setPadding(5);
        cell.setHorizontalAlignment(alinhamento);
        if (!linhaImpar) cell.setBackgroundColor(COR_LINHA_PAR);
        return cell;
    }

    protected PdfPCell celulaRodape(String texto, int colspan) {
        PdfPCell cell = new PdfPCell(new Phrase(texto, FONTE_RODAPE));
        cell.setColspan(colspan);
        cell.setPadding(6);
        cell.setBackgroundColor(COR_RODAPE_BG);
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        return cell;
    }

    // ----------------------------------------------------------------
    // Evento de página: número de página no canto inferior direito
    // ----------------------------------------------------------------

    private static class EventoRodapePagina extends PdfPageEventHelper {
        private static final Font FONTE_PAG = FontFactory.getFont(FontFactory.HELVETICA, 8, COR_TEXTO_GRAY);

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContent();
            String texto = "Pagina " + writer.getPageNumber();
            cb.beginText();
            cb.setFontAndSize(FontFactory.getFont(FontFactory.HELVETICA).getBaseFont(), 8);
            cb.setColorFill(COR_TEXTO_GRAY);
            cb.moveText(document.right() - 60, document.bottom() - 10);
            cb.showText(texto);
            cb.endText();
        }
    }
}
