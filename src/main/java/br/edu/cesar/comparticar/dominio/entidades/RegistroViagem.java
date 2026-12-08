package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class RegistroViagem extends Entidade {
    private Long grupo;
    private int versao;
    private String estado = "";
    private boolean realizada;
    private LocalDateTime prazo;
    private Long anterior;
    private Long autor;
    private String motivo = "";
    private Long administrador;
    private String decisao = "";
    private String evidencia = "";
    public Long getGrupo() { return grupo; }
    public void setGrupo(Long grupo) { this.grupo = grupo; }
    public int getVersao() { return versao; }
    public void setVersao(int versao) { this.versao = versao; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public boolean getRealizada() { return realizada; }
    public void setRealizada(boolean realizada) { this.realizada = realizada; }
    public LocalDateTime getPrazo() { return prazo; }
    public void setPrazo(LocalDateTime prazo) { this.prazo = prazo; }
    public Long getAnterior() { return anterior; }
    public void setAnterior(Long anterior) { this.anterior = anterior; }
    public Long getAutor() { return autor; }
    public void setAutor(Long autor) { this.autor = autor; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public Long getAdministrador() { return administrador; }
    public void setAdministrador(Long administrador) { this.administrador = administrador; }
    public String getDecisao() { return decisao; }
    public void setDecisao(String decisao) { this.decisao = decisao; }
    public String getEvidencia() { return evidencia; }
    public void setEvidencia(String evidencia) { this.evidencia = evidencia; }
}
