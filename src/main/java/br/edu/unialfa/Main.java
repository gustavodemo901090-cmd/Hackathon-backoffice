package br.edu.unialfa;

import br.edu.unialfa.dao.UsuarioDAO;
import br.edu.unialfa.gui.LoginGui;
import br.edu.unialfa.service.UsuarioService;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.out.println("Nao foi possivel aplicar o tema do sistema.");
            }
            // Composição raiz: dependências criadas aqui e injetadas via construtor
            UsuarioService usuarioService = new UsuarioService(new UsuarioDAO());
            new LoginGui(usuarioService).setVisible(true);
        });
    }
}
