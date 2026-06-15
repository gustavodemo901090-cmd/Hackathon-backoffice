package br.edu.unialfa.gui;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.Insets;

public interface PainelDefault {

    default void painelAdd(JPanel painel, Component component, int coluna, int linha) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx   = coluna;
        gbc.gridy   = linha;
        gbc.fill    = GridBagConstraints.HORIZONTAL;
        gbc.insets  = new Insets(4, 8, 4, 8);
        gbc.weightx = coluna == 0 ? 0.0 : 1.0;
        gbc.anchor  = GridBagConstraints.WEST;
        painel.add(component, gbc);
    }

    default void estilizarBotao(JButton botao, Color cor) {
        botao.setBackground(cor);
        botao.setForeground(Color.WHITE);
        botao.setOpaque(true);
        botao.setBorderPainted(false);
        botao.setFocusPainted(false);
    }

    default void configurarTabela(JTable tabela) {
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(24);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.setAutoCreateRowSorter(true);
        tabela.setFillsViewportHeight(true);
    }
}
