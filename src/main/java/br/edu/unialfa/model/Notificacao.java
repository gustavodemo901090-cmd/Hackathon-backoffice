package br.edu.unialfa.model;

public class Notificacao extends EntidadeBase {

    private Aluno aluno;
    private String titulo;
    private String mensagem;
    private boolean lida;

    public Notificacao() {
        this.lida = false;
    }

    public Notificacao(int id, Aluno aluno, String titulo, String mensagem, boolean lida) {
        super(id);
        this.aluno = aluno;
        this.titulo = titulo;
        this.mensagem = mensagem;
        this.lida = lida;
    }

    @Override
    public String toString() {
        return titulo;
    }

    public Aluno getAluno() { return aluno; }
    public void setAluno(Aluno aluno) { this.aluno = aluno; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }

    public boolean isLida() { return lida; }
    public void setLida(boolean lida) { this.lida = lida; }
}
