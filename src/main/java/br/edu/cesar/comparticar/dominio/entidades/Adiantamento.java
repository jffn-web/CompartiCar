package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class Adiantamento extends Entidade {
    private Long despesa;
    private Long estudante;
    private long centavos;
    public Long getDespesa() { return despesa; }
    public void setDespesa(Long despesa) { this.despesa = despesa; }
    public Long getEstudante() { return estudante; }
    public void setEstudante(Long estudante) { this.estudante = estudante; }
    public long getCentavos() { return centavos; }
    public void setCentavos(long centavos) { this.centavos = centavos; }
}
