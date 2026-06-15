package br.edu.unialfa.model;

public enum PerfilAcesso {
    ADMIN("Administrador"),
    COORDENADOR("Coordenador"),
    OPERADOR("Operador"),
    ALUNO("Aluno"),
    EMPRESA("Empresa");

    private final String descricao;

    PerfilAcesso(String descricao) {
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
