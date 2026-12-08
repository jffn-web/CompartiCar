package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class Ponto extends Entidade {
    private String nome = "";
    private Double latitude;
    private Double longitude;
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double valor) { latitude=valor; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double valor) { longitude=valor; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
}
