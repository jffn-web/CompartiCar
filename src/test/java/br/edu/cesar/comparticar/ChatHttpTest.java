package br.edu.cesar.comparticar;

import br.edu.cesar.comparticar.aplicacao.portas.Repositorio;
import br.edu.cesar.comparticar.dominio.entidades.*;
import br.edu.cesar.comparticar.infraestrutura.Transacoes;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import java.net.*;
import java.net.http.*;
import java.time.*;
import java.util.*;
import java.util.regex.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,properties={"spring.datasource.url=jdbc:h2:mem:chat_http;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop","comparticar.demo=true"})
class ChatHttpTest {
    @LocalServerPort int porta;
    @Autowired Repositorio banco;
    @Autowired Transacoes tx;
    @Autowired Clock relogio;
    private String base(){return "http://localhost:"+porta;}
    private HttpResponse<String> get(HttpClient c,String path)throws Exception{return c.send(HttpRequest.newBuilder(URI.create(base()+path)).GET().build(),HttpResponse.BodyHandlers.ofString());}
    private HttpResponse<String> post(HttpClient c,String path,String body)throws Exception{return c.send(HttpRequest.newBuilder(URI.create(base()+path)).header("Content-Type","application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());}
    private String encode(String s){return URLEncoder.encode(s,java.nio.charset.StandardCharsets.UTF_8);}
    private String csrf(String html){Matcher input=Pattern.compile("<input[^>]*name=\"_csrf\"[^>]*>").matcher(html);assertTrue(input.find());Matcher value=Pattern.compile("value=\"([^\"]+)\"").matcher(input.group());assertTrue(value.find());return value.group(1);}
    private HttpClient login(String email)throws Exception {
        var c=HttpClient.newBuilder().cookieHandler(new CookieManager(null,CookiePolicy.ACCEPT_ALL)).followRedirects(HttpClient.Redirect.NORMAL).build();
        var page=get(c,"/entrar");var response=post(c,"/entrar","username="+encode(email)+"&password="+encode("Demo@12345")+"&_csrf="+encode(csrf(page.body())));
        assertEquals(email.startsWith("admin")?"/admin":"/painel",response.uri().getPath());assertEquals(200,response.statusCode());return c;
    }
    private Conta conta(String email){return banco.listar(Conta.class).stream().filter(c->c.getEmail().equals(email)).findFirst().orElseThrow();}
    @Test void isolamentoDoChatEEntradaConfirmada()throws Exception {
        Long[] ids=tx.alterar(()->{
            Conta joao=conta("joao@comparticar.local"),guilherme=conta("guilherme@comparticar.local");
            Grupo g=new Grupo();g.setResponsavel(joao.getId());g.setCapacidade(4);g.setEstado("FORMACAO");g.setMetodo("IGUALITARIO");g.setVersaoPlano(1);g.setSaida(LocalDateTime.now(relogio).plusHours(1));g.setLimite(LocalDateTime.now(relogio).plusHours(2));banco.salvar(g);
            var pontos=banco.listar(Ponto.class);
            Participacao dono=new Participacao();dono.setGrupo(g.getId());dono.setEstudante(joao.getId());dono.setEstado("CONFIRMADA");dono.setOrigem(pontos.get(0).getId());dono.setDestino(pontos.get(1).getId());dono.setChegada(g.getSaida().plusMinutes(20));banco.salvar(dono);
            Participacao pedido=new Participacao();pedido.setGrupo(g.getId());pedido.setEstudante(guilherme.getId());pedido.setEstado("SOLICITADA");pedido.setOrigem(pontos.get(0).getId());pedido.setDestino(pontos.get(1).getId());pedido.setChegada(g.getSaida().plusMinutes(20));banco.salvar(pedido);
            return new Long[]{g.getId(),pedido.getId()};
        });
        var joao=login("joao@comparticar.local");var guilherme=login("guilherme@comparticar.local");var admin=login("admin@comparticar.local");
        String grupo="/grupos/"+ids[0],chat=grupo+"/chat";
        var pagina=get(joao,grupo);assertEquals(200,pagina.statusCode());assertTrue(pagina.body().contains("Chat da viagem"));
        assertEquals(403,get(guilherme,chat).statusCode());assertEquals(403,get(admin,chat).statusCode());
        var visitante=get(guilherme,grupo);assertEquals(200,visitante.statusCode());assertFalse(visitante.body().contains("data-chat-url"));
        assertEquals(403,post(joao,chat,"conteudo=semcsrf&chave="+UUID.randomUUID()).statusCode());
        String chave=UUID.randomUUID().toString(),conteudo="<script>alert(1)</script> mensagem privada";
        String body="conteudo="+encode(conteudo)+"&chave="+chave+"&_csrf="+encode(csrf(pagina.body()));
        var envio=post(joao,chat,body);assertEquals(200,envio.statusCode());assertTrue(envio.body().contains("&lt;script&gt;"));assertFalse(envio.body().contains("<script>alert(1)</script>"));
        assertEquals(200,post(joao,chat,body).statusCode());assertEquals(1,tx.ler(()->banco.listar(MensagemGrupo.class).size()));
        tx.alterar(()->{var p=banco.buscar(Participacao.class,ids[1]);p.setEstado("CONFIRMADA");banco.salvar(p);return null;});
        var leitura=get(guilherme,chat);assertEquals(200,leitura.statusCode());assertTrue(leitura.body().contains("mensagem privada"));assertTrue(leitura.headers().firstValue("Cache-Control").orElse("").contains("no-store"));
        tx.alterar(()->{var p=banco.buscar(Participacao.class,ids[1]);p.setEstado("SAIU");banco.salvar(p);return null;});
        assertEquals(403,get(guilherme,chat).statusCode());
    }
}
