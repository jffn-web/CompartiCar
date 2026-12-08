package br.edu.cesar.comparticar;

import br.edu.cesar.comparticar.aplicacao.Viagens;
import br.edu.cesar.comparticar.aplicacao.portas.Repositorio;
import br.edu.cesar.comparticar.dominio.entidades.*;
import br.edu.cesar.comparticar.infraestrutura.Transacoes;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:concorrencia;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000","spring.jpa.hibernate.ddl-auto=create-drop","comparticar.demo=false"})
class ConcorrenciaTest {
    @Autowired Repositorio banco;
    @Autowired Transacoes tx;
    @Autowired Viagens viagens;
    @Autowired Clock relogio;
    @Test void apenasUmaConfirmacaoOcupaAUltimaVaga() throws Exception {
        long[] dados=tx.alterar(()->{
            List<Conta> contas=new ArrayList<>();
            for(String nome:List.of("Responsavel","Primeiro","Segundo")){
                Conta c=new Conta();c.setNome(nome);c.setEmail(nome.toLowerCase()+"@concorrencia.local");c.setInstituicao("Teste");c.setMatricula(nome);c.setVinculo("APROVADO");c.setPapel("ESTUDANTE");c.setAtiva(true);c.setSenha("nao-utilizada-neste-teste");banco.salvar(c);contas.add(c);
            }
            var pontos=banco.listar(Ponto.class);LocalDateTime inicio=LocalDateTime.now(relogio).plusHours(1);
            List<Long> intencoes=new ArrayList<>();
            for(Conta c:contas){viagens.intencao(c.getId(),null,pontos.get(0).getId(),pontos.get(1).getId(),inicio,inicio.plusMinutes(30),5000);intencoes.add(banco.listar(Intencao.class).stream().filter(i->i.getEstudante().equals(c.getId())).findFirst().orElseThrow().getId());}
            Long grupo=viagens.criarGrupo(contas.get(0).getId(),intencoes.get(0),2,"IGUALITARIO");
            viagens.solicitar(contas.get(1).getId(),grupo,intencoes.get(1));viagens.solicitar(contas.get(2).getId(),grupo,intencoes.get(2));
            var pedidos=banco.listar(Participacao.class).stream().filter(p->p.getGrupo().equals(grupo) && p.getEstado().equals("SOLICITADA")).toList();
            return new long[]{contas.get(0).getId(),grupo,pedidos.get(0).getId(),pedidos.get(1).getId()};
        });
        ExecutorService pool=Executors.newFixedThreadPool(2);CountDownLatch inicio=new CountDownLatch(1);
        try{
            List<Future<Boolean>> respostas=new ArrayList<>();
            for(int i=2;i<4;i++){long pedido=dados[i];respostas.add(pool.submit(()->{assertTrue(inicio.await(5,TimeUnit.SECONDS));try{tx.alterar(()->{viagens.decidirSolicitacao(dados[0],pedido,true);return null;});return true;}catch(IllegalArgumentException semVaga){return false;}}));}
            inicio.countDown();int aceitos=0;for(Future<Boolean> resposta:respostas)if(resposta.get(15,TimeUnit.SECONDS))aceitos++;
            assertEquals(1,aceitos);int quantidade=tx.ler(()->viagens.participantes(dados[1]).size());assertEquals(2,quantidade);
        }finally{pool.shutdownNow();}
    }
}
