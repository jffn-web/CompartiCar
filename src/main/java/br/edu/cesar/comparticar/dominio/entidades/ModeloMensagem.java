package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class ModeloMensagem extends Entidade {
    private Long dono;
    private String titulo = "";
    private String conteudo = "";
    public Long getDono() { return dono; }
    public void setDono(Long dono) { this.dono = dono; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getConteudo() { return conteudo; }
    public void setConteudo(String conteudo) { this.conteudo = conteudo; }
}
