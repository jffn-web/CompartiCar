package br.edu.cesar.comparticar.infraestrutura;

import br.edu.cesar.comparticar.aplicacao.Financas;
import br.edu.cesar.comparticar.aplicacao.portas.Repositorio;
import br.edu.cesar.comparticar.dominio.entidades.*;
import java.nio.file.*;
import java.io.IOException;
import java.util.*;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.FileSystemResource;
import static br.edu.cesar.comparticar.dominio.Regras.*;

@Component
public class Arquivos {
    private final Repositorio banco;private final Financas financas;
    private final Path raiz=Path.of("dados","comprovantes").toAbsolutePath().normalize();
    public Arquivos(Repositorio banco,Financas financas){this.banco=banco;this.financas=financas;}
    /** Comprovacao academica: arquivo OU link. Referencias antigas proprias sao preservadas. */
    public String guardarVinculo(MultipartFile documento,Long dono,String alternativa){
        if(documento!=null && !documento.isEmpty())return guardar(documento,dono,"");
        String prova=alternativa==null?"":alternativa.trim();
        exigir(!prova.isEmpty(),"Envie um comprovante de matrícula (PDF, PNG ou JPEG) ou informe o link do documento.");
        if(dono!=null && prova.equals(banco.buscar(Conta.class,dono).getComprovante()))return guardar(null,dono,prova);
        boolean valido=false;
        try{var url=java.net.URI.create(prova);valido=Set.of("http","https").contains(String.valueOf(url.getScheme()).toLowerCase(Locale.ROOT)) && url.getHost()!=null && url.getUserInfo()==null;}catch(IllegalArgumentException ignorado){}
        exigir(valido && prova.length()<=2000,"Informe um link válido começando com https:// ou envie o arquivo do comprovante.");
        return prova;
    }
    public String guardar(MultipartFile documento,Long dono,String alternativa){
        if(documento==null || documento.isEmpty()){
            if(alternativa!=null && alternativa.startsWith("anexo:")){
                exigir(dono!=null,"Envie seu próprio comprovante.");autorizado(dono,Long.valueOf(alternativa.substring(6)));
            }
            return alternativa;
        }
        exigir(documento.getSize()<=5*1024*1024,"O arquivo deve ter até 5 MB.");
        try{
            byte[] b=documento.getBytes();
            boolean pdf=b.length>=5 && b[0]=='%' && b[1]=='P' && b[2]=='D' && b[3]=='F' && b[4]=='-';
            boolean png=b.length>=8 && (b[0]&255)==137 && b[1]=='P' && b[2]=='N' && b[3]=='G';
            boolean jpg=b.length>=3 && (b[0]&255)==255 && (b[1]&255)==216 && (b[2]&255)==255;
            exigir(pdf||png||jpg,"Envie um PDF, PNG ou JPEG.");
            String chave=UUID.randomUUID().toString();Files.createDirectories(raiz);Files.write(raiz.resolve(chave),b,StandardOpenOption.CREATE_NEW);
            if(org.springframework.transaction.support.TransactionSynchronizationManager.isSynchronizationActive())org.springframework.transaction.support.TransactionSynchronizationManager.registerSynchronization(new org.springframework.transaction.support.TransactionSynchronization(){
                @Override public void afterCompletion(int status){if(status!=STATUS_COMMITTED)try{Files.deleteIfExists(raiz.resolve(chave));}catch(IOException ignorado){}}
            });
            String nome=Optional.ofNullable(documento.getOriginalFilename()).orElse("comprovante").replaceAll("[\\\\/\\r\\n]","_");
            if(nome.length()>180)nome=nome.substring(nome.length()-180);
            Anexo anexo=new Anexo();anexo.setDono(dono);anexo.setNome(nome);anexo.setArquivo(chave);banco.salvar(anexo);return "anexo:"+anexo.getId();
        }catch(IOException e){throw new IllegalArgumentException("Não foi possível salvar o comprovante.",e);}
    }
    public void atribuir(String referencia,Long dono){if(referencia.startsWith("anexo:")){Anexo a=banco.buscar(Anexo.class,Long.valueOf(referencia.substring(6)));exigir(a.getDono()==null,"O anexo já possui titular.");a.setDono(dono);banco.salvar(a);}}
    public Anexo autorizado(Long usuario,Long id){
        Anexo a=banco.buscar(Anexo.class,id);Conta c=banco.buscar(Conta.class,usuario);String referencia="anexo:"+id;
        boolean autorizado=Objects.equals(a.getDono(),usuario) || c.getPapel().equals("ADMIN");
        for(Despesa d:banco.listar(Despesa.class))if(d.getComprovante().equals(referencia))autorizado|=financas.envolvidos(banco.buscar(VersaoRateio.class,d.getVersao()).getDemonstrativo()).contains(usuario);
        for(Demonstrativo d:banco.listar(Demonstrativo.class))if(referencia.equals(d.getComprovanteMediacao()))autorizado|=financas.envolvidos(d.getId()).contains(usuario);
        for(Acerto pagamento:banco.listar(Acerto.class))if(referencia.equals(pagamento.getComprovante()))autorizado|=Objects.equals(pagamento.getPagador(),usuario)||Objects.equals(pagamento.getRecebedor(),usuario);
        Set<Long> registros=new HashSet<>();
        for(RegistroViagem r:banco.listar(RegistroViagem.class))if(r.getEvidencia().equals(referencia))registros.add(r.getId());
        for(Manifestacao m:banco.listar(Manifestacao.class))if(m.getEvidencia().equals(referencia))registros.add(m.getRegistro());
        for(Voto v:banco.listar(Voto.class))if(v.getTipo().equals("REGISTRO") && registros.contains(v.getAlvo()) && v.getEstudante().equals(usuario))autorizado=true;
        exigir(autorizado,"Comprovante restrito aos envolvidos.");return a;
    }
    public Resource recurso(Anexo anexo){
        exigir(anexo.getArquivo().matches("[a-f0-9-]{36}"),"Identificador de arquivo inválido.");
        Path arquivo=raiz.resolve(anexo.getArquivo()).normalize();exigir(arquivo.startsWith(raiz) && Files.isRegularFile(arquivo),"Comprovante não encontrado.");return new FileSystemResource(arquivo);
    }
    public String tipo(Anexo anexo){
        recurso(anexo);
        try(var in=Files.newInputStream(raiz.resolve(anexo.getArquivo()))){byte[] b=in.readNBytes(8);return b.length>=5&&b[0]=='%'?"application/pdf":b.length>=3&&(b[0]&255)==137?"image/png":"image/jpeg";}
        catch(IOException e){throw new IllegalArgumentException("Comprovante não encontrado.");}
    }
}
