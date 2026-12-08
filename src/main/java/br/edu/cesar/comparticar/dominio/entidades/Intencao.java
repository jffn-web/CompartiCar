package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class Intencao extends Entidade {
    private Long estudante;
    private Long origem;
    private Long destino;
    private LocalDateTime inicio;
    private LocalDateTime fim;
    private int desvioMetros;
    private String estado = "";
    public Long getEstudante() { return estudante; }
    public void setEstudante(Long estudante) { this.estudante = estudante; }
    public Long getOrigem() { return origem; }
    public void setOrigem(Long origem) { this.origem = origem; }
    public Long getDestino() { return destino; }
    public void setDestino(Long destino) { this.destino = destino; }
    public LocalDateTime getInicio() { return inicio; }
    public void setInicio(LocalDateTime inicio) { this.inicio = inicio; }
    public LocalDateTime getFim() { return fim; }
    public void setFim(LocalDateTime fim) { this.fim = fim; }
    public int getDesvioMetros() { return desvioMetros; }
    public void setDesvioMetros(int desvioMetros) { this.desvioMetros = desvioMetros; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
