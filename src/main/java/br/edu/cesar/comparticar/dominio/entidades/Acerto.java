package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class Acerto extends Entidade {
    private String comprovante = "";
    public String getComprovante(){return comprovante;}
    public void setComprovante(String valor){comprovante=valor==null?"":valor;}
    private Long administrador = null;
    public Long getAdministrador(){return administrador;}
    public void setAdministrador(Long valor){administrador=valor;}
    private LocalDateTime enviadoEm = null;
    public LocalDateTime getEnviadoEm(){return enviadoEm;}
    public void setEnviadoEm(LocalDateTime valor){enviadoEm=valor;}
    private LocalDateTime analisadoEm = null;
    public LocalDateTime getAnalisadoEm(){return analisadoEm;}
    public void setAnalisadoEm(LocalDateTime valor){analisadoEm=valor;}
    private String justificativaAnalise = "";
    public String getJustificativaAnalise(){return justificativaAnalise;}
    public void setJustificativaAnalise(String valor){justificativaAnalise=valor==null?"":valor;}

    private Long versao;
    private Long demonstrativo;
    private Long pagador;
    private Long recebedor;
    private long centavos;
    private String estado = "";
    private LocalDateTime prazo;
    private Long pediuEstorno;
    public Long getVersao() { return versao; }
    public void setVersao(Long versao) { this.versao = versao; }
    public Long getDemonstrativo() { return demonstrativo; }
    public void setDemonstrativo(Long demonstrativo) { this.demonstrativo = demonstrativo; }
    public Long getPagador() { return pagador; }
    public void setPagador(Long pagador) { this.pagador = pagador; }
    public Long getRecebedor() { return recebedor; }
    public void setRecebedor(Long recebedor) { this.recebedor = recebedor; }
    public long getCentavos() { return centavos; }
    public void setCentavos(long centavos) { this.centavos = centavos; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDateTime getPrazo() { return prazo; }
    public void setPrazo(LocalDateTime prazo) { this.prazo = prazo; }
    public Long getPediuEstorno() { return pediuEstorno; }
    public void setPediuEstorno(Long pediuEstorno) { this.pediuEstorno = pediuEstorno; }
}
