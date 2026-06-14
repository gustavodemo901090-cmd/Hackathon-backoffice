package br.edu.unialfa.gui;

import br.edu.unialfa.model.PerfilAcesso;
import br.edu.unialfa.model.Usuario;
import br.edu.unialfa.service.UsuarioService;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

public class UsuarioGui extends JFrame implements PainelDefault {

    private final UsuarioService service;
    private final int idAdminLogado;

    private JLabel nomeLabel   = new JLabel("Nome:");
    private JLabel loginLabel  = new JLabel("Login:");
    private JLabel senhaLabel  = new JLabel("Senha:");
    private JLabel perfilLabel = new JLabel("Perfil:");
    private JLabel senhaHint   = new JLabel("(obrigatorio para novo; em branco = manter atual)");

    private JTextField     nomeField   = new JTextField(20);
    private JTextField     loginField  = new JTextField(20);
    private JPasswordField senhaField  = new JPasswordField(20);
    private JComboBox<PerfilAcesso> perfilCombo = new JComboBox<>(new PerfilAcesso[]{
            PerfilAcesso.ADMIN, PerfilAcesso.COORDENADOR, PerfilAcesso.OPERADOR
    });

    private JButton salvarButton = new JButton("Salvar");
    private JButton novoButton   = new JButton("Novo");

    private JTable table = new JTable();

    private JButton ativarButton        = new JButton("Ativar");
    private JButton desativarButton     = new JButton("Desativar");
    private JButton redefinirSenhaButton = new JButton("Redefinir Senha");
    private JButton excluirButton       = new JButton("Excluir");

    private List<Usuario> usuariosExibidos = new ArrayList<>();
    private Usuario usuarioSelecionado;

    public UsuarioGui(UsuarioService service, int idAdminLogado) {
        this.service        = service;
        this.idAdminLogado  = idAdminLogado;

        setTitle("Gerenciamento de Usuarios - Restrito ao Administrador");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        buildFormPanel();
        buildTablePanel();

        carregarTabela();
        table.getSelectionModel().addListSelectionListener(this::selecionarRegistro);
    }

    private void buildFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Dados do Usuario"));

        painelAdd(formPanel, nomeLabel,   0, 0);
        painelAdd(formPanel, nomeField,   1, 0);
        painelAdd(formPanel, loginLabel,  0, 1);
        painelAdd(formPanel, loginField,  1, 1);
        painelAdd(formPanel, senhaLabel,  0, 2);
        painelAdd(formPanel, senhaField,  1, 2);

        senhaHint.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        senhaHint.setForeground(Color.GRAY);
        GridBagConstraints gbcHint = new GridBagConstraints();
        gbcHint.gridx = 1; gbcHint.gridy = 3;
        gbcHint.fill  = GridBagConstraints.HORIZONTAL;
        gbcHint.insets = new Insets(0, 8, 4, 8);
        formPanel.add(senhaHint, gbcHint);

        painelAdd(formPanel, perfilLabel, 0, 4);
        painelAdd(formPanel, perfilCombo, 1, 4);

        estilizarBotao(salvarButton, new Color(25, 100, 180));
        salvarButton.addActionListener(this::salvar);
        novoButton.addActionListener(this::novo);

        JPanel botoesForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoesForm.add(salvarButton);
        botoesForm.add(novoButton);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.fill  = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 8, 4, 8);
        formPanel.add(botoesForm, gbc);

        add(formPanel, BorderLayout.NORTH);
    }

    private void buildTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.setBorder(BorderFactory.createTitledBorder("Lista de Usuarios"));

        configurarTabela(table);

        estilizarBotao(ativarButton,         new Color(25, 130, 56));
        estilizarBotao(desativarButton,      new Color(180, 100, 0));
        estilizarBotao(redefinirSenhaButton, new Color(0, 100, 180));
        estilizarBotao(excluirButton,        new Color(180, 30, 30));

        ativarButton.addActionListener(e        -> ativar());
        desativarButton.addActionListener(e     -> desativar());
        redefinirSenhaButton.addActionListener(e -> redefinirSenha());
        excluirButton.addActionListener(this::excluir);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acoes.setBorder(BorderFactory.createTitledBorder("Acoes sobre usuario selecionado"));
        acoes.add(ativarButton);
        acoes.add(desativarButton);
        acoes.add(Box.createHorizontalStrut(10));
        acoes.add(redefinirSenhaButton);
        acoes.add(Box.createHorizontalStrut(10));
        acoes.add(excluirButton);

        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);
        tablePanel.add(acoes, BorderLayout.SOUTH);

        add(tablePanel, BorderLayout.CENTER);
    }

    private DefaultTableModel getTableModel() {
        String[] colunas = {"ID", "Nome", "Login", "Perfil", "Status"};
        DefaultTableModel model = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Usuario u : usuariosExibidos) {
            model.addRow(new Object[]{
                u.getId(),
                u.getNome(),
                u.getLogin(),
                u.getPerfil().getDescricao(),
                u.isAtivo() ? "Ativo" : "Inativo"
            });
        }
        return model;
    }

    private void selecionarRegistro(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) return;
        int row = table.getSelectedRow();
        if (row < 0) return;
        usuarioSelecionado = usuariosExibidos.get(table.convertRowIndexToModel(row));
        preencherFormulario(usuarioSelecionado);
    }

    private void preencherFormulario(Usuario u) {
        nomeField.setText(u.getNome());
        loginField.setText(u.getLogin());
        senhaField.setText("");
        perfilCombo.setSelectedItem(u.getPerfil());
    }

    private void salvar(ActionEvent e) {
        Usuario usuario = usuarioSelecionado != null ? usuarioSelecionado : new Usuario();
        usuario.setNome(nomeField.getText().trim());
        usuario.setLogin(loginField.getText().trim());
        usuario.setPerfil((PerfilAcesso) perfilCombo.getSelectedItem());

        String senhaNova = new String(senhaField.getPassword()).trim();
        try {
            service.salvar(usuario, senhaNova.isEmpty() ? null : senhaNova);
            JOptionPane.showMessageDialog(this,
                "Usuario salvo com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            limpar();
            carregarTabela();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void novo(ActionEvent e) {
        limpar();
    }

    private void ativar() {
        if (usuarioSelecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um usuario na tabela.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (usuarioSelecionado.isAtivo()) {
            JOptionPane.showMessageDialog(this, "O usuario ja esta ativo.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            service.ativar(usuarioSelecionado.getId());
            JOptionPane.showMessageDialog(this, "Usuario ativado com sucesso.", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            carregarTabela();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void desativar() {
        if (usuarioSelecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um usuario na tabela.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!usuarioSelecionado.isAtivo()) {
            JOptionPane.showMessageDialog(this, "O usuario ja esta inativo.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int conf = JOptionPane.showConfirmDialog(this,
            "Desativar usuario '" + usuarioSelecionado.getNome() + "'?\nEle nao conseguira mais fazer login.",
            "Confirmar desativacao", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (conf != JOptionPane.YES_OPTION) return;
        try {
            service.desativar(usuarioSelecionado.getId(), idAdminLogado);
            JOptionPane.showMessageDialog(this, "Usuario desativado.", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            carregarTabela();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void redefinirSenha() {
        if (usuarioSelecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um usuario na tabela.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JPasswordField novaSenhaField = new JPasswordField(20);
        int opcao = JOptionPane.showConfirmDialog(this,
            new Object[]{"Nova senha para '" + usuarioSelecionado.getNome() + "':", novaSenhaField},
            "Redefinir Senha", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcao != JOptionPane.OK_OPTION) return;

        String novaSenha = new String(novaSenhaField.getPassword()).trim();
        try {
            service.redefinirSenha(usuarioSelecionado.getId(), novaSenha);
            JOptionPane.showMessageDialog(this, "Senha redefinida com sucesso.", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluir(ActionEvent e) {
        if (usuarioSelecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um usuario na tabela.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int conf = JOptionPane.showConfirmDialog(this,
            "Excluir definitivamente o usuario '" + usuarioSelecionado.getNome() + "'?",
            "Confirmar exclusao", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (conf != JOptionPane.YES_OPTION) return;
        try {
            service.excluir(usuarioSelecionado.getId(), idAdminLogado);
            JOptionPane.showMessageDialog(this, "Usuario excluido.", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            limpar();
            carregarTabela();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarTabela() {
        try {
            usuariosExibidos = service.listarTodos();
            table.setModel(getTableModel());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar usuarios:\n" + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpar() {
        usuarioSelecionado = null;
        nomeField.setText("");
        loginField.setText("");
        senhaField.setText("");
        perfilCombo.setSelectedIndex(0);
        table.clearSelection();
    }

}
