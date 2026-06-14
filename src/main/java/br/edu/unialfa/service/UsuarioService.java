package br.edu.unialfa.service;

import br.edu.unialfa.dao.IUsuarioDAO;
import br.edu.unialfa.exception.PortalException;
import br.edu.unialfa.exception.ValidacaoException;
import br.edu.unialfa.model.Usuario;
import br.edu.unialfa.util.SenhaUtil;

import java.util.List;

public class UsuarioService {

    private final IUsuarioDAO dao;

    public UsuarioService(IUsuarioDAO dao) {
        this.dao = dao;
    }

    public Usuario autenticar(String login, String senha) throws PortalException {
        if (login == null || login.isBlank())
            throw new ValidacaoException("O login e obrigatorio.");
        if (senha == null || senha.isBlank())
            throw new ValidacaoException("A senha e obrigatoria.");

        // UsuarioDAO.autenticar já verifica o hash internamente
        Usuario usuario = dao.autenticar(login.trim(), senha);
        if (usuario == null)
            throw new PortalException("Usuario ou senha invalidos, ou usuario inativo.");
        return usuario;
    }

    public void salvar(Usuario usuario, String senhaNova) throws PortalException {
        validarDados(usuario);
        if (usuario.getId() == 0) {
            if (senhaNova == null || senhaNova.isBlank())
                throw new ValidacaoException("A senha e obrigatoria para novos usuarios.");
            if (senhaNova.length() < 4)
                throw new ValidacaoException("A senha deve ter pelo menos 4 caracteres.");

            // Armazena o hash, nunca a senha em texto puro
            usuario.setSenha(SenhaUtil.hash(senhaNova));
            usuario.setAtivo(true);
            dao.inserir(usuario);
        } else {
            dao.atualizar(usuario);
            if (senhaNova != null && !senhaNova.isBlank()) {
                if (senhaNova.length() < 4)
                    throw new ValidacaoException("A senha deve ter pelo menos 4 caracteres.");
                dao.atualizarSenha(usuario.getId(), SenhaUtil.hash(senhaNova));
            }
        }
    }

    public void excluir(int id, int idAdminLogado) throws PortalException {
        if (id == idAdminLogado)
            throw new PortalException("Voce nao pode excluir sua propria conta.");
        dao.excluir(id);
    }

    public void ativar(int id) throws PortalException {
        obterUsuario(id);
        dao.atualizarAtivo(id, true);
    }

    public void desativar(int id, int idAdminLogado) throws PortalException {
        if (id == idAdminLogado)
            throw new PortalException("Voce nao pode desativar sua propria conta.");
        dao.atualizarAtivo(id, false);
    }

    public void redefinirSenha(int id, String novaSenha) throws PortalException {
        if (novaSenha == null || novaSenha.isBlank())
            throw new ValidacaoException("A nova senha nao pode ser vazia.");
        if (novaSenha.length() < 4)
            throw new ValidacaoException("A senha deve ter pelo menos 4 caracteres.");
        obterUsuario(id);
        dao.atualizarSenha(id, SenhaUtil.hash(novaSenha));
    }

    public List<Usuario> listarTodos() throws PortalException {
        return dao.listar();
    }

    public Usuario consultar(int id) throws PortalException {
        return obterUsuario(id);
    }

    private Usuario obterUsuario(int id) throws PortalException {
        Usuario u = dao.buscarPorId(id);
        if (u == null) throw new PortalException("Usuario nao encontrado.");
        return u;
    }

    private void validarDados(Usuario usuario) throws ValidacaoException {
        if (usuario.getNome() == null || usuario.getNome().isBlank())
            throw new ValidacaoException("O nome e obrigatorio.");
        if (usuario.getLogin() == null || usuario.getLogin().isBlank())
            throw new ValidacaoException("O login e obrigatorio.");
        if (usuario.getLogin().length() < 3)
            throw new ValidacaoException("O login deve ter pelo menos 3 caracteres.");
        if (usuario.getPerfil() == null)
            throw new ValidacaoException("O perfil de acesso e obrigatorio.");
    }
}
