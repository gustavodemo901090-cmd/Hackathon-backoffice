package br.edu.unialfa.model;

import java.time.Instant;

public class Candidatura extends EntidadeBase {

    private Aluno aluno;
    private Vaga vaga;
    private Instant dataCandidatura;
    private StatusCandidatura status;
    private String observacao;

    public Candidatura() {
        this.dataCandidatura = Instant.now();
        this.status = StatusCandidatura.PENDENTE;
    }

    public Candidatura(int id, Aluno aluno, Vaga vaga,
                       Instant dataCandidatura, StatusCandidatura status, String observacao) {
        super(id);
        this.aluno = aluno;
        this.vaga = vaga;
        this.dataCandidatura = dataCandidatura;
        this.status = status;
        this.observacao = observacao;
    }

    @Override
    public String toString() {
        String nomeAluno = aluno != null ? aluno.getNome() : "N/A";
        String tituloVaga = vaga != null ? vaga.getTitulo() : "N/A";
        return getId() + " - " + nomeAluno + " / " + tituloVaga;
    }

    public Aluno getAluno() {
        return aluno;
    }
    public void setAluno(Aluno aluno) {
        this.aluno = aluno;
    }

    public Vaga getVaga() {
        return vaga;
    }
    public void setVaga(Vaga vaga) {
        this.vaga = vaga;
    }

    public Instant getDataCandidatura() {
        return dataCandidatura;
    }
    public void setDataCandidatura(Instant dataCandidatura) {
        this.dataCandidatura = dataCandidatura;
    }

    public StatusCandidatura getStatus() {
        return status;
    }
    public void setStatus(StatusCandidatura status) {
        this.status = status;
    }

    public String getObservacao() {
        return observacao;
    }
    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }
}
