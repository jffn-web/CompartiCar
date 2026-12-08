package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class Aviso extends Entidade {
    private Long autor;
    private String titulo = "";
    private String conteudo = "";
    private boolean publicado;
    public Long getAutor() { return autor; }
    public void setAutor(Long autor) { this.autor = autor; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getConteudo() { return conteudo; }
    public void setConteudo(String conteudo) { this.conteudo = conteudo; }
    public boolean getPublicado() { return publicado; }
    public void setPublicado(boolean publicado) { this.publicado = publicado; }
}
