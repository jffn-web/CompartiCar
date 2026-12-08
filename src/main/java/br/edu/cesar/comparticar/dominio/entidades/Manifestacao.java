package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class Manifestacao extends Entidade {
    private Long registro;
    private Long autor;
    private String texto = "";
    private String evidencia = "";
    private LocalDateTime momento;
    public Long getRegistro() { return registro; }
    public void setRegistro(Long registro) { this.registro = registro; }
    public Long getAutor() { return autor; }
    public void setAutor(Long autor) { this.autor = autor; }
    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
    public String getEvidencia() { return evidencia; }
    public void setEvidencia(String evidencia) { this.evidencia = evidencia; }
    public LocalDateTime getMomento() { return momento; }
    public void setMomento(LocalDateTime momento) { this.momento = momento; }
}
