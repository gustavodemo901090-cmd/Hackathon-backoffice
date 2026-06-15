package br.edu.unialfa.dao;

import br.edu.unialfa.exception.PortalException;
import br.edu.unialfa.model.Empresa;
import br.edu.unialfa.model.StatusEmpresa;

import java.util.List;

public interface IEmpresaDAO {
    void inserir(Empresa empresa) throws PortalException;
    void atualizar(Empresa empresa) throws PortalException;
    void excluir(int id) throws PortalException;
    Empresa buscarPorId(int id) throws PortalException;
    List<Empresa> listar() throws PortalException;
    List<Empresa> buscarPorNomeOuCnpj(String termo) throws PortalException;
    void atualizarStatus(int id, StatusEmpresa status) throws PortalException;
}
