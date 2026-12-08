package verificacao;

import br.edu.cesar.comparticar.aplicacao.*;
import br.edu.cesar.comparticar.dominio.entidades.*;
import java.time.*;
import java.util.*;

public class VerificacaoVinculo {
    private static int verificacoes;
    private static void confere(boolean ok,String mensagem) {
        if(!ok) throw new AssertionError(mensagem);
        verificacoes++;
    }
    public static void main(String[] args) {
        verificacoes=0;
        RepositorioMemoria b=new RepositorioMemoria();
        AcessoCadastro acesso=new AcessoCadastro(b);
        Conta c=new Conta();c.setNome("Nova conta");c.setAtiva(true);c.setPapel("ESTUDANTE");c.setVinculo("PENDENTE");b.salvar(c);
        for(String estado:List.of("PENDENTE","REJEITADO")) {
            c.setVinculo(estado);b.salvar(c);
            confere(!acesso.liberado(c),estado+" não libera funcionalidades");
            for(String pagina:List.of("painel","conta")) confere(acesso.podeAbrirPagina(c,pagina),"Pode acompanhar e corrigir cadastro");
            for(String pagina:List.of("intencoes","grupos","pessoais","despesas","avaliacoes","admin"))
                confere(!acesso.podeAbrirPagina(c,pagina),"URL deve bloquear: "+pagina);
            for(String acao:List.of("atualizar","desativar","reativar"))
                confere(acesso.podeExecutar(c,"conta",acao,c.getId()),"Acompanhamento da própria conta permitido");
            for(String rota:List.of("intencoes/salvar","grupos/criar","grupos/solicitar","grupos/decidir","grupos/aprovar","grupos/alterar","grupos/iniciar","grupos/registrar","favoritos/salvar","favoritos/excluir","listas/salvar","itens/marcar","mensagens/salvar","despesas/criar","avaliacoes/salvar","avisos/salvar","admin/vinculo")) {
                String[] partes=rota.split("/");
                confere(!acesso.podeExecutar(c,partes[0],partes[1],1L),"POST deve bloquear: "+rota);
            }
            confere(!acesso.podeAbrirGrupo(c,1L),"Não pode abrir grupo por URL");
        }
        c.setVinculo("APROVADO");b.salvar(c);
        confere(acesso.liberado(b.buscar(Conta.class,c.getId())),"Aprovação libera na próxima consulta");
        confere(acesso.podeAbrirPagina(c,"intencoes"),"Aprovado acessa intenções");
        confere(acesso.podeExecutar(c,"favoritos","salvar",null),"Aprovado pode salvar favorito");
        c.setVinculo("PENDENTE");b.salvar(c);
        confere(!acesso.liberado(b.buscar(Conta.class,c.getId())),"Reanálise bloqueia sem exigir novo login");

        Grupo g=new Grupo();g.setResponsavel(c.getId());g.setEstado("ENCERRADO");b.salvar(g);
        Participacao p=new Participacao();p.setEstudante(c.getId());p.setGrupo(g.getId());p.setEstado("CONFIRMADA");p.setNoPlanoIniciado(true);b.salvar(p);
        confere(acesso.temHistorico(c),"Reconhece viagem anterior");
        confere(acesso.podeAbrirGrupo(c,g.getId()),"Reanálise mantém registro da própria viagem anterior");
        confere(!acesso.podeAbrirGrupo(c,999L),"Histórico não libera grupo alheio");
        confere(acesso.podeAbrirPagina(c,"despesas"),"Reanálise não impede resolver dívidas antigas");
        confere(acesso.podeAbrirPagina(c,"avaliacoes"),"Avaliações de viagens anteriores continuam disponíveis");
        confere(acesso.podeExecutar(c,"registros","votar",1L),"Votos anteriores continuam sujeitos à autorização do serviço");
        confere(acesso.podeExecutar(c,"despesas","acerto",1L),"Acertos anteriores continuam sujeitos à autorização do serviço");
        confere(!acesso.podeExecutar(c,"grupos","criar",null),"Histórico não libera novas viagens");
        confere(!acesso.podeAbrirPagina(c,"pessoais"),"Histórico não libera cadastros pessoais");
        Conversas chat=new Conversas(b,Clock.fixed(Instant.parse("2026-12-07T12:00:00Z"),ZoneId.of("America/Recife")));
        confere(!chat.podeLer(c.getId(),g.getId()) && !chat.podeEnviar(c.getId(),g.getId()),"Chat exige vínculo aprovado mesmo com participação existente");
        try { chat.enviar(c.getId(),g.getId(),"Tentativa",UUID.randomUUID().toString()); throw new AssertionError("Chat aceitou envio pendente"); }
        catch(IllegalArgumentException esperado) { confere(b.listar(MensagemGrupo.class).isEmpty(),"Chat bloqueado não persiste mensagem"); }
        c.setVinculo("APROVADO");b.salvar(c);
        confere(chat.podeLer(c.getId(),g.getId()),"Aprovação restaura leitura para participante");
        c.setAtiva(false);b.salvar(c);
        confere(!acesso.liberado(c) && !acesso.temHistorico(c),"Desativada permanece restrita");
        confere(!chat.podeLer(c.getId(),g.getId()),"Conta inativa continua sem chat");
        c.setAtiva(true);c.setPapel("ADMIN");c.setVinculo("PENDENTE");b.salvar(c);
        confere(acesso.liberado(c) && acesso.podeAbrirPagina(c,"admin"),"Administrador ativo mantém a análise de cadastros");
        System.out.println("Acesso por vínculo: "+verificacoes+" verificações passaram.");
    }
}
