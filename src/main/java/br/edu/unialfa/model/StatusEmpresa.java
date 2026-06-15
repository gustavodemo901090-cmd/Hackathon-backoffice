package br.edu.unialfa.model;

public enum StatusEmpresa {
    PENDENTE("Pendente"),
    APROVADA("Aprovada"),
    BLOQUEADA("Bloqueada");

    private final String descricao;

    StatusEmpresa(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
