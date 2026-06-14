package br.edu.unialfa.service;

import br.edu.unialfa.dao.IVagaDAO;
import br.edu.unialfa.exception.PortalException;
import br.edu.unialfa.exception.ValidacaoException;
import br.edu.unialfa.model.StatusVaga;
import br.edu.unialfa.model.Vaga;

import java.util.List;

public class VagaService {

    private final IVagaDAO dao;

    public VagaService(IVagaDAO dao) {
        this.dao = dao;
    }

    public void salvar(Vaga vaga) throws PortalException {
        validar(vaga);
        if (vaga.getId() == 0) dao.inserir(vaga);
        else dao.atualizar(vaga);
    }

    public void excluir(int id) throws PortalException {
        dao.excluir(id);
    }

    public List<Vaga> listarTodas() throws PortalException {
        return dao.listar();
    }

    public Vaga consultar(int id) throws PortalException {
        return dao.buscarPorId(id);
    }

    public List<Vaga> filtrarPorStatus(StatusVaga status) throws PortalException {
        return dao.filtrarPorStatus(status);
    }

    public List<Vaga> filtrarPorEmpresa(int empresaId) throws PortalException {
        return dao.filtrarPorEmpresa(empresaId);
    }

    private void validar(Vaga vaga) throws ValidacaoException {
        if (vaga.getTitulo() == null || vaga.getTitulo().isBlank())
            throw new ValidacaoException("O titulo da vaga e obrigatorio.");
        if (vaga.getEmpresa() == null)
            throw new ValidacaoException("A empresa e obrigatoria.");
        if (vaga.getDescricao() == null || vaga.getDescricao().isBlank())
            throw new ValidacaoException("A descricao da vaga e obrigatoria.");
        if (vaga.getRequisitos() == null || vaga.getRequisitos().isBlank())
            throw new ValidacaoException("Os requisitos da vaga sao obrigatorios.");
        if (vaga.getBolsa() == null)
            throw new ValidacaoException("O valor da bolsa e obrigatorio.");
        if (vaga.getModalidade() == null)
            throw new ValidacaoException("A modalidade da vaga e obrigatoria.");
    }
}
