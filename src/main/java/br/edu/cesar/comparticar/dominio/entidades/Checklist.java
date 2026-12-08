package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class Checklist extends Entidade {
    private Long dono;
    private String titulo = "";
    public Long getDono() { return dono; }
    public void setDono(Long dono) { this.dono = dono; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
}
