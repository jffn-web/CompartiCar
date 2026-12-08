package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class PercursoRealizado extends Entidade {
    private Long registro;
    private int ordem;
    private Long ponto;
    private int metros;
    private int minutos;
    public Long getRegistro() { return registro; }
    public void setRegistro(Long registro) { this.registro = registro; }
    public int getOrdem() { return ordem; }
    public void setOrdem(int ordem) { this.ordem = ordem; }
    public Long getPonto() { return ponto; }
    public void setPonto(Long ponto) { this.ponto = ponto; }
    public int getMetros() { return metros; }
    public void setMetros(int metros) { this.metros = metros; }
    public int getMinutos() { return minutos; }
    public void setMinutos(int minutos) { this.minutos = minutos; }
}
