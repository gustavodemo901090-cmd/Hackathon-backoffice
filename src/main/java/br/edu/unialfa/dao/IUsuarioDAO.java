package br.edu.unialfa.dao;

import br.edu.unialfa.exception.PortalException;
import br.edu.unialfa.model.Usuario;

import java.util.List;

public interface IUsuarioDAO {
    Usuario autenticar(String login, String senha) throws PortalException;
    Usuario buscarPorLogin(String login) throws PortalException;
    void inserir(Usuario usuario) throws PortalException;
    void atualizar(Usuario usuario) throws PortalException;
    void excluir(int id) throws PortalException;
    Usuario buscarPorId(int id) throws PortalException;
    List<Usuario> listar() throws PortalException;
    void atualizarAtivo(int id, boolean ativo) throws PortalException;
    void atualizarSenha(int id, String novaSenha) throws PortalException;
}
