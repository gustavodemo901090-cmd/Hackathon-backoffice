package br.edu.unialfa.model;

public class Aluno extends Pessoa {

    private String telefone;
    private String curso;
    private int periodo;
    private boolean aptoEstagio;
    private Integer usuarioId;

    public Aluno() {}

    public Aluno(int id, String nome, String email, String telefone,
                 String curso, int periodo, boolean aptoEstagio, Integer usuarioId) {
        super(id, nome, email);
        this.telefone = telefone;
        this.curso = curso;
        this.periodo = periodo;
        this.aptoEstagio = aptoEstagio;
        this.usuarioId = usuarioId;
    }

    @Override
    public String toString() {
        return getNome();
    }

    public String getTelefone() {
        return telefone;
    }
    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public Integer getUsuarioId() {
        return usuarioId;
    }
    public void setUsuarioId(Integer usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getCurso() {
        return curso;
    }
    public void setCurso(String curso) {
        this.curso = curso;
    }

    public int getPeriodo() {
        return periodo;
    }
    public void setPeriodo(int periodo) {
        this.periodo = periodo;
    }

    public boolean isAptoEstagio() {
        return aptoEstagio;
    }
    public void setAptoEstagio(boolean aptoEstagio) {
        this.aptoEstagio = aptoEstagio;
    }
}
