package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class Despesa extends Entidade {
    private Long versao;
    private String descricao = "";
    private long centavos;
    private String comprovante = "";
    private String requisicao = "";
    public Long getVersao() { return versao; }
    public void setVersao(Long versao) { this.versao = versao; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public long getCentavos() { return centavos; }
    public void setCentavos(long centavos) { this.centavos = centavos; }
    public String getComprovante() { return comprovante; }
    public void setComprovante(String comprovante) { this.comprovante = comprovante; }
    public String getRequisicao() { return requisicao; }
    public void setRequisicao(String requisicao) { this.requisicao = requisicao; }
}
