package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class Historico extends Entidade {
    private Long autor;
    private String acao = "";
    private String detalhes = "";
    private LocalDateTime momento;
    public Long getAutor() { return autor; }
    public void setAutor(Long autor) { this.autor = autor; }
    public String getAcao() { return acao; }
    public void setAcao(String acao) { this.acao = acao; }
    public String getDetalhes() { return detalhes; }
    public void setDetalhes(String detalhes) { this.detalhes = detalhes; }
    public LocalDateTime getMomento() { return momento; }
    public void setMomento(LocalDateTime momento) { this.momento = momento; }
}
