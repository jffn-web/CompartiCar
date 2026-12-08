package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class Voto extends Entidade {
    private String tipo = "";
    private Long alvo;
    private Long estudante;
    private String estado = "";
    private String motivo = "";
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public Long getAlvo() { return alvo; }
    public void setAlvo(Long alvo) { this.alvo = alvo; }
    public Long getEstudante() { return estudante; }
    public void setEstudante(Long estudante) { this.estudante = estudante; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
}
