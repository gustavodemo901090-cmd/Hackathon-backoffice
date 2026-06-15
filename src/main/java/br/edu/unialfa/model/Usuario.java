package br.edu.unialfa.model;

public class Usuario extends EntidadeBase {

    private String nome;
    private String login;
    private String senha;
    private PerfilAcesso perfil;
    private boolean ativo;

    public Usuario() {
        this.ativo = true;
    }

    public Usuario(int id, String nome, String login, String senha, PerfilAcesso perfil, boolean ativo) {
        super(id);
        this.nome  = nome;
        this.login = login;
        this.senha = senha;
        this.perfil = perfil;
        this.ativo = ativo;
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public PerfilAcesso getPerfil() { return perfil; }
    public void setPerfil(PerfilAcesso perfil) { this.perfil = perfil; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    @Override
    public String toString() {
        return nome + " (" + (perfil != null ? perfil.getDescricao() : "?") + ")";
    }
}
