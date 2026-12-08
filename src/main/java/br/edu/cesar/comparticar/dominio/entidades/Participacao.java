package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class Participacao extends Entidade {
    private Long origem;
    private Integer ordemEmbarque;
    public Integer getOrdemEmbarque() { return ordemEmbarque; }
    public void setOrdemEmbarque(Integer valor) { ordemEmbarque=valor; }
    private Long destino;
    public Long getOrigem(){return origem;}
    public void setOrigem(Long origem){this.origem=origem;}
    public Long getDestino(){return destino;}
    public void setDestino(Long destino){this.destino=destino;}
    private Long grupo;
    private Long estudante;
    private Long intencao;
    private String estado = "";
    private int aprovouVersao;
    private LocalDateTime chegada;
    private boolean noPlanoIniciado;
    public Long getGrupo() { return grupo; }
    public void setGrupo(Long grupo) { this.grupo = grupo; }
    public Long getEstudante() { return estudante; }
    public void setEstudante(Long estudante) { this.estudante = estudante; }
    public Long getIntencao() { return intencao; }
    public void setIntencao(Long intencao) { this.intencao = intencao; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public int getAprovouVersao() { return aprovouVersao; }
    public void setAprovouVersao(int aprovouVersao) { this.aprovouVersao = aprovouVersao; }
    public LocalDateTime getChegada() { return chegada; }
    public void setChegada(LocalDateTime chegada) { this.chegada = chegada; }
    public boolean getNoPlanoIniciado() { return noPlanoIniciado; }
    public void setNoPlanoIniciado(boolean noPlanoIniciado) { this.noPlanoIniciado = noPlanoIniciado; }
}
