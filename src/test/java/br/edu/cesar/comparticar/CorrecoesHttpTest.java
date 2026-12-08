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
import java.util.regex.*;
import static org.junit.jupiter.api.Assertions.*;

/** Exercita os formulários reais, a autenticação e a persistência em H2 isolado. */
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,properties={
    "spring.datasource.url=jdbc:h2:mem:correcoes_http;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop","comparticar.demo=true"})
class CorrecoesHttpTest {
    @LocalServerPort int porta;
    @Autowired Repositorio banco;
    @Autowired Transacoes tx;
    @Autowired Clock relogio;
    private String base() { return "http://localhost:"+porta; }
    private String encode(String s) { return URLEncoder.encode(s,java.nio.charset.StandardCharsets.UTF_8); }
    private HttpResponse<String> get(HttpClient c,String path) throws Exception {
        return c.send(HttpRequest.newBuilder(URI.create(base()+path)).GET().build(),HttpResponse.BodyHandlers.ofString());
    }
    private HttpResponse<String> post(HttpClient c,String path,String body) throws Exception {
        return c.send(HttpRequest.newBuilder(URI.create(base()+path)).header("Content-Type","application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());
    }
    private String csrf(String html) {
        Matcher input=Pattern.compile("<input[^>]*name=\"_csrf\"[^>]*>").matcher(html);
        assertTrue(input.find(),"Formulário deve conter CSRF");
        Matcher valor=Pattern.compile("value=\"([^\"]+)\"").matcher(input.group()); assertTrue(valor.find()); return valor.group(1);
    }
    private HttpClient login(String email) throws Exception {
        var c=HttpClient.newBuilder().cookieHandler(new CookieManager(null,CookiePolicy.ACCEPT_ALL))
            .followRedirects(HttpClient.Redirect.NORMAL).build();
        var pagina=get(c,"/entrar");
        var resposta=post(c,"/entrar","username="+encode(email)+"&password="+encode("Demo@12345")+"&_csrf="+encode(csrf(pagina.body())));
        assertEquals(200,resposta.statusCode()); assertEquals(email.startsWith("admin")?"/admin":"/painel",resposta.uri().getPath()); return c;
    }
    private Conta conta(String email) { return banco.listar(Conta.class).stream().filter(c -> c.getEmail().equals(email)).findFirst().orElseThrow(); }

    @Test void formularioNovoPreservaCoordenadasAntigasERecusaOutroDono() throws Exception {
        Long favorito=tx.alterar(() -> {
            Favorito f=new Favorito(); f.setDono(conta("joao@comparticar.local").getId());
            f.setNome("Casa antiga"); f.setEndereco("Rua antiga"); f.setLatitude("-8.05"); f.setLongitude("-34.90");
            return banco.salvar(f).getId();
        });
        var joao=login("joao@comparticar.local");
        var pagina=get(joao,"/pessoais"); assertEquals(200,pagina.statusCode());
        assertFalse(pagina.body().contains("name=\"latitude\""));
        String corpo="id="+favorito+"&nome=Casa+editada&endereco=Rua+nova&ponto=&voltar=/pessoais";
        var resposta=post(joao,"/favoritos/salvar",corpo+"&_csrf="+encode(csrf(pagina.body())));
        assertEquals(200,resposta.statusCode()); assertTrue(resposta.body().contains("Alteração salva."));
        Favorito salvo=tx.ler(() -> banco.buscar(Favorito.class,favorito));
        assertEquals("Casa editada",salvo.getNome()); assertEquals("Rua nova",salvo.getEndereco());
        assertEquals("-8.05",salvo.getLatitude()); assertEquals("-34.90",salvo.getLongitude());
        var gui=login("guilherme@comparticar.local"); pagina=get(gui,"/pessoais");
        resposta=post(gui,"/favoritos/salvar","id="+favorito+"&nome=Invasao&endereco=Outro&voltar=/pessoais&_csrf="+encode(csrf(pagina.body())));
        assertEquals(200,resposta.statusCode()); assertTrue(resposta.body().contains("outro usuário"));
        assertEquals("Casa editada",tx.ler(() -> banco.buscar(Favorito.class,favorito).getNome()));
        assertEquals("-8.05",tx.ler(() -> banco.buscar(Favorito.class,favorito).getLatitude()));
    }

    @Test void expiradoMostraRemarcacaoSomenteAoResponsavel() throws Exception {
        Long grupo=tx.alterar(() -> {
            Conta joao=conta("joao@comparticar.local"),gui=conta("guilherme@comparticar.local");
            var pontos=banco.listar(Ponto.class);
            Grupo g=new Grupo(); g.setResponsavel(joao.getId()); g.setEstado("EXPIRADO"); g.setCapacidade(4);
            g.setMetodo("IGUALITARIO"); g.setVersaoPlano(2); g.setSaida(LocalDateTime.now(relogio).minusHours(2));
            g.setLimite(LocalDateTime.now(relogio).minusHours(1)); banco.salvar(g);
            for(Conta c:java.util.List.of(joao,gui)) {
                Participacao p=new Participacao(); p.setGrupo(g.getId()); p.setEstudante(c.getId()); p.setEstado("CONFIRMADA");
                p.setOrigem(pontos.get(0).getId()); p.setDestino(pontos.get(1).getId()); p.setChegada(g.getSaida().plusMinutes(10)); banco.salvar(p);
            }
            return g.getId();
        });
        var joao=login("joao@comparticar.local");
        assertEquals(200,get(joao,"/despesas").statusCode());
        assertEquals(200,get(joao,"/grupos").statusCode(),"A lista deve aceitar grupo antigo expirado sem coordenadas.");
        var pagina=get(joao,"/grupos/"+grupo); assertEquals(200,pagina.statusCode());
        assertTrue(pagina.body().contains("action=\"/grupos/alterar\""),"Responsável precisa ter acesso ao formulário de remarcação");
        assertTrue(pagina.body().contains("atualizem primeiro as intenções"));
        for(String acao:java.util.List.of("iniciar","cancelar","solicitar","aprovar"))
            assertFalse(pagina.body().contains("action=\"/grupos/"+acao+"\""),"Expirado não pode oferecer "+acao);
        for(String email:java.util.List.of("guilherme@comparticar.local","gabriel@comparticar.local")) {
            var outro=login(email); pagina=get(outro,"/grupos/"+grupo); assertEquals(200,pagina.statusCode());
            assertFalse(pagina.body().contains("action=\"/grupos/alterar\""),"Somente responsável remarca");
        }
    }
}
