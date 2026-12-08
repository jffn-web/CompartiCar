package br.edu.cesar.comparticar.infraestrutura;

import br.edu.cesar.comparticar.aplicacao.Enderecos;
import br.edu.cesar.comparticar.aplicacao.portas.Mapas;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import static br.edu.cesar.comparticar.dominio.Regras.exigir;

@Component
public class MapasPublicos implements Mapas {
    private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(6)).build();
    private final JsonMapper json=JsonMapper.builder().build();
    private record Entrada<T>(long expira,T valor){}
    private final Map<String,Entrada<List<Local>>> buscas=new LinkedHashMap<>();
    private final Map<String,Entrada<Rota>> rotas=new LinkedHashMap<>();
    private JsonNode obter(String url){
        try{
            var req=HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(14)).header("User-Agent","CompartiCar-Academic/1.0").header("Accept","application/json").GET().build();
            var resposta=http.send(req,HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            exigir(resposta.statusCode()==200,"O serviço de mapas está indisponível. Tente novamente em instantes; seu trajeto pode ser salvo para depois.");
            return json.readTree(resposta.body());
        }catch(InterruptedException e){Thread.currentThread().interrupt();throw new IllegalArgumentException("A consulta ao mapa foi interrompida. Tente novamente.");}
        catch(java.io.IOException e){throw new IllegalArgumentException("Não foi possível consultar o mapa. Confira a conexão e tente novamente.");}
        catch(tools.jackson.core.JacksonException e){throw new IllegalArgumentException("O serviço de mapas respondeu com dados inválidos. Tente novamente em instantes.");}
    }
    private <T> void guardar(Map<String,Entrada<T>> cache,String chave,T valor,long validade){
        if(cache.size()>=200)cache.remove(cache.keySet().iterator().next());
        cache.put(chave,new Entrada<>(System.currentTimeMillis()+validade,valor));
    }
    @Override public synchronized List<Local> buscar(String endereco){
        String q=Enderecos.validar(endereco).replace('·',',');if(q.contains("—"))q=q.substring(q.lastIndexOf('—')+1).trim();
        String chave=q.toLowerCase(Locale.ROOT);var salva=buscas.get(chave);if(salva!=null&&salva.expira()>System.currentTimeMillis())return salva.valor();
        var dados=obter("https://photon.komoot.io/api/?limit=5&lat=-8.055&lon=-34.91&q="+URLEncoder.encode(q,StandardCharsets.UTF_8));
        List<Local> resultado=new ArrayList<>();
        for(JsonNode f:dados.path("features")){
            JsonNode c=f.path("geometry").path("coordinates"),p=f.path("properties");
            if(c.size()<2)continue;
            List<String> nomes=new ArrayList<>();for(String campo:List.of("name","street","housenumber","district","city","state")){
                String v=p.path(campo).asText("");if(!v.isBlank()&&!nomes.contains(v))nomes.add(v);
            }
            String nome=String.join(", ",nomes);if(nome.length()>250)nome=nome.substring(0,250);
            resultado.add(new Local(nome,new Coordenada(c.get(1).asDouble(),c.get(0).asDouble())));
        }
        var valor=List.copyOf(resultado);guardar(buscas,chave,valor,3600000);return valor;
    }
    @Override public synchronized Rota calcular(List<Coordenada> pontos){
        exigir(pontos!=null&&pontos.size()>=2&&pontos.size()<=5,"O percurso deve ter de dois a cinco pontos.");
        String chave=String.join(";",pontos.stream().map(p->p.longitude()+","+p.latitude()).toList());
        var salva=rotas.get(chave);if(salva!=null&&salva.expira()>System.currentTimeMillis())return salva.valor();
        JsonNode dados=obter("https://router.project-osrm.org/route/v1/driving/"+chave+"?overview=full&geometries=geojson&steps=false");
        exigir("Ok".equals(dados.path("code").asText())&&dados.path("routes").size()>0,"Não foi encontrada uma rota de carro. Confira os pontos escolhidos no mapa.");
        JsonNode r=dados.path("routes").get(0);List<TrechoRota> trechos=new ArrayList<>();List<List<Double>> desenho=new ArrayList<>();
        for(JsonNode t:r.path("legs"))trechos.add(new TrechoRota(t.path("distance").asDouble(),t.path("duration").asDouble()));
        for(JsonNode c:r.path("geometry").path("coordinates"))desenho.add(List.of(c.get(0).asDouble(),c.get(1).asDouble()));
        exigir(trechos.size()==pontos.size()-1,"O serviço devolveu uma rota incompleta. Tente novamente.");
        Rota rota=new Rota(r.path("distance").asDouble(),r.path("duration").asDouble(),List.copyOf(trechos),List.copyOf(desenho));
        exigir(Double.isFinite(rota.segundos())&&rota.segundos()>=0&&Double.isFinite(rota.metros())&&rota.metros()>=0,"Estimativa inválida recebida do mapa.");
        guardar(rotas,chave,rota,600000);return rota;
    }
}
