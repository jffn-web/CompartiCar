package verificacao;

import br.edu.cesar.comparticar.aplicacao.*;
import br.edu.cesar.comparticar.dominio.entidades.*;
import java.time.*;
import java.util.*;

/** Fixture de cenários: usada pelos passos Cucumber e pela verificação isolada do núcleo. */
public class CenariosAtualizacao {
    public final RepositorioMemoria banco = new RepositorioMemoria();
    public final Clock clock = Clock.fixed(Instant.parse("2026-12-06T12:00:00Z"), ZoneId.of("America/Recife"));
    public final Conversas chat = new Conversas(banco, clock);
    public final Utilidades util = new Utilidades(banco, clock);
    public Conta usuario, dono, outro;
    public Grupo grupo;
    public Participacao participacao;
    public Favorito favorito;
    public Ponto ponto;
    public Long pontoRetornado;
    public List<Utilidades.Companheiro> avaliaveis;
    public boolean recusado;
    public String chave = UUID.randomUUID().toString();
    public String conteudo;
    public static void confere(boolean condicao, String motivo) { if (!condicao) throw new AssertionError(motivo); }
    public void tenta(Runnable acao) { recusado=false; try { acao.run(); } catch (IllegalArgumentException e) { recusado=true; } }
    public Conta pessoa(String nome) {
        Conta c=new Conta(); c.setNome(nome); c.setEmail(nome+"@teste.local"); c.setInstituicao("CESAR");
        c.setMatricula(nome); c.setAtiva(true); c.setPapel("ESTUDANTE"); c.setVinculo("APROVADO"); c.setComprovante("Anterior");
        return banco.salvar(c);
    }
    public Participacao participa(Conta c, String estado) {
        Participacao v=new Participacao(); v.setGrupo(grupo.getId()); v.setEstudante(c.getId()); v.setEstado(estado);return banco.salvar(v);
    }
    public void prepararChat(String condicao) {
        dono=pessoa("Responsavel"); usuario=pessoa("Estudante");
        grupo=new Grupo();grupo.setResponsavel(dono.getId());grupo.setEstado("FORMACAO");
        grupo.setLimite(LocalDateTime.now(clock).plusHours(2));banco.salvar(grupo);participa(dono,"CONFIRMADA");
        chat.enviar(dono.getId(),grupo.getId(),"Encontro na entrada",UUID.randomUUID().toString());
        switch(condicao) {
            case "responsavel": usuario=dono;break;
            case "confirmado": participacao=participa(usuario,"CONFIRMADA");break;
            case "solicitante": participacao=participa(usuario,"SOLICITADA");break;
            case "saiu": participacao=participa(usuario,"SAIU");break;
            case "inativo": participacao=participa(usuario,"CONFIRMADA");usuario.setAtiva(false);banco.salvar(usuario);break;
            case "administrador": usuario.setPapel("ADMIN");banco.salvar(usuario);break;
            case "visitante": break;
            default: throw new AssertionError("Condição desconhecida: "+condicao);
        }
    }
    public void consultar() { tenta(()->chat.ler(usuario.getId(),grupo.getId(),null)); }
    public void consultaResultado(String resultado) {confere(recusado==resultado.equals("recusada"),"Permissão de leitura incorreta");}
    public void mudarParticipacao(String estado) { participacao.setEstado(estado);banco.salvar(participacao); }
    public void lerEnviar() {consultar();consultaResultado("permitida");enviar("normal");envioResultado("permitido");}
    public void negarAmbos() {consultar();consultaResultado("recusada");enviar("normal");envioResultado("recusado");}
    public void historicoPreservado() {confere(banco.listar(MensagemGrupo.class).size()==2,"Saída apagou histórico");}
    public void enviar(String tipo) {
        conteudo=switch(tipo) {case "so espacos" -> "   ";case "mil letras" -> "x".repeat(1000);
            case "mil e uma" -> "x".repeat(1001);case "texto literal" -> "<script>alert(1)</script>";case "normal" -> "Estou chegando";
            default -> throw new AssertionError("Tipo desconhecido");};
        tenta(()->chat.enviar(usuario.getId(),grupo.getId(),conteudo,chave));
    }
    public void envioResultado(String resultado) {confere(recusado==resultado.equals("recusado"),"Resultado do envio incorreto");}
    public void autoria() {
        var m=banco.listar(MensagemGrupo.class).stream().filter(x->x.getChave().equals(chave)).findFirst().orElseThrow();
        confere(m.getConteudo().equals(conteudo),"Texto alterado");confere(m.getAutor().equals(usuario.getId()),"Autor incorreto");
        confere(m.getEnviada().equals(LocalDateTime.now(clock)),"Horário incorreto");
    }
    public void repetir() {enviar("normal");envioResultado("permitido");enviar("normal");envioResultado("permitido");}
    public void unica() {confere(banco.listar(MensagemGrupo.class).stream().filter(m->m.getChave().equals(chave)).count()==1,"Duplicação");}
    public void reutilizar() {tenta(()->chat.enviar(usuario.getId(),grupo.getId(),"Texto diferente",chave));}
    public void situacao(String estado) {
        if(estado.equals("PRAZO_ESGOTADO"))grupo.setLimite(LocalDateTime.now(clock).minusSeconds(1)); else grupo.setEstado(estado);
        banco.salvar(grupo);
    }
    public void prepararFavorito(boolean associado) {
        usuario=pessoa("Titular");outro=pessoa("Outro");ponto=new Ponto();ponto.setNome("CESAR School");banco.salvar(ponto);
        favorito=new Favorito();favorito.setDono(usuario.getId());favorito.setNome("Faculdade");favorito.setEndereco("Entrada principal");
        if(associado)favorito.setPonto(ponto.getId());util.favoritos.salvar(usuario.getId(),favorito);
    }
    public void usarFavorito() {tenta(()->pontoRetornado=util.pontoFavorito(usuario.getId(),favorito.getId()));}
    public void pontoCorreto() {confere(!recusado && ponto.getId().equals(pontoRetornado),"Ponto incorreto");}
    public void negarFavoritoAlheio() {tenta(()->util.pontoFavorito(outro.getId(),favorito.getId()));confere(recusado,"Favorito alheio liberado");}
    public void enderecoMantido() {confere(recusado,"Endereço livre virou ponto");confere(banco.buscar(Favorito.class,favorito.getId()).getEndereco().equals("Entrada principal"),"Endereço perdido");}
    public void prepararAvaliacao() {
        usuario=pessoa("Primeiro");outro=pessoa("Segundo");Conta ausente=pessoa("Ausente");
        grupo=new Grupo();grupo.setEstado("ENCERRADO");banco.salvar(grupo);
        RegistroViagem r=new RegistroViagem();r.setGrupo(grupo.getId());r.setEstado("ENCERRADO");r.setRealizada(true);banco.salvar(r);
        grupo.setRegistroVigente(r.getId());banco.salvar(grupo);
        for(Conta c:List.of(usuario,outro,ausente)) {Presenca pr=new Presenca();pr.setRegistro(r.getId());pr.setEstudante(c.getId());pr.setPresente(c!=ausente);banco.salvar(pr);}
    }
    public void avaliarConsulta() {avaliaveis=util.companheirosAvaliaveis(usuario.getId());}
    public void unicoCompanheiro() {confere(avaliaveis.size()==1 && avaliaveis.get(0).pessoa().equals(outro.getId()),"Elegibilidade incorreta");}
    public void prepararConta() {usuario=pessoa("Titular");}
    public void trocarComprovante() {new Contas(banco,clock,s->s).atualizar(usuario.getId(),usuario.getNome(),usuario.getInstituicao(),usuario.getMatricula(),"anexo:novo");}
    public void contaPendente() {Conta c=banco.buscar(Conta.class,usuario.getId());confere(c.getVinculo().equals("PENDENTE") && c.getComprovante().equals("anexo:novo"),"Não pediu nova análise");}
}
