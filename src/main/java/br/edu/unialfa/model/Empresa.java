package br.edu.unialfa.model;

public class Empresa extends EntidadeBase {

    private String razaoSocial;
    private String nomeFantasia;
    private String cnpj;
    private String email;
    private String telefone;
    private StatusEmpresa status;
    private Integer usuarioId;

    public Empresa() {
        super();
        this.status = StatusEmpresa.PENDENTE;
    }

    public Empresa(int id, String razaoSocial, String nomeFantasia, String cnpj,
                   String email, String telefone, StatusEmpresa status, Integer usuarioId) {
        super(id);
        this.razaoSocial = razaoSocial;
        this.nomeFantasia = nomeFantasia;
        this.cnpj = cnpj;
        this.email = email;
        this.telefone = telefone;
        this.status = status;
        this.usuarioId = usuarioId;
    }

    @Override
    public String toString() {
        return razaoSocial;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }
    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = razaoSocial;
    }

    public String getNomeFantasia() {
        return nomeFantasia;
    }
    public void setNomeFantasia(String nomeFantasia) {
        this.nomeFantasia = nomeFantasia;
    }

    public String getCnpj() {
        return cnpj;
    }
    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }
    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public StatusEmpresa getStatus() {
        return status;
    }
    public void setStatus(StatusEmpresa status) {
        this.status = status;
    }

    public Integer getUsuarioId() {
        return usuarioId;
    }
    public void setUsuarioId(Integer usuarioId) {
        this.usuarioId = usuarioId;
    }
}
