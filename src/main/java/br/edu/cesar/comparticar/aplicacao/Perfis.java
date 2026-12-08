package br.edu.cesar.comparticar.aplicacao;

import br.edu.cesar.comparticar.aplicacao.portas.Repositorio;
import br.edu.cesar.comparticar.dominio.entidades.*;
import java.time.Clock;
import java.util.*;
import static br.edu.cesar.comparticar.dominio.Regras.*;

/** CRUD da apresentação pessoal. A reputação é calculada e nunca editada aqui. */
public class Perfis extends ServicoBase {
    private final CadastroPessoal<ApresentacaoPessoal> cadastro;
    public Perfis(Repositorio banco,Clock clock){
        super(banco,clock);
        cadastro=new CadastroPessoal<>(banco,ApresentacaoPessoal.class){
            protected Long dono(ApresentacaoPessoal p){return p.getDono();}
            protected void validar(ApresentacaoPessoal p){
                p.setCurso(p.getCurso().trim());p.setSobre(p.getSobre().trim());
                exigir(p.getCurso().length()<=100&&p.getSobre().length()<=300,"Curso deve ter até 100 caracteres e apresentação até 300.");
                exigir(Set.of("","MANHA","TARDE","NOITE","INTEGRAL").contains(p.getTurno()),"Escolha um turno válido.");
                exigir(!p.getCurso().isBlank()||!p.getSobre().isBlank()||!p.getTurno().isBlank(),"Preencha ao menos uma informação. Para limpar tudo, use Remover apresentação.");
            }
        };
    }
    private void estudante(Long usuario){aprovada(usuario);exigir(conta(usuario).getPapel().equals("ESTUDANTE"),"Administradores usam somente a área de gestão.");}
    public ApresentacaoPessoal consultar(Long pessoa){
        return filtrar(ApresentacaoPessoal.class,p->p.getDono().equals(pessoa)).stream().findFirst().orElseGet(()->{var p=new ApresentacaoPessoal();p.setDono(pessoa);return p;});
    }
    public void salvar(Long usuario,Long pessoa,String curso,String turno,String sobre){
        estudante(usuario);dono(usuario,pessoa);var p=consultar(pessoa);p.setCurso(curso);p.setTurno(turno);p.setSobre(sobre);cadastro.salvar(usuario,p);
    }
    public void excluir(Long usuario,Long pessoa){estudante(usuario);dono(usuario,pessoa);var p=consultar(pessoa);exigir(p.getId()!=null,"Você ainda não possui uma apresentação para remover.");cadastro.excluir(usuario,p.getId());}
    public String turno(String valor){return switch(valor){case "MANHA"->"Manhã";case "TARDE"->"Tarde";case "NOITE"->"Noite";case "INTEGRAL"->"Integral";default->"";};}
}
