package br.edu.cesar.comparticar;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import java.net.*;
import java.net.http.*;
import java.util.regex.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,properties={"spring.datasource.url=jdbc:h2:mem:telas;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop","comparticar.demo=true"})
class TelasTest {
    @LocalServerPort int porta;
    @Test void cssDisponivelSemLogin() throws Exception {
        HttpClient cliente=HttpClient.newHttpClient();
        var resposta=cliente.send(HttpRequest.newBuilder(URI.create("http://localhost:"+porta+"/css/app.css")).GET().build(),HttpResponse.BodyHandlers.ofString());
        assertEquals(200,resposta.statusCode(),"O CSS deve abrir sem login e sem conflito com rotas POST.");
        assertTrue(resposta.headers().firstValue("Content-Type").orElse("").startsWith("text/css"));
        assertTrue(resposta.body().contains(":root"));
    }
    @Test void paginasRenderizamDepoisDoLogin() throws Exception {
        CookieManager cookies=new CookieManager(null,CookiePolicy.ACCEPT_ALL);
        HttpClient cliente=HttpClient.newBuilder().cookieHandler(cookies).followRedirects(HttpClient.Redirect.NORMAL).build();
        String base="http://localhost:"+porta;
        var entrada=cliente.send(HttpRequest.newBuilder(URI.create(base+"/entrar")).GET().build(),HttpResponse.BodyHandlers.ofString());
        assertEquals(200,entrada.statusCode());
        Matcher campo=Pattern.compile("<input[^>]*name=\"_csrf\"[^>]*>").matcher(entrada.body());assertTrue(campo.find(),"Token CSRF ausente no formulário.");
        Matcher valor=Pattern.compile("value=\"([^\"]+)\"").matcher(campo.group());assertTrue(valor.find());
        String corpo="username=admin%40comparticar.local&password=Demo%4012345&_csrf="+URLEncoder.encode(valor.group(1),java.nio.charset.StandardCharsets.UTF_8);
        var login=cliente.send(HttpRequest.newBuilder(URI.create(base+"/entrar")).header("Content-Type","application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(corpo)).build(),HttpResponse.BodyHandlers.ofString());
        assertEquals("/admin",login.uri().getPath(),"Login não foi concluído.");
        var script=cliente.send(HttpRequest.newBuilder(URI.create(base+"/js/app.js")).GET().build(),HttpResponse.BodyHandlers.ofString());
        assertEquals(200,script.statusCode(),"O JavaScript também deve abrir sem conflito com rotas POST.");
        assertFalse(script.body().isBlank());
        for(String pagina:new String[]{"painel","intencoes","grupos","pessoais","avaliacoes","conta","admin","despesas"}){
            var resposta=cliente.send(HttpRequest.newBuilder(URI.create(base+"/"+pagina)).GET().build(),HttpResponse.BodyHandlers.ofString());
            assertEquals(200,resposta.statusCode(),pagina+": "+resposta.body());assertTrue(resposta.body().contains("CompartiCar"));assertFalse(resposta.body().contains("Whitelabel Error Page"));
        }
        var ataque=cliente.send(HttpRequest.newBuilder(URI.create(base+"/avisos/salvar")).header("Content-Type","application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString("titulo=X&conteudo=X")).build(),HttpResponse.BodyHandlers.ofString());
        assertEquals(403,ataque.statusCode(),"Uma alteração sem token CSRF deve ser bloqueada.");
    }
}
