package br.edu.cesar.comparticar;

import br.edu.cesar.comparticar.aplicacao.*;
import br.edu.cesar.comparticar.aplicacao.portas.Repositorio;
import br.edu.cesar.comparticar.dominio.entidades.*;
import br.edu.cesar.comparticar.infraestrutura.Transacoes;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import java.util.regex.*;
import static org.junit.jupiter.api.Assertions.*;

/** Exercita HTTP, arquivos, persistência JPA e autorização; não depende de mapas externos. */
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,properties={"spring.datasource.url=jdbc:h2:mem:pagamentos_perfis;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop","comparticar.demo=true"})
class PagamentosEPerfisHttpTest {
    @LocalServerPort int porta; @Autowired Repositorio banco; @Autowired Transacoes tx;
    @Autowired Clock clock; @Autowired Cobrancas cobrancas; @Autowired Financas financas; @Autowired Utilidades util;
    String enc(String s){return URLEncoder.encode(s,StandardCharsets.UTF_8);}
    HttpResponse<String> get(HttpClient c,String path)throws Exception{return c.send(HttpRequest.newBuilder(URI.create("http://localhost:"+porta+path)).GET().build(),HttpResponse.BodyHandlers.ofString());}
    String csrf(String h){Matcher m=Pattern.compile("<input[^>]*name=\"_csrf\"[^>]*>").matcher(h);assertTrue(m.find());Matcher v=Pattern.compile("value=\"([^\"]+)\"").matcher(m.group());assertTrue(v.find());return v.group(1);}
    HttpResponse<String> post(HttpClient c,String path,String body)throws Exception{return c.send(HttpRequest.newBuilder(URI.create("http://localhost:"+porta+path)).header("Content-Type","application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());}
    HttpClient login(String nome)throws Exception{var c=HttpClient.newBuilder().cookieHandler(new CookieManager(null,CookiePolicy.ACCEPT_ALL)).followRedirects(HttpClient.Redirect.NORMAL).build();var p=get(c,"/entrar");var r=post(c,"/entrar","username="+enc(nome+"@comparticar.local")+"&password=Demo%4012345&_csrf="+enc(csrf(p.body())));assertEquals(nome.startsWith("admin")?"/admin":"/painel",r.uri().getPath());return c;}
    HttpResponse<String> agir(HttpClient c,String pagina,String acao,String body)throws Exception{var p=get(c,pagina);assertEquals(200,p.statusCode());var r=post(c,acao,body+"&voltar="+pagina+"&_csrf="+enc(csrf(p.body())));assertEquals(200,r.statusCode(),r.body());assertFalse(r.body().contains("Whitelabel Error Page"));return r;}
    HttpResponse<String> upload(HttpClient c,String pagina,String acao,Map<String,String> campos,boolean arquivo,boolean pdf)throws Exception{
        var dados=new LinkedHashMap<>(campos);dados.put("voltar",pagina);dados.put("_csrf",csrf(get(c,pagina).body()));String limite="Ccar"+UUID.randomUUID().toString().replace("-","");var b=new StringBuilder();
        dados.forEach((k,v)->b.append("--").append(limite).append("\r\nContent-Disposition: form-data; name=\"").append(k).append("\"\r\n\r\n").append(v).append("\r\n"));
        if(arquivo)b.append("--").append(limite).append("\r\nContent-Disposition: form-data; name=\"documento\"; filename=\"recibo.pdf\"\r\nContent-Type: application/pdf\r\n\r\n").append(pdf?"%PDF-1.4\n% Comprovante ficticio para teste HTTP\n%%EOF":"texto que nao e PDF").append("\r\n");
        b.append("--").append(limite).append("--\r\n");var r=c.send(HttpRequest.newBuilder(URI.create("http://localhost:"+porta+acao+"?_csrf="+enc(dados.get("_csrf")))).header("Content-Type","multipart/form-data; boundary="+limite).POST(HttpRequest.BodyPublishers.ofString(b.toString())).build(),HttpResponse.BodyHandlers.ofString());assertEquals(200,r.statusCode(),r.body());return r;
    }
    Long u(String nome){return tx.ler(()->banco.listar(Conta.class).stream().filter(c->c.getEmail().equals(nome+"@comparticar.local")).findFirst().orElseThrow().getId());}
    Long viagem(String... nomes){return tx.alterar(()->{
        Long destino=banco.listar(Ponto.class).get(0).getId();Grupo g=new Grupo();g.setResponsavel(u(nomes[0]));g.setEstado("ENCERRADO");g.setSaida(LocalDateTime.now(clock).minusHours(1));g.setLimite(g.getSaida().plusMinutes(30));g.setMetodo("IGUALITARIO");g.setCapacidade(4);banco.salvar(g);
        RegistroViagem r=new RegistroViagem();r.setGrupo(g.getId());r.setAutor(g.getResponsavel());r.setEstado("ENCERRADO");r.setRealizada(true);r.setVersao(1);banco.salvar(r);g.setRegistroVigente(r.getId());banco.salvar(g);
        PercursoRealizado trecho=new PercursoRealizado();trecho.setRegistro(r.getId());trecho.setPonto(destino);trecho.setOrdem(1);trecho.setMetros(4000);trecho.setMinutos(15);banco.salvar(trecho);
        for(String nome:nomes){Presenca p=new Presenca();p.setRegistro(r.getId());p.setEstudante(u(nome));p.setDestino(destino);p.setPresente(true);banco.salvar(p);Participacao participacao=new Participacao();participacao.setGrupo(g.getId());participacao.setEstudante(u(nome));participacao.setEstado("CONFIRMADA");participacao.setNoPlanoIniciado(true);participacao.setDestino(destino);banco.salvar(participacao);}
        return g.getId();
    });}
    Long criar(HttpClient lider,Long grupo)throws Exception{var r=agir(lider,"/grupos/"+grupo,"/despesas/criar","grupo="+grupo);assertTrue(r.uri().getPath().matches("/despesas/[0-9]+"));return Long.valueOf(r.uri().getPath().substring(10));}
    Demonstrativo d(Long id){return tx.ler(()->banco.buscar(Demonstrativo.class,id));}
    Acerto ultimo(Long id){return tx.ler(()->banco.listar(Acerto.class).stream().filter(a->a.getDemonstrativo().equals(id)).max(Comparator.comparing(Acerto::getId)).orElseThrow());}
    long saldo(Long d,String nome){return tx.ler(()->financas.saldos(d).get(u(nome)));}
    String corrida(HttpClient lider,Long d,String valor)throws Exception{var r=upload(lider,"/despesas/"+d,"/despesas/enviar-corrida",Map.of("id",d.toString(),"valor",valor),true,true);assertEquals("EM_ANALISE",d(d).getEstado());return r.body();}
    void aprovar(HttpClient admin,Long d)throws Exception{agir(admin,"/despesas/"+d,"/despesas/analisar-corrida","id="+d+"&versao="+d(d).getProposta()+"&aprovar=sim");}

    @Test void reciboPdfRateioEComprovantePrecisamDeAdministrador()throws Exception{
        var joao=login("joao");var gui=login("guilherme");var admin=login("admin");var estranho=login("gabriel");Long id=criar(joao,viagem("joao","guilherme"));String pagina="/despesas/"+id;
        assertTrue(get(joao,pagina).body().contains("Quanto custou a corrida?"));assertFalse(get(gui,pagina).body().contains("action=\"/despesas/enviar-corrida\""));
        upload(joao,pagina,"/despesas/enviar-corrida",Map.of("id",id.toString(),"valor","60.00"),false,true);assertEquals("AGUARDANDO_COMPROVANTE",d(id).getEstado());
        upload(joao,pagina,"/despesas/enviar-corrida",Map.of("id",id.toString(),"valor","60.00"),true,false);assertEquals("AGUARDANDO_COMPROVANTE",d(id).getEstado());
        corrida(joao,id,"60.00");Long proposta=d(id).getProposta();assertEquals(0,saldo(id,"guilherme"));
        var partes=tx.ler(()->banco.listar(Parcela.class).stream().filter(p->p.getVersao().equals(proposta)).toList());assertEquals(2,partes.size());assertTrue(partes.stream().allMatch(p->p.getCentavos()==3000));
        agir(gui,pagina,"/despesas/analisar-corrida","id="+id+"&versao="+proposta+"&aprovar=sim");agir(gui,pagina,"/despesas/aprovar","id="+id+"&versao="+proposta+"&aprovar=sim");assertNull(d(id).getVigente());
        Long anexo=tx.ler(()->Long.valueOf(cobrancas.comprovante(d(id)).substring(6)));var pdf=get(admin,"/comprovantes/"+anexo+"?visualizar=true");assertEquals(200,pdf.statusCode());assertTrue(pdf.body().startsWith("%PDF-"));assertEquals("application/pdf",pdf.headers().firstValue("Content-Type").orElse(""));assertTrue(pdf.headers().firstValue("Content-Disposition").orElse("").startsWith("inline"));
        assertFalse(get(estranho,"/comprovantes/"+anexo).body().startsWith("%PDF-"));
        assertTrue(get(admin,"/admin/financeiro").body().contains("Analisar corrida"));assertTrue(get(admin,pagina).body().contains("action=\"/despesas/analisar-corrida\""));aprovar(admin,id);assertEquals("APROVADO",d(id).getEstado());assertEquals(-3000,saldo(id,"guilherme"));
        agir(gui,pagina,"/conta/desativar","");assertTrue(tx.ler(()->banco.buscar(Conta.class,u("guilherme")).getAtiva()));
        upload(gui,pagina,"/despesas/enviar-pagamento",Map.of("id",id.toString(),"recebedor",u("joao").toString(),"valor","30.00"),true,true);Acerto p=ultimo(id);assertEquals("EM_ANALISE",p.getEstado());assertEquals(-3000,saldo(id,"guilherme"));
        long quant=tx.ler(()->banco.listar(Acerto.class).size());upload(gui,pagina,"/despesas/enviar-pagamento",Map.of("id",id.toString(),"recebedor",u("joao").toString(),"valor","30.00"),true,true);assertEquals(quant,tx.ler(()->banco.listar(Acerto.class).size()).longValue());
        agir(joao,pagina,"/despesas/decidir","id="+p.getId()+"&decisao=confirmar");assertEquals("EM_ANALISE",ultimo(id).getEstado());
        agir(admin,pagina,"/despesas/analisar-pagamento","id="+p.getId()+"&aprovar=sim");assertEquals("QUITADO",d(id).getEstado());assertEquals(0,saldo(id,"guilherme"));assertEquals(u("admin"),ultimo(id).getAdministrador());
        agir(admin,pagina,"/despesas/analisar-pagamento","id="+p.getId()+"&aprovar=sim");assertEquals(0,saldo(id,"guilherme"));assertEquals(1,tx.ler(()->banco.listar(Acerto.class).stream().filter(a->a.getDemonstrativo().equals(id)&&a.getEstado().equals("CONFIRMADO")).count()));
    }
    @Test void recusasExigemMotivoEPermitemReenvioComHistorico()throws Exception{
        var lider=login("joao");var gui=login("guilherme");var admin=login("admin2");Long id=criar(lider,viagem("joao","guilherme"));String p="/despesas/"+id;corrida(lider,id,"60.01");Long versao=d(id).getProposta();
        agir(admin,p,"/despesas/analisar-corrida","id="+id+"&versao="+versao+"&aprovar=nao");assertEquals("EM_ANALISE",d(id).getEstado());
        agir(admin,p,"/despesas/analisar-corrida","id="+id+"&versao="+versao+"&aprovar=nao&motivo=Recibo+ilegivel");assertEquals("RECUSADO",d(id).getEstado());assertTrue(get(lider,p).body().contains("Recibo ilegivel"));
        corrida(lider,id,"60.01");assertNotEquals(versao,d(id).getProposta());assertEquals("REJEITADO",tx.ler(()->banco.buscar(VersaoRateio.class,versao).getResultadoAnalise()));aprovar(admin,id);
        long valor=-saldo(id,"guilherme");assertTrue(valor==3000||valor==3001);upload(gui,p,"/despesas/enviar-pagamento",Map.of("id",id.toString(),"recebedor",u("joao").toString(),"valor",String.valueOf(valor/100.0)),true,true);
        Long pagamento=ultimo(id).getId();agir(admin,p,"/despesas/analisar-pagamento","id="+pagamento+"&aprovar=nao&motivo=Comprovante+de+outra+corrida");assertEquals(-valor,saldo(id,"guilherme"));assertEquals("REJEITADO",ultimo(id).getEstado());assertTrue(get(gui,p).body().contains("Comprovante de outra corrida"));
        upload(gui,p,"/despesas/enviar-pagamento",Map.of("id",id.toString(),"recebedor",u("joao").toString(),"valor",String.valueOf(valor/100.0)),true,true);agir(admin,p,"/despesas/analisar-pagamento","id="+ultimo(id).getId()+"&aprovar=sim");assertEquals("QUITADO",d(id).getEstado());
    }
    @Test void revisaoMantemPagamentosAnterioresEImpedeAprovacaoObsoleta()throws Exception{
        var lider=login("joao");var gui=login("guilherme");var admin=login("admin");Long grupo=viagem("joao","guilherme");Long id=criar(lider,grupo);String p="/despesas/"+id;corrida(lider,id,"60.00");aprovar(admin,id);
        upload(gui,p,"/despesas/enviar-pagamento",Map.of("id",id.toString(),"recebedor",u("joao").toString(),"valor","30.00"),true,true);Long pago=ultimo(id).getId();agir(admin,p,"/despesas/analisar-pagamento","id="+pago+"&aprovar=sim");
        corrida(lider,id,"80.00");aprovar(admin,id);assertEquals(-1000,saldo(id,"guilherme"));assertEquals("CONFIRMADO",tx.ler(()->banco.buscar(Acerto.class,pago).getEstado()));
        corrida(lider,id,"90.00");Long antiga=d(id).getProposta();tx.alterar(()->{Grupo g=banco.buscar(Grupo.class,grupo);RegistroViagem r=new RegistroViagem();r.setGrupo(grupo);r.setRealizada(true);r.setEstado("ENCERRADO");r.setVersao(2);banco.salvar(r);g.setRegistroVigente(r.getId());banco.salvar(g);financas.registroRevisado(grupo,r.getId());return null;});
        agir(admin,p,"/despesas/analisar-corrida","id="+id+"&versao="+antiga+"&aprovar=sim");assertEquals("REVISAO_NECESSARIA",d(id).getEstado());assertEquals(-1000,saldo(id,"guilherme"));
    }
    @Test void historicoFinanceiroAntigoPodeAdotarComprovantesSemPerderPagamento()throws Exception{
        var lider=login("joao");var admin=login("admin");Long grupo=viagem("joao","guilherme"),joao=u("joao"),gui=u("guilherme");
        Long id=tx.alterar(()->{Long d=financas.criar(joao,grupo);financas.despesa(joao,d,"Corrida anterior",6000,"Referência antiga","legado-"+grupo,Map.of(joao,6000L));financas.submeter(joao,d);Long v=banco.buscar(Demonstrativo.class,d).getProposta();financas.aprovar(joao,d,v,true,"");financas.aprovar(gui,d,v,true,"");financas.registrarAcerto(gui,d,joao,3000);Acerto a=banco.listar(Acerto.class).stream().filter(p->p.getDemonstrativo().equals(d)).findFirst().orElseThrow();financas.decidirAcerto(joao,a.getId(),"confirmar");return d;});
        assertFalse(d(id).isAprovacaoAdministrativa());assertEquals(0,saldo(id,"guilherme"));assertTrue(get(lider,"/despesas/"+id).body().contains("Enviar recibo para aprovação do administrador"));
        corrida(lider,id,"80.00");aprovar(admin,id);assertTrue(d(id).isAprovacaoAdministrativa());assertEquals(-1000,saldo(id,"guilherme"));assertEquals("CONFIRMADO",ultimo(id).getEstado());assertNull(ultimo(id).getAdministrador());
    }
    @Test void perfilAgregaNotasReaisSemExporAutoresDasRecebidas()throws Exception{
        var lider=login("joao");var gui=login("guilherme");Long g1=viagem("joao","guilherme","gabriel"),g2=viagem("joao","guilherme");Long joao=u("joao"),guilherme=u("guilherme"),gabriel=u("gabriel");
        tx.alterar(()->{util.avaliar(guilherme,g1,joao,5,"Pontual e cordial");util.avaliar(gabriel,g1,joao,4,"Boa companhia");util.avaliar(guilherme,g2,joao,5,"Encontro tranquilo");return null;});
        var perfil=tx.ler(()->util.perfil(joao));assertEquals(3,perfil.quantidade());assertEquals(14.0/3,perfil.media(),0.0001);assertEquals("Bem avaliado",perfil.destaque());assertEquals("JD",perfil.iniciais());
        var resumo=get(gui,"/perfis/"+joao);assertEquals(200,resumo.statusCode());assertTrue(resumo.body().contains("Bem avaliado"));assertFalse(resumo.body().contains("Pontual e cordial"));assertFalse(resumo.body().contains("joao@comparticar.local"));assertFalse(resumo.body().contains("DEMO-2"));
        String recebidas=get(lider,"/avaliacoes").body().split("O que disseram sobre você",2)[1];assertTrue(recebidas.contains("Pontual e cordial"));assertTrue(recebidas.contains("Avaliação anônima"));assertFalse(recebidas.contains("Guilherme Demo"));assertFalse(recebidas.contains("Gabriel Demo"));assertFalse(recebidas.contains("/grupos/"));assertFalse(recebidas.contains("autor"));
        assertEquals(Set.of("nota","comentario"),Arrays.stream(Utilidades.AvaliacaoAnonima.class.getRecordComponents()).map(java.lang.reflect.RecordComponent::getName).collect(java.util.stream.Collectors.toSet()));
        tx.alterar(()->{util.avaliar(guilherme,g2,joao,2,"Atualizada");return null;});perfil=tx.ler(()->util.perfil(joao));assertEquals(3,perfil.quantidade());assertEquals(11.0/3,perfil.media(),0.0001);assertNotEquals("Bem avaliado",perfil.destaque());
    }
}
