package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class Favorito extends Entidade {
    private Long ponto;
    public Long getPonto() { return ponto; }
    public void setPonto(Long ponto) { this.ponto = ponto; }
    private Long dono;
    private String nome = "";
    private String endereco = "";
    private String latitude = "";
    private String longitude = "";
    public Long getDono() { return dono; }
    public void setDono(Long dono) { this.dono = dono; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
    public String getLatitude() { return latitude; }
    public void setLatitude(String latitude) { this.latitude = latitude; }
    public String getLongitude() { return longitude; }
    public void setLongitude(String longitude) { this.longitude = longitude; }
}
