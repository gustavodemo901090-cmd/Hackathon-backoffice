package br.edu.unialfa.service;

import br.edu.unialfa.dao.IAlunoDAO;
import br.edu.unialfa.dao.IUsuarioDAO;
import br.edu.unialfa.exception.PortalException;
import br.edu.unialfa.exception.ValidacaoException;
import br.edu.unialfa.model.Aluno;
import br.edu.unialfa.model.PerfilAcesso;
import br.edu.unialfa.model.Usuario;
import br.edu.unialfa.util.SenhaUtil;

import java.util.List;

public class AlunoService {

    // Senha inicial gerada automaticamente — o aluno deve trocar via portal PHP
    private static final String SENHA_PADRAO = "aluno@123";

    private final IAlunoDAO   dao;
    private final IUsuarioDAO usuarioDAO;

    public AlunoService(IAlunoDAO dao, IUsuarioDAO usuarioDAO) {
        this.dao       = dao;
        this.usuarioDAO = usuarioDAO;
    }

    public void salvar(Aluno aluno) throws PortalException {
        validar(aluno);
        if (aluno.getId() == 0) {
            criarComUsuario(aluno);
        } else {
            dao.atualizar(aluno);
        }
    }

    private void criarComUsuario(Aluno aluno) throws PortalException {
        // Reutiliza usuário existente (aluno cadastrado via PHP) ou cria um novo
        String login = aluno.getEmail().length() <= 50
                ? aluno.getEmail()
                : aluno.getEmail().substring(0, 50);

        Usuario usuario = usuarioDAO.buscarPorLogin(login);
        if (usuario == null) {
            usuario = new Usuario();
            usuario.setNome(aluno.getNome());
            usuario.setLogin(login);
            usuario.setSenha(SenhaUtil.hash(SENHA_PADRAO));
            usuario.setPerfil(PerfilAcesso.ALUNO);
            usuario.setAtivo(true);
            usuarioDAO.inserir(usuario);
        }
        aluno.setUsuarioId(usuario.getId());
        dao.inserir(aluno);
    }

    public void excluir(int id) throws PortalException {
        dao.excluir(id);
    }

    public Aluno consultar(int id) throws PortalException {
        return dao.buscarPorId(id);
    }

    public List<Aluno> listarTodos() throws PortalException {
        return dao.listar();
    }

    public List<Aluno> pesquisar(String termo) throws PortalException {
        return dao.buscarPorNomeOuEmail(termo);
    }

    public void marcarApto(int id) throws PortalException {
        Aluno aluno = dao.buscarPorId(id);
        if (aluno == null) throw new PortalException("Aluno nao encontrado.");
        aluno.setAptoEstagio(true);
        dao.atualizar(aluno);
    }

    public void marcarInapto(int id) throws PortalException {
        Aluno aluno = dao.buscarPorId(id);
        if (aluno == null) throw new PortalException("Aluno nao encontrado.");
        aluno.setAptoEstagio(false);
        dao.atualizar(aluno);
    }

    private void validar(Aluno aluno) throws ValidacaoException {
        if (aluno.getNome() == null || aluno.getNome().isBlank())
            throw new ValidacaoException("O nome do aluno e obrigatorio.");
        if (aluno.getEmail() == null || aluno.getEmail().isBlank())
            throw new ValidacaoException("O e-mail do aluno e obrigatorio.");
        if (!emailValido(aluno.getEmail()))
            throw new ValidacaoException("O e-mail informado e invalido.");
        if (aluno.getCurso() == null || aluno.getCurso().isBlank())
            throw new ValidacaoException("O curso do aluno e obrigatorio.");
        if (aluno.getPeriodo() < 1 || aluno.getPeriodo() > 10)
            throw new ValidacaoException("O periodo deve estar entre 1 e 10.");
    }

    private boolean emailValido(String email) {
        return email.contains("@") && email.contains(".") && email.indexOf("@") < email.lastIndexOf(".");
    }
}
