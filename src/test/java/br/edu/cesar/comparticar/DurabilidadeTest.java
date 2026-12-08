package br.edu.cesar.comparticar;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;import java.net.*;import java.net.http.*;import java.time.*;import java.util.*;import java.util.concurrent.TimeUnit;import java.util.regex.*;
import static org.junit.jupiter.api.Assertions.*;

/** Reinicia o H2 em arquivo apos encerrar o processo imediatamente, sem mexer em dados/. */
class DurabilidadeTest {
 @TempDir Path pasta;
 HttpClient cliente(){return HttpClient.newBuilder().cookieHandler(new CookieManager(null,CookiePolicy.ACCEPT_ALL)).followRedirects(HttpClient.Redirect.NORMAL).build();}
 HttpResponse<String> get(HttpClient c,String url)throws Exception{return c.send(HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(8)).GET().build(),HttpResponse.BodyHandlers.ofString());}
 String csrf(String h){var m=Pattern.compile("<input[^>]*name=\"_csrf\"[^>]*>").matcher(h);assertTrue(m.find());var v=Pattern.compile("value=\"([^\"]+)\"").matcher(m.group());assertTrue(v.find());return v.group(1);}
 String enc(String s){return URLEncoder.encode(s,java.nio.charset.StandardCharsets.UTF_8);}
 HttpResponse<String> post(HttpClient c,String url,String body)throws Exception{return c.send(HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(8)).header("Content-Type","application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());}
 HttpClient login(String base)throws Exception{
  // Tomcat pode aceitar conexões instantes antes do ApplicationRunner terminar a carga demo.
  for(int n=0;n<40;n++){var c=cliente();var p=get(c,base+"/entrar");var r=post(c,base+"/entrar","username=joao%40comparticar.local&password=Demo%4012345&_csrf="+enc(csrf(p.body())));if(r.uri().getPath().equals("/painel")){assertEquals(200,r.statusCode());return c;}Thread.sleep(150);}
  throw new AssertionError("Conta de demonstração não ficou disponível após iniciar o servidor.");
 }

 Process iniciar(int porta,int rodada)throws Exception{
  String cp=Arrays.stream(System.getProperty("surefire.test.class.path",System.getProperty("java.class.path")).split(java.io.File.pathSeparator)).filter(p->!p.replace('\\','/').endsWith("/target/test-classes")).collect(java.util.stream.Collectors.joining(java.io.File.pathSeparator));
  String java=Path.of(System.getProperty("java.home"),"bin",System.getProperty("os.name").startsWith("Windows")?"java.exe":"java").toString();
  // Usa os mesmos parametros de durabilidade da aplicacao, trocando somente o arquivo.
  var configuracao=new Properties();
  var recursos=Path.of(ComparticarApplication.class.getProtectionDomain().getCodeSource().getLocation().toURI());
  try(var entrada=Files.newInputStream(recursos.resolve("application.properties"))){configuracao.load(entrada);}
  String original=configuracao.getProperty("spring.datasource.url");
  assertNotNull(original,"URL do banco ausente na configuracao da aplicacao");
  assertTrue(original.startsWith("jdbc:h2:file:"),"O teste espera o banco H2 em arquivo");
  assertTrue(original.contains(";WRITE_DELAY=0"),"Gravacao imediata do H2 precisa estar habilitada na aplicacao");
  String parametros=original.substring(original.indexOf(';'));
  String banco="jdbc:h2:file:"+pasta.resolve("banco").toAbsolutePath().toString().replace('\\','/')+parametros;
  return new ProcessBuilder(java,"-cp",cp,"br.edu.cesar.comparticar.ComparticarApplication","--server.port="+porta,"--spring.datasource.url="+banco,"--spring.jpa.hibernate.ddl-auto=update","--comparticar.demo=true").redirectErrorStream(true).redirectOutput(pasta.resolve("servidor-"+rodada+".log").toFile()).start();
 }
 void pronto(Process p,String base,int rodada)throws Exception{var c=cliente();long fim=System.nanoTime()+TimeUnit.SECONDS.toNanos(35);while(System.nanoTime()<fim){if(!p.isAlive())fail(Files.readString(pasta.resolve("servidor-"+rodada+".log")));try{if(get(c,base+"/entrar").statusCode()==200)return;}catch(java.io.IOException esperado){}Thread.sleep(150);}fail("Servidor não iniciou no prazo");}
 // destroy() pode ser normal no Linux e forcado no Windows. Testa o mesmo caso em ambos.
 void parar(Process p)throws Exception{if(p.isAlive())p.destroyForcibly();assertTrue(p.waitFor(12,TimeUnit.SECONDS),"Processo do teste nao encerrou");}
 @Test void apresentacaoContinuaSalvaAposEncerrarEReabrirServidor()throws Exception{
  int porta;try(var s=new java.net.ServerSocket(0)){porta=s.getLocalPort();}String base="http://localhost:"+porta;String perfil=null;Process processo=iniciar(porta,1);
  try{pronto(processo,base,1);var c=login(base);var m=Pattern.compile("href=\"(/perfis/[0-9]+)\"").matcher(get(c,base+"/painel").body());assertTrue(m.find(),"Link de perfil ausente: "+get(c,base+"/painel").body());perfil=m.group(1);var pagina=get(c,base+perfil);var r=post(c,base+perfil+"/salvar","curso=Persistencia+em+arquivo&turno=NOITE&sobre=Conteudo+que+precisa+continuar&_csrf="+enc(csrf(pagina.body())));assertEquals(200,r.statusCode());assertTrue(r.body().contains("Conteudo que precisa continuar"),"Salvamento: "+r.uri()+" "+r.body());}finally{parar(processo);}
  assertTrue(Files.exists(pasta.resolve("banco.mv.db")));processo=iniciar(porta,2);
  try{pronto(processo,base,2);var c=login(base);var r=get(c,base+perfil);assertEquals(200,r.statusCode());assertEquals(perfil,r.uri().getPath(),"Perfil deixou de estar acessivel apos reiniciar");assertTrue(r.body().contains("Persistencia em arquivo"),"Curso salvo nao foi preservado apos reiniciar");assertTrue(r.body().contains("Conteudo que precisa continuar"),"Apresentacao salva nao foi preservada apos reiniciar");}finally{parar(processo);}
 }
}
