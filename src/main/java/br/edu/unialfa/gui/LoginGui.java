package br.edu.unialfa.gui;

import br.edu.unialfa.exception.PortalException;
import br.edu.unialfa.model.Usuario;
import br.edu.unialfa.service.UsuarioService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class LoginGui extends JFrame implements PainelDefault {

    private final UsuarioService service;

    private JLabel labelTitulo = new JLabel("Portal de Estagios UniALFA", SwingConstants.CENTER);
    private JLabel labelSub    = new JLabel("Back Office Institucional", SwingConstants.CENTER);
    private JLabel labelLogin  = new JLabel("Usuario:");
    private JLabel labelSenha  = new JLabel("Senha:");

    private JTextField    campoLogin = new JTextField(20);
    private JPasswordField campoSenha = new JPasswordField(20);
    private JButton botaoEntrar = new JButton("Entrar");

    public LoginGui(UsuarioService service) {
        this.service = service;

        setTitle("Login - Portal de Estagios UniALFA");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        construirLayout();

        botaoEntrar.addActionListener(this::entrar);
        campoSenha.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) entrar(null);
            }
        });
    }

    private void construirLayout() {
        JPanel painelPrincipal = new JPanel(new BorderLayout(10, 10));
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        painelPrincipal.setBackground(new Color(240, 245, 255));

        labelTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        labelTitulo.setForeground(new Color(25, 70, 140));
        labelSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        labelSub.setForeground(Color.GRAY);

        JPanel painelTopo = new JPanel(new GridLayout(2, 1, 0, 4));
        painelTopo.setBackground(new Color(240, 245, 255));
        painelTopo.add(labelTitulo);
        painelTopo.add(labelSub);

        JPanel painelForm = new JPanel(new GridBagLayout());
        painelForm.setBackground(new Color(240, 245, 255));

        painelAdd(painelForm, labelLogin, 0, 0);
        painelAdd(painelForm, campoLogin, 1, 0);
        painelAdd(painelForm, labelSenha, 0, 1);
        painelAdd(painelForm, campoSenha, 1, 1);

        botaoEntrar.setBackground(new Color(25, 100, 180));
        botaoEntrar.setForeground(Color.WHITE);
        botaoEntrar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        botaoEntrar.setPreferredSize(new Dimension(120, 32));
        botaoEntrar.setOpaque(true);
        botaoEntrar.setBorderPainted(false);
        botaoEntrar.setFocusPainted(false);

        JPanel painelBotao = new JPanel(new FlowLayout(FlowLayout.CENTER));
        painelBotao.setBackground(new Color(240, 245, 255));
        painelBotao.add(botaoEntrar);

        painelPrincipal.add(painelTopo, BorderLayout.NORTH);
        painelPrincipal.add(painelForm, BorderLayout.CENTER);
        painelPrincipal.add(painelBotao, BorderLayout.SOUTH);

        getContentPane().add(painelPrincipal);
    }

    private void entrar(ActionEvent event) {
        String login = campoLogin.getText();
        String senha = new String(campoSenha.getPassword());

        try {
            Usuario usuario = service.autenticar(login, senha);
            new PrincipalGui(usuario).setVisible(true);
            dispose();
        } catch (PortalException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Acesso negado",
                    JOptionPane.ERROR_MESSAGE);
            campoSenha.setText("");
            campoSenha.requestFocus();
        }
    }
}
