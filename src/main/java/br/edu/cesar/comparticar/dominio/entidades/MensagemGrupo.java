package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class MensagemGrupo extends Entidade {
    private Long grupo;
    private Long autor;
    private String conteudo = "";
    private String chave = "";
    private LocalDateTime enviada;
    public Long getGrupo() { return grupo; }
    public void setGrupo(Long grupo) { this.grupo = grupo; }
    public Long getAutor() { return autor; }
    public void setAutor(Long autor) { this.autor = autor; }
    public String getConteudo() { return conteudo; }
    public void setConteudo(String conteudo) { this.conteudo = conteudo; }
    public String getChave() { return chave; }
    public void setChave(String chave) { this.chave = chave; }
    public LocalDateTime getEnviada() { return enviada; }
    public void setEnviada(LocalDateTime enviada) { this.enviada = enviada; }
}
