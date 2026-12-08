package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class Parada extends Entidade {
    private Long grupo;
    private int ordem;
    private Long ponto;
    private int metros;
    private int minutos;
    public Long getGrupo() { return grupo; }
    public void setGrupo(Long grupo) { this.grupo = grupo; }
    public int getOrdem() { return ordem; }
    public void setOrdem(int ordem) { this.ordem = ordem; }
    public Long getPonto() { return ponto; }
    public void setPonto(Long ponto) { this.ponto = ponto; }
    public int getMetros() { return metros; }
    public void setMetros(int metros) { this.metros = metros; }
    public int getMinutos() { return minutos; }
    public void setMinutos(int minutos) { this.minutos = minutos; }
}
