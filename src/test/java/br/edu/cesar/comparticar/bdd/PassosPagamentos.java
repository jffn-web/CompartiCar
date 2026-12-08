package br.edu.cesar.comparticar.bdd;

import br.edu.cesar.comparticar.aplicacao.*;
import br.edu.cesar.comparticar.dominio.entidades.*;
import io.cucumber.java.en.*;
import java.util.*;
import verificacao.CenariosAtualizacao;
import static verificacao.CenariosAtualizacao.confere;

public class PassosPagamentos {
    private final CenariosAtualizacao c=new CenariosAtualizacao();
    private final Financas financas=new Financas(c.banco,c.clock);
    private final Cobrancas cobrancas=new Cobrancas(c.banco,c.clock,financas);
    private Conta lider,passageiro,admin;private Long grupo,demonstrativo;private String prova;
    @Given("uma corrida encerrada com líder e passageiro presentes") public void corrida(){
        lider=c.pessoa("Lider");passageiro=c.pessoa("Passageiro");admin=c.pessoa("Administrador");admin.setPapel("ADMIN");c.banco.salvar(admin);
        Grupo g=new Grupo();g.setResponsavel(lider.getId());g.setEstado("ENCERRADO");c.banco.salvar(g);grupo=g.getId();
        RegistroViagem r=new RegistroViagem();r.setGrupo(grupo);r.setEstado("ENCERRADO");r.setRealizada(true);c.banco.salvar(r);g.setRegistroVigente(r.getId());c.banco.salvar(g);
        for(Conta pessoa:List.of(lider,passageiro)){Presenca p=new Presenca();p.setRegistro(r.getId());p.setEstudante(pessoa.getId());p.setPresente(true);c.banco.salvar(p);}
        demonstrativo=cobrancas.criar(lider.getId(),grupo);
    }
    private String anexo(Conta dono){Anexo a=new Anexo();a.setDono(dono.getId());a.setNome("recibo.pdf");c.banco.salvar(a);return "anexo:"+a.getId();}
    @When("o líder envia recibo de sessenta reais") public void recibo(){prova=anexo(lider);cobrancas.enviarCorrida(lider.getId(),demonstrativo,6000,prova,"");}
    @Then("a divisão prevê trinta reais por pessoa e aguarda o administrador") public void divisao(){
        var d=c.banco.buscar(Demonstrativo.class,demonstrativo);var partes=c.banco.listar(Parcela.class);confere(partes.size()==2&&partes.stream().allMatch(p->p.getCentavos()==3000),"Divisão incorreta");confere(d.getEstado().equals("EM_ANALISE")&&d.getVigente()==null,"Aprovação prematura");
        try{cobrancas.analisarCorrida(lider.getId(),demonstrativo,d.getProposta(),true,"");throw new AssertionError("Líder aprovou sem administrador");}catch(IllegalArgumentException esperado){}
    }
    @When("o administrador aprova o recibo da corrida") public void aprovar(){var d=c.banco.buscar(Demonstrativo.class,demonstrativo);cobrancas.analisarCorrida(admin.getId(),demonstrativo,d.getProposta(),true,"");}
    @When("o passageiro envia seu comprovante de trinta reais") public void pagamento(){cobrancas.enviarPagamento(passageiro.getId(),demonstrativo,lider.getId(),3000,anexo(passageiro));}
    @Then("a dívida continua em trinta reais enquanto o pagamento está em análise") public void pendente(){confere(financas.saldos(demonstrativo).get(passageiro.getId())==-3000,"Arquivo quitou dívida");confere(c.banco.listar(Acerto.class).get(0).getEstado().equals("EM_ANALISE"),"Análise ausente");}
    @When("o administrador aprova o comprovante do passageiro") public void quitar(){cobrancas.analisarPagamento(admin.getId(),c.banco.listar(Acerto.class).get(0).getId(),true,"");}
    @Then("a corrida fica quitada e conserva quem aprovou o comprovante") public void quitada(){confere(c.banco.buscar(Demonstrativo.class,demonstrativo).getEstado().equals("QUITADO"),"Corrida não quitada");confere(financas.saldos(demonstrativo).values().stream().allMatch(v->v==0),"Saldo restante");confere(c.banco.listar(Acerto.class).get(0).getAdministrador().equals(admin.getId()),"Auditoria ausente");}
    @When("o administrador tenta recusar o recibo sem motivo") public void recusa(){var d=c.banco.buscar(Demonstrativo.class,demonstrativo);try{cobrancas.analisarCorrida(admin.getId(),demonstrativo,d.getProposta(),false,"");throw new AssertionError("Recusa sem motivo aceita");}catch(IllegalArgumentException esperado){}}
    @Then("o recibo continua aguardando uma decisão válida") public void aguarda(){confere(c.banco.buscar(Demonstrativo.class,demonstrativo).getEstado().equals("EM_ANALISE"),"Estado alterado sem decisão");}
    @When("o passageiro avalia o líder com cinco estrelas") public void avaliar(){c.util.avaliar(passageiro.getId(),grupo,lider.getId(),5,"Pontual");}
    @Then("o perfil mostra a nota real e a avaliação recebida não contém autor nem viagem") public void perfil(){var p=c.util.perfil(lider.getId());confere(p.quantidade()==1&&p.media()==5&&p.destaque().equals("Primeiras avaliações"),"Resumo inventado");var a=c.util.recebidasAnonimas(lider.getId());confere(a.size()==1&&a.get(0).nota()==5,"Nota ausente");confere(Arrays.stream(Utilidades.AvaliacaoAnonima.class.getRecordComponents()).map(java.lang.reflect.RecordComponent::getName).collect(java.util.stream.Collectors.toSet()).equals(Set.of("nota","comentario")),"DTO revela metadados");}
}
