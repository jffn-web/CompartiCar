package br.edu.cesar.comparticar.infraestrutura;

import br.edu.cesar.comparticar.aplicacao.portas.*;
import br.edu.cesar.comparticar.dominio.entidades.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DadosIniciais implements ApplicationRunner {
    private final Transacoes transacoes;private final Repositorio banco;private final Senhas senhas;private final boolean demo;
    public DadosIniciais(Transacoes transacoes,Repositorio banco,Senhas senhas,@Value("${comparticar.demo}") boolean demo){this.transacoes=transacoes;this.banco=banco;this.senhas=senhas;this.demo=demo;}
    @Override public void run(ApplicationArguments args){
        transacoes.preparar();transacoes.alterar(() -> {
            if(banco.listar(Ponto.class).isEmpty()){
                String[] nomes={"CESAR School","Praça do Derby","Parque da Jaqueira","Shopping Recife","Casa Forte"};
                for(String nome:nomes){Ponto p=new Ponto();p.setNome(nome);banco.salvar(p);}
                int[][] km={{0,4,7,10,9},{4,0,3,9,6},{7,3,0,12,2},{10,9,12,0,14},{9,6,2,14,0}};
                var pontos=banco.listar(Ponto.class);
                for(int i=0;i<pontos.size();i++)for(int j=0;j<pontos.size();j++)if(i!=j){Trecho t=new Trecho();t.setOrigem(pontos.get(i).getId());t.setDestino(pontos.get(j).getId());t.setMetros(km[i][j]*1000);t.setMinutos(km[i][j]*3);banco.salvar(t);}
            }
            if(demo && banco.listar(Conta.class).isEmpty()){
                String[] nomes={"Administrador Demo","Administrador Auxiliar","João Demo","Guilherme Demo","Gabriel Demo"};
                String[] emails={"admin@comparticar.local","admin2@comparticar.local","joao@comparticar.local","guilherme@comparticar.local","gabriel@comparticar.local"};
                for(int i=0;i<nomes.length;i++){
                    Conta c=new Conta();c.setNome(nomes[i]);c.setEmail(emails[i]);c.setSenha(senhas.proteger("Demo@12345"));c.setInstituicao("CESAR School");c.setMatricula("DEMO-"+i);c.setPapel(i<2?"ADMIN":"ESTUDANTE");c.setVinculo("APROVADO");c.setAtiva(true);c.setComprovante("Dado fictício de demonstração.");banco.salvar(c);
                }
            }
            return null;
        });
    }
}
