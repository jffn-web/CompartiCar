package br.edu.cesar.comparticar.apresentacao.web;
import br.edu.cesar.comparticar.aplicacao.AcessoCadastro;
import br.edu.cesar.comparticar.aplicacao.portas.*;
import br.edu.cesar.comparticar.dominio.entidades.Conta;
import br.edu.cesar.comparticar.infraestrutura.Transacoes;
import java.security.Principal;
import java.time.*;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/mapas")
public class MapasController {
    private final Mapas mapas;private final Repositorio banco;private final Transacoes tx;private final Clock clock;
    public MapasController(Mapas mapas,Repositorio banco,Transacoes tx,Clock clock){this.mapas=mapas;this.banco=banco;this.tx=tx;this.clock=clock;}
    private boolean autorizado(Principal p){return tx.ler(()->banco.listar(Conta.class).stream().filter(c->c.getEmail().equals(p.getName())).anyMatch(c->new AcessoCadastro(banco).estudanteLiberado(c)));}
    @GetMapping("/enderecos") public ResponseEntity<?> buscar(@RequestParam String q,Principal p){
        if(!autorizado(p))return ResponseEntity.status(403).body(Map.of("mensagem","Seu vínculo precisa estar aprovado para consultar o mapa."));
        try{return ResponseEntity.ok(mapas.buscar(q));}catch(IllegalArgumentException e){return ResponseEntity.status(502).body(Map.of("mensagem",e.getMessage()));}
    }
    public record Pedido(List<Mapas.Coordenada> pontos){}
    @PostMapping("/rota") public ResponseEntity<?> rota(@RequestBody Pedido pedido,Principal p){
        if(!autorizado(p))return ResponseEntity.status(403).body(Map.of("mensagem","Seu vínculo precisa estar aprovado para consultar a rota."));
        try{return ResponseEntity.ok(mapas.calcular(pedido.pontos()));}catch(IllegalArgumentException e){return ResponseEntity.status(502).body(Map.of("mensagem",e.getMessage()));}
    }
    @GetMapping("/horario") public Map<String,Object> horario(){return Map.of("agora",Instant.now(clock).toEpochMilli(),"local",LocalDateTime.now(clock).toString(),"fuso","America/Recife");}
}
