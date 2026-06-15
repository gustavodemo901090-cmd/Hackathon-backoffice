package br.edu.unialfa.dao;

import br.edu.unialfa.exception.PortalException;
import br.edu.unialfa.model.Aluno;

import java.util.List;

public interface IAlunoDAO {
    void inserir(Aluno aluno) throws PortalException;
    void atualizar(Aluno aluno) throws PortalException;
    void excluir(int id) throws PortalException;
    Aluno buscarPorId(int id) throws PortalException;
    List<Aluno> listar() throws PortalException;
    List<Aluno> buscarPorNomeOuEmail(String termo) throws PortalException;
}
