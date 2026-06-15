package br.edu.unialfa.dao;

import br.edu.unialfa.exception.PortalException;
import br.edu.unialfa.model.StatusVaga;
import br.edu.unialfa.model.Vaga;

import java.util.List;

public interface IVagaDAO {
    void inserir(Vaga vaga) throws PortalException;
    void atualizar(Vaga vaga) throws PortalException;
    void excluir(int id) throws PortalException;
    Vaga buscarPorId(int id) throws PortalException;
    List<Vaga> listar() throws PortalException;
    List<Vaga> filtrarPorStatus(StatusVaga status) throws PortalException;
    List<Vaga> filtrarPorEmpresa(int empresaId) throws PortalException;
}
