package br.edu.unialfa.gui;

import br.edu.unialfa.model.Aluno;
import br.edu.unialfa.service.AlunoService;
import br.edu.unialfa.util.ImportadorAlunoTXT;
import br.edu.unialfa.util.TelefoneUtil;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class AlunoGui extends JFrame implements PainelDefault {

    private final AlunoService service;

    private JLabel nomeLabel      = new JLabel("Nome:");
    private JLabel emailLabel     = new JLabel("E-mail:");
    private JLabel telefoneLabel  = new JLabel("Telefone:");
    private JLabel cursoLabel     = new JLabel("Curso:");
    private JLabel periodoLabel   = new JLabel("Periodo:");
    private JLabel aptoLabel      = new JLabel("Apto para Estagio:");

    private JTextField nomeField      = new JTextField(20);
    private JTextField emailField     = new JTextField(20);
    private JTextField telefoneField  = new JTextField(20);
    private JTextField cursoField     = new JTextField(20);
    private JSpinner   periodoSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
    private JCheckBox  aptoCheckBox   = new JCheckBox();

    private JButton salvarButton = new JButton("Salvar");
    private JButton novoButton   = new JButton("Novo");

    private JTable table = new JTable();

    private JTextField pesquisaField = new JTextField(20);

    private JButton excluirButton  = new JButton("Excluir");
    private JButton aptoButton     = new JButton("Marcar Apto");
    private JButton inaptoButton   = new JButton("Marcar Inapto");
    private JButton importarButton = new JButton("Importar TXT");
    private JButton exemploButton  = new JButton("Exemplo de Importacao");

    private List<Aluno> alunosExibidos = new ArrayList<>();
    private Aluno alunoSelecionado;

    public AlunoGui(AlunoService service) {
        this.service = service;
        setTitle("Cadastro de Alunos");
        setSize(950, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        buildFormPanel();
        buildTablePanel();

        carregarTabela();
        table.getSelectionModel().addListSelectionListener(this::selecionarRegistro);
    }

    private void buildFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Dados do Aluno"));

        painelAdd(formPanel, nomeLabel,      0, 0);
        painelAdd(formPanel, nomeField,      1, 0);
        painelAdd(formPanel, emailLabel,     0, 1);
        painelAdd(formPanel, emailField,     1, 1);
        painelAdd(formPanel, telefoneLabel,  0, 2);
        painelAdd(formPanel, telefoneField,  1, 2);
        painelAdd(formPanel, cursoLabel,     0, 3);
        painelAdd(formPanel, cursoField,     1, 3);
        painelAdd(formPanel, periodoLabel,   0, 4);
        painelAdd(formPanel, periodoSpinner, 1, 4);
        painelAdd(formPanel, aptoLabel,      0, 5);
        painelAdd(formPanel, aptoCheckBox,   1, 5);

        estilizarBotao(salvarButton, new Color(25, 100, 180));
        salvarButton.addActionListener(this::salvar);
        novoButton.addActionListener(this::novo);

        JPanel botoesForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoesForm.add(salvarButton);
        botoesForm.add(novoButton);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 8, 4, 8);
        formPanel.add(botoesForm, gbc);

        add(formPanel, BorderLayout.NORTH);
    }

    private void buildTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.setBorder(BorderFactory.createTitledBorder("Lista de Alunos"));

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

        estilizarBotao(excluirButton,  new Color(180, 30, 30));
        estilizarBotao(aptoButton,     new Color(25, 130, 56));
        estilizarBotao(inaptoButton,   new Color(180, 100, 0));
        estilizarBotao(importarButton, new Color(0, 100, 180));

        excluirButton.addActionListener(this::excluir);
        aptoButton.addActionListener(e -> marcarApto(true));
        inaptoButton.addActionListener(e -> marcarApto(false));
        importarButton.addActionListener(this::importarTXT);
        exemploButton.addActionListener(this::gerarExemploImportacao);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acoes.setBorder(BorderFactory.createTitledBorder("Acoes sobre aluno selecionado"));
        acoes.add(excluirButton);
        acoes.add(Box.createHorizontalStrut(10));
        acoes.add(aptoButton);
        acoes.add(inaptoButton);
        acoes.add(Box.createHorizontalStrut(10));
        acoes.add(importarButton);
        acoes.add(exemploButton);

        tablePanel.add(searchPanel, BorderLayout.NORTH);
        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);
        tablePanel.add(acoes, BorderLayout.SOUTH);

        add(tablePanel, BorderLayout.CENTER);
    }

    private DefaultTableModel getTableModel() {
        String[] colunas = {"ID", "Nome", "E-mail", "Curso", "Periodo", "Apto"};
        DefaultTableModel model = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Aluno a : alunosExibidos) {
            model.addRow(new Object[]{
                a.getId(), a.getNome(), a.getEmail(),
                a.getCurso(), a.getPeriodo(), a.isAptoEstagio() ? "Sim" : "Nao"
            });
        }
        return model;
    }

    private void selecionarRegistro(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) return;
        int row = table.getSelectedRow();
        if (row < 0) return;
        alunoSelecionado = alunosExibidos.get(table.convertRowIndexToModel(row));
        preencherFormulario(alunoSelecionado);
    }

    private void preencherFormulario(Aluno a) {
        nomeField.setText(a.getNome());
        emailField.setText(a.getEmail() != null ? a.getEmail() : "");
        telefoneField.setText(TelefoneUtil.formatar(a.getTelefone()));
        cursoField.setText(a.getCurso());
        periodoSpinner.setValue(a.getPeriodo());
        aptoCheckBox.setSelected(a.isAptoEstagio());
    }

    private void salvar(ActionEvent e) {
        Aluno aluno = alunoSelecionado != null ? alunoSelecionado : new Aluno();
        aluno.setNome(nomeField.getText().trim());
        aluno.setEmail(emailField.getText().trim());
        // Persiste somente dígitos (mesmo padrão do portal/API), aceitando entrada com máscara.
        aluno.setTelefone(TelefoneUtil.apenasDigitos(telefoneField.getText()));
        aluno.setCurso(cursoField.getText().trim());
        aluno.setPeriodo((Integer) periodoSpinner.getValue());
        aluno.setAptoEstagio(aptoCheckBox.isSelected());
        try {
            service.salvar(aluno);
            JOptionPane.showMessageDialog(this, "Aluno salvo com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            limpar();
            carregarTabela();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void novo(ActionEvent e) {
        limpar();
    }

    private void excluir(ActionEvent e) {
        if (alunoSelecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um aluno na tabela.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int r = JOptionPane.showConfirmDialog(this,
            "Excluir aluno '" + alunoSelecionado.getNome() + "'?",
            "Confirmar exclusao", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) return;
        try {
            service.excluir(alunoSelecionado.getId());
            JOptionPane.showMessageDialog(this, "Aluno excluido.", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            limpar();
            carregarTabela();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void marcarApto(boolean apto) {
        if (alunoSelecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um aluno na tabela.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (apto) service.marcarApto(alunoSelecionado.getId());
            else      service.marcarInapto(alunoSelecionado.getId());
            carregarTabela();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void importarTXT(ActionEvent e) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Selecionar arquivo TXT de alunos");
        fc.setFileFilter(new FileNameExtensionFilter("Arquivos de texto (*.txt)", "txt"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File arquivo = fc.getSelectedFile();
        try {
            ImportadorAlunoTXT importador = new ImportadorAlunoTXT(service);
            ImportadorAlunoTXT.ResultadoImportacao resultado = importador.importar(arquivo);
            StringBuilder msg = new StringBuilder("Importacao concluida!\n\n");
            msg.append("Total: ").append(resultado.totalLinhas()).append("\n");
            msg.append("Importados: ").append(resultado.importados()).append("\n");
            msg.append("Falhas: ").append(resultado.falhas()).append("\n");
            if (!resultado.erros().isEmpty()) {
                msg.append("\nErros:\n");
                resultado.erros().forEach(err -> msg.append("  - ").append(err).append("\n"));
            }
            JTextArea area = new JTextArea(msg.toString());
            area.setEditable(false);
            area.setFont(new Font("Monospaced", Font.PLAIN, 12));
            JScrollPane scroll = new JScrollPane(area);
            scroll.setPreferredSize(new Dimension(480, 280));
            JOptionPane.showMessageDialog(this, scroll, "Resultado da Importacao",
                resultado.falhas() > 0 ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
            carregarTabela();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao importar:\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void gerarExemploImportacao(ActionEvent e) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Salvar arquivo de exemplo");
        fc.setSelectedFile(new File("exemplo_importacao_alunos.txt"));
        fc.setFileFilter(new FileNameExtensionFilter("Arquivos de texto (*.txt)", "txt"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File destino = fc.getSelectedFile();
        if (!destino.getName().endsWith(".txt"))
            destino = new File(destino.getAbsolutePath() + ".txt");
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(destino), StandardCharsets.UTF_8))) {
            pw.println("nome;email;telefone;curso;periodo");
            pw.println("Joao Silva;joao.silva@aluno.unialfa.com.br;44999991234;Ciencia da Computacao;5");
            pw.println("Maria Santos;maria.santos@aluno.unialfa.com.br;44988884321;Sistemas de Informacao;3");
            pw.println("Pedro Alves;pedro.alves@aluno.unialfa.com.br;;Engenharia de Software;7");
            JOptionPane.showMessageDialog(this,
                "Arquivo de exemplo gerado com sucesso!\n" + destino.getAbsolutePath()
                + "\n\nFormato: nome;email;telefone;curso;periodo\n(telefone pode ficar em branco)",
                "Exemplo gerado", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao gerar arquivo:\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pesquisar() {
        String termo = pesquisaField.getText().trim();
        if (termo.isBlank()) { carregarTabela(); return; }
        try {
            alunosExibidos = service.pesquisar(termo);
            table.setModel(getTableModel());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarTabela() {
        try {
            alunosExibidos = service.listarTodos();
            table.setModel(getTableModel());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar alunos:\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpar() {
        alunoSelecionado = null;
        nomeField.setText("");
        emailField.setText("");
        telefoneField.setText("");
        cursoField.setText("");
        periodoSpinner.setValue(1);
        aptoCheckBox.setSelected(false);
        table.clearSelection();
    }
}
