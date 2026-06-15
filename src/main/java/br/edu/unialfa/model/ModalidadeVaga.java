package br.edu.unialfa.model;

public enum ModalidadeVaga {
    PRESENCIAL("Presencial"),
    REMOTO("Remoto"),
    HIBRIDO("Hibrido");

    private final String descricao;

    ModalidadeVaga(String descricao) {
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
