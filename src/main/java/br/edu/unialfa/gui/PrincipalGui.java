package br.edu.unialfa.gui;

import br.edu.unialfa.dao.AlunoDAO;
import br.edu.unialfa.dao.CandidaturaDAO;
import br.edu.unialfa.dao.EmpresaDAO;
import br.edu.unialfa.dao.UsuarioDAO;
import br.edu.unialfa.dao.VagaDAO;
import br.edu.unialfa.exception.PortalException;
import br.edu.unialfa.model.PerfilAcesso;
import br.edu.unialfa.model.StatusVaga;
import br.edu.unialfa.model.Usuario;
import br.edu.unialfa.service.*;
import br.edu.unialfa.util.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PrincipalGui extends JFrame {

    private final Usuario usuarioLogado;

    private JMenuBar menuBar = new JMenuBar();

    private JMenu menuCadastros    = new JMenu("Cadastros");
    private JMenu menuRelatorios   = new JMenu("Relatorios");
    private JMenu menuAdmin        = new JMenu("Administracao");
    private JMenu menuArquivo      = new JMenu("Arquivo");

    private JMenuItem itemAlunos       = new JMenuItem("Alunos");
    private JMenuItem itemEmpresas     = new JMenuItem("Empresas");
    private JMenuItem itemVagas        = new JMenuItem("Vagas");
    private JMenuItem itemCandidaturas = new JMenuItem("Candidaturas");

    private JMenuItem itemRelEmpresas     = new JMenuItem("Relatorio de Empresas");
    private JMenuItem itemRelAlunos       = new JMenuItem("Relatorio de Alunos");
    private JMenuItem itemRelVagas        = new JMenuItem("Relatorio de Vagas");
    private JMenuItem itemRelCandidaturas = new JMenuItem("Relatorio de Candidaturas");

    private JMenuItem itemGerenciarUsuarios = new JMenuItem("Gerenciar Usuarios");

    private JMenuItem itemSair  = new JMenuItem("Sair");
    private JMenuItem itemSobre = new JMenuItem("Sobre");

    public PrincipalGui(Usuario usuarioLogado) {
        this.usuarioLogado = usuarioLogado;

        setTitle("Portal de Estagios - UniALFA | " +
                 usuarioLogado.getNome() + " [" + usuarioLogado.getPerfil().getDescricao() + "]");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(700, 450);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(500, 350));

        construirMenu();
        construirCentro();
    }

    private void construirMenu() {
        aplicarPermissoesMenu();

        itemAlunos.addActionListener(this::abrirAlunos);
        itemEmpresas.addActionListener(this::abrirEmpresas);
        itemVagas.addActionListener(this::abrirVagas);
        itemCandidaturas.addActionListener(this::abrirCandidaturas);

        menuCadastros.add(itemAlunos);
        menuCadastros.add(itemEmpresas);
        menuCadastros.add(itemVagas);
        menuCadastros.add(itemCandidaturas);

        itemRelEmpresas.addActionListener(e     -> gerarRelatorio("empresas"));
        itemRelAlunos.addActionListener(e       -> gerarRelatorio("alunos"));
        itemRelVagas.addActionListener(e        -> gerarRelatorio("vagas"));
        itemRelCandidaturas.addActionListener(e -> gerarRelatorio("candidaturas"));

        menuRelatorios.add(itemRelEmpresas);
        menuRelatorios.add(itemRelAlunos);
        menuRelatorios.add(itemRelVagas);
        menuRelatorios.add(itemRelCandidaturas);

        itemGerenciarUsuarios.addActionListener(this::abrirGerenciarUsuarios);
        menuAdmin.add(itemGerenciarUsuarios);

        itemSair.addActionListener(e -> {
            int r = JOptionPane.showConfirmDialog(this, "Deseja sair do sistema?", "Confirmar",
                JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) System.exit(0);
        });
        itemSobre.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "Portal de Estagios UniALFA\nVersao 2.0\n\nSistema de Back Office para gestao de estagios universitarios.",
            "Sobre", JOptionPane.INFORMATION_MESSAGE));

        menuArquivo.add(itemSobre);
        menuArquivo.addSeparator();
        menuArquivo.add(itemSair);

        menuBar.add(menuCadastros);
        menuBar.add(menuRelatorios);
        if (usuarioLogado.getPerfil() == PerfilAcesso.ADMIN) {
            menuBar.add(menuAdmin);
        }
        menuBar.add(menuArquivo);
        setJMenuBar(menuBar);
    }

    private void aplicarPermissoesMenu() {
        PerfilAcesso perfil = usuarioLogado.getPerfil();

        // OPERADOR: somente Alunos e Vagas; sem acesso a Empresas e Candidaturas
        if (perfil == PerfilAcesso.OPERADOR) {
            itemEmpresas.setEnabled(false);
            itemEmpresas.setToolTipText("Acesso restrito ao Coordenador e Administrador.");
            itemCandidaturas.setEnabled(false);
            itemCandidaturas.setToolTipText("Acesso restrito ao Coordenador e Administrador.");
            menuRelatorios.setEnabled(false);
            menuRelatorios.setToolTipText("Acesso restrito ao Coordenador e Administrador.");
        }
    }

    private void construirCentro() {
        JPanel centro = new JPanel(new GridBagLayout());
        centro.setBackground(new Color(240, 245, 255));

        JLabel titulo = new JLabel("Portal de Estagios UniALFA", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setForeground(new Color(25, 70, 140));

        JLabel sub = new JLabel("Utilize o menu Cadastros para gerenciar os registros do sistema.", SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sub.setForeground(Color.GRAY);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0; gbc.insets = new Insets(10, 10, 6, 10);
        centro.add(titulo, gbc);
        gbc.gridy = 1;
        centro.add(sub, gbc);

        add(centro, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBackground(new Color(230, 235, 245));
        rodape.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(180, 190, 210)));

        JLabel labelUsuario = new JLabel("  Logado como: " + usuarioLogado.getNome() +
                                         " (" + usuarioLogado.getPerfil().getDescricao() + ")");
        labelUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        labelUsuario.setForeground(new Color(25, 70, 140));

        JLabel labelSistema = new JLabel("UniALFA 2026  |  Sistema de Gestao de Estagios  ");
        labelSistema.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        labelSistema.setForeground(Color.GRAY);

        rodape.add(labelUsuario, BorderLayout.WEST);
        rodape.add(labelSistema, BorderLayout.EAST);
        add(rodape, BorderLayout.SOUTH);
    }

    // --- referências das janelas abertas (evita abrir duplicatas) ---

    private AlunoGui       janelaAlunos;
    private EmpresaGui     janelaEmpresas;
    private VagaGui        janelaVagas;
    private CandidaturaGui janelaCandidaturas;
    private UsuarioGui     janelaUsuarios;

    // --- fábrica de DAOs e Services (composição root — DIP) ---

    private AlunoService novoAlunoService() {
        return new AlunoService(new AlunoDAO(), new UsuarioDAO());
    }

    private EmpresaService novoEmpresaService() {
        return new EmpresaService(new EmpresaDAO());
    }

    private VagaService novoVagaService() {
        return new VagaService(new VagaDAO());
    }

    private CandidaturaService novoCandidaturaService() {
        return new CandidaturaService(new CandidaturaDAO());
    }

    private UsuarioService novoUsuarioService() {
        return new UsuarioService(new UsuarioDAO());
    }

    // --- controle de janela única: traz ao foco se já aberta, cria se não existir ---

    private boolean janelaAtiva(JFrame janela) {
        return janela != null && janela.isDisplayable();
    }

    // --- abrir telas ---

    private void abrirAlunos(ActionEvent e) {
        if (janelaAtiva(janelaAlunos)) {
            janelaAlunos.toFront();
        } else {
            janelaAlunos = new AlunoGui(novoAlunoService());
            janelaAlunos.setVisible(true);
        }
    }

    private void abrirEmpresas(ActionEvent e) {
        if (janelaAtiva(janelaEmpresas)) {
            janelaEmpresas.toFront();
        } else {
            janelaEmpresas = new EmpresaGui(novoEmpresaService());
            janelaEmpresas.setVisible(true);
        }
    }

    private void abrirVagas(ActionEvent e) {
        if (janelaAtiva(janelaVagas)) {
            janelaVagas.toFront();
        } else {
            janelaVagas = new VagaGui(novoVagaService());
            janelaVagas.setVisible(true);
        }
    }

    private void abrirCandidaturas(ActionEvent e) {
        if (janelaAtiva(janelaCandidaturas)) {
            janelaCandidaturas.toFront();
        } else {
            janelaCandidaturas = new CandidaturaGui(novoCandidaturaService(), novoAlunoService(), novoVagaService());
            janelaCandidaturas.setVisible(true);
        }
    }

    private void abrirGerenciarUsuarios(ActionEvent e) {
        if (janelaAtiva(janelaUsuarios)) {
            janelaUsuarios.toFront();
        } else {
            janelaUsuarios = new UsuarioGui(novoUsuarioService(), usuarioLogado.getId());
            janelaUsuarios.setVisible(true);
        }
    }

    // --- relatórios usando interface Relatorio (OCP) ---

    private void gerarRelatorio(String tipo) {
        // 1. Selecionar formato
        String[] opcoes = {"TXT", "PDF", "CSV"};
        int escolha = JOptionPane.showOptionDialog(this,
                "Selecione o formato do relatorio:", "Formato do Relatorio",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, opcoes, opcoes[0]);
        if (escolha < 0) return;
        String formato = opcoes[escolha].toLowerCase();

        // 2. Definir nome sugerido e abrir seletor de arquivo
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Salvar relatorio");
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String nomeBase = tipo.equals("vagas") ? "vagas_disponiveis" : tipo;
        fc.setSelectedFile(new File("relatorio_" + nomeBase + "_" + ts + "." + formato));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File destino = fc.getSelectedFile();

        // 3. Gerar usando a implementação correta (OCP + polimorfismo)
        try {
            Relatorio relatorio = criarRelatorio(tipo, formato);
            relatorio.gerar(destino);
            JOptionPane.showMessageDialog(this,
                    "Relatorio gerado com sucesso!\n" + destino.getAbsolutePath(),
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao gerar relatorio:\n" + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Relatorio criarRelatorio(String tipo, String formato) throws PortalException {
        return switch (formato) {
            case "txt" -> switch (tipo) {
                case "empresas"     -> new RelatorioEmpresas(novoEmpresaService().listarTodas());
                case "alunos"       -> new RelatorioAlunos(novoAlunoService().listarTodos());
                case "vagas"        -> new RelatorioVagas(novoVagaService().filtrarPorStatus(StatusVaga.ATIVA));
                case "candidaturas" -> new RelatorioCandidaturas(novoCandidaturaService().listarTodas());
                default             -> throw new PortalException("Tipo desconhecido: " + tipo);
            };
            case "pdf" -> switch (tipo) {
                case "empresas"     -> new RelatorioEmpresasPDF(novoEmpresaService().listarTodas());
                case "alunos"       -> new RelatorioAlunosPDF(novoAlunoService().listarTodos());
                case "vagas"        -> new RelatorioVagasPDF(novoVagaService().filtrarPorStatus(StatusVaga.ATIVA));
                case "candidaturas" -> new RelatorioCandidaturasPDF(novoCandidaturaService().listarTodas());
                default             -> throw new PortalException("Tipo desconhecido: " + tipo);
            };
            case "csv" -> switch (tipo) {
                case "empresas"     -> new RelatorioEmpresasCSV(novoEmpresaService().listarTodas());
                case "alunos"       -> new RelatorioAlunosCSV(novoAlunoService().listarTodos());
                case "vagas"        -> new RelatorioVagasCSV(novoVagaService().filtrarPorStatus(StatusVaga.ATIVA));
                case "candidaturas" -> new RelatorioCandidaturasCSV(novoCandidaturaService().listarTodas());
                default             -> throw new PortalException("Tipo desconhecido: " + tipo);
            };
            default -> throw new PortalException("Formato desconhecido: " + formato);
        };
    }
}
