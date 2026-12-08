import br.edu.cesar.comparticar.aplicacao.*;
import br.edu.cesar.comparticar.aplicacao.portas.*;
import br.edu.cesar.comparticar.apresentacao.web.EstadoTelaGrupo;
import br.edu.cesar.comparticar.dominio.entidades.*;
import verificacao.RepositorioMemoria;
import java.time.*;
import java.util.*;

/** Reproduções de auditoria: documentam falhas existentes; não corrigem a aplicação. */
public class ProvasRN {
    static Clock clock=Clock.fixed(Instant.parse("2026-12-05T12:00:00Z"),ZoneId.of("America/Recife"));
    static LocalDateTime agora=LocalDateTime.now(clock);
    static Conta pessoa(RepositorioMemoria b,String nome) {
        Conta c=new Conta();c.setNome(nome);c.setEmail(nome+"@teste.local");c.setInstituicao("CESAR");c.setMatricula(nome);c.setAtiva(true);c.setVinculo("APROVADO");c.setPapel("ESTUDANTE");return b.salvar(c);
    }
    static void verificar(boolean resultado,String mensagem) {if(!resultado)throw new AssertionError(mensagem);}
    public static void main(String[] args) {
        sugestaoInaceitavel();desativacaoContestada();remarcacaoOculta();
    }
    static void sugestaoInaceitavel() {
        var b=new RepositorioMemoria();var a=pessoa(b,"A");var c=pessoa(b,"B");
        Ponto origem=new Ponto();origem.setNome("Origem");b.salvar(origem);Ponto destino=new Ponto();destino.setNome("Destino");b.salvar(destino);
        Trecho t=new Trecho();t.setOrigem(origem.getId());t.setDestino(destino.getId());t.setMetros(1000);t.setMinutos(10);b.salvar(t);
        Viagens v=new Viagens(b,clock,List.of());
        v.intencao(a.getId(),null,origem.getId(),destino.getId(),agora.plusHours(1),agora.plusHours(3),0);
        v.intencao(c.getId(),null,origem.getId(),destino.getId(),agora.plusHours(2),agora.plusHours(3),0);
        Long grupo=b.transacao(()->v.criarGrupo(a.getId(),1L,2,"IGUALITARIO"));
        verificar(v.sugerir(c.getId(),2L).contains(grupo),"O cenário não produziu a sugestão esperada.");
        v.solicitar(c.getId(),grupo,2L);
        Long pedido=b.listar(Participacao.class).stream().filter(p->p.getEstudante().equals(c.getId())).findFirst().orElseThrow().getId();
        try {b.transacao(()->{v.decidirSolicitacao(a.getId(),pedido,true);return null;});throw new AssertionError("Esperava divergência da aceitação.");}
        catch(IllegalArgumentException e) {
            verificar(e.getMessage().contains("Horário fora do intervalo comum"),e.getMessage());
            System.out.println("REPRODUZIDO J-GRU-RN3/RN4: grupo sugerido para saída às 11h, mas aceitar conserva 10h e falha: "+e.getMessage());
        }
    }
    static void desativacaoContestada() {
        var b=new RepositorioMemoria();var relogio=new verificacao.RelogioMutavel();var a=pessoa(b,"Autor");var c=pessoa(b,"Pendente");
        Ponto origem=new Ponto();origem.setNome("Origem");b.salvar(origem);Ponto destino=new Ponto();destino.setNome("Destino");b.salvar(destino);
        Trecho t=new Trecho();t.setOrigem(origem.getId());t.setDestino(destino.getId());t.setMetros(1000);t.setMinutos(10);b.salvar(t);
        Viagens v=new Viagens(b,relogio,List.of());
        v.intencao(a.getId(),null,origem.getId(),destino.getId(),agora.plusMinutes(1),agora.plusHours(1),0);
        v.intencao(c.getId(),null,origem.getId(),destino.getId(),agora.plusMinutes(1),agora.plusHours(1),0);
        Long grupo=v.criarGrupo(a.getId(),1L,2,"IGUALITARIO");v.solicitar(c.getId(),grupo,2L);
        Long pedido=b.listar(Participacao.class).stream().filter(p->p.getEstudante().equals(c.getId())).findFirst().orElseThrow().getId();
        v.decidirSolicitacao(a.getId(),pedido,true);int versao=b.buscar(Grupo.class,grupo).getVersaoPlano();
        v.aprovarPlano(a.getId(),grupo,versao);v.aprovarPlano(c.getId(),grupo,versao);relogio.avancar(Duration.ofMinutes(1));v.iniciar(a.getId(),grupo);
        Long registro=v.registrarViagem(a.getId(),grupo,true,Set.of(a.getId(),c.getId()),List.of(destino.getId()),"Recibo","Concluída");
        v.confirmarRegistro(a.getId(),registro,false,"Contesto o percurso informado");
        verificar(b.listar(Voto.class).stream().anyMatch(x->x.getEstudante().equals(c.getId()) && x.getEstado().equals("PENDENTE")),"Falta voto pendente no cenário.");
        new Contas(b,relogio,x->x).desativar(c.getId());
        verificar(!b.buscar(Conta.class,c.getId()).getAtiva(),"O cenário não reproduziu a desativação.");
        System.out.println("REPRODUZIDO GU-CON-RN5: conta desativada com voto PENDENTE em registro CONTESTADO ainda não encerrado.");
    }
    static void remarcacaoOculta() {
        var b=new RepositorioMemoria();var a=pessoa(b,"Dono");Grupo g=new Grupo();g.setResponsavel(a.getId());g.setEstado("EXPIRADO");g.setCapacidade(2);g.setLimite(agora.minusMinutes(1));b.salvar(g);
        Participacao p=new Participacao();p.setGrupo(g.getId());p.setEstudante(a.getId());p.setEstado("CONFIRMADA");b.salvar(p);
        var tela=EstadoTelaGrupo.montar(a,g,List.of(p),List.of(),List.of(),agora);
        verificar(Boolean.FALSE.equals(tela.get("podeGerenciar")),"O formulário de gerência foi liberado.");
        System.out.println("REPRODUZIDO J-GRU-RN9: grupo expirado define podeGerenciar=false; o template coloca a remarcação dentro dessa seção oculta.");
    }
}
