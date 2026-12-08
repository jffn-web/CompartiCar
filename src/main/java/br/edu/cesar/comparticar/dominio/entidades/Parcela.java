package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class Parcela extends Entidade {
    private Long versao;
    private Long estudante;
    private long centavos;
    public Long getVersao() { return versao; }
    public void setVersao(Long versao) { this.versao = versao; }
    public Long getEstudante() { return estudante; }
    public void setEstudante(Long estudante) { this.estudante = estudante; }
    public long getCentavos() { return centavos; }
    public void setCentavos(long centavos) { this.centavos = centavos; }
}
