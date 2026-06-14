package br.edu.unialfa.service;

import br.edu.unialfa.dao.IEmpresaDAO;
import br.edu.unialfa.exception.PortalException;
import br.edu.unialfa.exception.ValidacaoException;
import br.edu.unialfa.model.Empresa;
import br.edu.unialfa.model.StatusEmpresa;

import java.util.List;

public class EmpresaService {

    private final IEmpresaDAO dao;

    public EmpresaService(IEmpresaDAO dao) {
        this.dao = dao;
    }

    public void salvar(Empresa empresa) throws PortalException {
        validar(empresa);
        if (empresa.getId() == 0) {
            empresa.setStatus(StatusEmpresa.PENDENTE);
            dao.inserir(empresa);
        } else {
            dao.atualizar(empresa);
        }
    }

    public void excluir(int id) throws PortalException {
        dao.excluir(id);
    }

    public Empresa consultar(int id) throws PortalException {
        return dao.buscarPorId(id);
    }

    public List<Empresa> listarTodas() throws PortalException {
        return dao.listar();
    }

    public List<Empresa> pesquisar(String termo) throws PortalException {
        return dao.buscarPorNomeOuCnpj(termo);
    }

    // Máquina de estados: PENDENTE → APROVADA
    public void aprovar(int id) throws PortalException {
        Empresa e = obterEmpresa(id);
        if (e.getStatus() == StatusEmpresa.APROVADA)
            throw new PortalException("A empresa ja esta aprovada.");
        if (e.getStatus() == StatusEmpresa.BLOQUEADA)
            throw new PortalException("Empresa bloqueada nao pode ser aprovada diretamente. Use 'Reativar'.");
        dao.atualizarStatus(id, StatusEmpresa.APROVADA);
    }

    // Máquina de estados: PENDENTE ou APROVADA → BLOQUEADA
    public void bloquear(int id) throws PortalException {
        Empresa e = obterEmpresa(id);
        if (e.getStatus() == StatusEmpresa.BLOQUEADA)
            throw new PortalException("A empresa ja esta bloqueada.");
        dao.atualizarStatus(id, StatusEmpresa.BLOQUEADA);
    }

    // Máquina de estados: BLOQUEADA → APROVADA
    public void reativar(int id) throws PortalException {
        Empresa e = obterEmpresa(id);
        if (e.getStatus() != StatusEmpresa.BLOQUEADA)
            throw new PortalException("Apenas empresas bloqueadas podem ser reativadas.");
        dao.atualizarStatus(id, StatusEmpresa.APROVADA);
    }

    private Empresa obterEmpresa(int id) throws PortalException {
        Empresa e = dao.buscarPorId(id);
        if (e == null) throw new PortalException("Empresa nao encontrada.");
        return e;
    }

    private void validar(Empresa empresa) throws ValidacaoException {
        if (empresa.getRazaoSocial() == null || empresa.getRazaoSocial().isBlank())
            throw new ValidacaoException("A razao social e obrigatoria.");
        if (empresa.getCnpj() == null || empresa.getCnpj().isBlank())
            throw new ValidacaoException("O CNPJ e obrigatorio.");
        if (empresa.getNomeFantasia() == null || empresa.getNomeFantasia().isBlank())
            throw new ValidacaoException("O nome fantasia e obrigatorio.");
        if (empresa.getEmail() == null || empresa.getEmail().isBlank())
            throw new ValidacaoException("O e-mail e obrigatorio.");
        if (!emailValido(empresa.getEmail()))
            throw new ValidacaoException("O e-mail informado e invalido.");
        if (empresa.getTelefone() == null || empresa.getTelefone().isBlank())
            throw new ValidacaoException("O telefone e obrigatorio.");
    }

    private boolean emailValido(String email) {
        return email.contains("@") && email.contains(".") && email.indexOf("@") < email.lastIndexOf(".");
    }
}
