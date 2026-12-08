package br.edu.cesar.comparticar.bdd;
import io.cucumber.java.en.*;
import br.edu.cesar.comparticar.dominio.Regras;
import br.edu.cesar.comparticar.dominio.rateio.*;
import br.edu.cesar.comparticar.dominio.viagens.Planejador;
import br.edu.cesar.comparticar.dominio.entidades.*;
import br.edu.cesar.comparticar.aplicacao.*;
import verificacao.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class Passos {
    private long total;private List<TrechoRateio> trechos;private Map<Long,Long> parcelas;private boolean recusado;
    private final RepositorioMemoria banco=new RepositorioMemoria();
    private final RelogioMutavel relogio=new RelogioMutavel();
    private final Utilidades util=new Utilidades(banco,relogio);
    private Conta primeiro,segundo,admin;private LocalDateTime agora;
    private List<Intencao> intencoes;
    @Given("uma despesa de {long} centavos para os passageiros 1 e 2") public void despesa(long valor){total=valor;trechos=List.of(new TrechoRateio(1,1000,List.of(1L,2L)));}
    @When("calculo o rateio igualitário") public void igualitario(){parcelas=new RateioIgualitario().calcular(total,trechos);}
    @Then("o passageiro {long} recebe parcela de {long} centavos") public void parcela(long id,long valor){assertEquals(valor,parcelas.get(id).longValue());}
    @Then("a soma das parcelas é {long} centavos") public void soma(long valor){assertEquals(valor,parcelas.values().stream().mapToLong(Long::longValue).sum());}
    @Given("uma despesa de {long} centavos em três trechos iguais") public void despesaTrechos(long valor){total=valor;}
    @Given("os passageiros desembarcam na ordem 1, 2 e 3") public void desembarques(){trechos=List.of(new TrechoRateio(1,1000,List.of(1L,2L,3L)),new TrechoRateio(2,1000,List.of(2L,3L)),new TrechoRateio(3,1000,List.of(3L)));}
    @When("calculo o rateio por trechos") public void proporcional(){parcelas=new RateioPorTrechos().calcular(total,trechos);}
    @Given("uma despesa com um trecho sem passageiros") public void vazio(){total=100;trechos=List.of(new TrechoRateio(1,1000,List.of()));}
    @When("tento calcular o rateio por trechos") public void falhaRateio(){tentar(()->new RateioPorTrechos().calcular(total,trechos));}
    private void tentar(Runnable acao){recusado=false;try{acao.run();}catch(IllegalArgumentException e){recusado=true;}}
    @Then("o cálculo é recusado") public void recusado(){assertTrue(recusado);}
    private Conta conta(String nome,String papel){Conta c=new Conta();c.setNome(nome);c.setEmail(nome+"@teste.local");c.setPapel(papel);c.setAtiva(true);c.setVinculo("APROVADO");return banco.salvar(c);}
    @Given("dois estudantes cadastrados") public void estudantes(){primeiro=conta("Ana","ESTUDANTE");segundo=conta("Bruno","ESTUDANTE");}
    @When("o segundo tenta consultar o comprovante do primeiro") public void comprovante(){tentar(()->new ComprovanteProtegido(banco,new ComprovanteDoCadastro(banco)).consultar(segundo.getId(),primeiro.getId()));}
    @Then("a consulta é recusada") public void consultaRecusada(){assertTrue(recusado);}
    @Given("o primeiro possui um favorito") public void favorito(){Favorito f=new Favorito();f.setDono(primeiro.getId());f.setNome("Casa");f.setEndereco("Rua A");util.favoritos.salvar(primeiro.getId(),f);}
    @When("o segundo tenta excluir esse favorito") public void excluir(){tentar(()->util.favoritos.excluir(segundo.getId(),1L));}
    @Then("a exclusão é recusada") public void exclusaoRecusada(){assertTrue(recusado);}
    @Then("o favorito continua cadastrado") public void continua(){assertEquals(1,banco.listar(Favorito.class).size());}
    @Given("um checklist com um item concluído") public void checklist(){primeiro=conta("Ana","ESTUDANTE");util.checklist(primeiro.getId(),null,"Viagem");util.item(primeiro.getId(),1L,null,"Mochila");util.acaoItem(primeiro.getId(),1L,false);}
    @When("o titular reinicia a lista") public void reinicia(){util.acaoLista(primeiro.getId(),1L,false);}
    @Then("o item continua cadastrado e fica pendente") public void pendente(){assertEquals(1,banco.listar(ItemChecklist.class).size());assertFalse(banco.buscar(ItemChecklist.class,1L).getConcluido());}
    @Given("um aviso publicado pelo administrador") public void aviso(){admin=conta("Admin","ADMIN");util.aviso(admin.getId(),null,"Original","Texto original");util.acaoAviso(admin.getId(),1L,"publicar");}
    @When("o administrador tenta editar o aviso publicado") public void editar(){tentar(()->util.aviso(admin.getId(),1L,"Alterado","Texto novo"));}
    @Then("a edição é recusada") public void edicaoRecusada(){assertTrue(recusado);}
    @Then("o aviso mantém o texto original") public void original(){assertEquals("Texto original",banco.buscar(Aviso.class,1L).getConteudo());}
    @Given("que agora são 09:00") public void horario(){agora=LocalDateTime.of(2026,12,5,9,0);}
    @When("publico uma intenção com início às {string} e fim às {string}") public void intervalo(String inicio,String fim){tentar(()->Regras.intervalo(agora.toLocalDate().atTime(LocalTime.parse(inicio)),agora.toLocalDate().atTime(LocalTime.parse(fim)),agora));}
    @Then("a publicação é recusada") public void publicacaoRecusada(){assertTrue(recusado);}
    @Given("duas intenções com destinos sem trechos cadastrados") public void semTrechos(){intencoes=new ArrayList<>();for(long id=1;id<=2;id++){Intencao i=new Intencao();i.setEstudante(id);i.setOrigem(1L);i.setDestino(id+1);i.setInicio(LocalDateTime.of(2026,12,5,10,0));i.setFim(i.getInicio().plusHours(1));i.setDesvioMetros(5000);intencoes.add(i);}}
    @When("solicito um planejamento de percurso") public void planejar(){tentar(()->new Planejador().calcular(intencoes,List.of(),null));}
    @Then("o planejamento é recusado") public void planejamentoRecusado(){assertTrue(recusado);}
}
