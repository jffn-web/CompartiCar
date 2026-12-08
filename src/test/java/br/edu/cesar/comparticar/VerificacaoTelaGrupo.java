package br.edu.cesar.comparticar;

import br.edu.cesar.comparticar.apresentacao.web.EstadoTelaGrupo;
import br.edu.cesar.comparticar.dominio.entidades.*;
import java.time.LocalDateTime;
import java.util.*;

public class VerificacaoTelaGrupo {
    private static int verificacoes;
    private static final LocalDateTime AGORA = LocalDateTime.of(2026,12,5,7,22);
    private static void confere(boolean condicao,String mensagem) {
        if(!condicao) throw new AssertionError(mensagem);
        verificacoes++;
    }
    private static boolean flag(Map<String,Object> t,String nome) {return Boolean.TRUE.equals(t.get(nome));}
    private static Conta conta(long id) {Conta c=new Conta();c.setId(id);c.setAtiva(true);c.setVinculo("APROVADO");c.setPapel("ESTUDANTE");return c;}
    private static Participacao pessoa(long id,String estado,int versao) {Participacao p=new Participacao();p.setEstudante(id);p.setGrupo(1L);p.setEstado(estado);p.setAprovouVersao(versao);return p;}
    private static Intencao intencao(long dono,String estado,LocalDateTime fim) {Intencao i=new Intencao();i.setEstudante(dono);i.setEstado(estado);i.setFim(fim);return i;}
    public static void main(String[] args) {
        verificacoes=0;
        Grupo g=new Grupo();g.setId(1L);g.setResponsavel(1L);g.setCapacidade(4);g.setVersaoPlano(1);
        g.setEstado("FORMACAO");g.setSaida(AGORA.plusMinutes(10));g.setLimite(AGORA.plusHours(1));
        Conta joao=conta(1),guilherme=conta(2);
        Participacao dono=pessoa(1,"CONFIRMADA",0);
        List<Participacao> pessoas=new ArrayList<>(List.of(dono));
        List<Intencao> intencoes=new ArrayList<>(List.of(intencao(1,"ATIVA",AGORA.plusHours(1))));
        var t=EstadoTelaGrupo.montar(guilherme,g,pessoas,intencoes,List.of(),AGORA);
        confere(flag(t,"mostrarSolicitacao"),"Visitante pode consultar orientação para pedir vaga.");
        confere(flag(t,"podeSolicitar"),"Visitante pode pedir vaga diretamente sem intenção anterior.");
        confere(!flag(t,"podeAprovar") && !flag(t,"podeSair"),"Visitante não aprova nem sai.");
        confere(!flag(t,"podeRegistrar") && !flag(t,"podeGerenciar"),"Visitante não registra nem gerencia.");
        confere(((List<?>)t.get("intencoesDisponiveis")).isEmpty(),"Intenção de João não aparece para Guilherme.");
        intencoes.add(intencao(2,"CANCELADA",AGORA.plusHours(1)));
        intencoes.add(intencao(2,"ATIVA",AGORA.minusMinutes(1)));
        t=EstadoTelaGrupo.montar(guilherme,g,pessoas,intencoes,List.of(),AGORA);
        confere(flag(t,"podeSolicitar"),"Pedido direto coleta uma disponibilidade nova, mesmo com intenções antigas vencidas.");
        intencoes.add(intencao(2,"ATIVA",AGORA.plusHours(1)));
        t=EstadoTelaGrupo.montar(guilherme,g,pessoas,intencoes,List.of(),AGORA);
        confere(flag(t,"podeSolicitar"),"Visitante com intenção válida pode solicitar.");
        confere(((List<?>)t.get("intencoesDisponiveis")).size()==1,"Lista filtra dono, estado e prazo.");
        t=EstadoTelaGrupo.montar(joao,g,pessoas,intencoes,List.of(),AGORA);
        confere(!flag(t,"mostrarSolicitacao") && !flag(t,"podeSair"),"Responsável já ocupa vaga e não pode abandonar o grupo.");
        confere(flag(t,"podeAprovar") && flag(t,"podeGerenciar"),"Responsável confirmado aprova/gerencia.");
        confere(!flag(t,"podeIniciar") && !flag(t,"podeRegistrar"),"Grupo com uma pessoa não inicia nem registra.");
        Participacao convidado=pessoa(2,"SOLICITADA",0);pessoas.add(convidado);
        t=EstadoTelaGrupo.montar(guilherme,g,pessoas,intencoes,List.of(),AGORA);
        confere(flag(t,"solicitacaoPendente") && flag(t,"podeSair"),"Solicitante pode retirar pedido.");
        confere(!flag(t,"podeSolicitar") && !flag(t,"podeAprovar"),"Solicitante não repete pedido nem aprova antes do aceite.");
        convidado.setEstado("CONFIRMADA");
        t=EstadoTelaGrupo.montar(guilherme,g,pessoas,intencoes,List.of(),AGORA);
        confere(flag(t,"podeAprovar") && !flag(t,"mostrarSolicitacao"),"Aceito aprova, não solicita de novo.");
        confere(t.get("totalConfirmados").equals(2) && t.get("vagasDisponiveis").equals(2),"Vagas calculadas com confirmados.");
        dono.setAprovouVersao(1);convidado.setAprovouVersao(1);g.setEstado("PRONTO");
        t=EstadoTelaGrupo.montar(joao,g,pessoas,intencoes,List.of(),AGORA);
        confere(!flag(t,"podeAprovar") && flag(t,"jaAproveiPlano"),"Não pede aprovação repetida.");
        confere(!flag(t,"podeIniciar"),"Não inicia antes do horário.");
        confere(flag(t,"podeRegistrar") && !flag(t,"podeInformarRealizacao"),"Antes de iniciar só responsável pode informar não realização.");
        t=EstadoTelaGrupo.montar(joao,g,pessoas,intencoes,List.of(),g.getSaida());
        confere(flag(t,"podeIniciar"),"Inicia no horário com duas pessoas aprovadas sem exigir lotação.");
        t=EstadoTelaGrupo.montar(guilherme,g,pessoas,intencoes,List.of(),g.getSaida());
        confere(!flag(t,"podeIniciar") && !flag(t,"podeRegistrar"),"Participante comum não inicia nem cria primeiro registro.");
        g.setVersaoPlano(2);g.setEstado("FORMACAO");
        t=EstadoTelaGrupo.montar(guilherme,g,pessoas,intencoes,List.of(),AGORA);
        confere(flag(t,"podeAprovar") && !flag(t,"jaAproveiPlano"),"Nova versão pede nova aprovação.");
        g.setEstado("EXPIRADO");g.setLimite(AGORA.minusMinutes(5));
        for(Conta c:List.of(joao,guilherme,conta(3))) {
            t=EstadoTelaGrupo.montar(c,g,pessoas,intencoes,List.of(),AGORA);
            confere(flag(t,"podeReplanejar")==c.getId().equals(joao.getId()),"Só o responsável confirmado pode remarcar o expirado.");
            for(String f:List.of("podeSolicitar","mostrarSolicitacao","podeAprovar","podeSair","podeGerenciar","podeIniciar","podeRegistrar"))
                confere(!flag(t,f),"Expirado não exibe ação: "+f);
        }
        joao.setAtiva(false);
        confere(!flag(EstadoTelaGrupo.montar(joao,g,pessoas,intencoes,List.of(),AGORA),"podeReplanejar"),"Inativo não remarca.");
        joao.setAtiva(true);joao.setVinculo("PENDENTE");
        confere(!flag(EstadoTelaGrupo.montar(joao,g,pessoas,intencoes,List.of(),AGORA),"podeReplanejar"),"Vínculo pendente não remarca.");
        joao.setVinculo("APROVADO");
        for(String estado:List.of("CANCELADO","EM_VIAGEM","ENCERRADO","AGUARDANDO_REGISTRO")) {
            g.setEstado(estado);
            confere(!flag(EstadoTelaGrupo.montar(joao,g,pessoas,intencoes,List.of(),AGORA),"podeReplanejar"),"Estado não permite remarcar: "+estado);
        }
        g.setEstado("FORMACAO");
        confere(flag(EstadoTelaGrupo.montar(joao,g,pessoas,intencoes,List.of(),AGORA),"podeReplanejar"),"Responsável pode remarcar prazo vencido antes de atualizar estado.");
        t=EstadoTelaGrupo.montar(guilherme,g,pessoas,intencoes,List.of(),AGORA);
        confere(!flag(t,"podeAprovar"),"Prazo vencido bloqueia ações mesmo antes de atualizar estado.");
        g.setEstado("EM_VIAGEM");dono.setNoPlanoIniciado(true);convidado.setNoPlanoIniciado(true);
        t=EstadoTelaGrupo.montar(joao,g,pessoas,intencoes,List.of(),AGORA);
        confere(flag(t,"podeRegistrar") && flag(t,"podeInformarRealizacao"),"Responsável registra viagem iniciada.");
        RegistroViagem r=new RegistroViagem();r.setId(1L);r.setGrupo(1L);r.setEstado("PENDENTE");g.setEstado("AGUARDANDO_REGISTRO");
        t=EstadoTelaGrupo.montar(joao,g,pessoas,intencoes,List.of(r),AGORA);
        confere(!flag(t,"podeRegistrar") && flag(t,"exibirRegistros"),"Registro pendente aparece sem permitir duplicação.");
        r.setEstado("ENCERRADO");g.setEstado("ENCERRADO");g.setRegistroVigente(1L);
        t=EstadoTelaGrupo.montar(guilherme,g,pessoas,intencoes,List.of(r),AGORA);
        confere(flag(t,"podeCorrigirRegistro") && flag(t,"podeRegistrar"),"Envolvido pode propor correção posterior.");
        r.setEstado("EM_ANALISE");
        t=EstadoTelaGrupo.montar(guilherme,g,pessoas,intencoes,List.of(r),AGORA);
        confere(!flag(t,"podeRegistrar"),"Análise em aberto impede outra proposta na interface.");
        System.out.println("Tela de grupo: "+verificacoes+" verificações passaram.");
    }
}
