package verificacao;

import br.edu.cesar.comparticar.aplicacao.*;
import br.edu.cesar.comparticar.dominio.entidades.*;
import java.time.*;
import java.util.*;

/** Regressões dos quatro defeitos identificados na auditoria de dezembro. */
public class VerificacaoCorrecoes {
    private static int verificacoes;
    private static void confere(boolean ok, String mensagem) {
        if (!ok) throw new AssertionError(mensagem);
        verificacoes++;
    }
    private static class Cenario {
        final RepositorioMemoria b = new RepositorioMemoria();
        final RelogioMutavel clock = new RelogioMutavel();
        final Viagens viagens = new Viagens(b, clock, List.of());
        final Contas contas = new Contas(b, clock, s -> s);
        final Utilidades util = new Utilidades(b, clock);
        final Conta joao = pessoa("Joao"), gui = pessoa("Guilherme");
        final Ponto origem = ponto("CESAR School"), destino = ponto("Derby");
        Cenario() {
            Trecho t = new Trecho(); t.setOrigem(origem.getId()); t.setDestino(destino.getId());
            t.setMetros(1000); t.setMinutos(10); b.salvar(t);
        }
        LocalDateTime agora() { return LocalDateTime.now(clock); }
        Conta pessoa(String nome) {
            Conta c = new Conta(); c.setNome(nome); c.setEmail(nome+"@teste.local");
            c.setInstituicao("CESAR"); c.setMatricula(nome); c.setAtiva(true);
            c.setVinculo("APROVADO"); c.setPapel("ESTUDANTE"); return b.salvar(c);
        }
        Ponto ponto(String nome) { Ponto p = new Ponto(); p.setNome(nome); return b.salvar(p); }
        void tx(Runnable acao) { b.transacao(() -> { acao.run(); return null; }); }
        void recusa(Runnable acao, String motivo) {
            try { tx(acao); } catch (IllegalArgumentException e) {
                confere(e.getMessage().contains(motivo), "Recusa inesperada: "+e.getMessage()); return;
            }
            throw new AssertionError("Deveria recusar: "+motivo);
        }
        Long intencao(Conta c, LocalDateTime inicio, LocalDateTime fim) {
            tx(() -> viagens.intencao(c.getId(),null,origem.getId(),destino.getId(),inicio,fim,0));
            return b.listar(Intencao.class).stream().filter(i -> i.getEstudante().equals(c.getId())).reduce((a,z)->z).orElseThrow().getId();
        }
        void atualizar(Conta c, Long id, LocalDateTime inicio, LocalDateTime fim) {
            tx(() -> viagens.intencao(c.getId(),id,origem.getId(),destino.getId(),inicio,fim,0));
        }
        Long grupo(Long intencao) { return b.transacao(() -> viagens.criarGrupo(joao.getId(),intencao,2,"IGUALITARIO")); }
        Participacao participante(Long grupo, Conta c) {
            return b.listar(Participacao.class).stream().filter(p -> p.getGrupo().equals(grupo) && p.getEstudante().equals(c.getId())).findFirst().orElseThrow();
        }
        Long pedir(Long g, Conta c, Long i) {
            tx(() -> viagens.solicitar(c.getId(),g,i)); return participante(g,c).getId();
        }
        void aprovar(Long g, Conta c) { tx(() -> viagens.aprovarPlano(c.getId(),g,b.buscar(Grupo.class,g).getVersaoPlano())); }
    }

    public static void horariosDiferentes() {
        Cenario c = new Cenario();
        Long ia = c.intencao(c.joao,c.agora().plusHours(1),c.agora().plusHours(3));
        Long ib = c.intencao(c.gui,c.agora().plusHours(2),c.agora().plusHours(3));
        Long g = c.grupo(ia); c.aprovar(g,c.joao);
        int versao = c.b.buscar(Grupo.class,g).getVersaoPlano();
        confere(c.viagens.sugerir(c.gui.getId(),ib).contains(g), "Grupo compatível deve ser sugerido");
        Long pedido = c.pedir(g,c.gui,ib);
        c.tx(() -> c.viagens.decidirSolicitacao(c.joao.getId(),pedido,true));
        Grupo atual = c.b.buscar(Grupo.class,g);
        confere(atual.getSaida().equals(c.agora().plusHours(2)), "Aceite deve usar saída comum às 11h");
        confere(atual.getVersaoPlano()==versao+1 && atual.getEstado().equals("FORMACAO"), "Aceite gera novo plano");
        confere(c.participante(g,c.gui).getEstado().equals("CONFIRMADA"), "Pedido deve ser aceito");
        for (Conta pessoa:List.of(c.joao,c.gui)) {
            Participacao p = c.participante(g,pessoa);
            confere(p.getAprovouVersao()==0, "Todos precisam aprovar o novo horário");
            confere(p.getChegada().equals(atual.getSaida().plusMinutes(10)), "Chegada recalculada");
        }
        c.recusa(() -> c.viagens.aprovarPlano(c.joao.getId(),g,versao), "O plano mudou");
        c.aprovar(g,c.joao); c.aprovar(g,c.gui);
        confere(c.b.buscar(Grupo.class,g).getEstado().equals("PRONTO"), "Duas aprovações deixam o grupo pronto");
        Conta terceiro=c.pessoa("Terceiro"); Long ic=c.intencao(terceiro,c.agora().plusHours(2),c.agora().plusHours(3));
        Long terceiroPedido=c.pedir(g,terceiro,ic);
        c.recusa(() -> c.viagens.decidirSolicitacao(c.joao.getId(),terceiroPedido,true), "Não há vagas");
        confere(c.participante(g,terceiro).getEstado().equals("SOLICITADA"), "Sem vaga não confirma participante");

        Cenario semIntervalo = new Cenario();
        Long a=semIntervalo.intencao(semIntervalo.joao,semIntervalo.agora().plusHours(1),semIntervalo.agora().plusHours(2));
        Long b=semIntervalo.intencao(semIntervalo.gui,semIntervalo.agora().plusHours(3),semIntervalo.agora().plusHours(4));
        Long outro=semIntervalo.grupo(a), p=semIntervalo.pedir(outro,semIntervalo.gui,b);
        confere(!semIntervalo.viagens.sugerir(semIntervalo.gui.getId(),b).contains(outro), "Sem intervalo comum não sugere");
        semIntervalo.recusa(() -> semIntervalo.viagens.decidirSolicitacao(semIntervalo.joao.getId(),p,true), "Não existe intervalo");
        confere(semIntervalo.participante(outro,semIntervalo.gui).getEstado().equals("SOLICITADA"), "Falha desfaz confirmação");
        confere(semIntervalo.b.buscar(Grupo.class,outro).getVersaoPlano()==1, "Falha preserva plano anterior");
    }

    public static void remarcarExpirado() {
        Cenario c=new Cenario();
        Long ia=c.intencao(c.joao,c.agora().plusMinutes(1),c.agora().plusHours(1));
        Long ib=c.intencao(c.gui,c.agora().plusMinutes(1),c.agora().plusHours(1));
        Long g=c.grupo(ia), pedido=c.pedir(g,c.gui,ib);
        c.tx(() -> c.viagens.decidirSolicitacao(c.joao.getId(),pedido,true));
        c.aprovar(g,c.joao); c.aprovar(g,c.gui);
        int versao=c.b.buscar(Grupo.class,g).getVersaoPlano();
        c.clock.avancar(Duration.ofHours(2)); c.tx(c.viagens::expirar);
        confere(c.b.buscar(Grupo.class,g).getEstado().equals("EXPIRADO"), "Prazo expira grupo pronto");
        LocalDateTime novo=c.agora().plusHours(1), fim=novo.plusHours(1);
        c.recusa(() -> c.viagens.alterarPlano(c.joao.getId(),g,novo,"TRECHOS"), "Horário fora");
        confere(c.b.buscar(Grupo.class,g).getMetodo().equals("IGUALITARIO"), "Falha não muda o rateio");
        c.atualizar(c.joao,ia,novo,fim);
        c.recusa(() -> c.viagens.alterarPlano(c.joao.getId(),g,novo,"TRECHOS"), "Não existe intervalo");
        c.atualizar(c.gui,ib,novo,fim);
        c.recusa(() -> c.viagens.alterarPlano(c.gui.getId(),g,novo,"TRECHOS"), "outro usuário");
        c.recusa(() -> c.viagens.alterarPlano(c.joao.getId(),g,c.agora(),"TRECHOS"), "horário futuro");
        c.tx(() -> c.viagens.alterarPlano(c.joao.getId(),g,novo,"TRECHOS"));
        Grupo atual=c.b.buscar(Grupo.class,g);
        confere(atual.getEstado().equals("FORMACAO") && atual.getVersaoPlano()==versao+1, "Remarcação reabre com nova versão");
        confere(atual.getSaida().equals(novo) && atual.getLimite().equals(fim), "Remarcação atualiza prazos");
        confere(atual.getMetodo().equals("TRECHOS"), "Novo rateio guardado");
        confere(c.b.listar(Participacao.class).size()==2, "Remarcação preserva participantes");
        confere(c.participante(g,c.joao).getAprovouVersao()==0 && c.participante(g,c.gui).getAprovouVersao()==0, "Aprovações antigas invalidadas");
        c.recusa(() -> c.viagens.aprovarPlano(c.joao.getId(),g,versao), "O plano mudou");
        c.aprovar(g,c.joao); c.aprovar(g,c.gui);
        c.clock.avancar(Duration.ofHours(1)); c.tx(() -> c.viagens.iniciar(c.joao.getId(),g));
        confere(c.b.buscar(Grupo.class,g).getEstado().equals("EM_VIAGEM"), "Grupo remarcado pode iniciar após aprovações");
        c.recusa(() -> c.viagens.alterarPlano(c.joao.getId(),g,c.agora().plusHours(1),"TRECHOS"), "não pode mais");
    }

    public static void desativacaoComPendencia() {
        // Fluxo real: um participante contesta; o voto do outro continua pendente.
        Cenario c=new Cenario();
        Long ia=c.intencao(c.joao,c.agora().plusMinutes(1),c.agora().plusHours(1));
        Long ib=c.intencao(c.gui,c.agora().plusMinutes(1),c.agora().plusHours(1));
        Long g=c.grupo(ia), pedido=c.pedir(g,c.gui,ib);
        c.tx(() -> c.viagens.decidirSolicitacao(c.joao.getId(),pedido,true));
        c.aprovar(g,c.joao); c.aprovar(g,c.gui); c.clock.avancar(Duration.ofMinutes(1));
        c.tx(() -> c.viagens.iniciar(c.joao.getId(),g));
        Long r=c.b.transacao(() -> c.viagens.registrarViagem(c.joao.getId(),g,true,Set.of(c.joao.getId(),c.gui.getId()),List.of(c.destino.getId()),"Recibo","Realizada"));
        c.recusa(() -> c.contas.desativar(c.gui.getId()), "confirmação de viagem pendente");
        c.tx(() -> c.viagens.confirmarRegistro(c.joao.getId(),r,false,"Percurso divergente"));
        confere(c.b.buscar(RegistroViagem.class,r).getEstado().equals("CONTESTADO"), "Registro realmente contestado");
        int historicos=c.b.listar(Historico.class).size();
        c.recusa(() -> c.contas.desativar(c.gui.getId()), "aguardando análise");
        confere(c.b.buscar(Conta.class,c.gui.getId()).getAtiva(), "Conta com pendência deve ficar ativa");
        confere(c.b.listar(Historico.class).size()==historicos, "Recusa não registra desativação");
        RegistroViagem registro=c.b.buscar(RegistroViagem.class,r); registro.setEstado("EM_ANALISE"); c.b.salvar(registro);
        c.recusa(() -> c.contas.desativar(c.gui.getId()), "aguardando análise");
        registro.setEstado("INCONCLUSIVO"); c.b.salvar(registro);
        c.tx(() -> c.contas.desativar(c.gui.getId()));
        confere(!c.b.buscar(Conta.class,c.gui.getId()).getAtiva(), "Inconclusivo encerrado não prende conta indefinidamente");
        confere(c.b.buscar(RegistroViagem.class,r).getEstado().equals("INCONCLUSIVO"), "Histórico da viagem preservado");
    }

    public static void favoritosAntigos() {
        Cenario c=new Cenario();
        Favorito f=c.util.salvarFavorito(c.joao.getId(),null,"Casa","Endereço antigo",null,"-8.05","-34.90");
        c.tx(() -> c.util.salvarFavorito(c.joao.getId(),f.getId(),"Faculdade","Entrada principal",c.origem.getId(),null,null));
        Favorito salvo=c.b.buscar(Favorito.class,f.getId());
        confere(salvo.getLatitude().equals("-8.05") && salvo.getLongitude().equals("-34.90"), "Formulário novo preserva coordenadas antigas");
        confere(salvo.getNome().equals("Faculdade") && salvo.getEndereco().equals("Entrada principal"), "Edição aplica os campos enviados");
        confere(salvo.getPonto().equals(c.origem.getId()) && salvo.getDono().equals(c.joao.getId()), "Mantém dono e permite associar ponto");
        c.recusa(() -> c.util.salvarFavorito(c.gui.getId(),f.getId(),"Outro","Outro endereço",null,null,null), "outro usuário");
        confere(c.b.buscar(Favorito.class,f.getId()).getNome().equals("Faculdade"), "Outro usuário não altera o favorito");
        c.recusa(() -> c.util.salvarFavorito(c.joao.getId(),f.getId(),"Teste","Endereço",null,"-8",null), "juntas");
        c.recusa(() -> c.util.salvarFavorito(c.joao.getId(),f.getId(),"Teste","Endereço",null,"100","-34"), "Coordenadas inválidas");
        confere(c.b.buscar(Favorito.class,f.getId()).getLatitude().equals("-8.05"), "Edição inválida não perde dados");
        Favorito novo=c.util.salvarFavorito(c.joao.getId(),null,"Casa nova","Rua nova",null,null,null);
        confere(novo.getLatitude().isEmpty() && novo.getLongitude().isEmpty(), "Novo favorito dispensa coordenadas");
        c.tx(() -> c.util.salvarFavorito(c.joao.getId(),f.getId(),"Casa","Rua",null,"-8.1","-34.9"));
        confere(c.b.buscar(Favorito.class,f.getId()).getLatitude().equals("-8.1"), "Atualização explícita válida continua possível");
    }

    public static void main(String[] args) {
        verificacoes=0;
        horariosDiferentes(); remarcarExpirado(); desativacaoComPendencia(); favoritosAntigos();
        System.out.println("Correções de regras: "+verificacoes+" verificações passaram.");
    }
}
