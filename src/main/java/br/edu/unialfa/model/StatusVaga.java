package br.edu.unialfa.model;

public enum StatusVaga {
    ATIVA("Ativa"),
    ENCERRADA("Encerrada");

    private final String descricao;

    StatusVaga(String descricao) {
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
