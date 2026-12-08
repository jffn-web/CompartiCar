package br.edu.cesar.comparticar;

import br.edu.cesar.comparticar.aplicacao.portas.Repositorio;
import br.edu.cesar.comparticar.dominio.entidades.*;
import br.edu.cesar.comparticar.infraestrutura.Transacoes;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.*;
import java.net.*;import java.net.http.*;import java.time.*;import java.util.*;import java.util.regex.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,properties={"spring.datasource.url=jdbc:h2:mem:gestao_http;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop","comparticar.demo=true"})
class AdministracaoHttpTest {
 @TestConfiguration static class Tempo{@Bean @Primary Clock tempo(){return new verificacao.RelogioMutavel();}}
 @LocalServerPort int porta;@Autowired Repositorio banco;@Autowired Transacoes tx;@Autowired Clock clock;
 String enc(String s){return URLEncoder.encode(s,java.nio.charset.StandardCharsets.UTF_8);}
 HttpResponse<String> get(HttpClient c,String p)throws Exception{return c.send(HttpRequest.newBuilder(URI.create("http://localhost:"+porta+p)).GET().build(),HttpResponse.BodyHandlers.ofString());}
 String csrf(String h){var m=Pattern.compile("<input[^>]*name=\"_csrf\"[^>]*>").matcher(h);assertTrue(m.find());var v=Pattern.compile("value=\"([^\"]+)\"").matcher(m.group());assertTrue(v.find());return v.group(1);}
 HttpResponse<String> post(HttpClient c,String p,String b)throws Exception{return c.send(HttpRequest.newBuilder(URI.create("http://localhost:"+porta+p)).header("Content-Type","application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(b)).build(),HttpResponse.BodyHandlers.ofString());}
 HttpClient login(String nome)throws Exception{var c=HttpClient.newBuilder().cookieHandler(new CookieManager(null,CookiePolicy.ACCEPT_ALL)).followRedirects(HttpClient.Redirect.NORMAL).build();var pg=get(c,"/entrar");var r=post(c,"/entrar","username="+enc(nome+"@comparticar.local")+"&password=Demo%4012345&_csrf="+enc(csrf(pg.body())));assertEquals(nome.startsWith("admin")?"/admin":"/painel",r.uri().getPath());assertEquals(200,r.statusCode());return c;}
 HttpResponse<String> agir(HttpClient c,String pagina,String acao,String campos)throws Exception{var pg=get(c,pagina);assertEquals(200,pg.statusCode(),pg.body());var r=post(c,acao,campos+"&_csrf="+enc(csrf(pg.body())));assertEquals(200,r.statusCode(),r.body());assertFalse(r.body().contains("Whitelabel"));return r;}
 Long u(String nome){return tx.ler(()->banco.listar(Conta.class).stream().filter(c->c.getEmail().equals(nome+"@comparticar.local")).findFirst().orElseThrow().getId());}
 @Test void duasContasAdministrativasTemMenuProprioEBloqueioDeAcoesEstudantis()throws Exception{
  for(String nome:List.of("admin","admin2")){var a=login(nome);String h=get(a,"/admin").body();assertTrue(h.contains("Cadastros e vínculos"));assertTrue(h.contains("Histórico de decisões"));assertFalse(h.contains("href=\"/intencoes\""));assertFalse(h.contains("Situação do cadastro"));
   for(String p:List.of("/intencoes","/grupos","/pessoais","/avaliacoes","/despesas"))assertEquals("/admin",get(a,p).uri().getPath());
   for(String p:List.of("resumo","vinculos","usuarios","viagens","financeiro","avisos","historico","conta")){var r=get(a,"/admin/"+p);assertEquals(200,r.statusCode(),p+":"+r.body());}
   long antes=tx.ler(()->banco.listar(Favorito.class).size());agir(a,"/admin","/favoritos/salvar","nome=Favorito+ilegal&endereco=Rua&voltar=/admin");assertEquals(antes,tx.ler(()->banco.listar(Favorito.class).size()).longValue());
   long grupos=tx.ler(()->banco.listar(Grupo.class).size());agir(a,"/admin","/grupos/criar-endereco","origemEndereco=Rua&destinoEndereco=Destino&voltar=/admin");assertEquals(grupos,tx.ler(()->banco.listar(Grupo.class).size()).longValue());
   assertEquals(403,get(a,"/mapas/enderecos?q=Recife").statusCode());
  }
  var j=login("joao");assertEquals("/painel",get(j,"/admin/usuarios").uri().getPath());String pg=get(j,"/painel").body();assertTrue(pg.contains("Planejar viagem"));assertFalse(pg.contains("menu-admin"));
 }
 @Test void avisosTemCicloCompletoDeGravacaoExibicaoEdicaoEExclusao()throws Exception{
  var a=login("admin2");var j=login("joao");String titulo="Aviso-"+UUID.randomUUID();agir(a,"/admin/avisos","/avisos/salvar","titulo="+titulo+"&conteudo=Conteudo+original&voltar=/admin/avisos");
  Long id=tx.ler(()->banco.listar(Aviso.class).stream().filter(x->x.getTitulo().equals(titulo)).findFirst().orElseThrow().getId());assertFalse(get(j,"/painel").body().contains(titulo));
  agir(a,"/admin/avisos","/avisos/acao","id="+id+"&decisao=publicar&voltar=/admin/avisos");assertTrue(get(j,"/painel").body().contains(titulo));
  agir(a,"/admin/avisos","/avisos/salvar","id="+id+"&titulo=Alteracao+proibida&conteudo=X&voltar=/admin/avisos");assertEquals(titulo,tx.ler(()->banco.buscar(Aviso.class,id).getTitulo()));
  agir(a,"/admin/avisos","/avisos/acao","id="+id+"&decisao=retirar&voltar=/admin/avisos");agir(a,"/admin/avisos","/avisos/salvar","id="+id+"&titulo="+titulo+"&conteudo=Conteudo+revisado&voltar=/admin/avisos");assertEquals("Conteudo revisado",tx.ler(()->banco.buscar(Aviso.class,id).getConteudo()));
  agir(j,"/painel","/avisos/acao","id="+id+"&decisao=excluir&voltar=/painel");assertTrue(tx.ler(()->banco.listar(Aviso.class).stream().anyMatch(x->x.getId().equals(id))));
  agir(a,"/admin/avisos","/avisos/acao","id="+id+"&decisao=excluir&voltar=/admin/avisos");assertFalse(tx.ler(()->banco.listar(Aviso.class).stream().anyMatch(x->x.getId().equals(id))));assertTrue(get(a,"/admin/historico").body().contains("Administrador Auxiliar"));
 }
 @Test void apresentacaoPessoalPermiteCrudDoTitularSemEditarReputacao()throws Exception{
  var j=login("joao");var g=login("guilherme");var a=login("admin");Long id=u("joao");String p="/perfis/"+id;
  agir(j,p,p+"/salvar","curso=Ciencia+da+Computacao&turno=NOITE&sobre=Prefiro+combinar+pelo+chat");var perfil=tx.ler(()->banco.listar(ApresentacaoPessoal.class).stream().filter(x->x.getDono().equals(id)).findFirst().orElseThrow());
  assertTrue(get(g,p).body().contains("Prefiro combinar pelo chat"));assertFalse(get(g,p).body().contains("Salvar apresentação"));
  agir(g,p,p+"/salvar","curso=Invadido&turno=MANHA&sobre=Alterado");assertEquals("Ciencia da Computacao",tx.ler(()->banco.buscar(ApresentacaoPessoal.class,perfil.getId()).getCurso()));
  agir(a,"/admin",p+"/salvar","curso=Invadido&turno=MANHA&sobre=Alterado");assertEquals("Ciencia da Computacao",tx.ler(()->banco.buscar(ApresentacaoPessoal.class,perfil.getId()).getCurso()));
  agir(j,p,p+"/salvar","curso=Curso&turno=INVALIDO&sobre="+"a".repeat(301));assertEquals("Ciencia da Computacao",tx.ler(()->banco.buscar(ApresentacaoPessoal.class,perfil.getId()).getCurso()));
  agir(j,p,p+"/salvar","curso=Curso+atualizado&turno=MANHA&sobre="+enc("<script>alert(1)</script>")+"&nota=5&vinculo=APROVADO");String html=get(g,p).body();assertTrue(html.contains("Curso atualizado"));assertTrue(html.contains("&lt;script&gt;"));assertFalse(html.contains("<script>alert(1)</script>"));
  long notas=tx.ler(()->banco.listar(Avaliacao.class).size());agir(j,p,p+"/excluir","");assertFalse(tx.ler(()->banco.listar(ApresentacaoPessoal.class).stream().anyMatch(x->x.getDono().equals(id))));assertEquals(notas,tx.ler(()->banco.listar(Avaliacao.class).size()).longValue());assertTrue(tx.ler(()->banco.buscar(Conta.class,id).getAtiva()));
 }
 @Test void analiseDeViagemContinuaFuncionandoNaAreaDeGestao()throws Exception{
  Long[] ids=tx.alterar(()->{Grupo g=new Grupo();g.setResponsavel(u("joao"));g.setEstado("AGUARDANDO_REGISTRO");banco.salvar(g);RegistroViagem r=new RegistroViagem();r.setGrupo(g.getId());r.setAutor(u("joao"));r.setEstado("CONTESTADO");r.setRealizada(false);r.setVersao(1);r.setEvidencia("Informacao para analise");banco.salvar(r);return new Long[]{g.getId(),r.getId()};});
  var a=login("admin");String p="/admin/viagens/"+ids[0];assertTrue(get(a,p).body().contains("Assumir análise"));assertEquals(p,get(a,"/grupos/"+ids[0]).uri().getPath());
  agir(a,p,"/registros/abrir","id="+ids[1]+"&voltar="+p);assertEquals("EM_ANALISE",tx.ler(()->banco.buscar(RegistroViagem.class,ids[1]).getEstado()));
  agir(a,p,"/registros/decidir","id="+ids[1]+"&decisao=inconclusivo&motivo=Teste&voltar="+p);assertEquals("EM_ANALISE",tx.ler(()->banco.buscar(RegistroViagem.class,ids[1]).getEstado()));
  ((verificacao.RelogioMutavel)clock).avancar(Duration.ofHours(73));agir(a,p,"/registros/decidir","id="+ids[1]+"&decisao=inconclusivo&motivo=Evidencias+insuficientes&voltar="+p);assertEquals("INCONCLUSIVO",tx.ler(()->banco.buscar(RegistroViagem.class,ids[1]).getEstado()));
 }
}
