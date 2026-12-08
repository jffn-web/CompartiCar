package br.edu.cesar.comparticar.bdd;

import io.cucumber.java.en.*;
import verificacao.CenariosAtualizacao;

public class PassosAtualizacao {
    private final CenariosAtualizacao c = new CenariosAtualizacao();
    @Given("um chat com usuário na condição {string}") public void prepararPerfil(String condicao) { c.prepararChat(condicao); }
    @When("o usuário consulta as mensagens") public void consultarMensagens() { c.consultar(); }
    @Then("a consulta do chat é {string}") public void conferirConsulta(String resultado) { c.consultaResultado(resultado); }
    @When("a participação passa para confirmada") public void confirmarParticipacao() { c.mudarParticipacao("CONFIRMADA"); }
    @Then("o usuário consegue ler e enviar mensagens") public void permitirLeituraEnvio() { c.lerEnviar(); }
    @When("a participação passa para saiu") public void sairDoGrupo() { c.mudarParticipacao("SAIU"); }
    @Then("o usuário não consegue ler nem enviar mensagens") public void recusarLeituraEnvio() { c.negarAmbos(); }
    @Then("o histórico anterior permanece armazenado") public void preservarHistorico() { c.historicoPreservado(); }
    @When("o usuário envia conteúdo do tipo {string}") public void enviarConteudo(String tipo) { c.enviar(tipo); }
    @Then("o envio do chat é {string}") public void conferirEnvio(String resultado) { c.envioResultado(resultado); }
    @Then("a mensagem conserva o texto literal e registra autor e horário corretos") public void conferirAutoria() { c.autoria(); }
    @When("o usuário repete a mesma tentativa de envio") public void repetirTentativa() { c.repetir(); }
    @Then("existe apenas uma mensagem dessa tentativa") public void conferirMensagemUnica() { c.unica(); }
    @When("o usuário reutiliza a chave com outro conteúdo") public void reutilizarChave() { c.reutilizar(); }
    @Given("o grupo está na situação {string}") public void alterarSituacao(String situacao) { c.situacao(situacao); }
    @Then("o histórico continua acessível ao participante") public void lerHistorico() { c.consultar(); c.consultaResultado("permitida"); }
    @Given("um favorito pessoal associado a ponto cadastrado") public void criarFavoritoAssociado() { c.prepararFavorito(true); }
    @When("o titular usa o favorito como origem") public void usarComoOrigem() { c.usarFavorito(); }
    @Then("o ponto retornado corresponde ao ponto do favorito") public void conferirPonto() { c.pontoCorreto(); }
    @Then("outro usuário não pode usar esse favorito") public void negarFavoritoAlheio() { c.negarFavoritoAlheio(); }
    @Given("um favorito pessoal sem ponto associado") public void criarFavoritoLivre() { c.prepararFavorito(false); }
    @When("o titular tenta usar o favorito no planejamento") public void tentarUsarFavorito() { c.usarFavorito(); }
    @Then("o uso como ponto é recusado e o endereço continua salvo") public void conferirEnderecoMantido() { c.enderecoMantido(); }
    @Given("uma viagem encerrada com dois presentes e um ausente") public void prepararPresencas() { c.prepararAvaliacao(); }
    @When("consulto os companheiros avaliáveis do primeiro presente") public void consultarCompanheiros() { c.avaliarConsulta(); }
    @Then("somente o outro presente aparece para avaliação") public void conferirCompanheiro() { c.unicoCompanheiro(); }
    @Given("uma conta aprovada sem viagem ativa") public void prepararContaAprovada() { c.prepararConta(); }
    @When("o titular substitui o comprovante acadêmico") public void substituirComprovante() { c.trocarComprovante(); }
    @Then("o vínculo fica pendente com o novo comprovante") public void conferirNovaAnalise() { c.contaPendente(); }
}
