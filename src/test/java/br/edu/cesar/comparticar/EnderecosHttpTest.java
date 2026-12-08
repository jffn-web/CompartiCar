package br.edu.cesar.comparticar;

import br.edu.cesar.comparticar.aplicacao.portas.Repositorio;
import br.edu.cesar.comparticar.dominio.entidades.*;
import br.edu.cesar.comparticar.infraestrutura.Transacoes;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import java.net.*;
import java.net.http.*;
import java.time.*;
import java.util.regex.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,properties={"spring.datasource.url=jdbc:h2:mem:enderecos_http;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop","comparticar.demo=true"})
class EnderecosHttpTest {
    @TestConfiguration static class Tempo {
        @Bean @Primary Clock relogioTeste(){return new verificacao.RelogioMutavel();}
        @Bean @Primary br.edu.cesar.comparticar.aplicacao.portas.Mapas mapasTeste(){return new br.edu.cesar.comparticar.aplicacao.portas.Mapas(){
            public java.util.List<Local> buscar(String q){return java.util.List.of(new Local(q,new Coordenada(-8.055,-34.92)));}
            public Rota calcular(java.util.List<Coordenada> p){var trechos=new java.util.ArrayList<TrechoRota>();for(int n=1;n<p.size();n++)trechos.add(new TrechoRota(1500,1200));return new Rota(1500*(p.size()-1),1200*(p.size()-1),trechos,p.stream().map(c->java.util.List.of(c.longitude(),c.latitude())).toList());}
        };}
    }
    @Autowired br.edu.cesar.comparticar.aplicacao.Viagens viagens;
    @LocalServerPort int porta;@Autowired Repositorio banco;@Autowired Transacoes tx;@Autowired Clock clock;
    String enc(String s){return URLEncoder.encode(s,java.nio.charset.StandardCharsets.UTF_8);}
    HttpResponse<String> get(HttpClient c,String path)throws Exception{return c.send(HttpRequest.newBuilder(URI.create("http://localhost:"+porta+path)).GET().build(),HttpResponse.BodyHandlers.ofString());}
    HttpResponse<String> post(HttpClient c,String path,String body)throws Exception{return c.send(HttpRequest.newBuilder(URI.create("http://localhost:"+porta+path)).header("Content-Type","application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());}
    String csrf(String html){Matcher m=Pattern.compile("<input[^>]*name=\"_csrf\"[^>]*>").matcher(html);assertTrue(m.find());Matcher v=Pattern.compile("value=\"([^\"]+)\"").matcher(m.group());assertTrue(v.find());return v.group(1);}
    HttpClient login(String email)throws Exception{HttpClient c=HttpClient.newBuilder().cookieHandler(new CookieManager(null,CookiePolicy.ACCEPT_ALL)).followRedirects(HttpClient.Redirect.NORMAL).build();var p=get(c,"/entrar");assertEquals(200,post(c,"/entrar","username="+enc(email)+"&password=Demo%4012345&_csrf="+enc(csrf(p.body()))).statusCode());return c;}
    HttpResponse<String> agir(HttpClient c,String pagina,String acao,String body)throws Exception{var p=get(c,pagina);assertEquals(200,p.statusCode());var r=post(c,acao,body+"&_csrf="+enc(csrf(p.body())));assertEquals(200,r.statusCode(),r.body());return r;}
    Long usuario(String email){return tx.ler(()->banco.listar(Conta.class).stream().filter(c->c.getEmail().equals(email)).findFirst().orElseThrow().getId());}
    Participacao participacao(Long g,Long u){return tx.ler(()->banco.listar(Participacao.class).stream().filter(p->p.getGrupo().equals(g)&&p.getEstudante().equals(u)).findFirst().orElseThrow());}
    @Test void sairAgoraUsaHorarioAtualERecusaEmbarqueAlemDe3km()throws Exception{
        var joao=login("joao@comparticar.local");var gui=login("guilherme@comparticar.local");
        get(joao,"/intencoes");((verificacao.RelogioMutavel)clock).avancar(Duration.ofMinutes(20));
        var criada=agir(joao,"/intencoes","/grupos/criar-endereco","origemEndereco=Minha+saida+automatica&origemEnderecoLatitude=-8.055&origemEnderecoLongitude=-34.92&destinoEndereco=Destino+automatico&destinoEnderecoLatitude=-8.06&destinoEnderecoLongitude=-34.95&quando=agora&saidaMarcada=2020-01-01T00:00&janela=30&capacidade=4&duracao=999&voltar=/intencoes");
        Long id=Long.valueOf(criada.uri().getPath().replace("/grupos/",""));String pagina="/grupos/"+id;
        try{
            Grupo g=tx.ler(()->banco.buscar(Grupo.class,id));assertTrue(g.isRotaAutomatica());assertEquals(LocalDateTime.now(clock).plusSeconds(30),g.getSaida());assertEquals(20,g.getDuracaoEstimadaMinutos().intValue());
            assertFalse(get(joao,"/intencoes").body().contains("name=\"duracao\""));
            var negado=agir(gui,pagina,"/grupos/pedir-vaga","id="+id+"&embarqueEndereco=Muito+longe&embarqueEnderecoLatitude=-8.20&embarqueEnderecoLongitude=-35.10&quando=viagem&voltar="+pagina);
            assertTrue(negado.body().contains("além de 3 km"));assertEquals(1,tx.ler(()->banco.listar(Participacao.class).stream().filter(p->p.getGrupo().equals(id)).count()).intValue());
            agir(gui,pagina,"/grupos/pedir-vaga","id="+id+"&embarqueEndereco=Perto+da+saida&embarqueEnderecoLatitude=-8.056&embarqueEnderecoLongitude=-34.921&quando=viagem&voltar="+pagina);
            assertEquals("SOLICITADA",participacao(id,usuario("guilherme@comparticar.local")).getEstado());
        }finally{tx.alterar(()->{viagens.cancelarGrupo(usuario("joao@comparticar.local"),id);return null;});}
    }
    @Test void agendamentoPassadoMostraErroSemApagarEnderecos()throws Exception{
        var c=login("joao@comparticar.local");String data=LocalDateTime.now(clock).minusMinutes(2).toString();
        var pagina=agir(c,"/intencoes","/grupos/criar-endereco","origemEndereco=Endereco+que+deve+continuar&destinoEndereco=Outro+local&quando=agendar&saidaMarcada="+enc(data)+"&janela=30&capacidade=2&voltar=/intencoes");
        assertTrue(pagina.body().contains("Esse horário já passou em Recife"));assertTrue(pagina.body().contains("value=\"Endereco que deve continuar\""));
    }
    @Test void agendamentoNoMinutoAtualNaoFalhaPorSegundos()throws Exception{
        ((verificacao.RelogioMutavel)clock).avancar(Duration.ofSeconds(17));var c=login("gabriel@comparticar.local");
        String minuto=LocalDateTime.now(clock).withSecond(0).withNano(0).toString();
        var pagina=agir(c,"/intencoes","/grupos/criar-endereco","origemEndereco=Saida+no+minuto+atual&origemEnderecoLatitude=-8.055&origemEnderecoLongitude=-34.92&destinoEndereco=Destino+do+minuto&destinoEnderecoLatitude=-8.06&destinoEnderecoLongitude=-34.95&quando=agendar&saidaMarcada="+enc(minuto)+"&janela=30&capacidade=2&voltar=/intencoes");
        Long id=Long.valueOf(pagina.uri().getPath().replace("/grupos/",""));
        try{assertTrue(tx.ler(()->banco.buscar(Grupo.class,id).getSaida()).isAfter(LocalDateTime.now(clock)));}
        finally{tx.alterar(()->{viagens.cancelarGrupo(usuario("gabriel@comparticar.local"),id);return null;});}
    }
    @Test void favoritoAbrePlanejamentoEViagensExpiradasDeOutrosNaoAparecem()throws Exception{
        var c=login("joao@comparticar.local");Long u=usuario("joao@comparticar.local");
        agir(c,"/pessoais","/favoritos/salvar","nome=Minha+faculdade+favorita&endereco=Rua+do+favorito+123&voltar=/pessoais");
        Long favorito=tx.ler(()->banco.listar(Favorito.class).stream().filter(f->f.getDono().equals(u)&&f.getNome().equals("Minha faculdade favorita")).findFirst().orElseThrow().getId());
        var p=get(c,"/intencoes?favorito="+favorito+"&uso=destino");assertEquals(200,p.statusCode());assertTrue(p.body().contains("value=\"Rua do favorito 123\""));assertTrue(p.body().contains("data-favorito-para=\"origemEndereco\""));
        Long expirado=tx.alterar(()->{Grupo g=new Grupo();g.setResponsavel(usuario("gabriel@comparticar.local"));g.setEstado("EXPIRADO");g.setSaida(LocalDateTime.now(clock).minusDays(3));g.setLimite(LocalDateTime.now(clock).minusDays(2));g.setCapacidade(4);g.setMetodo("IGUALITARIO");return banco.salvar(g).getId();});
        p=get(c,"/grupos");assertEquals(200,p.statusCode());assertFalse(p.body().contains("href=\"/grupos/"+expirado+"\""));
    }
    @Test void gruposSemCoordenadasAbremDepoisDasDespesas()throws Exception{
        var joao=login("joao@comparticar.local");
        LocalDateTime inicio=LocalDateTime.now(clock).plusDays(2),fim=inicio.plusHours(1);
        tx.alterar(()->viagens.criarGrupoEndereco(usuario("joao@comparticar.local"),"Rua sem mapa","Faculdade sem mapa",inicio,fim,2,30));
        for(String caminho:java.util.List.of("/despesas","/grupos","/painel","/intencoes","/grupos")){
            var pagina=get(joao,caminho);assertEquals(200,pagina.statusCode(),caminho);assertFalse(pagina.body().contains("Whitelabel Error Page"));
        }
    }
    @Test void planejamentoSalvaTrajetoSemDuracaoERetomaSemDuplicarIntencao()throws Exception{
        var gabriel=login("gabriel@comparticar.local");Long u=usuario("gabriel@comparticar.local");
        var grupos=get(gabriel,"/grupos");assertEquals(200,grupos.statusCode());
        assertFalse(grupos.body().contains("action=\"/grupos/criar-endereco\""));assertFalse(grupos.body().contains("Criar grupo usando uma intenção"));
        LocalDateTime inicio=LocalDateTime.now(clock).plusDays(4),fim=inicio.plusHours(1);
        String campos="origemEndereco=Rua+Salva+do+Gabriel&origemEnderecoLatitude=-8.055&origemEnderecoLongitude=-34.92&destinoEndereco=Faculdade+Salva&destinoEnderecoLatitude=-8.06&destinoEnderecoLongitude=-34.95&inicio="+enc(inicio.toString())+"&fim="+enc(fim.toString())+"&voltar=/intencoes";
        long gruposAntes=tx.ler(()->banco.listar(Grupo.class).size());
        var salvo=agir(gabriel,"/intencoes","/intencoes/salvar",campos);assertTrue(salvo.body().contains("Trajetos salvos"));
        assertEquals(gruposAntes,tx.ler(()->banco.listar(Grupo.class).size()).longValue());
        Intencao i=tx.ler(()->banco.listar(Intencao.class).stream().filter(x->x.getEstudante().equals(u)&&banco.buscar(Ponto.class,x.getOrigem()).getNome().equals("Rua Salva do Gabriel")).findFirst().orElseThrow());
        var invasor=get(login("joao@comparticar.local"),"/intencoes?intencao="+i.getId());
        assertEquals("/painel",invasor.uri().getPath());assertFalse(invasor.body().contains("Rua Salva do Gabriel"));
        var retomado=get(gabriel,"/intencoes?intencao="+i.getId());assertEquals(200,retomado.statusCode());
        assertTrue(retomado.body().contains("Rua Salva do Gabriel"));assertTrue(retomado.body().contains("data-lat-inicial=\"-8.055\""));
        // Retomar e publicar não precisa criar outra intenção nem apagar a localização anterior.
        long intencoesAntes=tx.ler(()->banco.listar(Intencao.class).size());
        String semCoordenadas="id="+i.getId()+"&origemEndereco=Rua+Salva+do+Gabriel&destinoEndereco=Faculdade+Salva&inicio="+enc(inicio.toString())+"&fim="+enc(fim.toString())+"&capacidade=3&duracao=40&voltar=/intencoes";
        var criado=agir(gabriel,"/intencoes?intencao="+i.getId(),"/grupos/criar-endereco",semCoordenadas);assertTrue(criado.uri().getPath().matches("/grupos/[0-9]+"));
        assertEquals(intencoesAntes,tx.ler(()->banco.listar(Intencao.class).size()).longValue());
        assertEquals(i.getOrigem(),tx.ler(()->banco.buscar(Intencao.class,i.getId()).getOrigem()));
        var ajuste=get(gabriel,"/intencoes?intencao="+i.getId());assertEquals(200,ajuste.statusCode());
        assertFalse(ajuste.body().contains("Publicar viagem e criar grupo"));assertTrue(ajuste.body().contains("Salvar alterações do trajeto"));
    }
    @Test void fluxoHttpDeEnderecosAteRateio()throws Exception{
        var joao=login("joao@comparticar.local");var gui=login("guilherme@comparticar.local");var bia=login("gabriel@comparticar.local");
        Long u1=usuario("joao@comparticar.local"),u2=usuario("guilherme@comparticar.local");
        LocalDateTime inicio=LocalDateTime.now(clock).plusMinutes(5),fim=inicio.plusHours(1);
        var criado=agir(joao,"/intencoes","/grupos/criar-endereco","voltar=/intencoes&origemEndereco="+enc("Rua Livre, 10, Recife")+"&origemEnderecoLatitude=-8.05&origemEnderecoLongitude=-34.91&destinoEndereco="+enc("Universidade Teste, Recife")+"&destinoEnderecoLatitude=-8.06&destinoEnderecoLongitude=-34.95&inicio="+enc(inicio.toString())+"&fim="+enc(fim.toString())+"&capacidade=3&duracao=35");
        String caminho=criado.uri().getPath();assertTrue(caminho.matches("/grupos/[0-9]+"));Long g=Long.valueOf(caminho.substring(caminho.lastIndexOf('/')+1));
        assertTrue(criado.body().contains("Meu grupo"));assertTrue(criado.body().contains("data-mapa-grupo"));
        assertTrue(get(joao,"/grupos").body().contains("Gerenciar meu grupo"));
        var visitante=get(gui,caminho);assertTrue(visitante.body().contains("/grupos/pedir-vaga"));assertFalse(visitante.body().contains("data-mapa-grupo"));assertFalse(visitante.body().contains("action=\"/grupos/aprovar\""));
        agir(gui,caminho,"/grupos/pedir-vaga","id="+g+"&voltar="+caminho+"&embarqueEndereco="+enc("Endereço privado do Guilherme")+"&embarqueEnderecoLatitude=-8.054&embarqueEnderecoLongitude=-34.92&inicio="+enc(inicio.toString())+"&fim="+enc(fim.toString()));
        Participacao p=participacao(g,u2);assertEquals("SOLICITADA",p.getEstado());
        assertTrue(get(joao,caminho).body().contains("Endereço privado do Guilherme"));assertFalse(get(bia,caminho).body().contains("Endereço privado do Guilherme"));
        agir(joao,caminho,"/grupos/decidir","id="+p.getId()+"&aceitar=sim&voltar="+caminho);
        int versao=tx.ler(()->banco.buscar(Grupo.class,g).getVersaoPlano());
        agir(joao,caminho,"/grupos/aprovar","id="+g+"&versao="+versao+"&voltar="+caminho);
        agir(gui,caminho,"/grupos/aprovar","id="+g+"&versao="+versao+"&voltar="+caminho);
        assertTrue(get(joao,caminho).body().contains("O início será liberado"));
        ((verificacao.RelogioMutavel)clock).avancar(Duration.ofMinutes(5));
        var iniciada=agir(joao,caminho,"/grupos/iniciar","id="+g+"&voltar="+caminho);assertTrue(iniciada.body().contains("Finalizar viagem e informar quem foi"));
        Long destino=tx.ler(()->banco.buscar(Grupo.class,g).getDestinoCombinado());
        agir(joao,caminho,"/grupos/registrar","id="+g+"&voltar="+caminho+"&realizada=sim&presentes="+u1+"&presentes="+u2+"&paradas="+destino+"&evidencia=Teste");
        Long registro=tx.ler(()->banco.listar(RegistroViagem.class).stream().filter(r->r.getGrupo().equals(g)).findFirst().orElseThrow().getId());
        agir(joao,caminho,"/registros/votar","id="+registro+"&aprovar=sim&voltar="+caminho);agir(gui,caminho,"/registros/votar","id="+registro+"&aprovar=sim&voltar="+caminho);
        assertTrue(get(joao,caminho).body().contains("Informar valor e comprovante da corrida"));
        var rateio=agir(joao,caminho,"/despesas/criar","grupo="+g+"&voltar="+caminho);assertTrue(rateio.uri().getPath().startsWith("/despesas/"));
        String paginaRateio=rateio.uri().getPath();Long demonstrativo=Long.valueOf(paginaRateio.substring(paginaRateio.lastIndexOf('/')+1));
        assertTrue(rateio.body().contains("Quanto custou a corrida?"));
        assertTrue(rateio.body().contains("action=\"/despesas/enviar-corrida\""));
        assertTrue(tx.ler(()->banco.buscar(Demonstrativo.class,demonstrativo).isAprovacaoAdministrativa()));
        assertFalse(rateio.body().contains("action=\"/despesas/aprovar\""));
        assertEquals(43,tx.ler(()->banco.buscar(Grupo.class,g).getDuracaoEstimadaMinutos()).intValue(),"Tempo calculado, incluindo a nova parada; ignora duração manual do POST.");
    }
}
