package br.edu.cesar.comparticar.aplicacao;

import br.edu.cesar.comparticar.aplicacao.portas.Repositorio;
import br.edu.cesar.comparticar.dominio.entidades.Ponto;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static br.edu.cesar.comparticar.dominio.Regras.*;

/** Endereços escritos pelo usuário. Não realiza geocodificação nem chamadas externas. */
public final class Enderecos {
    private Enderecos() { }
    public static List<String> sugestoes() {
        return List.of(
            "CESAR School — Avenida Cais do Apolo, 77, Recife - PE",
            "UFPE — Avenida Professor Moraes Rego, 1235, Recife - PE",
            "UNICAP — Rua do Príncipe, 526, Boa Vista, Recife - PE");
    }
    public static String validar(String endereco) {
        return texto(endereco == null ? "" : endereco.strip().replaceAll("\\s+", " "),250,"Endereço");
    }
    public static Long ponto(Repositorio banco, String endereco) {
        return ponto(banco,endereco,null,null);
    }
    public static Long ponto(Repositorio banco, String endereco, Double latitude, Double longitude) {
        String nome=validar(endereco);
        exigir((latitude==null)==(longitude==null),"Confirme o endereço no mapa novamente.");
        if(latitude!=null)exigir(Double.isFinite(latitude) && Double.isFinite(longitude)
            && latitude>=-90 && latitude<=90 && longitude>=-180 && longitude<=180,"Localização inválida.");
        // Não altera os pontos já utilizados por grupos, favoritos ou registros antigos.
        return banco.listar(Ponto.class).stream()
            .filter(p -> validar(p.getNome()).equalsIgnoreCase(nome))
            .filter(p -> latitude==null || (Objects.equals(latitude,p.getLatitude()) && Objects.equals(longitude,p.getLongitude()))).findFirst()
            .map(Ponto::getId).orElseGet(() -> {
                Ponto p=new Ponto();p.setNome(nome);p.setLatitude(latitude);p.setLongitude(longitude);return banco.salvar(p).getId();
            });
    }
    public static String mapa(String endereco) {
        return "https://www.google.com/maps/search/?api=1&query="+codificar(validar(endereco));
    }
    public static String rota(String origem, List<String> destinos) {
        exigir(!destinos.isEmpty() && destinos.size()<=4,"Informe de um a quatro destinos.");
        String url="https://www.google.com/maps/dir/?api=1&travelmode=driving&origin="+codificar(validar(origem))
            +"&destination="+codificar(validar(destinos.get(destinos.size()-1)));
        if(destinos.size()>1)url+="&waypoints="+codificar(String.join("|",destinos.subList(0,destinos.size()-1)));
        return url.length()<=2048?url:null;
    }
    private static String codificar(String valor) { return URLEncoder.encode(valor,StandardCharsets.UTF_8); }
}
