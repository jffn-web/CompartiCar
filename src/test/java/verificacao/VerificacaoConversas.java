package verificacao;

import br.edu.cesar.comparticar.aplicacao.*;
import br.edu.cesar.comparticar.dominio.entidades.*;
import java.time.*;
import java.util.*;

public class VerificacaoConversas {
    private static int total;
    private static void igual(Object esperado,Object valor) {if(!Objects.equals(esperado,valor))throw new AssertionError("Esperado "+esperado+"; obtido "+valor);total++;}
    private static void rejeita(Runnable acao) {try{acao.run();}catch(IllegalArgumentException e){total++;return;}throw new AssertionError("Acesso/operação deveria falhar.");}
    private static Conta pessoa(RepositorioMemoria b,String nome,String papel) {
        Conta c=new Conta();c.setNome(nome);c.setEmail(nome+"@teste.local");c.setInstituicao("CESAR");c.setMatricula(nome);c.setPapel(papel);c.setAtiva(true);c.setVinculo("APROVADO");c.setComprovante("Documento anterior");return b.salvar(c);
    }
    private static Participacao participacao(RepositorioMemoria b,Long g,Long u,String estado) {
        Participacao p=new Participacao();p.setGrupo(g);p.setEstudante(u);p.setEstado(estado);return b.salvar(p);
    }
    private static String chave(){return UUID.randomUUID().toString();}
    public static void main(String[] args) {
        total=0;var b=new RepositorioMemoria();Clock clock=Clock.fixed(Instant.parse("2026-12-05T12:00:00Z"),ZoneId.of("America/Recife"));
        var dono=pessoa(b,"Dono","ESTUDANTE");var membro=pessoa(b,"Membro","ESTUDANTE");var visitante=pessoa(b,"Visitante","ESTUDANTE");var admin=pessoa(b,"Admin","ADMIN");
        Grupo g=new Grupo();g.setResponsavel(dono.getId());g.setEstado("FORMACAO");g.setSaida(LocalDateTime.now(clock).plusHours(1));b.salvar(g);
        participacao(b,g.getId(),dono.getId(),"CONFIRMADA");var pedido=participacao(b,g.getId(),membro.getId(),"SOLICITADA");
        var chat=new Conversas(b,clock);
        igual(true,chat.podeLer(dono.getId(),g.getId()));igual(false,chat.podeLer(membro.getId(),g.getId()));
        for(var u:List.of(membro,visitante,admin)) {
            rejeita(()->chat.ler(u.getId(),g.getId(),null));rejeita(()->chat.enviar(u.getId(),g.getId(),"Não autorizada",chave()));
        }
        String primeira=chave();chat.enviar(dono.getId(),g.getId(),"Encontro na entrada",primeira);
        chat.enviar(dono.getId(),g.getId(),"Encontro na entrada",primeira);igual(1,b.listar(MensagemGrupo.class).size());
        rejeita(()->chat.enviar(dono.getId(),g.getId(),"Outro texto",primeira));
        rejeita(()->chat.enviar(dono.getId(),g.getId(),"   ",chave()));rejeita(()->chat.enviar(dono.getId(),g.getId(),"x".repeat(1001),chave()));
        pedido.setEstado("CONFIRMADA");b.salvar(pedido);igual(1,chat.ler(membro.getId(),g.getId(),null).size());
        chat.enviar(membro.getId(),g.getId(),"<script>alert(1)</script>",chave());
        igual(membro.getId(),b.listar(MensagemGrupo.class).get(1).getAutor());igual(LocalDateTime.now(clock),b.listar(MensagemGrupo.class).get(1).getEnviada());
        igual("<script>alert(1)</script>",chat.ler(dono.getId(),g.getId(),1L).get(0).getConteudo());
        Conta outroEstudante=pessoa(b,"Outro grupo","ESTUDANTE");Grupo outro=new Grupo();outro.setEstado("FORMACAO");b.salvar(outro);participacao(b,outro.getId(),outroEstudante.getId(),"CONFIRMADA");
        chat.enviar(outroEstudante.getId(),outro.getId(),"Mensagem privada de outro grupo",chave());
        participacao(b,outro.getId(),admin.getId(),"CONFIRMADA");rejeita(()->chat.enviar(admin.getId(),outro.getId(),"Admin não participa",chave()));rejeita(()->chat.ler(admin.getId(),outro.getId(),null));
        igual(2,chat.ler(dono.getId(),g.getId(),null).size());rejeita(()->chat.ler(dono.getId(),outro.getId(),null));
        pedido.setEstado("SAIU");b.salvar(pedido);rejeita(()->chat.ler(membro.getId(),g.getId(),null));rejeita(()->chat.enviar(membro.getId(),g.getId(),"Saiu",chave()));
        dono.setAtiva(false);b.salvar(dono);rejeita(()->chat.ler(dono.getId(),g.getId(),null));dono.setAtiva(true);b.salvar(dono);
        for(int i=0;i<105;i++)chat.enviar(dono.getId(),g.getId(),"Mensagem "+i,chave());
        var recentes=chat.ler(dono.getId(),g.getId(),null);igual(100,recentes.size());igual("Mensagem 104",recentes.get(99).getConteudo());
        igual(100,chat.ler(dono.getId(),g.getId(),0L).size());igual(0,chat.ler(dono.getId(),g.getId(),recentes.get(99).getId()).size());
        g.setLimite(LocalDateTime.now(clock).minusSeconds(1));b.salvar(g);igual(false,chat.podeEnviar(dono.getId(),g.getId()));rejeita(()->chat.enviar(dono.getId(),g.getId(),"Prazo encerrado",chave()));
        for(String estado:List.of("CANCELADO","EXPIRADO")){g.setEstado(estado);b.salvar(g);igual(100,chat.ler(dono.getId(),g.getId(),null).size());rejeita(()->chat.enviar(dono.getId(),g.getId(),"Fechado",chave()));}
        var util=new Utilidades(b,clock);Ponto ponto=new Ponto();ponto.setNome("CESAR School");b.salvar(ponto);
        Favorito f=new Favorito();f.setDono(dono.getId());f.setNome("Faculdade");f.setEndereco("Entrada principal");f.setPonto(ponto.getId());util.favoritos.salvar(dono.getId(),f);
        igual(ponto.getId(),util.pontoFavorito(dono.getId(),f.getId()));rejeita(()->util.pontoFavorito(visitante.getId(),f.getId()));
        f.setPonto(999L);rejeita(()->util.favoritos.salvar(dono.getId(),f));f.setPonto(null);util.favoritos.salvar(dono.getId(),f);rejeita(()->util.pontoFavorito(dono.getId(),f.getId()));
        igual(0,util.companheirosAvaliaveis(dono.getId()).size());
        RegistroViagem registro=new RegistroViagem();registro.setGrupo(g.getId());registro.setEstado("ENCERRADO");registro.setRealizada(true);b.salvar(registro);g.setRegistroVigente(registro.getId());g.setEstado("ENCERRADO");b.salvar(g);
        Presenca pd=new Presenca();pd.setRegistro(registro.getId());pd.setEstudante(dono.getId());pd.setPresente(true);b.salvar(pd);
        Presenca pm=new Presenca();pm.setRegistro(registro.getId());pm.setEstudante(membro.getId());pm.setPresente(true);b.salvar(pm);
        igual(1,util.companheirosAvaliaveis(dono.getId()).size());igual(membro.getId(),util.companheirosAvaliaveis(dono.getId()).get(0).pessoa());
        igual(0,util.companheirosAvaliaveis(visitante.getId()).size());igual(0,util.companheirosAvaliaveis(admin.getId()).size());
        util.avaliar(dono.getId(),g.getId(),membro.getId(),5,"Pontual");igual(5,util.companheirosAvaliaveis(dono.getId()).get(0).avaliacao().getNota());
        util.avaliar(dono.getId(),g.getId(),membro.getId(),4,"Corrigida");igual(1,b.listar(Avaliacao.class).size());
        rejeita(()->util.avaliar(visitante.getId(),g.getId(),membro.getId(),5,""));
        pm.setPresente(false);b.salvar(pm);igual(0,util.companheirosAvaliaveis(dono.getId()).size());igual(false,util.elegivel(b.listar(Avaliacao.class).get(0)));
        var contas=new Contas(b,clock,senha->senha);contas.atualizar(visitante.getId(),"Visitante","CESAR","Visitante","anexo:77");
        igual("PENDENTE",b.buscar(Conta.class,visitante.getId()).getVinculo());igual("anexo:77",b.buscar(Conta.class,visitante.getId()).getComprovante());
        contas.analisar(admin.getId(),visitante.getId(),true,"");igual("APROVADO",b.buscar(Conta.class,visitante.getId()).getVinculo());
        rejeita(()->contas.reativar(visitante.getId()));contas.desativar(visitante.getId());contas.reativar(visitante.getId());igual(true,b.buscar(Conta.class,visitante.getId()).getAtiva());
        igual(4,b.listar(Historico.class).size());
        System.out.println(total+" verificações de chat, favoritos, avaliações e conta passaram.");
    }
}
