package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class Grupo extends Entidade {
    private Long responsavel;
    private int capacidade;
    private String estado = "";
    private String metodo = "";
    private int versaoPlano;
    private LocalDateTime saida;
    private LocalDateTime limite;
    private Long registroVigente;
    // Campos opcionais: nulos nos grupos antigos, que continuam usando os trechos cadastrados.
    private Long origemCombinada;
    private Long destinoCombinado;
    private Integer duracaoEstimadaMinutos;
    private Boolean rotaAutomatica;
    private Long referenciaProximidade;
    private String modoEmbarque;
    public Boolean getRotaAutomatica(){return rotaAutomatica;}
    public void setRotaAutomatica(Boolean valor){rotaAutomatica=valor;}
    public boolean isRotaAutomatica(){return Boolean.TRUE.equals(rotaAutomatica);}
    public Long getReferenciaProximidade(){return referenciaProximidade;}
    public void setReferenciaProximidade(Long valor){referenciaProximidade=valor;}
    public String getModoEmbarque(){return modoEmbarque;}
    public void setModoEmbarque(String valor){modoEmbarque=valor;}
    public boolean isEncontroUnico(){return "PONTO".equals(modoEmbarque);}
    public boolean isPorEndereco() { return duracaoEstimadaMinutos != null; }
    public Long getOrigemCombinada() { return origemCombinada; }
    public void setOrigemCombinada(Long valor) { origemCombinada=valor; }
    public Long getDestinoCombinado() { return destinoCombinado; }
    public void setDestinoCombinado(Long valor) { destinoCombinado=valor; }
    public Integer getDuracaoEstimadaMinutos() { return duracaoEstimadaMinutos; }
    public void setDuracaoEstimadaMinutos(Integer valor) { duracaoEstimadaMinutos=valor; }
    public Long getResponsavel() { return responsavel; }
    public void setResponsavel(Long responsavel) { this.responsavel = responsavel; }
    public int getCapacidade() { return capacidade; }
    public void setCapacidade(int capacidade) { this.capacidade = capacidade; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getMetodo() { return metodo; }
    public void setMetodo(String metodo) { this.metodo = metodo; }
    public int getVersaoPlano() { return versaoPlano; }
    public void setVersaoPlano(int versaoPlano) { this.versaoPlano = versaoPlano; }
    public LocalDateTime getSaida() { return saida; }
    public void setSaida(LocalDateTime saida) { this.saida = saida; }
    public LocalDateTime getLimite() { return limite; }
    public void setLimite(LocalDateTime limite) { this.limite = limite; }
    public Long getRegistroVigente() { return registroVigente; }
    public void setRegistroVigente(Long registroVigente) { this.registroVigente = registroVigente; }
}
