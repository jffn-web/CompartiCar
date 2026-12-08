package br.edu.cesar.comparticar;

import br.edu.cesar.comparticar.aplicacao.portas.Repositorio;
import br.edu.cesar.comparticar.dominio.entidades.*;
import br.edu.cesar.comparticar.infraestrutura.Transacoes;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import java.net.*;
import java.net.http.*;
import java.util.*;
import java.util.regex.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,properties={
    "spring.datasource.url=jdbc:h2:mem:vinculo_http;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop","comparticar.demo=true"})
class VinculoHttpTest {
    @LocalServerPort int porta;
    @Autowired Repositorio banco;
    @Autowired Transacoes tx;
    @AfterEach void limparArquivosDoBancoIsolado() throws Exception {
        for(Anexo a:tx.ler(() -> banco.listar(Anexo.class)))
            java.nio.file.Files.deleteIfExists(java.nio.file.Path.of("dados","comprovantes",a.getArquivo()));
    }
    private String base() { return "http://localhost:"+porta; }
    private String enc(String s) { return URLEncoder.encode(s,java.nio.charset.StandardCharsets.UTF_8); }
    private HttpClient cliente() {
        return HttpClient.newBuilder().cookieHandler(new CookieManager(null,CookiePolicy.ACCEPT_ALL)).followRedirects(HttpClient.Redirect.NORMAL).build();
    }
    private HttpResponse<String> get(HttpClient c,String path) throws Exception {
        return c.send(HttpRequest.newBuilder(URI.create(base()+path)).GET().build(),HttpResponse.BodyHandlers.ofString());
    }
    private HttpResponse<String> post(HttpClient c,String path,String body) throws Exception {
        return c.send(HttpRequest.newBuilder(URI.create(base()+path)).header("Content-Type","application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());
    }
    private Map<String,String> dadosCadastro(HttpClient c,String email) throws Exception {
        var dados=new LinkedHashMap<String,String>();
        dados.put("nome","Nome Teste");dados.put("email",email);dados.put("senha","Teste@12345");
        dados.put("instituicao","Faculdade Exemplo");dados.put("matricula",UUID.randomUUID().toString());
        dados.put("_csrf",csrf(get(c,"/cadastro").body()));return dados;
    }
    private HttpResponse<String> enviar(HttpClient c,String rota,Map<String,String> dados,byte[] arquivo) throws Exception {
        if(arquivo==null)return post(c,rota,dados.entrySet().stream().map(e->enc(e.getKey())+"="+enc(e.getValue())).collect(java.util.stream.Collectors.joining("&")));
        String limite="CompartiCar"+UUID.randomUUID();var corpo=new java.io.ByteArrayOutputStream();
        for(var campo:dados.entrySet())corpo.write(("--"+limite+"\r\nContent-Disposition: form-data; name=\""+campo.getKey()+"\"\r\n\r\n"+campo.getValue()+"\r\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        corpo.write(("--"+limite+"\r\nContent-Disposition: form-data; name=\"documento\"; filename=\"matricula-teste.pdf\"\r\nContent-Type: application/pdf\r\n\r\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        corpo.write(arquivo);corpo.write(("\r\n--"+limite+"--\r\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return c.send(HttpRequest.newBuilder(URI.create(base()+rota)).header("Content-Type","multipart/form-data; boundary="+limite).POST(HttpRequest.BodyPublishers.ofByteArray(corpo.toByteArray())).build(),HttpResponse.BodyHandlers.ofString());
    }
    private boolean existe(String email){return tx.ler(()->banco.listar(Conta.class).stream().anyMatch(c->c.getEmail().equals(email)));}
    private byte[] pdf(){return "%PDF-1.4\nDOCUMENTO FICTICIO PARA TESTES\n%%EOF".getBytes(java.nio.charset.StandardCharsets.UTF_8);}

    @Test void cadastroExigeArquivoOuLinkEConservaDadosSemGuardarSenha() throws Exception {
        var c=cliente();String email="sem-prova-"+UUID.randomUUID()+"@teste.example";var dados=dadosCadastro(c,email);
        var script=get(c,"/js/vinculo.js");assertEquals(200,script.statusCode());assertEquals("/js/vinculo.js",script.uri().getPath());assertTrue(script.body().contains("setCustomValidity"));
        var semProva=enviar(c,"/cadastro",dados,null);
        assertEquals("/cadastro",semProva.uri().getPath());assertTrue(semProva.body().contains("Envie um comprovante de matrícula"));
        assertTrue(semProva.body().contains("value=\"Nome Teste\""));assertTrue(semProva.body().contains("value=\""+email+"\""));
        assertFalse(semProva.body().contains("value=\"Teste@12345\""));assertFalse(existe(email));
        for(String prova:List.of("texto sem documento","javascript:alert(1)","anexo:1")){
            dados.put("comprovante",prova);var invalido=enviar(c,"/cadastro",dados,null);
            assertEquals("/cadastro",invalido.uri().getPath());assertTrue(invalido.body().contains("Informe um link válido"));assertFalse(existe(email));
        }
    }
    @Test void camposPessoaisObrigatoriosContinuamValidadosNoServidor() throws Exception {
        var c=cliente();String email="campos-"+UUID.randomUUID()+"@teste.example";var dados=dadosCadastro(c,email);
        dados.put("comprovante","https://example.com/matricula-teste.pdf");
        for(String campo:List.of("nome","email","senha","instituicao","matricula")){
            var incompleto=new LinkedHashMap<>(dados);incompleto.put(campo,"");
            assertEquals("/cadastro",enviar(c,"/cadastro",incompleto,null).uri().getPath(),campo);assertFalse(existe(email));
        }
    }
    @Test void somentePdfCriaPendenteEAdministradorAbreMesmoArquivo() throws Exception {
        var c=cliente();String email="pdf-"+UUID.randomUUID()+"@teste.example";var dados=dadosCadastro(c,email);
        var criado=enviar(c,"/cadastro",dados,pdf());assertEquals("/entrar",criado.uri().getPath());
        Conta conta=conta(email);assertEquals("PENDENTE",conta.getVinculo());assertTrue(conta.getComprovante().startsWith("anexo:"));
        var admin=login("admin@comparticar.local","Demo@12345");
        var arquivo=get(admin,"/comprovantes/"+conta.getComprovante().substring(6));
        assertEquals(200,arquivo.statusCode());assertTrue(arquivo.headers().firstValue("Content-Type").orElse("").contains("application/pdf"));assertEquals(new String(pdf(),java.nio.charset.StandardCharsets.UTF_8),arquivo.body());
        var titular=login(email,"Teste@12345");
        alterar(admin,"/admin","/admin/vinculo","id="+conta.getId()+"&aprovar=sim&voltar=/admin");
        // Salvar o nome sem enviar documento novo conserva o anexo e a aprovacao.
        alterar(titular,"/conta","/conta/atualizar","nome=Nome+Corrigido&instituicao="+enc(conta.getInstituicao())+"&matricula="+enc(conta.getMatricula())+"&voltar=/conta");
        assertEquals(conta.getComprovante(),conta(email).getComprovante());assertEquals("APROVADO",conta(email).getVinculo());
    }
    @Test void somenteLinkCriaPendenteEPdfPodeSubstituirMesmoComLinkAntigoInvalido() throws Exception {
        var c=cliente();String email="link-"+UUID.randomUUID()+"@teste.example";var dados=dadosCadastro(c,email);
        String link="https://example.com/matricula-"+UUID.randomUUID()+".pdf";dados.put("comprovante",link);
        assertEquals("/entrar",enviar(c,"/cadastro",dados,null).uri().getPath());
        Conta conta=conta(email);assertEquals("PENDENTE",conta.getVinculo());assertEquals(link,conta.getComprovante());
        var admin=login("admin@comparticar.local","Demo@12345");
        assertTrue(get(admin,"/admin/vinculos").body().contains("href=\""+link+"\""));
        var titular=login(email,"Teste@12345");
        var mudanca=new LinkedHashMap<String,String>();mudanca.put("nome",conta.getNome());mudanca.put("instituicao",conta.getInstituicao());mudanca.put("matricula",conta.getMatricula());mudanca.put("voltar","/conta");mudanca.put("comprovante","referencia antiga");mudanca.put("_csrf",csrf(get(titular,"/conta").body()));
        assertEquals("/conta",enviar(titular,"/conta/atualizar",mudanca,pdf()).uri().getPath());
        assertTrue(conta(email).getComprovante().startsWith("anexo:"));assertEquals("PENDENTE",conta(email).getVinculo());
    }
    private String csrf(String html) {
        Matcher input=Pattern.compile("<input[^>]*name=\"_csrf\"[^>]*>").matcher(html); assertTrue(input.find(),"CSRF ausente");
        Matcher valor=Pattern.compile("value=\"([^\"]+)\"").matcher(input.group()); assertTrue(valor.find()); return valor.group(1);
    }
    private HttpClient login(String email,String senha) throws Exception {
        var c=cliente(); var entrada=get(c,"/entrar");
        var resposta=post(c,"/entrar","username="+enc(email)+"&password="+enc(senha)+"&_csrf="+enc(csrf(entrada.body())));
        assertEquals(200,resposta.statusCode()); assertEquals(email.startsWith("admin")?"/admin":"/painel",resposta.uri().getPath()); return c;
    }
    private Conta conta(String email) { return tx.ler(() -> banco.listar(Conta.class).stream().filter(c -> c.getEmail().equals(email)).findFirst().orElseThrow()); }
    private void alterar(HttpClient c,String pagina,String rota,String body) throws Exception {
        var formulario=get(c,pagina); assertEquals(200,formulario.statusCode());
        var resposta=post(c,rota,body+"&_csrf="+enc(csrf(formulario.body())));
        assertEquals(200,resposta.statusCode()); assertFalse(resposta.body().contains("Whitelabel Error Page"));
    }

    @Test void cadastroPendenteNaoLiberaUrlsOuPostsEAprovacaoLiberaMesmaSessao() throws Exception {
        String email="cadastro-"+UUID.randomUUID()+"@teste.example", matricula=UUID.randomUUID().toString();
        var publico=cliente();var cadastro=get(publico,"/cadastro");
        var resposta=post(publico,"/cadastro","nome=Conta+Teste&email="+enc(email)+"&senha=Teste%4012345&instituicao=Faculdade+Exemplo&matricula="+matricula+"&comprovante=https%3A%2F%2Fexample.com%2Fmatricula.pdf&_csrf="+enc(csrf(cadastro.body())));
        assertEquals(200,resposta.statusCode());assertEquals("/entrar",resposta.uri().getPath());
        assertTrue(resposta.body().contains("Seu comprovante aguarda aprovação"));
        Long id=conta(email).getId(); assertEquals("PENDENTE",conta(email).getVinculo());
        var estudante=login(email,"Teste@12345");
        var painel=get(estudante,"/painel");
        assertTrue(painel.body().contains("Aguardando aprovação do vínculo"));
        assertFalse(painel.body().contains("href=\"/intencoes\""));
        assertFalse(painel.body().contains("href=\"/pessoais\""));
        assertTrue(painel.body().contains("Conferir dados e comprovante"));
        assertEquals("/conta",get(estudante,"/conta").uri().getPath());
        for(String pagina:List.of("intencoes","grupos","pessoais","avaliacoes","despesas","admin","grupos/999","despesas/999")) {
            var negado=get(estudante,"/"+pagina);
            assertEquals(200,negado.statusCode());assertEquals("/painel",negado.uri().getPath(),pagina);
            assertTrue(negado.body().contains("Aguardando aprovação do vínculo"),pagina);
        }
        for(String rota:List.of("intencoes/salvar","grupos/criar","grupos/criar-endereco","grupos/pedir-vaga","grupos/ordenar","grupos/solicitar","grupos/alterar","grupos/aprovar","grupos/iniciar","grupos/registrar","favoritos/salvar","listas/salvar","itens/salvar","mensagens/salvar","avaliacoes/salvar","despesas/criar","avisos/salvar","admin/vinculo")) {
            alterar(estudante,"/painel","/"+rota,"nome=Tentativa&titulo=Tentativa&conteudo=Teste&voltar=/painel");
            assertEquals("PENDENTE",conta(email).getVinculo());
        }
        assertEquals(0,tx.ler(() -> banco.listar(Favorito.class).size()).intValue());
        assertEquals(0,tx.ler(() -> banco.listar(Checklist.class).size()).intValue());
        assertEquals(0,tx.ler(() -> banco.listar(Intencao.class).size()).intValue());
        assertEquals(0,tx.ler(() -> banco.listar(Grupo.class).size()).intValue());
        assertEquals(403,get(estudante,"/grupos/999/chat").statusCode());
        assertEquals(403,get(estudante,"/mapas/enderecos?q=Recife").statusCode());
        alterar(estudante,"/painel","/grupos/999/chat","conteudo=Teste&chave="+UUID.randomUUID());
        assertEquals(0,tx.ler(() -> banco.listar(MensagemGrupo.class).size()).intValue());

        var admin=login("admin@comparticar.local","Demo@12345");
        alterar(admin,"/admin","/admin/vinculo","id="+id+"&aprovar=nao&motivo=Documento+ilegivel&voltar=/admin");
        var rejeitado=get(estudante,"/painel");
        assertTrue(rejeitado.body().contains("Seu comprovante precisa de ajuste"));
        assertTrue(rejeitado.body().contains("Documento ilegivel"));
        assertEquals("/painel",get(estudante,"/pessoais").uri().getPath());
        alterar(estudante,"/conta","/conta/atualizar","nome=Conta+Teste&instituicao=Faculdade+Exemplo&matricula="+matricula+"&comprovante=https%3A%2F%2Fexample.com%2Fnova-matricula.pdf&voltar=/conta");
        assertEquals("PENDENTE",conta(email).getVinculo());
        alterar(admin,"/admin","/admin/vinculo","id="+id+"&aprovar=sim&voltar=/admin");
        assertEquals("APROVADO",conta(email).getVinculo());
        var aprovado=get(estudante,"/painel");
        assertFalse(aprovado.body().contains("Aguardando aprovação do vínculo"));
        assertTrue(aprovado.body().contains("href=\"/intencoes\""));
        assertEquals("/pessoais",get(estudante,"/pessoais").uri().getPath());
        alterar(estudante,"/pessoais","/favoritos/salvar","nome=Faculdade&endereco=Entrada+principal&ponto=&voltar=/pessoais");
        assertEquals(1,tx.ler(() -> banco.listar(Favorito.class).stream().filter(f -> f.getDono().equals(id)).count()).longValue());
        // Outra alteração acadêmica revoga o acesso na mesma sessão, inclusive em formulário antigo.
        alterar(estudante,"/conta","/conta/atualizar","nome=Conta+Teste&instituicao=Faculdade+Exemplo&matricula="+matricula+"&comprovante=https%3A%2F%2Fexample.com%2Foutra-matricula.pdf&voltar=/conta");
        assertEquals("PENDENTE",conta(email).getVinculo());
        alterar(estudante,"/painel","/favoritos/salvar","nome=Bloqueado&endereco=Teste&voltar=/painel");
        assertEquals(1,tx.ler(() -> banco.listar(Favorito.class).stream().filter(f -> f.getDono().equals(id)).count()).longValue());
        assertEquals("/painel",get(estudante,"/pessoais").uri().getPath());
    }
}
