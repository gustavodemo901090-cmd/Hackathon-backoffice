package br.edu.unialfa.gui;

import br.edu.unialfa.model.Candidatura;
import br.edu.unialfa.service.CandidaturaService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CandidaturaGui extends JFrame implements PainelDefault {

    private final CandidaturaService candidaturaService;

    private JTable table = new JTable();
    private JComboBox<String> empresaFiltroCombo = new JComboBox<>();
    private JButton atualizarButton = new JButton("Atualizar");

    private List<Candidatura> todasCandidaturas = new ArrayList<>();
    private List<Candidatura> candidaturasExibidas = new ArrayList<>();
    private boolean atualizandoFiltro = false;

    public CandidaturaGui(CandidaturaService candidaturaService) {
        this.candidaturaService = candidaturaService;
        setTitle("Consulta de Candidaturas");
        setSize(1100, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        buildTablePanel();
        carregarTabela();
    }

    private void buildTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.setBorder(BorderFactory.createTitledBorder("Lista de Candidaturas"));

        JPanel filtroPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtroPanel.add(new JLabel("Filtrar por Empresa:"));
        empresaFiltroCombo.setPreferredSize(new Dimension(260, 25));
        empresaFiltroCombo.addActionListener(e -> aplicarFiltro());
        filtroPanel.add(empresaFiltroCombo);

        estilizarBotao(atualizarButton, new Color(0, 100, 180));
        atualizarButton.addActionListener(e -> carregarTabela());
        filtroPanel.add(Box.createHorizontalStrut(10));
        filtroPanel.add(atualizarButton);

        configurarTabela(table);

        tablePanel.add(filtroPanel, BorderLayout.NORTH);
        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);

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

    private void popularFiltroEmpresas() {
        atualizandoFiltro = true;
        String selecaoAtual = (String) empresaFiltroCombo.getSelectedItem();
        empresaFiltroCombo.removeAllItems();
        empresaFiltroCombo.addItem("Todas as Empresas");
        todasCandidaturas.stream()
            .filter(c -> c.getVaga() != null && c.getVaga().getEmpresa() != null)
            .map(c -> c.getVaga().getEmpresa().getRazaoSocial())
            .distinct()
            .sorted()
            .forEach(empresaFiltroCombo::addItem);
        if (selecaoAtual != null && !"Todas as Empresas".equals(selecaoAtual)) {
            for (int i = 0; i < empresaFiltroCombo.getItemCount(); i++) {
                if (selecaoAtual.equals(empresaFiltroCombo.getItemAt(i))) {
                    empresaFiltroCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
        atualizandoFiltro = false;
        aplicarFiltro();
    }

    private void aplicarFiltro() {
        if (atualizandoFiltro) return;
        String empresaSelecionada = (String) empresaFiltroCombo.getSelectedItem();
        if (empresaSelecionada == null || "Todas as Empresas".equals(empresaSelecionada)) {
            candidaturasExibidas = new ArrayList<>(todasCandidaturas);
        } else {
            candidaturasExibidas = todasCandidaturas.stream()
                .filter(c -> c.getVaga() != null && c.getVaga().getEmpresa() != null &&
                             empresaSelecionada.equals(c.getVaga().getEmpresa().getRazaoSocial()))
                .collect(Collectors.toList());
        }
        table.setModel(getTableModel());
    }

    private void carregarTabela() {
        try {
            todasCandidaturas = candidaturaService.listarTodas();
            popularFiltroEmpresas();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Erro ao carregar candidaturas:\n" + ex.getMessage(),
                "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
