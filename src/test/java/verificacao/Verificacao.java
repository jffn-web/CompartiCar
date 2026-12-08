package verificacao;
import br.edu.cesar.comparticar.aplicacao.*;
import br.edu.cesar.comparticar.dominio.*;
import br.edu.cesar.comparticar.dominio.entidades.*;
import br.edu.cesar.comparticar.dominio.rateio.*;
import br.edu.cesar.comparticar.dominio.viagens.*;
import java.time.*;
import java.util.*;

public class Verificacao {
    private static int verificacoes;
    public static void igual(Object esperado,Object atual){if(!Objects.equals(esperado,atual))throw new AssertionError("Esperado: "+esperado+"; obtido: "+atual);verificacoes++;}
    public static void falha(Runnable acao){try{acao.run();}catch(IllegalArgumentException e){verificacoes++;return;}throw new AssertionError("A operação deveria ter sido rejeitada.");}
    private static Conta pessoa(RepositorioMemoria banco,String nome,String papel){Conta c=new Conta();c.setNome(nome);c.setEmail(nome.toLowerCase()+"@teste.local");c.setInstituicao("CESAR");c.setMatricula(nome);c.setAtiva(true);c.setVinculo("APROVADO");c.setPapel(papel);return banco.salvar(c);}
    private static void trecho(RepositorioMemoria banco,long origem,long destino,int metros,int minutos){Trecho t=new Trecho();t.setOrigem(origem);t.setDestino(destino);t.setMetros(metros);t.setMinutos(minutos);banco.salvar(t);}
    public static void main(String[] args){
        var dois=List.of(new TrechoRateio(1,1000,List.of(1L,2L)));
        igual(Map.of(1L,501L,2L,500L),new RateioIgualitario().calcular(1001,dois));
        igual(Map.of(1L,100L,2L,250L,3L,550L),new RateioPorTrechos().calcular(900,List.of(new TrechoRateio(1,1000,List.of(1L,2L,3L)),new TrechoRateio(2,1000,List.of(2L,3L)),new TrechoRateio(3,1000,List.of(3L)))));
        igual(1001L,new RateioPorTrechos().calcular(1001,List.of(new TrechoRateio(1,1300,List.of(1L,2L,3L)),new TrechoRateio(2,1700,List.of(2L,3L)))).values().stream().reduce(0L,Long::sum));
        igual(Long.MAX_VALUE,Centavos.distribuir(Long.MAX_VALUE,Map.of(1L,3000L,2L,7000L)).values().stream().reduce(0L,Math::addExact));
        falha(()->new RateioPorTrechos().calcular(100,List.of(new TrechoRateio(1,0,List.of(1L)))));
        falha(()->new RateioPorTrechos().calcular(100,List.of(new TrechoRateio(1,10,List.of()))));
        igual(2,new Compensador().propor(Map.of(1L,1000L,2L,-600L,3L,-400L)).size());
        igual(new Compensador.Transferencia(2L,1L,600L),new Compensador().propor(Map.of(1L,1000L,2L,-600L,3L,-400L)).get(0));
        falha(()->new Compensador().propor(Map.of(1L,100L)));
        var agora=LocalDateTime.of(2026,12,5,9,0);falha(()->Regras.intervalo(agora.plusHours(2),agora.plusHours(1),agora));
        falha(()->Regras.intervalo(agora,agora.plusHours(1),agora));
        igual(false,Regras.sobrepoe(agora,agora.plusHours(1),agora.plusHours(1),agora.plusHours(2)));
        RepositorioMemoria banco=new RepositorioMemoria();RelogioMutavel relogio=new RelogioMutavel();
        Conta a=pessoa(banco,"Ana","ESTUDANTE"),b=pessoa(banco,"Bruno","ESTUDANTE"),c=pessoa(banco,"Caio","ESTUDANTE"),admin=pessoa(banco,"Admin","ADMIN");
        for(String nome:List.of("Origem","Destino A","Destino B")){Ponto p=new Ponto();p.setNome(nome);banco.salvar(p);}
        trecho(banco,1,2,1000,5);trecho(banco,1,3,2000,10);trecho(banco,2,3,1000,5);trecho(banco,3,2,1000,5);
        Financas financas=new Financas(banco,relogio);Viagens viagens=new Viagens(banco,relogio,List.of(financas));Utilidades util=new Utilidades(banco,relogio);
        viagens.intencao(a.getId(),null,1L,2L,agora.plusMinutes(1),agora.plusHours(1),0);
        viagens.intencao(b.getId(),null,1L,3L,agora.plusMinutes(1),agora.plusHours(1),0);
        viagens.intencao(c.getId(),null,1L,3L,agora.plusMinutes(1),agora.plusHours(1),0);
        Planejador.Plano plano=new Planejador().calcular(banco.listar(Intencao.class).subList(0,2),banco.listar(Trecho.class),agora.plusMinutes(1));
        igual(2000L,plano.metros());igual(agora.plusMinutes(16),plano.chegadas().get(b.getId()));
        var mesmos=List.of(banco.buscar(Intencao.class,2L),banco.buscar(Intencao.class,3L));igual(1,new Planejador().calcular(mesmos,banco.listar(Trecho.class),null).etapas().size());
        Long grupo=viagens.criarGrupo(a.getId(),1L,2,"IGUALITARIO");viagens.solicitar(b.getId(),grupo,2L);viagens.decidirSolicitacao(a.getId(),2L,true);
        igual(2,viagens.participantes(grupo).size());
        viagens.solicitar(c.getId(),grupo,3L);falha(()->banco.transacao(()->{viagens.decidirSolicitacao(a.getId(),3L,true);return null;}));igual(2,viagens.participantes(grupo).size());
        int versao=banco.buscar(Grupo.class,grupo).getVersaoPlano();falha(()->viagens.aprovarPlano(a.getId(),grupo,versao-1));
        viagens.aprovarPlano(a.getId(),grupo,versao);igual("FORMACAO",banco.buscar(Grupo.class,grupo).getEstado());
        viagens.aprovarPlano(b.getId(),grupo,versao);igual("PRONTO",banco.buscar(Grupo.class,grupo).getEstado());
        falha(()->viagens.iniciar(a.getId(),grupo));relogio.avancar(Duration.ofMinutes(1));viagens.iniciar(a.getId(),grupo);igual("EM_VIAGEM",banco.buscar(Grupo.class,grupo).getEstado());
        falha(()->viagens.solicitar(c.getId(),grupo,3L));
        Long registro=viagens.registrarViagem(a.getId(),grupo,true,Set.of(a.getId(),b.getId()),List.of(2L,3L),"Recibo de demonstração","Conclusão");
        viagens.confirmarRegistro(a.getId(),registro,true,"");viagens.confirmarRegistro(b.getId(),registro,true,"");igual("ENCERRADO",banco.buscar(RegistroViagem.class,registro).getEstado());
        util.avaliar(a.getId(),grupo,b.getId(),5,"Bom companheiro");falha(()->util.avaliar(a.getId(),grupo,a.getId(),5,""));igual(true,util.elegivel(banco.listar(Avaliacao.class).get(0)));
        Long d=financas.criar(a.getId(),grupo);financas.despesa(a.getId(),d,"Corrida",1001,"Recibo","pedido-1",Map.of(a.getId(),1001L));
        financas.despesa(a.getId(),d,"Corrida",1001,"Recibo","pedido-1",Map.of(a.getId(),1001L));igual(1,banco.listar(Despesa.class).size());
        falha(()->financas.despesa(a.getId(),d,"Corrida",1002,"Recibo","pedido-1",Map.of(a.getId(),1002L)));
        financas.submeter(a.getId(),d);Long v=banco.buscar(Demonstrativo.class,d).getProposta();financas.aprovar(a.getId(),d,v,true,"");financas.aprovar(b.getId(),d,v,true,"");
        igual(Map.of(a.getId(),500L,b.getId(),-500L),financas.saldos(d));
        falha(()->financas.registrarAcerto(b.getId(),d,a.getId(),501));financas.registrarAcerto(b.getId(),d,a.getId(),500);igual(-500L,financas.saldos(d).get(b.getId()));
        falha(()->financas.decidirAcerto(b.getId(),1L,"confirmar"));financas.decidirAcerto(a.getId(),1L,"confirmar");igual("QUITADO",banco.buscar(Demonstrativo.class,d).getEstado());
        falha(()->financas.decidirAcerto(a.getId(),1L,"confirmar"));
        financas.revisar(a.getId(),d,"Valor corrigido");Long v2=banco.buscar(Demonstrativo.class,d).getProposta();
        Long copiada=banco.listar(Despesa.class).stream().filter(x->x.getVersao().equals(v2)).findFirst().orElseThrow().getId();financas.removerDespesa(a.getId(),copiada);
        financas.despesa(a.getId(),d,"Corrida corrigida",2001,"Recibo corrigido","pedido-2",Map.of(a.getId(),2001L));financas.submeter(a.getId(),d);
        financas.aprovar(a.getId(),d,v2,true,"");financas.aprovar(b.getId(),d,v2,true,"");igual(Map.of(a.getId(),500L,b.getId(),-500L),financas.saldos(d));
        financas.registrarAcerto(b.getId(),d,a.getId(),500);financas.decidirAcerto(a.getId(),2L,"confirmar");igual("QUITADO",banco.buscar(Demonstrativo.class,d).getEstado());
        Long correcao=viagens.registrarViagem(b.getId(),grupo,true,Set.of(a.getId()),List.of(2L),"Evidência de ausência","Bruno não participou");
        viagens.confirmarRegistro(a.getId(),correcao,true,"");viagens.confirmarRegistro(b.getId(),correcao,true,"");
        igual("REVISAO_NECESSARIA",banco.buscar(Demonstrativo.class,d).getEstado());igual(false,util.elegivel(banco.listar(Avaliacao.class).get(0)));
        financas.revisar(a.getId(),d,"Adotar presença corrigida");Long v3=banco.buscar(Demonstrativo.class,d).getProposta();financas.submeter(a.getId(),d);financas.aprovar(a.getId(),d,v3,true,"");financas.aprovar(b.getId(),d,v3,true,"");
        igual(Map.of(a.getId(),-1000L,b.getId(),1000L),financas.saldos(d));
        financas.registrarAcerto(a.getId(),d,b.getId(),1000);financas.decidirAcerto(b.getId(),3L,"confirmar");igual("QUITADO",banco.buscar(Demonstrativo.class,d).getEstado());
        financas.decidirAcerto(a.getId(),3L,"pedir-estorno");falha(()->financas.decidirAcerto(a.getId(),3L,"aceitar-estorno"));financas.decidirAcerto(b.getId(),3L,"aceitar-estorno");igual(-1000L,financas.saldos(d).get(a.getId()));
        var proxy=new ComprovanteProtegido(banco,new ComprovanteDoCadastro(banco));falha(()->proxy.consultar(b.getId(),a.getId()));igual("",proxy.consultar(admin.getId(),a.getId()));
        Favorito f=new Favorito();f.setDono(a.getId());f.setNome("Casa");f.setEndereco("Rua A");util.favoritos.salvar(a.getId(),f);falha(()->util.favoritos.excluir(b.getId(),f.getId()));
        f.setLatitude("NaN");f.setLongitude("0");falha(()->util.favoritos.salvar(a.getId(),f));
        util.checklist(a.getId(),null,"Antes de sair");util.item(a.getId(),1L,null,"Conferir mochila");util.acaoItem(a.getId(),1L,false);igual(true,banco.buscar(ItemChecklist.class,1L).getConcluido());util.acaoLista(a.getId(),1L,false);igual(false,banco.buscar(ItemChecklist.class,1L).getConcluido());util.acaoLista(a.getId(),1L,true);igual(0,banco.listar(ItemChecklist.class).size());
        util.aviso(admin.getId(),null,"Aviso","Conteúdo");util.acaoAviso(admin.getId(),1L,"publicar");falha(()->util.aviso(admin.getId(),1L,"Mudou","Texto"));util.acaoAviso(admin.getId(),1L,"retirar");util.aviso(admin.getId(),1L,"Mudou","Texto");igual("Mudou",banco.buscar(Aviso.class,1L).getTitulo());
        // Prazos reais com relógio controlado: silêncio nunca confirma uma viagem ou um pagamento.
        financas.registrarAcerto(a.getId(),d,b.getId(),1000);relogio.avancar(Duration.ofHours(49));financas.expirar();
        igual("EXPIRADO",banco.buscar(Acerto.class,4L).getEstado());igual(-1000L,financas.saldos(d).get(a.getId()));
        Conta gestor=pessoa(banco,"Gestor","ADMIN");LocalDateTime hora=LocalDateTime.now(relogio);
        viagens.intencao(c.getId(),null,1L,2L,hora.plusMinutes(1),hora.plusHours(1),0);
        viagens.intencao(admin.getId(),null,1L,3L,hora.plusMinutes(1),hora.plusHours(1),0);
        Long g2=viagens.criarGrupo(c.getId(),4L,2,"TRECHOS");viagens.solicitar(admin.getId(),g2,5L);
        Long solicitacao=banco.listar(Participacao.class).stream().filter(p->p.getGrupo().equals(g2) && p.getEstudante().equals(admin.getId())).findFirst().orElseThrow().getId();
        viagens.decidirSolicitacao(c.getId(),solicitacao,true);int vp=banco.buscar(Grupo.class,g2).getVersaoPlano();viagens.aprovarPlano(c.getId(),g2,vp);viagens.aprovarPlano(admin.getId(),g2,vp);relogio.avancar(Duration.ofMinutes(1));viagens.iniciar(c.getId(),g2);
        Long r2=viagens.registrarViagem(c.getId(),g2,true,Set.of(c.getId(),admin.getId()),List.of(2L,3L),"Recibo demonstrativo","Conclusão");viagens.confirmarRegistro(c.getId(),r2,true,"");
        relogio.avancar(Duration.ofHours(49));viagens.expirar();igual("CONTESTADO",banco.buscar(RegistroViagem.class,r2).getEstado());
        falha(()->viagens.abrirAnalise(admin.getId(),r2));viagens.abrirAnalise(gestor.getId(),r2);falha(()->viagens.decidirRegistro(gestor.getId(),r2,"aprovar","Evidência conferida"));
        relogio.avancar(Duration.ofHours(72));viagens.decidirRegistro(gestor.getId(),r2,"aprovar","Recibo e percurso conferidos");igual("ENCERRADO",banco.buscar(RegistroViagem.class,r2).getEstado());
        Long d2=financas.criar(c.getId(),g2);financas.despesa(c.getId(),d2,"Corrida",1000,"Recibo","mediacao-1",Map.of(c.getId(),1000L));financas.submeter(c.getId(),d2);Long vr=banco.buscar(Demonstrativo.class,d2).getProposta();financas.aprovar(c.getId(),d2,vr,true,"");financas.aprovar(admin.getId(),d2,vr,false,"Discordo do valor");
        falha(()->financas.pedirMediacao(c.getId(),d2,"Sem acordo"));relogio.avancar(Duration.ofHours(49));financas.pedirMediacao(c.getId(),d2,"Sem acordo");
        falha(()->financas.mediar(admin.getId(),d2,"Proposta"));financas.mediar(gestor.getId(),d2,"Conferir comprovante e buscar consenso");relogio.avancar(Duration.ofHours(73));financas.expirar();igual("ARQUIVADO",banco.buscar(Demonstrativo.class,d2).getEstado());
        falha(()->financas.registrarAcerto(admin.getId(),d2,c.getId(),100));financas.reabrir(c.getId(),d2);igual("PENDENTE",banco.buscar(Demonstrativo.class,d2).getEstado());
        // Mediação de um acerto expirado não pode confirmar o pagamento automaticamente.
        financas.pedirMediacaoAcerto(a.getId(),4L,"Pagamento enviado mas não confirmado","Comprovante do banco");financas.mediar(gestor.getId(),d,"Reabrir e conferir o comprovante");
        financas.responderMediacaoAcerto(a.getId(),d,true,"");financas.responderMediacaoAcerto(b.getId(),d,true,"");igual("PENDENTE",banco.buscar(Acerto.class,4L).getEstado());igual(-1000L,financas.saldos(d).get(a.getId()));
        financas.decidirAcerto(b.getId(),4L,"confirmar");igual("QUITADO",banco.buscar(Demonstrativo.class,d).getEstado());
        // Uma correção para não realização zera despesas, preservando o histórico financeiro.
        Long naoRealizada=viagens.registrarViagem(a.getId(),grupo,false,Set.of(),List.of(),"Comprovante de cancelamento","A viagem não ocorreu");viagens.confirmarRegistro(a.getId(),naoRealizada,true,"");viagens.confirmarRegistro(b.getId(),naoRealizada,true,"");
        financas.revisar(a.getId(),d,"Adotar não realização");Long v4=banco.buscar(Demonstrativo.class,d).getProposta();financas.submeter(a.getId(),d);financas.aprovar(a.getId(),d,v4,true,"");financas.aprovar(b.getId(),d,v4,true,"");igual(0L,financas.saldos(d).values().stream().reduce(0L,Long::sum));
        Contas contasServico=new Contas(banco,relogio,senha -> "hash-teste");
        Conta nova=contasServico.cadastrar("Nova estudante","nova@teste.local","Senha123","Outra instituição","123","Comprovante");igual("PENDENTE",nova.getVinculo());
        falha(()->contasServico.cadastrar("Duplicada","NOVA@TESTE.LOCAL","Senha123","Outra","456","Comprovante"));
        falha(()->contasServico.cadastrar("Duplicada","matricula@teste.local","Senha123","outra instituição","123","Comprovante"));
        falha(()->contasServico.analisar(a.getId(),nova.getId(),true,""));
        falha(()->contasServico.analisar(gestor.getId(),nova.getId(),false,""));
        contasServico.analisar(gestor.getId(),nova.getId(),true,"");igual("APROVADO",banco.buscar(Conta.class,nova.getId()).getVinculo());
        System.out.println("OK: " + verificacoes + " verificações do núcleo, incluindo viagem, revisão, acerto, restituição e permissões.");
    }
}
