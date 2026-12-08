package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class Presenca extends Entidade {
    private Long registro;
    private Long estudante;
    private Long destino;
    private boolean presente;
    public Long getRegistro() { return registro; }
    public void setRegistro(Long registro) { this.registro = registro; }
    public Long getEstudante() { return estudante; }
    public void setEstudante(Long estudante) { this.estudante = estudante; }
    public Long getDestino() { return destino; }
    public void setDestino(Long destino) { this.destino = destino; }
    public boolean getPresente() { return presente; }
    public void setPresente(boolean presente) { this.presente = presente; }
}
