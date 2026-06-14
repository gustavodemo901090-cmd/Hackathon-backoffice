package br.edu.unialfa.dao;

import br.edu.unialfa.exception.PortalException;
import br.edu.unialfa.model.Candidatura;
import br.edu.unialfa.model.StatusCandidatura;

import java.util.List;

public interface ICandidaturaDAO {
    void inserir(Candidatura candidatura) throws PortalException;
    void atualizar(Candidatura candidatura) throws PortalException;
    void excluir(int id) throws PortalException;
    Candidatura buscarPorId(int id) throws PortalException;
    List<Candidatura> listar() throws PortalException;
    void atualizarStatus(int id, StatusCandidatura status) throws PortalException;
    List<Candidatura> filtrarPorStatus(StatusCandidatura status) throws PortalException;
}
