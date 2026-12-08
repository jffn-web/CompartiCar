package br.edu.cesar.comparticar.aplicacao;

import br.edu.cesar.comparticar.aplicacao.portas.Repositorio;
import br.edu.cesar.comparticar.dominio.entidades.*;
import java.util.*;

/** A situação do vínculo é consultada no banco a cada requisição, não na sessão. */
public class AcessoCadastro {
    private final Repositorio banco;
    public AcessoCadastro(Repositorio banco) { this.banco = banco; }

    public boolean administrador(Conta conta){return conta.getAtiva()&&"ADMIN".equals(conta.getPapel());}
    public boolean estudanteLiberado(Conta conta){return conta.getAtiva()&&"ESTUDANTE".equals(conta.getPapel())&&"APROVADO".equals(conta.getVinculo());}
    public boolean liberado(Conta conta) {
        return conta.getAtiva() && ("ADMIN".equals(conta.getPapel()) || "APROVADO".equals(conta.getVinculo()));
    }

    /** Uma reanálise não pode impedir a resolução de obrigações de viagens anteriores. */
    public Set<Long> gruposAnteriores(Long usuario) {
        Set<Long> grupos = new HashSet<>();
        for (Participacao p : banco.listar(Participacao.class))
            if (Objects.equals(p.getEstudante(),usuario) && p.getNoPlanoIniciado()) grupos.add(p.getGrupo());
        for (Voto v : banco.listar(Voto.class))
            if (Objects.equals(v.getEstudante(),usuario) && "REGISTRO".equals(v.getTipo()))
                grupos.add(banco.buscar(RegistroViagem.class,v.getAlvo()).getGrupo());
        return Set.copyOf(grupos);
    }

    public boolean temHistorico(Conta conta) {
        return conta.getAtiva() && !gruposAnteriores(conta.getId()).isEmpty();
    }

    public boolean podeAbrirPagina(Conta conta, String pagina) {
        if(administrador(conta))return Set.of("painel","conta","admin").contains(pagina);
        if(pagina.equals("admin"))return false;
        if (Set.of("painel","conta").contains(pagina)) return true;
        if (liberado(conta)) return true;
        return Set.of("despesas","avaliacoes").contains(pagina) && temHistorico(conta);
    }

    public boolean podeAbrirGrupo(Conta conta, Long grupo) {
        return !"ADMIN".equals(conta.getPapel())&&(liberado(conta) || (conta.getAtiva() && gruposAnteriores(conta.getId()).contains(grupo)));
    }

    public boolean podeExecutar(Conta conta, String secao, String acao, Long id) {
        String operacao=secao+"/"+acao;
        Set<String> gestao=Set.of("admin/vinculo","admin/atualizar-conta","registros/abrir","registros/decidir","despesas/analisar-corrida","despesas/analisar-pagamento","despesas/mediar","avisos/salvar","avisos/acao");
        if("ADMIN".equals(conta.getPapel()))return administrador(conta)&&gestao.contains(operacao);
        if(gestao.contains(operacao))return false;
        if (secao.equals("conta") && Set.of("atualizar","desativar","reativar").contains(acao)) return true;
        if (liberado(conta)) return true;
        if (!temHistorico(conta)) return false;
        // Cada serviço ainda verifica o vínculo do usuário com o registro/demonstrativo específico.
        if (Set.of("registros","despesas","avaliacoes").contains(secao)) return true;
        return secao.equals("grupos") && acao.equals("registrar") && gruposAnteriores(conta.getId()).contains(id);
    }

    public String orientacao(Conta conta) {
        if("ADMIN".equals(conta.getPapel()))return "Administradores usam a área de gestão e não realizam ações de estudantes.";
        if(liberado(conta))return "Esta ação não está disponível para seu perfil de acesso.";
        return "REJEITADO".equals(conta.getVinculo())
                ? "Seu vínculo não foi aprovado. Confira o motivo e atualize seu comprovante em Minha conta."
                : "Seu comprovante está aguardando análise do administrador. As funcionalidades serão liberadas após a aprovação do vínculo.";
    }
}
