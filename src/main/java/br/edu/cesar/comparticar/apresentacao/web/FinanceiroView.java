package br.edu.cesar.comparticar.apresentacao.web;

import br.edu.cesar.comparticar.aplicacao.*;
import br.edu.cesar.comparticar.aplicacao.portas.Repositorio;
import br.edu.cesar.comparticar.dominio.entidades.*;
import java.util.*;
import org.springframework.ui.Model;

/** Dados de apresentação: valores positivos e uma ação principal por pessoa. */
public final class FinanceiroView {
    private FinanceiroView(){}
    public static String situacao(String e){return switch(e){
        case "AGUARDANDO_COMPROVANTE","RASCUNHO"->"Aguardando recibo da corrida";case "EM_ANALISE"->"Aguardando o administrador";case "RECUSADO"->"Comprovante precisa de ajuste";case "APROVADO"->"Pagamentos em andamento";case "QUITADO"->"Tudo pago";case "REVISAO_NECESSARIA"->"Atualizar cobrança após revisão";default->"Registro financeiro anterior";};}
    public static Map<String,Object> resumo(Conta usuario,Demonstrativo d,Repositorio banco,Financas financas,Cobrancas cobrancas){
        Map<String,Object> r=new HashMap<>();var v=cobrancas.versao(d);var saldos=financas.saldos(d.getId());long saldo=saldos.getOrDefault(usuario.getId(),0L);
        long parte=v==null?0:banco.listar(Parcela.class).stream().filter(p->p.getVersao().equals(v.getId())&&p.getEstudante().equals(usuario.getId())).mapToLong(Parcela::getCentavos).sum();
        boolean aprovada=d.getVigente()!=null&&d.getProposta()==null&&Set.of("APROVADO","QUITADO").contains(d.getEstado());
        r.put("id",d.getId());r.put("grupo",d.getGrupo());r.put("situacao",situacao(d.getEstado()));r.put("total",cobrancas.total(d));r.put("saldo",saldo);r.put("valorPessoal",aprovada?Math.abs(saldo):parte);r.put("valorTitulo",aprovada?(saldo<0?"Você precisa pagar":saldo>0?"Você tem a receber":"Você está em dia"):"Sua parte prevista");r.put("aprovada",aprovada);
        if(usuario.getPapel().equals("ADMIN")&&!financas.envolvidos(d.getId()).contains(usuario.getId())){r.put("valorTitulo","Valor da corrida");r.put("valorPessoal",cobrancas.total(d));}
        return r;
    }
    public static void montar(Model m,Conta usuario,Demonstrativo d,Repositorio banco,Financas financas,Cobrancas cobrancas){
        Grupo g=banco.buscar(Grupo.class,d.getGrupo());var v=cobrancas.versao(d);var resumo=resumo(usuario,d,banco,financas,cobrancas);m.addAttribute("financeiro",resumo);m.addAttribute("grupoFinanceiro",g);m.addAttribute("versaoCorrida",v);m.addAttribute("reciboCorrida",cobrancas.comprovante(d));m.addAttribute("souLiderFinanceiro",g.getResponsavel().equals(usuario.getId()));
        var saldos=financas.saldos(d.getId());var acertos=banco.listar(Acerto.class).stream().filter(a->a.getDemonstrativo().equals(d.getId())).toList();
        List<Map<String,Object>> linhas=new ArrayList<>();if(v!=null)for(Parcela p:banco.listar(Parcela.class))if(p.getVersao().equals(v.getId())){
            Map<String,Object> l=new HashMap<>();long saldo=saldos.getOrDefault(p.getEstudante(),0L);boolean pendente=acertos.stream().anyMatch(a->a.getPagador().equals(p.getEstudante())&&a.getEstado().equals("EM_ANALISE"));
            l.put("pessoa",p.getEstudante());l.put("nome",banco.buscar(Conta.class,p.getEstudante()).getNome());l.put("parcela",p.getCentavos());l.put("saldo",saldo);
            l.put("situacao",!(boolean)resumo.get("aprovada")?"Aguardando análise da corrida":pendente?"Comprovante em análise":p.getEstudante().equals(v.getAutor())?"Pagou a corrida":saldo<0?"Falta pagar":saldo>0?"Tem a receber":"Pago");linhas.add(l);
        }
        m.addAttribute("parcelasCorrida",linhas);m.addAttribute("pagamentosDaPessoa",acertos.stream().filter(a->a.getPagador().equals(usuario.getId())).toList());
        m.addAttribute("pagamentosEmAnalise",acertos.stream().filter(a->a.getEstado().equals("EM_ANALISE")).toList());m.addAttribute("meusPagamentosSugeridos",cobrancas.pagamentosDe(usuario.getId(),d.getId()));
        boolean podeEnviar=false;try{cobrancas.podeEnviarCorrida(usuario.getId(),d.getId());podeEnviar=true;}catch(IllegalArgumentException ignorado){}
        m.addAttribute("podeEnviarCorrida",podeEnviar);boolean podePagar=false;try{cobrancas.podeEnviarPagamento(usuario.getId(),d.getId());podePagar=true;}catch(IllegalArgumentException ignorado){}
        m.addAttribute("podeEnviarPagamento",podePagar);m.addAttribute("podeAnalisarFinanceiro",usuario.getPapel().equals("ADMIN")&&!financas.envolvidos(d.getId()).contains(usuario.getId()));
    }
}
