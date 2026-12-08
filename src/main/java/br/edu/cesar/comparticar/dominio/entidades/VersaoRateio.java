package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class VersaoRateio extends Entidade {
    private Long administrador = null;
    public Long getAdministrador(){return administrador;}
    public void setAdministrador(Long valor){administrador=valor;}
    private LocalDateTime analisadaEm = null;
    public LocalDateTime getAnalisadaEm(){return analisadaEm;}
    public void setAnalisadaEm(LocalDateTime valor){analisadaEm=valor;}
    private String resultadoAnalise = "";
    public String getResultadoAnalise(){return resultadoAnalise;}
    public void setResultadoAnalise(String valor){resultadoAnalise=valor==null?"":valor;}
    private String justificativaAnalise = "";
    public String getJustificativaAnalise(){return justificativaAnalise;}
    public void setJustificativaAnalise(String valor){justificativaAnalise=valor==null?"":valor;}

    private Long demonstrativo;
    private Long registro;
    private int numero;
    private String motivo = "";
    private Long autor;
    public Long getDemonstrativo() { return demonstrativo; }
    public void setDemonstrativo(Long demonstrativo) { this.demonstrativo = demonstrativo; }
    public Long getRegistro() { return registro; }
    public void setRegistro(Long registro) { this.registro = registro; }
    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public Long getAutor() { return autor; }
    public void setAutor(Long autor) { this.autor = autor; }
}
