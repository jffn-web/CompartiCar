package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class Trecho extends Entidade {
    private Long origem;
    private Long destino;
    private int metros;
    private int minutos;
    public Long getOrigem() { return origem; }
    public void setOrigem(Long origem) { this.origem = origem; }
    public Long getDestino() { return destino; }
    public void setDestino(Long destino) { this.destino = destino; }
    public int getMetros() { return metros; }
    public void setMetros(int metros) { this.metros = metros; }
    public int getMinutos() { return minutos; }
    public void setMinutos(int minutos) { this.minutos = minutos; }
}
