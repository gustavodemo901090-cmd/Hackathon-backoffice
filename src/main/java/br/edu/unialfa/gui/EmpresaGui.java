package br.edu.unialfa.gui;

import br.edu.unialfa.model.Empresa;
import br.edu.unialfa.service.EmpresaService;
import br.edu.unialfa.util.TelefoneUtil;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class EmpresaGui extends JFrame implements PainelDefault {

    private final EmpresaService service;

    // Painel de detalhe (read-only — empresas sao cadastradas pelo portal PHP)
    private JTextField razaoSocialField  = new JTextField(25);
    private JTextField nomeFantasiaField = new JTextField(25);
    private JTextField cnpjField         = new JTextField(15);
    private JTextField emailField        = new JTextField(25);
    private JTextField telefoneField     = new JTextField(15);
    private JTextField statusField       = new JTextField(12);

    // Tabela
    private JTable table = new JTable();

    // Pesquisa
    private JTextField pesquisaField = new JTextField(20);

    // Botoes de acao
    private JButton aprovarButton  = new JButton("Aprovar");
    private JButton bloquearButton = new JButton("Bloquear");
    private JButton reativarButton = new JButton("Reativar");

    // Estado
    private List<Empresa> empresasExibidas = new ArrayList<>();
    private Empresa empresaSelecionada;

    public EmpresaGui(EmpresaService service) {
        this.service = service;
        setTitle("Gestao de Empresas");
        setSize(1050, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        buildDetalhePanel();
        buildTablePanel();

        carregarTabela();
        table.getSelectionModel().addListSelectionListener(this::selecionarRegistro);
    }

    private void buildDetalhePanel() {
        // Todos os campos sao somente leitura — empresas cadastram-se pelo portal PHP
        for (JTextField f : new JTextField[]{razaoSocialField, nomeFantasiaField,
                cnpjField, emailField, telefoneField, statusField}) {
            f.setEditable(false);
            f.setBackground(new Color(245, 245, 248));
        }

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createTitledBorder("Dados da Empresa Selecionada (somente leitura)"));

        detalheAdd(painel, new JLabel("Razao Social:"),  0, 0, false);
        detalheAdd(painel, razaoSocialField,             1, 0, true);
        detalheAdd(painel, new JLabel("Nome Fantasia:"), 2, 0, false);
        detalheAdd(painel, nomeFantasiaField,            3, 0, true);

        detalheAdd(painel, new JLabel("CNPJ:"),          0, 1, false);
        detalheAdd(painel, cnpjField,                    1, 1, true);
        detalheAdd(painel, new JLabel("Telefone:"),      2, 1, false);
        detalheAdd(painel, telefoneField,                3, 1, true);

        detalheAdd(painel, new JLabel("E-mail:"),        0, 2, false);
        detalheAdd(painel, emailField,                   1, 2, true);
        detalheAdd(painel, new JLabel("Status:"),        2, 2, false);
        detalheAdd(painel, statusField,                  3, 2, true);

        add(painel, BorderLayout.NORTH);
    }

    private void detalheAdd(JPanel p, Component c, int col, int row, boolean expand) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx   = col;
        gbc.gridy   = row;
        gbc.fill    = GridBagConstraints.HORIZONTAL;
        gbc.insets  = new Insets(4, 8, 4, 8);
        gbc.weightx = expand ? 1.0 : 0.0;
        gbc.anchor  = GridBagConstraints.WEST;
        p.add(c, gbc);
    }

    private void buildTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.setBorder(BorderFactory.createTitledBorder("Lista de Empresas"));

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

        estilizarBotao(aprovarButton,  new Color(25, 130, 56));
        estilizarBotao(bloquearButton, new Color(200, 120, 0));
        estilizarBotao(reativarButton, new Color(0, 100, 180));

        aprovarButton.addActionListener(e  -> executarAcao("aprovar"));
        bloquearButton.addActionListener(e -> executarAcao("bloquear"));
        reativarButton.addActionListener(e -> executarAcao("reativar"));

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acoes.setBorder(BorderFactory.createTitledBorder("Acoes sobre empresa selecionada"));
        acoes.add(aprovarButton);
        acoes.add(bloquearButton);
        acoes.add(reativarButton);

        tablePanel.add(searchPanel, BorderLayout.NORTH);
        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);
        tablePanel.add(acoes, BorderLayout.SOUTH);

        add(tablePanel, BorderLayout.CENTER);
    }

    private DefaultTableModel getTableModel() {
        String[] colunas = {"ID", "Razao Social", "Nome Fantasia", "CNPJ", "E-mail", "Telefone", "Status"};
        DefaultTableModel model = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Empresa e : empresasExibidas) {
            model.addRow(new Object[]{
                e.getId(), e.getRazaoSocial(), e.getNomeFantasia(),
                e.getCnpj(), e.getEmail(), TelefoneUtil.formatar(e.getTelefone()),
                e.getStatus().getDescricao()
            });
        }
        return model;
    }

    private void selecionarRegistro(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) return;
        int row = table.getSelectedRow();
        if (row < 0) {
            limparDetalhe();
            return;
        }
        empresaSelecionada = empresasExibidas.get(table.convertRowIndexToModel(row));
        preencherDetalhe(empresaSelecionada);
    }

    private void preencherDetalhe(Empresa e) {
        razaoSocialField.setText(e.getRazaoSocial());
        nomeFantasiaField.setText(e.getNomeFantasia() != null ? e.getNomeFantasia() : "");
        cnpjField.setText(e.getCnpj());
        emailField.setText(e.getEmail() != null ? e.getEmail() : "");
        telefoneField.setText(TelefoneUtil.formatar(e.getTelefone()));
        statusField.setText(e.getStatus().getDescricao());
    }

    private void executarAcao(String acao) {
        if (empresaSelecionada == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma empresa na tabela.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            switch (acao) {
                case "aprovar"  -> service.aprovar(empresaSelecionada.getId());
                case "bloquear" -> service.bloquear(empresaSelecionada.getId());
                case "reativar" -> service.reativar(empresaSelecionada.getId());
            }
            JOptionPane.showMessageDialog(this, "Acao realizada com sucesso.", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            carregarTabela();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pesquisar() {
        String termo = pesquisaField.getText().trim();
        if (termo.isBlank()) { carregarTabela(); return; }
        try {
            empresasExibidas = service.pesquisar(termo);
            table.setModel(getTableModel());
            limparDetalhe();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarTabela() {
        try {
            empresasExibidas = service.listarTodas();
            table.setModel(getTableModel());
            limparDetalhe();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar empresas:\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparDetalhe() {
        empresaSelecionada = null;
        razaoSocialField.setText("");
        nomeFantasiaField.setText("");
        cnpjField.setText("");
        emailField.setText("");
        telefoneField.setText("");
        statusField.setText("");
        table.clearSelection();
    }
}
