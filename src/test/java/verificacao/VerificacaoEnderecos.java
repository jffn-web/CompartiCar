package verificacao;

import br.edu.cesar.comparticar.aplicacao.*;
import br.edu.cesar.comparticar.dominio.entidades.*;
import java.time.*;
import java.util.*;

/** Fluxo de embarques diferentes, confirmação, viagem, registro e rateio sem APIs externas. */
public class VerificacaoEnderecos {
    static int total;
    static void ok(boolean v,String m){if(!v)throw new AssertionError(m);total++;}
    static class Cenario {
        final RepositorioMemoria b=new RepositorioMemoria();final RelogioMutavel clock=new RelogioMutavel();
        final Financas f=new Financas(b,clock);final Viagens v=new Viagens(b,clock,List.of(f));
        Conta pessoa(String nome){Conta c=new Conta();c.setNome(nome);c.setEmail(nome+"@teste.example");c.setAtiva(true);c.setVinculo("APROVADO");c.setPapel("ESTUDANTE");return b.salvar(c);}
        final Conta joao=pessoa("Joao"),gui=pessoa("Gui"),bia=pessoa("Bia");
        LocalDateTime agora(){return LocalDateTime.now(clock);}
        void tx(Runnable acao){b.transacao(()->{acao.run();return null;});}
        void recusa(Runnable acao,String mensagem){try{tx(acao);}catch(IllegalArgumentException e){ok(e.getMessage().contains(mensagem),e.getMessage());return;}throw new AssertionError("Deveria recusar: "+mensagem);}
        Participacao p(Long g,Conta c){return b.listar(Participacao.class).stream().filter(x->x.getGrupo().equals(g)&&x.getEstudante().equals(c.getId())).findFirst().orElseThrow();}
        void aprovar(Long g,Conta c){tx(()->v.aprovarPlano(c.getId(),g,b.buscar(Grupo.class,g).getVersaoPlano()));}
        Long grupo(){return b.transacao(()->v.criarGrupoEndereco(joao.getId(),"Rua Alfa, 10, Recife","Faculdade Teste, Recife",agora().plusMinutes(5),agora().plusHours(1),3,30));}
    }
    public static void fluxoCompleto(){
        Cenario c=new Cenario();Long g=c.grupo();Grupo grupo=c.b.buscar(Grupo.class,g);
        ok(grupo.isPorEndereco(),"Novo grupo aceita endereço livre");ok(c.b.listar(Trecho.class).isEmpty(),"Não fabrica distâncias na matriz");
        Long casa=c.b.transacao(()->Enderecos.ponto(c.b,"Rua Beta, 20, Recife",-8.06,-34.92));
        c.tx(()->c.v.solicitarDireto(c.gui.getId(),g,casa,c.agora().plusMinutes(10),c.agora().plusHours(1)));
        ok(c.b.listar(Intencao.class).size()==2,"Pedido cria intenção automaticamente");ok(c.p(g,c.gui).getEstado().equals("SOLICITADA"),"Pedido não entra automaticamente");
        c.recusa(()->c.v.aprovarPlano(c.gui.getId(),g,grupo.getVersaoPlano()),"não participa");
        c.recusa(()->c.v.decidirSolicitacao(c.gui.getId(),c.p(g,c.gui).getId(),true),"outro usuário");
        c.tx(()->c.v.decidirSolicitacao(c.joao.getId(),c.p(g,c.gui).getId(),true));
        ok(c.p(g,c.gui).getOrigem().equals(casa),"Cada pessoa mantém seu endereço de embarque");
        ok(c.b.buscar(Grupo.class,g).getSaida().equals(c.agora().plusMinutes(10)),"Aceite escolhe janela comum");
        ok(c.p(g,c.gui).getChegada().equals(c.agora().plusMinutes(40)),"Chegada usa duração total combinada");
        c.aprovar(g,c.joao);c.aprovar(g,c.gui);
        ok(c.b.buscar(Grupo.class,g).getEstado().equals("PRONTO"),"Confirmar prepara; não inicia nem encerra");
        c.recusa(()->c.v.iniciar(c.joao.getId(),g),"Aguarde o horário");
        int versao=c.b.buscar(Grupo.class,g).getVersaoPlano();
        c.recusa(()->c.v.ordenarEmbarques(c.gui.getId(),g,List.of(c.p(g,c.gui).getId(),c.p(g,c.joao).getId()),40),"outro usuário");
        c.recusa(()->c.v.ordenarEmbarques(c.joao.getId(),g,List.of(c.p(g,c.gui).getId(),c.p(g,c.gui).getId()),40),"uma vez");
        c.tx(()->c.v.ordenarEmbarques(c.joao.getId(),g,List.of(c.p(g,c.gui).getId(),c.p(g,c.joao).getId()),40));
        ok(c.b.buscar(Grupo.class,g).getOrigemCombinada().equals(casa),"Ordem atualiza primeira saída");
        ok(c.b.buscar(Grupo.class,g).getVersaoPlano()==versao+1,"Nova ordem gera nova versão");
        ok(c.p(g,c.gui).getAprovouVersao()==0 && c.p(g,c.joao).getAprovouVersao()==0,"Ordem exige nova confirmação de todos");
        c.recusa(()->c.v.alterarPlano(c.joao.getId(),g,c.agora().plusMinutes(10),"TRECHOS"),"igualitário");
        c.aprovar(g,c.joao);c.aprovar(g,c.gui);c.clock.avancar(Duration.ofMinutes(10));
        c.recusa(()->c.v.iniciar(c.gui.getId(),g),"outro usuário");c.tx(()->c.v.iniciar(c.joao.getId(),g));
        ok(c.b.buscar(Grupo.class,g).getEstado().equals("EM_VIAGEM"),"Líder inicia no horário com todos de acordo");
        Long destino=c.b.buscar(Grupo.class,g).getDestinoCombinado();
        Long registro=c.b.transacao(()->c.v.registrarViagem(c.joao.getId(),g,true,Set.of(c.joao.getId(),c.gui.getId()),List.of(destino),"Viagem teste",""));
        ok(c.b.buscar(Grupo.class,g).getEstado().equals("AGUARDANDO_REGISTRO"),"Finalização solicita confirmação");
        c.recusa(()->c.f.criar(c.joao.getId(),g),"sem registro encerrado");
        c.tx(()->c.v.confirmarRegistro(c.joao.getId(),registro,true,""));c.tx(()->c.v.confirmarRegistro(c.gui.getId(),registro,true,""));
        ok(c.b.buscar(Grupo.class,g).getEstado().equals("ENCERRADO"),"Confirmações encerram viagem");
        Long demonstrativo=c.b.transacao(()->c.f.criar(c.joao.getId(),g));
        c.tx(()->c.f.despesa(c.joao.getId(),demonstrativo,"Corrida",6000,"Recibo fictício","endereco-teste",Map.of(c.joao.getId(),6000L)));
        var parcelas=c.b.listar(Parcela.class);ok(parcelas.size()==2 && parcelas.stream().allMatch(p->p.getCentavos()==3000),"Rateio R$60 para dois presentes resulta R$30 cada");
        c.tx(()->c.f.submeter(c.joao.getId(),demonstrativo));
    }
    public static void validacoes(){
        Cenario c=new Cenario();Long g=c.grupo();int quantidade=c.b.listar(Intencao.class).size();
        c.recusa(()->c.v.solicitarDireto(c.gui.getId(),g,null,c.agora().plusHours(2),c.agora().plusHours(3)),"intervalo de saída em comum");
        ok(c.b.listar(Intencao.class).size()==quantidade,"Pedido incompatível não deixa intenção órfã");
        c.recusa(()->c.v.criarGrupoEndereco(c.gui.getId(),"Rua X","Rua X",c.agora().plusMinutes(5),c.agora().plusHours(1),2,10),"diferentes");
        c.recusa(()->c.v.criarGrupoEndereco(c.gui.getId(),"Rua X","Rua Y",c.agora().plusMinutes(5),c.agora().plusHours(1),2,0),"duração");
        Conta pendente=c.b.buscar(Conta.class,c.gui.getId());pendente.setVinculo("PENDENTE");c.b.salvar(pendente);
        c.recusa(()->c.v.solicitarDireto(c.gui.getId(),g,null,c.agora().plusMinutes(5),c.agora().plusHours(1)),"aprovado");
        Long a=Enderecos.ponto(c.b," Rua São João, 12, Recife ");Long b=Enderecos.ponto(c.b,"rua  são joão, 12, recife");ok(a.equals(b),"Ignora caixa e espaços duplicados");
        String url=Enderecos.rota("Rua A & B, Recife",List.of("Rua C #1, Recife","UFPE, Recife"));
        ok(url.startsWith("https://www.google.com/maps/dir/?api=1&"),"Link externo tem domínio fixo");ok(url.contains("%26") && url.contains("%23") && url.contains("waypoints="),"Codifica endereços e paradas");
        c.recusa(()->Enderecos.ponto(c.b,"Rua X",Double.NaN,1.0),"inválida");
        Utilidades util=new Utilidades(c.b,c.clock);Favorito f=util.salvarFavorito(c.joao.getId(),null,"Minha casa","Rua livre",null,null,null);
        ok(util.enderecoFavorito(c.joao.getId(),f.getId()).equals("Rua livre"),"Favorito sem ponto pode preencher endereço");
        c.recusa(()->util.enderecoFavorito(c.bia.getId(),f.getId()),"outro usuário");
    }
    public static void main(String[] args){total=0;fluxoCompleto();validacoes();System.out.println("Endereços e embarques: "+total+" verificações passaram.");}
}
