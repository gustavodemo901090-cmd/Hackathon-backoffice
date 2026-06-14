package br.edu.unialfa.service;

import br.edu.unialfa.dao.ICandidaturaDAO;
import br.edu.unialfa.exception.PortalException;
import br.edu.unialfa.exception.ValidacaoException;
import br.edu.unialfa.model.Candidatura;
import br.edu.unialfa.model.StatusCandidatura;

import java.util.List;

public class CandidaturaService {

    private final ICandidaturaDAO dao;

    public CandidaturaService(ICandidaturaDAO dao) {
        this.dao = dao;
    }

    public void salvar(Candidatura candidatura) throws PortalException {
        validar(candidatura);
        if (candidatura.getId() == 0) dao.inserir(candidatura);
        else dao.atualizar(candidatura);
    }

    public void excluir(int id) throws PortalException {
        dao.excluir(id);
    }

    public List<Candidatura> listarTodas() throws PortalException {
        return dao.listar();
    }

    public Candidatura consultar(int id) throws PortalException {
        return dao.buscarPorId(id);
    }

    public List<Candidatura> filtrarPorStatus(StatusCandidatura status) throws PortalException {
        return dao.filtrarPorStatus(status);
    }

    // PENDENTE → EM_ANALISE
    public void colocarEmAnalise(int id) throws PortalException {
        Candidatura c = obterCandidatura(id);
        if (c.getStatus() != StatusCandidatura.PENDENTE)
            throw new PortalException("Apenas candidaturas PENDENTES podem ser colocadas em analise.");
        dao.atualizarStatus(id, StatusCandidatura.EM_ANALISE);
    }

    // EM_ANALISE → APROVADA
    public void aprovar(int id) throws PortalException {
        Candidatura c = obterCandidatura(id);
        if (c.getStatus() != StatusCandidatura.EM_ANALISE)
            throw new PortalException("Apenas candidaturas EM ANALISE podem ser aprovadas.");
        dao.atualizarStatus(id, StatusCandidatura.APROVADA);
    }

    // EM_ANALISE → REPROVADA
    public void reprovar(int id) throws PortalException {
        Candidatura c = obterCandidatura(id);
        if (c.getStatus() != StatusCandidatura.EM_ANALISE)
            throw new PortalException("Apenas candidaturas EM ANALISE podem ser reprovadas.");
        dao.atualizarStatus(id, StatusCandidatura.REPROVADA);
    }

    // Dispatcher centralizado — chama o método correto conforme o status desejado
    public void alterarStatus(int id, StatusCandidatura novoStatus) throws PortalException {
        switch (novoStatus) {
            case EM_ANALISE -> colocarEmAnalise(id);
            case APROVADA   -> aprovar(id);
            case REPROVADA  -> reprovar(id);
            default -> throw new PortalException("Transicao de status invalida.");
        }
    }

    private Candidatura obterCandidatura(int id) throws PortalException {
        Candidatura c = dao.buscarPorId(id);
        if (c == null) throw new PortalException("Candidatura nao encontrada.");
        return c;
    }

    private void validar(Candidatura candidatura) throws ValidacaoException {
        if (candidatura.getAluno() == null)
            throw new ValidacaoException("O aluno e obrigatorio.");
        if (candidatura.getVaga() == null)
            throw new ValidacaoException("A vaga e obrigatoria.");
    }
}
