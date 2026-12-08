package br.edu.cesar.comparticar.aplicacao.portas;

import java.util.List;
import static br.edu.cesar.comparticar.dominio.Regras.exigir;

/** Porta para dados de localização e estimativas pelas ruas, sem vínculo com um provedor. */
public interface Mapas {
    record Coordenada(double latitude,double longitude) {
        public Coordenada { exigir(Double.isFinite(latitude)&&Double.isFinite(longitude)&&Math.abs(latitude)<=90&&Math.abs(longitude)<=180,"Localização inválida."); }
    }
    record Local(String endereco,Coordenada coordenada) { }
    record TrechoRota(double metros,double segundos) { }
    record Rota(double metros,double segundos,List<TrechoRota> trechos,List<List<Double>> desenho) {
        public int minutos(){return Math.max(1,(int)Math.ceil(segundos/60));}
    }
    List<Local> buscar(String endereco);
    Rota calcular(List<Coordenada> pontos);
}
