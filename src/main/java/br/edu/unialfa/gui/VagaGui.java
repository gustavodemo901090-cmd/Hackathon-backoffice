package br.edu.unialfa.gui;

import br.edu.unialfa.model.Vaga;
import br.edu.unialfa.service.VagaService;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class VagaGui extends JFrame implements PainelDefault {

    private final VagaService vagaService;

    private JTextField tituloField       = new JTextField(25);
    private JTextField empresaField      = new JTextField(25);
    private JTextField bolsaField        = new JTextField(12);
    private JTextField modalidadeField   = new JTextField(12);
    private JTextField statusField       = new JTextField(12);
    private JTextField areaField         = new JTextField(25);
    private JTextField localField        = new JTextField(25);
    private JTextField cargaHorariaField = new JTextField(12);
    private JTextField descricaoField    = new JTextField(40);
    private JTextField requisitosField   = new JTextField(40);
    private JTextArea  atividadesArea    = new JTextArea(3, 40);

    private JTextField pesquisaField = new JTextField(20);

    private JTable table = new JTable();

    private List<Vaga> todasVagas    = new ArrayList<>();
    private List<Vaga> vagasExibidas = new ArrayList<>();

    public VagaGui(VagaService vagaService) {
        this.vagaService = vagaService;
        setTitle("Consulta de Vagas");
        setSize(1000, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        buildDetalhePanel();
        buildTablePanel();

        carregarTabela();
        table.getSelectionModel().addListSelectionListener(this::selecionarRegistro);
    }

    private void buildDetalhePanel() {
        for (JTextField f : new JTextField[]{tituloField, empresaField, bolsaField,
                modalidadeField, statusField, areaField, localField, cargaHorariaField,
                descricaoField, requisitosField}) {
            f.setEditable(false);
            f.setBackground(new Color(245, 245, 248));
        }
        atividadesArea.setEditable(false);
        atividadesArea.setBackground(new Color(245, 245, 248));
        atividadesArea.setLineWrap(true);
        atividadesArea.setWrapStyleWord(true);

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createTitledBorder("Dados da Vaga Selecionada"));

        detalheAdd(painel, new JLabel("Titulo:"),         0, 0, false, 1);
        detalheAdd(painel, tituloField,                   1, 0, true,  1);
        detalheAdd(painel, new JLabel("Empresa:"),        2, 0, false, 1);
        detalheAdd(painel, empresaField,                  3, 0, true,  1);

        detalheAdd(painel, new JLabel("Bolsa (R$):"),     0, 1, false, 1);
        detalheAdd(painel, bolsaField,                    1, 1, false, 1);
        detalheAdd(painel, new JLabel("Modalidade:"),     2, 1, false, 1);
        detalheAdd(painel, modalidadeField,               3, 1, false, 1);

        detalheAdd(painel, new JLabel("Status:"),         0, 2, false, 1);
        detalheAdd(painel, statusField,                   1, 2, false, 1);
        detalheAdd(painel, new JLabel("Carga horaria:"),  2, 2, false, 1);
        detalheAdd(painel, cargaHorariaField,             3, 2, false, 1);

        detalheAdd(painel, new JLabel("Area:"),           0, 3, false, 1);
        detalheAdd(painel, areaField,                     1, 3, true,  1);
        detalheAdd(painel, new JLabel("Local:"),          2, 3, false, 1);
        detalheAdd(painel, localField,                    3, 3, true,  1);

        detalheAdd(painel, new JLabel("Descricao:"),      0, 4, false, 1);
        detalheAdd(painel, descricaoField,                1, 4, true,  3);

        detalheAdd(painel, new JLabel("Requisitos:"),     0, 5, false, 1);
        detalheAdd(painel, requisitosField,               1, 5, true,  3);

        detalheAdd(painel, new JLabel("Atividades:"),     0, 6, false, 1);
        detalheAdd(painel, new JScrollPane(atividadesArea), 1, 6, true, 3);

        add(painel, BorderLayout.NORTH);
    }

    private void detalheAdd(JPanel p, Component c, int col, int row, boolean expand, int gridwidth) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx     = col;
        gbc.gridy     = row;
        gbc.gridwidth = gridwidth;
        gbc.fill      = GridBagConstraints.HORIZONTAL;
        gbc.insets    = new Insets(4, 8, 4, 8);
        gbc.weightx   = expand ? 1.0 : 0.0;
        gbc.anchor    = GridBagConstraints.WEST;
        p.add(c, gbc);
    }

    private void buildTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.setBorder(BorderFactory.createTitledBorder("Lista de Vagas"));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton pesquisarBtn = new JButton("Pesquisar");
        JButton listarBtn    = new JButton("Listar Todos");
        pesquisarBtn.addActionListener(e -> pesquisar());
        pesquisaField.addActionListener(e -> pesquisar());
        listarBtn.addActionListener(e -> carregarTabela());
        searchPanel.add(new JLabel("Pesquisar:"));
        searchPanel.add(pesquisaField);
        searchPanel.add(pesquisarBtn);
        searchPanel.add(listarBtn);

        configurarTabela(table);

        tablePanel.add(searchPanel, BorderLayout.NORTH);
        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);

        add(tablePanel, BorderLayout.CENTER);
    }

    private DefaultTableModel getTableModel() {
        String[] colunas = {"ID", "Titulo", "Empresa", "Bolsa (R$)", "Modalidade", "Status"};
        DefaultTableModel model = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Vaga v : vagasExibidas) {
            String empresa = v.getEmpresa() != null ? v.getEmpresa().getRazaoSocial() : "N/A";
            String bolsa   = v.getBolsa() != null ? String.format("%.2f", v.getBolsa()) : "-";
            model.addRow(new Object[]{
                v.getId(), v.getTitulo(), empresa, bolsa,
                v.getModalidade().getDescricao(), v.getStatus().getDescricao()
            });
        }
        return model;
    }

    private void selecionarRegistro(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) return;
        int row = table.getSelectedRow();
        if (row < 0) { limparDetalhe(); return; }
        preencherDetalhe(vagasExibidas.get(table.convertRowIndexToModel(row)));
    }

    private void preencherDetalhe(Vaga v) {
        tituloField.setText(v.getTitulo() != null ? v.getTitulo() : "");
        empresaField.setText(v.getEmpresa() != null ? v.getEmpresa().getRazaoSocial() : "N/A");
        bolsaField.setText(v.getBolsa() != null ? String.format("R$ %.2f", v.getBolsa()) : "-");
        modalidadeField.setText(v.getModalidade() != null ? v.getModalidade().getDescricao() : "");
        statusField.setText(v.getStatus() != null ? v.getStatus().getDescricao() : "");
        areaField.setText(v.getArea() != null ? v.getArea() : "");
        localField.setText(v.getLocal() != null ? v.getLocal() : "");
        cargaHorariaField.setText(v.getCargaHoraria() != null ? v.getCargaHoraria() : "");
        descricaoField.setText(v.getDescricao() != null ? v.getDescricao() : "");
        requisitosField.setText(v.getRequisitos() != null ? v.getRequisitos() : "");
        atividadesArea.setText(v.getAtividades() != null ? v.getAtividades() : "");
        atividadesArea.setCaretPosition(0);
    }

    private void pesquisar() {
        String termo = pesquisaField.getText().trim().toLowerCase();
        if (termo.isBlank()) { carregarTabela(); return; }
        vagasExibidas = todasVagas.stream()
            .filter(v -> v.getTitulo().toLowerCase().contains(termo)
                      || (v.getEmpresa() != null && v.getEmpresa().getRazaoSocial().toLowerCase().contains(termo)))
            .collect(Collectors.toList());
        table.setModel(getTableModel());
        limparDetalhe();
    }

    private void carregarTabela() {
        try {
            todasVagas    = vagaService.listarTodas();
            vagasExibidas = new ArrayList<>(todasVagas);
            table.setModel(getTableModel());
            limparDetalhe();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar vagas:\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparDetalhe() {
        tituloField.setText("");
        empresaField.setText("");
        bolsaField.setText("");
        modalidadeField.setText("");
        statusField.setText("");
        areaField.setText("");
        localField.setText("");
        cargaHorariaField.setText("");
        descricaoField.setText("");
        requisitosField.setText("");
        atividadesArea.setText("");
        table.clearSelection();
    }
}
