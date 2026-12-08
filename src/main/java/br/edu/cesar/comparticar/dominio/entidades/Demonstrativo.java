package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class Demonstrativo extends Entidade {
    private Boolean aprovacaoAdministrativa = null;
    public Boolean getAprovacaoAdministrativa(){return aprovacaoAdministrativa;}
    public void setAprovacaoAdministrativa(Boolean valor){aprovacaoAdministrativa=valor;}
    public boolean isAprovacaoAdministrativa(){return Boolean.TRUE.equals(aprovacaoAdministrativa);}

    private Long acertoEmMediacao;
    private String comprovanteMediacao="";
    public Long getAcertoEmMediacao(){return acertoEmMediacao;}
    public void setAcertoEmMediacao(Long acerto){this.acertoEmMediacao=acerto;}
    public String getComprovanteMediacao(){return comprovanteMediacao;}
    public void setComprovanteMediacao(String comprovante){this.comprovanteMediacao=comprovante;}
    private Long grupo;
    private Long vigente;
    private Long proposta;
    private String estado = "";
    private LocalDateTime prazo;
    private String mediacao = "";
    public Long getGrupo() { return grupo; }
    public void setGrupo(Long grupo) { this.grupo = grupo; }
    public Long getVigente() { return vigente; }
    public void setVigente(Long vigente) { this.vigente = vigente; }
    public Long getProposta() { return proposta; }
    public void setProposta(Long proposta) { this.proposta = proposta; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDateTime getPrazo() { return prazo; }
    public void setPrazo(LocalDateTime prazo) { this.prazo = prazo; }
    public String getMediacao() { return mediacao; }
    public void setMediacao(String mediacao) { this.mediacao = mediacao; }
}
