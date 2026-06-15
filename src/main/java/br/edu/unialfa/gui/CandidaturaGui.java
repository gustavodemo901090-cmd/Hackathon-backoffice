package br.edu.unialfa.gui;

import br.edu.unialfa.model.Candidatura;
import br.edu.unialfa.model.StatusCandidatura;
import br.edu.unialfa.service.AlunoService;
import br.edu.unialfa.service.CandidaturaService;
import br.edu.unialfa.service.VagaService;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CandidaturaGui extends JFrame implements PainelDefault {

    private final CandidaturaService candidaturaService;

    private JTable table = new JTable();

    private JButton analiseButton  = new JButton("Em Analise");
    private JButton aprovarButton  = new JButton("Aprovar");
    private JButton reprovarButton = new JButton("Reprovar");

    private List<Candidatura> candidaturasExibidas = new ArrayList<>();
    private Candidatura candidaturaSelecionada;

    public CandidaturaGui(CandidaturaService candidaturaService,
                          AlunoService alunoService,
                          VagaService vagaService) {
        this.candidaturaService = candidaturaService;
        setTitle("Consulta de Candidaturas");
        setSize(1100, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        buildTablePanel();

        carregarTabela();
        table.getSelectionModel().addListSelectionListener(this::selecionarRegistro);
    }

    private void buildTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.setBorder(BorderFactory.createTitledBorder("Lista de Candidaturas"));

        configurarTabela(table);

        estilizarBotao(analiseButton,  new Color(0, 100, 180));
        estilizarBotao(aprovarButton,  new Color(25, 130, 56));
        estilizarBotao(reprovarButton, new Color(180, 30, 30));

        analiseButton.addActionListener(e  -> alterarStatus(StatusCandidatura.EM_ANALISE));
        aprovarButton.addActionListener(e  -> alterarStatus(StatusCandidatura.APROVADA));
        reprovarButton.addActionListener(e -> alterarStatus(StatusCandidatura.REPROVADA));

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acoes.setBorder(BorderFactory.createTitledBorder("Alterar status da candidatura selecionada"));
        acoes.add(analiseButton);
        acoes.add(aprovarButton);
        acoes.add(reprovarButton);

        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);
        tablePanel.add(acoes, BorderLayout.SOUTH);

        add(tablePanel, BorderLayout.CENTER);
    }

    private DefaultTableModel getTableModel() {
        String[] colunas = {"ID", "Aluno", "E-mail", "Vaga", "Empresa", "Data", "Status"};
        DefaultTableModel model = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Candidatura c : candidaturasExibidas) {
            String aluno   = c.getAluno() != null ? c.getAluno().getNome()  : "N/A";
            String email   = c.getAluno() != null ? c.getAluno().getEmail() : "-";
            String vaga    = c.getVaga()  != null ? c.getVaga().getTitulo() : "N/A";
            String empresa = (c.getVaga() != null && c.getVaga().getEmpresa() != null)
                    ? c.getVaga().getEmpresa().getRazaoSocial() : "N/A";
            model.addRow(new Object[]{
                c.getId(), aluno, email, vaga, empresa,
                c.getDataCandidatura(), c.getStatus().getDescricao()
            });
        }
        return model;
    }

    private void selecionarRegistro(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) return;
        int row = table.getSelectedRow();
        if (row < 0) { candidaturaSelecionada = null; return; }
        candidaturaSelecionada = candidaturasExibidas.get(table.convertRowIndexToModel(row));
    }

    private void alterarStatus(StatusCandidatura novoStatus) {
        if (candidaturaSelecionada == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma candidatura na tabela.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            candidaturaService.alterarStatus(candidaturaSelecionada.getId(), novoStatus);
            JOptionPane.showMessageDialog(this, "Status alterado para: " + novoStatus.getDescricao(), "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            carregarTabela();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarTabela() {
        try {
            candidaturasExibidas = candidaturaService.listarTodas();
            table.setModel(getTableModel());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar candidaturas:\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
