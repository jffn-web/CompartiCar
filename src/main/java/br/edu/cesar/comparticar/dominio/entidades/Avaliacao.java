package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class Avaliacao extends Entidade {
    private Long grupo;
    private Long autor;
    private Long avaliado;
    private int nota;
    private String comentario = "";
    public Long getGrupo() { return grupo; }
    public void setGrupo(Long grupo) { this.grupo = grupo; }
    public Long getAutor() { return autor; }
    public void setAutor(Long autor) { this.autor = autor; }
    public Long getAvaliado() { return avaliado; }
    public void setAvaliado(Long avaliado) { this.avaliado = avaliado; }
    public int getNota() { return nota; }
    public void setNota(int nota) { this.nota = nota; }
    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }
}
