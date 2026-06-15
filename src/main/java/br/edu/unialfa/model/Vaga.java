package br.edu.unialfa.model;

import java.math.BigDecimal;

public class Vaga extends EntidadeBase {

    private String titulo;
    private String descricao;
    private String requisitos;
    private String area;
    private String local;
    private String cargaHoraria;
    private String atividades;
    private BigDecimal bolsa;
    private ModalidadeVaga modalidade;
    private StatusVaga status;
    private Empresa empresa;

    public Vaga() {
        this.status = StatusVaga.ATIVA;
    }

    public Vaga(int id, String titulo, String descricao, String requisitos,
                BigDecimal bolsa, ModalidadeVaga modalidade, StatusVaga status, Empresa empresa) {
        super(id);
        this.titulo = titulo;
        this.descricao = descricao;
        this.requisitos = requisitos;
        this.bolsa = bolsa;
        this.modalidade = modalidade;
        this.status = status;
        this.empresa = empresa;
    }

    @Override
    public String toString() {
        return getId() + " - " + titulo;
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getRequisitos() { return requisitos; }
    public void setRequisitos(String requisitos) { this.requisitos = requisitos; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public String getLocal() { return local; }
    public void setLocal(String local) { this.local = local; }

    public String getCargaHoraria() { return cargaHoraria; }
    public void setCargaHoraria(String cargaHoraria) { this.cargaHoraria = cargaHoraria; }

    public String getAtividades() { return atividades; }
    public void setAtividades(String atividades) { this.atividades = atividades; }

    public BigDecimal getBolsa() { return bolsa; }
    public void setBolsa(BigDecimal bolsa) { this.bolsa = bolsa; }

    public ModalidadeVaga getModalidade() { return modalidade; }
    public void setModalidade(ModalidadeVaga modalidade) { this.modalidade = modalidade; }

    public StatusVaga getStatus() { return status; }
    public void setStatus(StatusVaga status) { this.status = status; }

    public Empresa getEmpresa() { return empresa; }
    public void setEmpresa(Empresa empresa) { this.empresa = empresa; }
}
