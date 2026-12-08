package br.edu.cesar.comparticar.apresentacao.web;

import br.edu.cesar.comparticar.aplicacao.Conversas;
import br.edu.cesar.comparticar.aplicacao.portas.Repositorio;
import br.edu.cesar.comparticar.dominio.entidades.Conta;
import br.edu.cesar.comparticar.infraestrutura.Transacoes;
import java.security.Principal;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class ChatController {
    private final Conversas conversas;
    private final Repositorio banco;
    private final Transacoes tx;
    public ChatController(Conversas conversas,Repositorio banco,Transacoes tx) {
        this.conversas=conversas;this.banco=banco;this.tx=tx;
    }
    private Long usuario(Principal principal) {
        return banco.listar(Conta.class).stream().filter(c -> c.getEmail().equals(principal.getName()))
            .findFirst().orElseThrow().getId();
    }
    @GetMapping("/grupos/{grupo}/chat") @ResponseBody
    public ResponseEntity<Map<String,Object>> ler(@PathVariable Long grupo,@RequestParam(required=false) Long depois,Principal principal) {
        return tx.ler(() -> {
            Long u=usuario(principal);
            if(!conversas.podeLer(u,grupo))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Chat restrito aos participantes confirmados.");
            var mensagens=conversas.ler(u,grupo,depois).stream().map(m -> Map.<String,Object>of(
                "id",m.getId(),"nome",banco.buscar(Conta.class,m.getAutor()).getNome(),"minha",m.getAutor().equals(u),
                "texto",m.getConteudo(),"horario",new Formatos().data(m.getEnviada()))).toList();
            return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of("mensagens",mensagens,"podeEnviar",conversas.podeEnviar(u,grupo)));
        });
    }
    @PostMapping("/grupos/{grupo}/chat")
    public String enviar(@PathVariable Long grupo,@RequestParam String conteudo,@RequestParam String chave,Principal principal,RedirectAttributes flash) {
        try { tx.alterar(() -> {conversas.enviar(usuario(principal),grupo,conteudo,chave);return null;}); }
        catch(IllegalArgumentException erro) {flash.addFlashAttribute("erro",erro.getMessage());flash.addFlashAttribute("rascunhoChat",conteudo);}
        return "redirect:/grupos/"+grupo+"#chat";
    }
}
