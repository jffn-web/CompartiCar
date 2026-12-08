package br.edu.cesar.comparticar.bdd;
import br.edu.cesar.comparticar.aplicacao.*;
import br.edu.cesar.comparticar.dominio.entidades.*;
import io.cucumber.java.en.*;
import verificacao.CenariosAtualizacao;
import static verificacao.CenariosAtualizacao.confere;

public class PassosGestaoEPerfil {
 private final CenariosAtualizacao c=new CenariosAtualizacao();private final Perfis perfis=new Perfis(c.banco,c.clock);private final AcessoCadastro acesso=new AcessoCadastro(c.banco);private Conta titular,outro;
 @Given("um estudante aprovado com apresentação pessoal vazia") public void titular(){titular=c.pessoa("Titular");outro=c.pessoa("Colega");}
 @When("o estudante salva curso turno e apresentação") public void salvar(){perfis.salvar(titular.getId(),titular.getId(),"Ciência da Computação","NOITE","Combino a saída pelo chat.");}
 @Then("seu perfil guarda a apresentação sem criar uma avaliação") public void conferir(){var p=perfis.consultar(titular.getId());confere(p.getCurso().equals("Ciência da Computação")&&p.getTurno().equals("NOITE"),"Apresentação não salva");confere(c.banco.listar(Avaliacao.class).isEmpty(),"Apresentação inventou reputação");}
 @When("outro estudante tenta editar essa apresentação") public void invadir(){try{perfis.salvar(outro.getId(),titular.getId(),"Curso invadido","MANHA","Invasão");throw new AssertionError("Edição de outro titular aceita");}catch(IllegalArgumentException esperado){}}
 @Then("os dados do titular continuam preservados") public void intacto(){conferir();}
 @When("o titular remove sua apresentação") public void excluir(){perfis.excluir(titular.getId(),titular.getId());}
 @Then("somente a apresentação é removida e a conta continua ativa") public void removida(){confere(c.banco.listar(ApresentacaoPessoal.class).isEmpty()&&c.banco.buscar(Conta.class,titular.getId()).getAtiva(),"Remoção afetou a conta");}
 @Given("uma conta administrativa ativa para gestão") public void admin(){titular=c.pessoa("Admin");titular.setPapel("ADMIN");c.banco.salvar(titular);}
 @Then("ela pode analisar vínculos e publicar avisos mas não criar grupos nem favoritos") public void papeis(){confere(acesso.podeExecutar(titular,"admin","vinculo",null),"Análise não liberada");confere(acesso.podeExecutar(titular,"avisos","salvar",null),"Aviso não liberado");confere(!acesso.podeExecutar(titular,"grupos","criar-endereco",null)&&!acesso.podeExecutar(titular,"favoritos","salvar",null),"Admin realizou ação estudantil");}
}
