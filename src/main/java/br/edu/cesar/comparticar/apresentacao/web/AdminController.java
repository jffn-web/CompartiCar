package br.edu.cesar.comparticar.apresentacao.web;

import br.edu.cesar.comparticar.aplicacao.*;
import br.edu.cesar.comparticar.aplicacao.portas.*;
import br.edu.cesar.comparticar.dominio.entidades.*;
import br.edu.cesar.comparticar.infraestrutura.Transacoes;
import java.security.Principal;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/** Navegação de gestão. As escritas continuam nos respectivos casos de uso de domínio. */
@Controller
public class AdminController {
    private final Repositorio banco;private final Transacoes tx;private final Cobrancas cobrancas;private final Viagens viagens;private final Financas financas;private final ConsultaComprovante comprovantes;
    public AdminController(Repositorio b,Transacoes t,Cobrancas c,Viagens v,Financas f,ConsultaComprovante p){banco=b;tx=t;cobrancas=c;viagens=v;financas=f;comprovantes=p;}
    private Conta atual(Principal p){return banco.listar(Conta.class).stream().filter(c->c.getEmail().equals(p.getName())).findFirst().orElseThrow();}
    private boolean admin(Conta c){return c.getAtiva()&&"ADMIN".equals(c.getPapel());}
    private void base(Model m,Conta c,String secao){m.addAttribute("usuario",c);m.addAttribute("pagina","admin-"+secao);m.addAttribute("secaoAdmin",secao);m.addAttribute("fmt",new Formatos());m.addAttribute("funcionalidadesLiberadas",false);m.addAttribute("acessoHistoricoViagens",false);Map<Long,String> nomes=new TreeMap<>();for(var x:banco.listar(Conta.class))nomes.put(x.getId(),x.getNome());m.addAttribute("nomes",nomes);Map<Long,String> locais=new TreeMap<>();for(var x:banco.listar(Ponto.class))locais.put(x.getId(),x.getNome());m.addAttribute("locais",locais);}
    @GetMapping({"/admin","/admin/{secao:resumo|vinculos|usuarios|viagens|financeiro|avisos|historico|conta}"})
    public String pagina(@PathVariable(required=false) String secao,@RequestParam(defaultValue="") String busca,@RequestParam(defaultValue="PENDENTES") String filtro,Principal p,Model m){
        if(!tx.ler(()->admin(atual(p))))return tx.ler(()->atual(p).getAtiva())?"redirect:/painel":"redirect:/entrar?inativo";
        tx.alterar(()->{viagens.expirar();financas.expirar();return null;});
        String s=secao==null?"resumo":secao,q=busca.trim().toLowerCase(Locale.ROOT),f=filtro.toUpperCase(Locale.ROOT);
        return tx.ler(()->{Conta c=atual(p);base(m,c,s);m.addAttribute("busca",busca);m.addAttribute("filtro",f);
            var estudantes=banco.listar(Conta.class).stream().filter(x->x.getPapel().equals("ESTUDANTE")).toList();
            var registros=banco.listar(RegistroViagem.class);var ds=banco.listar(Demonstrativo.class);var acertos=banco.listar(Acerto.class);
            m.addAttribute("vinculosPendentes",estudantes.stream().filter(x->x.getVinculo().equals("PENDENTE")).count());
            m.addAttribute("viagensPendentes",registros.stream().filter(x->Set.of("CONTESTADO","EM_ANALISE").contains(x.getEstado())).count());
            m.addAttribute("financeiroPendente",ds.stream().filter(x->x.isAprovacaoAdministrativa()&&x.getEstado().equals("EM_ANALISE")).count()+acertos.stream().filter(x->x.getEstado().equals("EM_ANALISE")).count());
            if(Set.of("vinculos","usuarios").contains(s)){
                var pessoas=estudantes.stream().filter(x->(x.getNome()+" "+x.getEmail()+" "+x.getMatricula()+" "+x.getInstituicao()).toLowerCase(Locale.ROOT).contains(q)).filter(x->s.equals("usuarios")||f.equals("TODOS")||(f.equals("PENDENTES")?x.getVinculo().equals("PENDENTE"):x.getVinculo().equals(f))).toList();m.addAttribute("contas",pessoas);
                Map<Long,String> provas=new HashMap<>();if(s.equals("vinculos"))for(var x:pessoas)provas.put(x.getId(),comprovantes.consultar(c.getId(),x.getId()));m.addAttribute("provas",provas);
            }
            if(s.equals("viagens")){var pendentes=registros.stream().filter(x->Set.of("CONTESTADO","EM_ANALISE").contains(x.getEstado())).map(RegistroViagem::getGrupo).toList();m.addAttribute("gruposAdmin",banco.listar(Grupo.class).stream().filter(g->!f.equals("PENDENTES")||pendentes.contains(g.getId())).toList());}
            if(s.equals("financeiro")){
                var corridas=ds.stream().filter(x->x.isAprovacaoAdministrativa()&&(!f.equals("PENDENTES")||x.getEstado().equals("EM_ANALISE"))).toList();m.addAttribute("corridasParaAnalisar",corridas);m.addAttribute("pagamentosParaAnalisar",acertos.stream().filter(x->!f.equals("PENDENTES")||x.getEstado().equals("EM_ANALISE")).toList());Map<Long,Long> totais=new HashMap<>();for(var d:corridas)totais.put(d.getId(),cobrancas.total(d));m.addAttribute("totaisCorridas",totais);m.addAttribute("mediacoes",ds.stream().filter(x->Set.of("AGUARDANDO_MEDIACAO","MEDIACAO").contains(x.getEstado())).toList());
            }
            if(s.equals("avisos"))m.addAttribute("todosAvisos",banco.listar(Aviso.class).stream().filter(x->(x.getTitulo()+" "+x.getConteudo()).toLowerCase(Locale.ROOT).contains(q)).toList());
            if(s.equals("historico"))m.addAttribute("historicoAdmin",banco.listar(Historico.class).stream().filter(x->(x.getAcao()+" "+x.getDetalhes()).toLowerCase(Locale.ROOT).contains(q)).sorted(Comparator.comparing(Historico::getMomento).reversed()).limit(100).toList());
            return "admin";
        });
    }
    @GetMapping("/admin/viagens/{id}") public String viagem(@PathVariable Long id,Principal p,Model m){
        return tx.ler(()->{Conta c=atual(p);if(!admin(c))return c.getAtiva()?"redirect:/painel":"redirect:/entrar?inativo";Grupo g=banco.buscar(Grupo.class,id);base(m,c,"viagem");m.addAttribute("grupoAdmin",g);m.addAttribute("participantesAdmin",banco.listar(Participacao.class).stream().filter(x->x.getGrupo().equals(id)).toList());var registros=banco.listar(RegistroViagem.class).stream().filter(x->x.getGrupo().equals(id)).toList();m.addAttribute("registrosAdmin",registros);var ids=registros.stream().map(RegistroViagem::getId).toList();m.addAttribute("presencasAdmin",banco.listar(Presenca.class).stream().filter(x->ids.contains(x.getRegistro())).toList());m.addAttribute("votosAdmin",banco.listar(Voto.class).stream().filter(x->x.getTipo().equals("REGISTRO")&&ids.contains(x.getAlvo())).toList());m.addAttribute("manifestacoesAdmin",banco.listar(Manifestacao.class).stream().filter(x->ids.contains(x.getRegistro())).toList());return "admin";});
    }
    @ExceptionHandler(IllegalArgumentException.class) public String erro(IllegalArgumentException e,org.springframework.web.servlet.mvc.support.RedirectAttributes flash){flash.addFlashAttribute("erro",e.getMessage());return "redirect:/admin";}
}
