package br.edu.cesar.comparticar.apresentacao.web;

import br.edu.cesar.comparticar.aplicacao.*;
import br.edu.cesar.comparticar.aplicacao.portas.*;
import br.edu.cesar.comparticar.dominio.entidades.*;
import br.edu.cesar.comparticar.dominio.rateio.Compensador;
import br.edu.cesar.comparticar.infraestrutura.Transacoes;
import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import static br.edu.cesar.comparticar.dominio.Regras.*;

@Controller
public class WebController {
    private final Perfis perfis;
    private final Cobrancas cobrancas;
    private final AcessoCadastro acessoCadastro;private final Conversas conversas;private final java.time.Clock relogio;private final Repositorio banco;private final Transacoes tx;private final Contas contas;private final Viagens viagens;private final Financas financas;private final Utilidades util;private final ConsultaComprovante comprovantes;private final br.edu.cesar.comparticar.infraestrutura.Arquivos arquivos;
    public WebController(Repositorio banco,Transacoes tx,Contas contas,Viagens viagens,Financas financas,Utilidades util,ConsultaComprovante comprovantes,br.edu.cesar.comparticar.infraestrutura.Arquivos arquivos,java.time.Clock relogio,Conversas conversas,Cobrancas cobrancas,Perfis perfis){this.perfis=perfis;this.cobrancas=cobrancas;this.acessoCadastro=new AcessoCadastro(banco);this.conversas=conversas;this.relogio=relogio;this.banco=banco;this.tx=tx;this.contas=contas;this.viagens=viagens;this.financas=financas;this.util=util;this.comprovantes=comprovantes;this.arquivos=arquivos;}
    @GetMapping("/") public String inicio(){return "redirect:/painel";}
    @GetMapping("/entrar") public String entrar(){return "entrar";}
    @GetMapping("/cadastro") public String cadastro(){return "cadastro";}
    @PostMapping("/cadastro") public String cadastrar(@RequestParam Map<String,String> p,@RequestParam(required=false) org.springframework.web.multipart.MultipartFile documento,RedirectAttributes flash){
        try{tx.alterar(() -> {String prova=arquivos.guardarVinculo(documento,null,p.get("comprovante"));Conta c=contas.cadastrar(p.get("nome"),p.get("email"),p.get("senha"),p.get("instituicao"),p.get("matricula"),prova);arquivos.atribuir(prova,c.getId());return c;});flash.addFlashAttribute("sucesso","Conta criada. Seu comprovante aguarda aprovação do administrador. Entre para acompanhar a análise; as funcionalidades serão liberadas após a aprovação.");return "redirect:/entrar";}
        catch(IllegalArgumentException erro){var dados=new HashMap<String,String>();for(String campo:List.of("nome","email","instituicao","matricula","comprovante"))dados.put(campo,p.getOrDefault(campo,""));flash.addFlashAttribute("cadastroDados",dados);flash.addFlashAttribute("erro",erro.getMessage());return "redirect:/cadastro";}
    }
    private Conta atual(Principal principal){return banco.listar(Conta.class).stream().filter(c -> c.getEmail().equals(principal.getName())).findFirst().orElseThrow();}
    private void prazos(){tx.alterar(() -> {viagens.expirar();financas.expirar();return null;});}
    private void base(Model m,Conta usuario,String pagina){
        m.addAttribute("usuario",usuario);m.addAttribute("pagina",pagina);m.addAttribute("fmt",new Formatos());
        m.addAttribute("funcionalidadesLiberadas",acessoCadastro.estudanteLiberado(usuario));m.addAttribute("acessoHistoricoViagens",acessoCadastro.temHistorico(usuario));m.addAttribute("orientacaoVinculo",acessoCadastro.orientacao(usuario));
        Map<Long,String> nomes=new TreeMap<>();for(Conta c:banco.listar(Conta.class))nomes.put(c.getId(),c.getNome());m.addAttribute("nomes",nomes);
        Map<Long,Utilidades.PerfilResumo> reputacoes=new HashMap<>();for(Conta c:banco.listar(Conta.class))reputacoes.put(c.getId(),util.perfil(c.getId()));m.addAttribute("reputacoes",reputacoes);
        Map<Long,String> locais=new TreeMap<>();for(Ponto p:banco.listar(Ponto.class))locais.put(p.getId(),p.getNome());m.addAttribute("locais",locais);m.addAttribute("pontos",banco.listar(Ponto.class));
        m.addAttribute("avisos",banco.listar(Aviso.class).stream().filter(Aviso::getPublicado).toList());
        m.addAttribute("minhasIntencoes",banco.listar(Intencao.class).stream().filter(i -> i.getEstudante().equals(usuario.getId())).toList());
        m.addAttribute("grupos",banco.listar(Grupo.class));m.addAttribute("participacoes",banco.listar(Participacao.class));
        m.addAttribute("sugestoesEnderecos",Enderecos.sugestoes());
        m.addAttribute("instanteAtual",LocalDateTime.now(relogio).plusMinutes(1).withSecond(0).withNano(0));
        m.addAttribute("saidaSugerida",LocalDateTime.now(relogio).plusMinutes(5).withSecond(0).withNano(0));m.addAttribute("limiteSugerido",LocalDateTime.now(relogio).plusHours(1).withSecond(0).withNano(0));
        Map<Long,Map<String,Object>> resumos=new HashMap<>();List<Grupo> meus=new ArrayList<>(),outros=new ArrayList<>(),historico=new ArrayList<>();
        for(Grupo g:banco.listar(Grupo.class)){
            var pessoas=banco.listar(Participacao.class).stream().filter(p -> p.getGrupo().equals(g.getId())).toList();
            var confirmados=pessoas.stream().filter(p -> p.getEstado().equals("CONFIRMADA")).toList();
            Participacao minha=pessoas.stream().filter(p -> p.getEstudante().equals(usuario.getId())).findFirst().orElse(null);
            boolean dono=g.getResponsavel().equals(usuario.getId()),membro=minha!=null && Set.of("CONFIRMADA","SOLICITADA").contains(minha.getEstado());
            boolean aberto=Set.of("FORMACAO","PRONTO").contains(g.getEstado()) && g.getLimite()!=null && !g.getLimite().isBefore(LocalDateTime.now(relogio));
            if(dono||membro){if(Set.of("FORMACAO","PRONTO","EM_VIAGEM","AGUARDANDO_REGISTRO").contains(g.getEstado()))meus.add(g);else historico.add(g);}
            else if(aberto && confirmados.size()<g.getCapacidade() && g.isRotaAutomatica())outros.add(g);
            Map<String,Object> r=new HashMap<>();r.put("lat",null);r.put("lon",null);Long origem=g.getOrigemCombinada(),destino=g.getDestinoCombinado();
            if(origem==null && !confirmados.isEmpty()){origem=confirmados.get(0).getOrigem();destino=confirmados.get(0).getDestino();}
            r.put("origem",origem==null?"Ponto de saída":locais.get(origem));r.put("destino",destino==null?"Consultar percurso":locais.get(destino));
            r.put("vagas",Math.max(0,g.getCapacidade()-confirmados.size()));
            r.put("relacao",dono?"Você organiza":membro?("SOLICITADA".equals(minha.getEstado())?"Sua solicitação está pendente":"Você participa"):"Grupo disponível para consulta");
            r.put("meu",dono||membro);r.put("dono",dono);
            r.put("podePedir",!dono&&!membro&&acessoCadastro.liberado(usuario)&&confirmados.size()<g.getCapacidade()&&Set.of("FORMACAO","PRONTO").contains(g.getEstado()));
            if(origem!=null){Ponto ponto=banco.buscar(Ponto.class,origem);if(ponto.getLatitude()!=null){r.put("lat",ponto.getLatitude());r.put("lon",ponto.getLongitude());}}
            resumos.put(g.getId(),r);
        }
        m.addAttribute("resumosGrupos",resumos);m.addAttribute("gruposDoUsuario",meus);m.addAttribute("outrosGrupos",outros);m.addAttribute("historicoGrupos",historico);
        m.addAttribute("favoritosPlanejamento",banco.listar(Favorito.class).stream().filter(f->f.getDono().equals(usuario.getId())).toList());
        Map<String,List<Intencao>> repetidas=new HashMap<>();for(Intencao i:banco.listar(Intencao.class))if(i.getEstudante().equals(usuario.getId()))repetidas.computeIfAbsent(i.getOrigem()+":"+i.getDestino(),k->new ArrayList<>()).add(i);
        m.addAttribute("trajetosFrequentes",repetidas.values().stream().filter(l->l.size()>=2).sorted(Comparator.<List<Intencao>>comparingInt(List::size).reversed()).limit(3).map(l->l.stream().max(Comparator.comparing(Intencao::getInicio)).orElseThrow()).toList());
    }
    @GetMapping({"/painel","/intencoes","/grupos","/pessoais","/avaliacoes","/conta","/despesas"})
    public String pagina(Principal principal,Model m,jakarta.servlet.http.HttpServletRequest request,@RequestParam(required=false) Long intencao,@RequestParam(required=false) Long favorito,@RequestParam(defaultValue="origem") String uso,@RequestParam(defaultValue="false") boolean repetir){
        prazos();return tx.ler(() -> {
            Conta usuario=atual(principal);String pagina=request.getRequestURI().substring(1);
            if("ADMIN".equals(usuario.getPapel()))return !usuario.getAtiva()?"redirect:/entrar?inativo":"redirect:"+(pagina.equals("conta")?"/admin/conta":"/admin");
            if(!usuario.getAtiva() && !pagina.equals("conta"))return "redirect:/conta";
            if(!acessoCadastro.podeAbrirPagina(usuario,pagina))return "redirect:/painel";
            base(m,usuario,pagina);
            if(pagina.equals("painel") && !acessoCadastro.liberado(usuario)) {
                m.addAttribute("pagina","situacao");
                var anteriores=acessoCadastro.gruposAnteriores(usuario.getId());
                m.addAttribute("viagensAnteriores",banco.listar(Grupo.class).stream().filter(g -> anteriores.contains(g.getId())).toList());
                return "painel";
            }
            if(pagina.equals("intencoes") && favorito!=null) {
                exigir(Set.of("origem","destino").contains(uso),"Uso do favorito inválido.");
                m.addAttribute(uso+"EnderecoFavorito",util.enderecoFavorito(usuario.getId(),favorito));
                m.addAttribute("favoritoSelecionado",banco.buscar(Favorito.class,favorito).getNome());
            }
            if(pagina.equals("intencoes")) {
                Map<Long,Grupo> gruposPorIntencao=new HashMap<>();
                for(Participacao p:banco.listar(Participacao.class))if(usuario.getId().equals(p.getEstudante()) && p.getIntencao()!=null && "CONFIRMADA".equals(p.getEstado())) {
                    Grupo g=banco.buscar(Grupo.class,p.getGrupo());
                    if(Set.of("FORMACAO","PRONTO","EM_VIAGEM","AGUARDANDO_REGISTRO").contains(g.getEstado()))gruposPorIntencao.put(p.getIntencao(),g);
                }
                m.addAttribute("gruposDasIntencoes",gruposPorIntencao);
                if(intencao!=null) {
                    Intencao i=banco.buscar(Intencao.class,intencao);exigir(usuario.getId().equals(i.getEstudante()),"Este trajeto pertence a outro usuário.");
                    if(!repetir){m.addAttribute("planoEmEdicao",i);m.addAttribute("grupoDoPlano",gruposPorIntencao.get(i.getId()));}
                    m.addAttribute("pontoOrigemPlanejamento",banco.buscar(Ponto.class,i.getOrigem()));m.addAttribute("pontoDestinoPlanejamento",banco.buscar(Ponto.class,i.getDestino()));
                }
                prepararPlanejamento(m);
            }
            if(pagina.equals("painel")) {
                var meusGrupos=banco.listar(Grupo.class).stream().filter(g -> banco.listar(Participacao.class).stream().anyMatch(p -> p.getGrupo().equals(g.getId()) && p.getEstudante().equals(usuario.getId()) && p.getEstado().equals("CONFIRMADA"))).toList();
                m.addAttribute("meusGrupos",meusGrupos);
                m.addAttribute("proximasViagens",meusGrupos.stream().filter(g -> Set.of("FORMACAO","PRONTO","EM_VIAGEM").contains(g.getEstado())).sorted(Comparator.comparing(Grupo::getSaida)).toList());
            }
            if(pagina.equals("grupos") && intencao!=null){m.addAttribute("sugestoes",viagens.sugerir(usuario.getId(),intencao));m.addAttribute("novosGrupos",viagens.sugerirNovos(usuario.getId(),intencao));m.addAttribute("intencaoSelecionada",intencao);}
            if(pagina.equals("conta"))m.addAttribute("historicoConta",banco.listar(Historico.class).stream().filter(h -> (h.getAutor().equals(usuario.getId()) && Set.of("CADASTRO","ATUALIZAÇÃO DE CONTA","DESATIVAÇÃO","REATIVAÇÃO").contains(h.getAcao())) || h.getDetalhes().startsWith("Conta "+usuario.getId()+": ")).sorted(Comparator.comparing(Historico::getMomento).reversed()).toList());
            if(pagina.equals("pessoais")){
                m.addAttribute("favoritos",banco.listar(Favorito.class).stream().filter(f -> f.getDono().equals(usuario.getId())).toList());
                var listas=banco.listar(Checklist.class).stream().filter(f -> f.getDono().equals(usuario.getId())).toList();m.addAttribute("listas",listas);
                m.addAttribute("itens",banco.listar(ItemChecklist.class).stream().filter(i -> listas.stream().anyMatch(l -> l.getId().equals(i.getChecklist()))).toList());
            }
            if(pagina.equals("avaliacoes")){
                var avaliacoes=banco.listar(Avaliacao.class).stream().filter(util::elegivel).toList();
                var recebidas=avaliacoes.stream().filter(a -> a.getAvaliado().equals(usuario.getId())).toList();
                m.addAttribute("recebidas",util.recebidasAnonimas(usuario.getId()));
                m.addAttribute("meuPerfil",util.perfil(usuario.getId()));
                m.addAttribute("companheirosAvaliaveis",util.companheirosAvaliaveis(usuario.getId()));
                var notas=recebidas.stream().mapToInt(Avaliacao::getNota).summaryStatistics();
                m.addAttribute("minhaMedia",notas.getCount()==0?"Ainda sem avaliações":String.format(Locale.forLanguageTag("pt-BR"),"%.1f / 5 · %d avaliações",notas.getAverage(),notas.getCount()));
            }
            if(pagina.equals("despesas")){
                var demonstrativos=banco.listar(Demonstrativo.class).stream().filter(d -> financas.envolvidos(d.getId()).contains(usuario.getId())).toList();m.addAttribute("demonstrativos",demonstrativos);
                m.addAttribute("resumosFinanceiros",demonstrativos.stream().map(d->FinanceiroView.resumo(usuario,d,banco,financas,cobrancas)).toList());
            }
            return "painel";
        });
    }
    @GetMapping("/grupos/{id}") public String grupo(@PathVariable Long id,Principal principal,Model m){
        prazos();return tx.ler(() -> {
            Conta usuario=atual(principal);if("ADMIN".equals(usuario.getPapel()))return "redirect:/admin/viagens/"+id;exigir(usuario.getAtiva(),"Reative sua conta para acessar grupos.");if(!acessoCadastro.podeAbrirGrupo(usuario,id))return "redirect:/painel";base(m,usuario,"grupos");Grupo g=banco.buscar(Grupo.class,id);m.addAttribute("grupo",g);
            var pessoas=banco.listar(Participacao.class).stream().filter(p -> p.getGrupo().equals(id)).toList();m.addAttribute("pessoas",pessoas);
            var confirmados=pessoas.stream().filter(p -> p.getEstado().equals("CONFIRMADA"))
                .sorted(Comparator.comparingInt((Participacao p) -> p.getOrdemEmbarque()==null?Integer.MAX_VALUE:p.getOrdemEmbarque()).thenComparing(Participacao::getId)).toList();
            boolean membroConfirmado=confirmados.stream().anyMatch(p -> p.getEstudante().equals(usuario.getId()));
            m.addAttribute("embarques",membroConfirmado?confirmados:List.of());
            Map<Long,Ponto> enderecos=new HashMap<>();
            for(Participacao p:pessoas)if(p.getIntencao()!=null && (g.getResponsavel().equals(usuario.getId()) || p.getEstudante().equals(usuario.getId()) || (membroConfirmado && p.getEstado().equals("CONFIRMADA"))))
                enderecos.put(p.getId(),banco.buscar(Ponto.class,banco.buscar(Intencao.class,p.getIntencao()).getOrigem()));
            m.addAttribute("enderecosParticipantes",enderecos);
            m.addAttribute("destinoEndereco",g.isPorEndereco()?banco.buscar(Ponto.class,g.getDestinoCombinado()):null);
            m.addAttribute("mostrarMapaEmbarques",g.isPorEndereco()&&membroConfirmado);
            if(g.isRotaAutomatica()&&membroConfirmado){
                List<Map<String,Object>> roteiro=new ArrayList<>();var pontos=viagens.pontosDaRota(g,confirmados);
                for(int n=0;n<pontos.size();n++){
                    Ponto ponto=banco.buscar(Ponto.class,pontos.get(n));Map<String,Object> item=new HashMap<>();item.put("ponto",ponto);item.put("numero",n);item.put("titulo",n==0?"Ponto de saída":n==pontos.size()-1?"Destino final":n+"ª parada · Embarque");
                    item.put("pessoas",confirmados.stream().filter(p->ponto.getId().equals(p.getOrigem())).map(p->banco.buscar(Conta.class,p.getEstudante()).getNome()).collect(java.util.stream.Collectors.joining(", ")));roteiro.add(item);
                }
                m.addAttribute("roteiroAutomatico",roteiro);
                var propria=confirmados.stream().filter(p->p.getEstudante().equals(usuario.getId())).findFirst().orElseThrow();m.addAttribute("meuEmbarque",banco.buscar(Ponto.class,propria.getOrigem()));
            }
            if(g.isPorEndereco()&&membroConfirmado&&!confirmados.isEmpty()){
                List<String> caminho=new ArrayList<>();for(Participacao p:confirmados)caminho.add(enderecos.get(p.getId()).getNome());
                caminho.add(banco.buscar(Ponto.class,g.getDestinoCombinado()).getNome());
                m.addAttribute("urlRota",Enderecos.rota(caminho.get(0),caminho.subList(1,caminho.size())));
            }
            m.addAttribute("paradas",banco.listar(Parada.class).stream().filter(p -> p.getGrupo().equals(id)).sorted(Comparator.comparingInt(Parada::getOrdem)).toList());
            boolean envolvido=pessoas.stream().anyMatch(p -> p.getEstudante().equals(usuario.getId()) && (p.getNoPlanoIniciado() || p.getEstado().equals("CONFIRMADA")));
            boolean acesso=envolvido || usuario.getPapel().equals("ADMIN");m.addAttribute("acesso",acesso);
            var registros=acesso?banco.listar(RegistroViagem.class).stream().filter(r -> r.getGrupo().equals(id)).toList():List.<RegistroViagem>of();m.addAttribute("registros",registros);
            var destinosGrupo=pessoas.stream().map(Participacao::getDestino).filter(Objects::nonNull).collect(java.util.stream.Collectors.toSet());
            m.addAttribute("pontosRegistro",banco.listar(Ponto.class).stream().filter(p -> destinosGrupo.contains(p.getId())).toList());
            boolean rateioLiberado=g.getRegistroVigente()!=null && registros.stream().anyMatch(r -> r.getId().equals(g.getRegistroVigente()) && r.getEstado().equals("ENCERRADO") && r.getRealizada());
            m.addAttribute("rateioLiberado",rateioLiberado);
            m.addAllAttributes(EstadoTelaGrupo.montar(usuario,g,pessoas,banco.listar(Intencao.class),registros,LocalDateTime.now(relogio)));
            boolean chatPermitido=conversas.podeLer(usuario.getId(),id);m.addAttribute("chatPermitido",chatPermitido);
            var mensagensChat=chatPermitido?conversas.ler(usuario.getId(),id,null):List.<MensagemGrupo>of();
            m.addAttribute("mensagensChat",mensagensChat);m.addAttribute("chatEnvioPermitido",chatPermitido && conversas.podeEnviar(usuario.getId(),id));
            m.addAttribute("chatUltima",mensagensChat.isEmpty()?0:mensagensChat.get(mensagensChat.size()-1).getId());m.addAttribute("chatChave",UUID.randomUUID().toString());
            Set<Long> ids=new HashSet<>();registros.forEach(r -> ids.add(r.getId()));
            m.addAttribute("presencas",banco.listar(Presenca.class).stream().filter(p -> ids.contains(p.getRegistro())).toList());
            m.addAttribute("percursos",banco.listar(PercursoRealizado.class).stream().filter(p -> ids.contains(p.getRegistro())).toList());
            m.addAttribute("votosRegistro",banco.listar(Voto.class).stream().filter(v -> v.getTipo().equals("REGISTRO") && ids.contains(v.getAlvo())).toList());
            m.addAttribute("manifestacoes",banco.listar(Manifestacao.class).stream().filter(v -> ids.contains(v.getRegistro())).toList());
            m.addAttribute("transferencias",banco.listar(Voto.class).stream().filter(v -> v.getTipo().equals("TRANSFERENCIA") && v.getAlvo().equals(id) && v.getEstudante().equals(usuario.getId()) && v.getEstado().equals("PENDENTE")).toList());
            m.addAttribute("demonstrativos",acesso?banco.listar(Demonstrativo.class).stream().filter(d -> d.getGrupo().equals(id)).toList():List.of());return "grupo";
        });
    }
    @GetMapping("/despesas/{id}") public String despesas(@PathVariable Long id,Principal principal,Model m){
        prazos();return tx.ler(() -> {
            Conta usuario=atual(principal);if(!acessoCadastro.administrador(usuario)&&!acessoCadastro.podeAbrirPagina(usuario,"despesas"))return "redirect:/painel";Demonstrativo d=banco.buscar(Demonstrativo.class,id);exigir(financas.envolvidos(id).contains(usuario.getId()) || usuario.getPapel().equals("ADMIN"),"Demonstrativo restrito aos envolvidos.");base(m,usuario,"despesas");
            m.addAttribute("demonstrativo",d);var versoes=banco.listar(VersaoRateio.class).stream().filter(v -> v.getDemonstrativo().equals(id)).toList();m.addAttribute("versoes",versoes);
            FinanceiroView.montar(m,usuario,d,banco,financas,cobrancas);
            var ids=versoes.stream().map(VersaoRateio::getId).toList();var despesas=banco.listar(Despesa.class).stream().filter(v -> ids.contains(v.getVersao())).toList();m.addAttribute("despesas",despesas);
            m.addAttribute("adiantamentos",banco.listar(Adiantamento.class).stream().filter(a -> despesas.stream().anyMatch(x -> x.getId().equals(a.getDespesa()))).toList());
            m.addAttribute("parcelas",banco.listar(Parcela.class).stream().filter(v -> ids.contains(v.getVersao())).toList());
            m.addAttribute("acertos",banco.listar(Acerto.class).stream().filter(a -> a.getDemonstrativo().equals(id)).toList());
            m.addAttribute("votos",banco.listar(Voto.class).stream().filter(v -> v.getTipo().equals("RATEIO") && ids.contains(v.getAlvo())).toList());
            Map<Long,Long> saldos=financas.saldos(id);m.addAttribute("saldos",saldos);m.addAttribute("transferencias",new Compensador().propor(saldos));m.addAttribute("envolvidos",financas.envolvidos(id));m.addAttribute("chave",UUID.randomUUID().toString());
            return "despesas";
        });
    }
    @GetMapping("/perfis/{id}") public String perfil(@PathVariable Long id,Principal principal,Model m){
        return tx.ler(()->{Conta usuario=atual(principal);if(!acessoCadastro.estudanteLiberado(usuario))return "redirect:/painel";Conta pessoa=banco.buscar(Conta.class,id);exigir(pessoa.getAtiva()&&pessoa.getVinculo().equals("APROVADO"),"Este perfil não está disponível.");base(m,usuario,"avaliacoes");m.addAttribute("perfilPublico",util.perfil(id));var apresentacao=perfis.consultar(id);m.addAttribute("apresentacao",apresentacao);m.addAttribute("turnoPerfil",perfis.turno(apresentacao.getTurno()));m.addAttribute("podeEditarPerfil",usuario.getId().equals(id));return "perfil";});
    }
    @PostMapping("/perfis/{pessoa}/{acao:salvar|excluir}") public String apresentacao(@PathVariable Long pessoa,@PathVariable String acao,@RequestParam Map<String,String> p,Principal principal,RedirectAttributes flash){
        Long usuario=tx.ler(()->atual(principal).getId());
        try{tx.alterar(()->{if(acao.equals("salvar"))perfis.salvar(usuario,pessoa,p.getOrDefault("curso",""),p.getOrDefault("turno",""),p.getOrDefault("sobre",""));else perfis.excluir(usuario,pessoa);return null;});flash.addFlashAttribute("sucesso",acao.equals("salvar")?"Apresentação salva no seu perfil.":"Apresentação removida. Sua conta e suas avaliações foram preservadas.");}
        catch(IllegalArgumentException e){flash.addFlashAttribute("erro",e.getMessage());if(pessoa.equals(usuario))flash.addFlashAttribute("apresentacaoAnterior",Map.of("curso",p.getOrDefault("curso",""),"turno",p.getOrDefault("turno",""),"sobre",p.getOrDefault("sobre","")));}
        return "redirect:/perfis/"+usuario;
    }
    @GetMapping("/comprovantes/{id}") @ResponseBody
    public org.springframework.http.ResponseEntity<org.springframework.core.io.Resource> comprovante(@PathVariable Long id,Principal principal,@RequestParam(defaultValue="false") boolean visualizar){
        return tx.ler(() -> {Anexo a=arquivos.autorizado(atual(principal).getId(),id);
            return org.springframework.http.ResponseEntity.ok().contentType(org.springframework.http.MediaType.APPLICATION_OCTET_STREAM)
                .contentType(org.springframework.http.MediaType.parseMediaType(arquivos.tipo(a)))
                .header("X-Content-Type-Options","nosniff")
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION,(visualizar?org.springframework.http.ContentDisposition.inline():org.springframework.http.ContentDisposition.attachment()).filename(a.getNome(),java.nio.charset.StandardCharsets.UTF_8).build().toString())
                .cacheControl(org.springframework.http.CacheControl.noStore()).body(arquivos.recurso(a));});
    }
    private Long id(MultiValueMap<String,String> p,String nome){String v=p.getFirst(nome);return v==null || v.isBlank()?null:Long.valueOf(v);}
    private String texto(MultiValueMap<String,String> p,String nome){return Optional.ofNullable(p.getFirst(nome)).orElse("");}
    private int numero(MultiValueMap<String,String> p,String nome){return Integer.parseInt(texto(p,nome));}
    private Integer opcionalNumero(MultiValueMap<String,String> p,String nome){return texto(p,nome).isBlank()?null:numero(p,nome);}
    private Long endereco(MultiValueMap<String,String> p,String nome){
        Double lat=texto(p,nome+"Latitude").isBlank()?null:Double.valueOf(texto(p,nome+"Latitude"));
        Double lon=texto(p,nome+"Longitude").isBlank()?null:Double.valueOf(texto(p,nome+"Longitude"));
        return Enderecos.ponto(banco,texto(p,nome),lat,lon);
    }
    private Long enderecoDaIntencao(MultiValueMap<String,String> p,String nome,Long id,boolean origem) {
        if(id!=null && texto(p,nome+"Latitude").isBlank() && texto(p,nome+"Longitude").isBlank()) {
            Intencao i=banco.buscar(Intencao.class,id);Long ponto=origem?i.getOrigem():i.getDestino();
            if(Enderecos.validar(texto(p,nome)).equalsIgnoreCase(Enderecos.validar(banco.buscar(Ponto.class,ponto).getNome())))return ponto;
        }
        return endereco(p,nome);
    }
    private boolean sim(MultiValueMap<String,String> p,String nome){return texto(p,nome).equals("sim");}
    private long centavos(String v){return new BigDecimal(v.replace(",",".")).movePointRight(2).longValueExact();}
    private List<Long> ids(MultiValueMap<String,String> p,String nome){return p.getOrDefault(nome,List.of()).stream().filter(v -> !v.isBlank()).map(Long::valueOf).toList();}
    private void horarioPlanejamento(MultiValueMap<String,String> p){
        if(!p.containsKey("quando"))return;
        LocalDateTime agora=LocalDateTime.now(relogio),inicio;
        if("viagem".equals(texto(p,"quando"))){Grupo g=banco.buscar(Grupo.class,id(p,"id"));inicio=g.getSaida().isAfter(agora.plusSeconds(30))?g.getSaida():agora.plusSeconds(30);exigir(!inicio.isAfter(g.getLimite()),"O prazo de saída terminou. Escolha outra viagem.");p.set("inicio",inicio.toString());p.set("fim",g.getLimite().toString());return;}
        else if("agora".equals(texto(p,"quando")))inicio=agora.plusSeconds(30);
        else {
            inicio=LocalDateTime.parse(texto(p,"saidaMarcada"));
            exigir(!inicio.isBefore(agora.withSecond(0).withNano(0)),"Esse horário já passou em Recife. Escolha Sair agora ou agende um horário posterior.");
            if(!inicio.isAfter(agora))inicio=agora.plusSeconds(30);
        }
        int janela=texto(p,"janela").isBlank()?30:numero(p,"janela");exigir(janela>=5&&janela<=120,"A tolerância de saída deve ficar entre 5 e 120 minutos.");
        p.set("inicio",inicio.toString());p.set("fim",inicio.plusMinutes(janela).toString());
    }
    @SuppressWarnings("unchecked") private void prepararPlanejamento(Model m){
        Map<String,String> f=new HashMap<>();f.put("quando","agora");f.put("janela","30");f.put("saidaMarcada",LocalDateTime.now(relogio).plusMinutes(20).withSecond(0).withNano(0).toString());
        var i=(Intencao)m.getAttribute("planoEmEdicao");if(i!=null){f.put("id",i.getId().toString());if(i.getInicio().isAfter(LocalDateTime.now(relogio))){f.put("quando","agendar");f.put("saidaMarcada",i.getInicio().toString());}}
        for(String lado:List.of("origem","destino")){
            var ponto=(Ponto)m.getAttribute("ponto"+(lado.equals("origem")?"Origem":"Destino")+"Planejamento");
            if(ponto!=null){f.put(lado+"Endereco",ponto.getNome());if(ponto.getLatitude()!=null){f.put(lado+"EnderecoLatitude",ponto.getLatitude().toString());f.put(lado+"EnderecoLongitude",ponto.getLongitude().toString());}}
            Object favorito=m.getAttribute(lado+"EnderecoFavorito");if(favorito!=null){f.put(lado+"Endereco",favorito.toString());f.remove(lado+"EnderecoLatitude");f.remove(lado+"EnderecoLongitude");}
        }
        if(m.getAttribute("formAnterior") instanceof Map<?,?> anterior)for(var e:anterior.entrySet())if(e.getKey() instanceof String k&&e.getValue() instanceof String v)f.put(k,v);
        m.addAttribute("formPlanejamento",f);
    }
    @PostMapping("/{secao:conta|admin|intencoes|grupos|registros|despesas|favoritos|mensagens|listas|itens|avisos|avaliacoes}/{acao}") public String agir(@PathVariable String secao,@PathVariable String acao,@RequestParam MultiValueMap<String,String> p,@RequestParam(required=false) org.springframework.web.multipart.MultipartFile documento,Principal principal,RedirectAttributes flash){
        String voltar=texto(p,"voltar");if(!voltar.matches("/(painel|intencoes|grupos|pessoais|avaliacoes|conta|admin|despesas)(/[0-9]+)?")&&!voltar.matches("/admin/(resumo|vinculos|usuarios|viagens|financeiro|avisos|historico|conta)(/[0-9]+)?"))voltar="/painel";
        try{
            String destino=tx.alterar(() -> {
                viagens.expirar();financas.expirar();Conta c=atual(principal);Long u=c.getId();
                exigir(c.getAtiva() || (secao+"/"+acao).equals("conta/reativar"),"Conta desativada. Reative pelo perfil.");
                Long id=id(p,"id");
                exigir(acessoCadastro.podeExecutar(c,secao,acao,id),acessoCadastro.orientacao(c));
                if(Set.of("intencoes/salvar","grupos/criar-endereco","grupos/pedir-vaga").contains(secao+"/"+acao))horarioPlanejamento(p);
                if(Set.of("conta/atualizar","despesas/adicionar","despesas/corrigir","despesas/mediacao-acerto","grupos/registrar","registros/manifestar").contains(secao+"/"+acao)){
                    String campo=(secao.equals("registros") || (secao.equals("grupos") && acao.equals("registrar")))?"evidencia":"comprovante";
                    exigir(Set.of("conta/atualizar","despesas/adicionar","despesas/corrigir","despesas/mediacao-acerto","grupos/registrar","registros/manifestar").contains(secao+"/"+acao),"Esta ação não aceita arquivo.");
                    if(secao.equals("conta")){
                        String alternativa=texto(p,campo);if(alternativa.isBlank())alternativa=c.getComprovante();
                        p.set(campo,arquivos.guardarVinculo(documento,u,alternativa));
                    }else p.set(campo,arquivos.guardar(documento,u,texto(p,campo)));
                }
                switch(secao+"/"+acao){
                    case "conta/atualizar" -> contas.atualizar(u,texto(p,"nome"),texto(p,"instituicao"),texto(p,"matricula"),texto(p,"comprovante"));
                    case "conta/desativar" -> contas.desativar(u);
                    case "conta/reativar" -> contas.reativar(u);
                    case "admin/atualizar-conta" -> contas.atualizarNomeAdministrador(u,texto(p,"nome"));
                    case "admin/vinculo" -> contas.analisar(u,id,sim(p,"aprovar"),texto(p,"motivo"));
                    case "intencoes/salvar" -> viagens.intencao(u,id,p.containsKey("origemEndereco")?enderecoDaIntencao(p,"origemEndereco",id,true):id(p,"origem"),p.containsKey("destinoEndereco")?enderecoDaIntencao(p,"destinoEndereco",id,false):id(p,"destino"),LocalDateTime.parse(texto(p,"inicio")),LocalDateTime.parse(texto(p,"fim")),new BigDecimal(texto(p,"desvio").isBlank()?"0":texto(p,"desvio").replace(",",".")).movePointRight(3).intValueExact());
                    case "intencoes/cancelar" -> viagens.cancelarIntencao(u,id);
                    case "grupos/criar" -> {return "/grupos/"+viagens.criarGrupo(u,id(p,"intencao"),numero(p,"capacidade"),texto(p,"metodo"),opcionalNumero(p,"duracao"));}
                    case "grupos/criar-endereco" -> {
                        Long intencaoNova=viagens.intencao(u,id,enderecoDaIntencao(p,"origemEndereco",id,true),enderecoDaIntencao(p,"destinoEndereco",id,false),LocalDateTime.parse(texto(p,"inicio")),LocalDateTime.parse(texto(p,"fim")),0);
                        return "/grupos/"+viagens.criarGrupoAutomatico(u,intencaoNova,numero(p,"capacidade"),"BUSCA");
                    }
                    case "grupos/pedir-vaga" -> viagens.solicitarDireto(u,id,texto(p,"embarqueEndereco").isBlank()?null:endereco(p,"embarqueEndereco"),LocalDateTime.parse(texto(p,"inicio")),LocalDateTime.parse(texto(p,"fim")));
                    case "grupos/solicitar" -> viagens.solicitar(u,id,id(p,"intencao"));
                    case "grupos/decidir" -> viagens.decidirSolicitacao(u,id,sim(p,"aceitar"));
                    case "grupos/aprovar" -> viagens.aprovarPlano(u,id,numero(p,"versao"));
                    case "grupos/alterar" -> viagens.alterarPlano(u,id,LocalDateTime.parse(texto(p,"horario")),texto(p,"metodo"),opcionalNumero(p,"duracao"));
                    case "grupos/ordenar" -> viagens.ordenarEmbarques(u,id,ids(p,"embarques"),texto(p,"duracao").isBlank()?0:numero(p,"duracao"));
                    case "grupos/sair" -> viagens.sair(u,id);
                    case "grupos/cancelar" -> viagens.cancelarGrupo(u,id);
                    case "grupos/transferir" -> viagens.transferir(u,id,id(p,"novo"));
                    case "grupos/responsabilidade" -> viagens.aceitarResponsabilidade(u,id,sim(p,"aceitar"));
                    case "grupos/iniciar" -> viagens.iniciar(u,id);
                    case "grupos/registrar" -> viagens.registrarViagem(u,id,sim(p,"realizada"),new TreeSet<>(ids(p,"presentes")),ids(p,"paradas"),texto(p,"evidencia"),texto(p,"motivo"));
                    case "registros/votar" -> viagens.confirmarRegistro(u,id,sim(p,"aprovar"),texto(p,"motivo"));
                    case "registros/abrir" -> viagens.abrirAnalise(u,id);
                    case "registros/decidir" -> viagens.decidirRegistro(u,id,texto(p,"decisao"),texto(p,"motivo"));
                    case "registros/manifestar" -> viagens.manifestar(u,id,texto(p,"texto"),texto(p,"evidencia"));
                    case "despesas/criar" -> {return "/despesas/"+cobrancas.criar(u,id(p,"grupo"));}
                    case "despesas/enviar-corrida" -> {cobrancas.podeEnviarCorrida(u,id);String comprovante=arquivos.guardar(documento,u,texto(p,"comprovante"));cobrancas.enviarCorrida(u,id,centavos(texto(p,"valor")),comprovante,texto(p,"observacao"));}
                    case "despesas/enviar-pagamento" -> {cobrancas.podeEnviarPagamento(u,id);String comprovante=arquivos.guardar(documento,u,"");cobrancas.enviarPagamento(u,id,id(p,"recebedor"),centavos(texto(p,"valor")),comprovante);}
                    case "despesas/analisar-corrida" -> cobrancas.analisarCorrida(u,id,id(p,"versao"),sim(p,"aprovar"),texto(p,"motivo"));
                    case "despesas/analisar-pagamento" -> cobrancas.analisarPagamento(u,id,sim(p,"aprovar"),texto(p,"motivo"));
                    case "despesas/revisar" -> financas.revisar(u,id,texto(p,"motivo"));
                    case "despesas/adicionar" -> {Map<Long,Long> pagadores=new TreeMap<>();for(var e:p.entrySet())if(e.getKey().startsWith("pagamento_") && !e.getValue().get(0).isBlank()){long valor=centavos(e.getValue().get(0));if(valor>0)pagadores.put(Long.valueOf(e.getKey().substring(10)),valor);}financas.despesa(u,id,texto(p,"descricao"),centavos(texto(p,"valor")),texto(p,"comprovante"),texto(p,"chave"),pagadores);}
                    case "despesas/corrigir" -> {Map<Long,Long> pagadores=new TreeMap<>();for(var e:p.entrySet())if(e.getKey().startsWith("pagamento_") && !e.getValue().get(0).isBlank()){long valor=centavos(e.getValue().get(0));if(valor>0)pagadores.put(Long.valueOf(e.getKey().substring(10)),valor);}financas.corrigirDespesa(u,id,texto(p,"descricao"),centavos(texto(p,"valor")),texto(p,"comprovante"),pagadores);}
                    case "despesas/remover" -> financas.removerDespesa(u,id);
                    case "despesas/submeter" -> financas.submeter(u,id);
                    case "despesas/aprovar" -> financas.aprovar(u,id,id(p,"versao"),sim(p,"aprovar"),texto(p,"motivo"));
                    case "despesas/retirar" -> financas.retirar(u,id);
                    case "despesas/acerto" -> financas.registrarAcerto(u,id,id(p,"recebedor"),centavos(texto(p,"valor")));
                    case "despesas/decidir" -> financas.decidirAcerto(u,id,texto(p,"decisao"));
                    case "despesas/mediacao" -> financas.pedirMediacao(u,id,texto(p,"motivo"));
                    case "despesas/mediacao-acerto" -> financas.pedirMediacaoAcerto(u,id,texto(p,"motivo"),texto(p,"comprovante"));
                    case "despesas/responder-mediacao" -> financas.responderMediacaoAcerto(u,id,sim(p,"aprovar"),texto(p,"motivo"));
                    case "despesas/mediar" -> financas.mediar(u,id,texto(p,"proposta"));
                    case "despesas/reabrir" -> financas.reabrir(u,id);
                    case "favoritos/salvar" -> util.salvarFavorito(u,id,texto(p,"nome"),texto(p,"endereco"),id(p,"ponto"),p.getFirst("latitude"),p.getFirst("longitude"));
                    case "favoritos/excluir" -> util.favoritos.excluir(u,id);
                    case "mensagens/salvar" -> {ModeloMensagem x=new ModeloMensagem();x.setId(id);x.setDono(u);x.setTitulo(texto(p,"titulo"));x.setConteudo(texto(p,"conteudo"));util.mensagens.salvar(u,x);}
                    case "mensagens/excluir" -> util.mensagens.excluir(u,id);
                    case "listas/salvar" -> util.checklist(u,id,texto(p,"titulo"));
                    case "listas/reiniciar" -> util.acaoLista(u,id,false);
                    case "listas/excluir" -> util.acaoLista(u,id,true);
                    case "itens/salvar" -> util.item(u,id(p,"lista"),id,texto(p,"descricao"));
                    case "itens/marcar" -> util.acaoItem(u,id,false);
                    case "itens/excluir" -> util.acaoItem(u,id,true);
                    case "avisos/salvar" -> util.aviso(u,id,texto(p,"titulo"),texto(p,"conteudo"));
                    case "avisos/acao" -> util.acaoAviso(u,id,texto(p,"decisao"));
                    case "avaliacoes/salvar" -> util.avaliar(u,id(p,"grupo"),id(p,"avaliado"),numero(p,"nota"),texto(p,"comentario"));
                    case "avaliacoes/excluir" -> util.excluirAvaliacao(u,id);
                    default -> throw new IllegalArgumentException("Ação desconhecida.");
                }
                return null;
            });
            flash.addFlashAttribute("sucesso","Alteração salva.");return "redirect:"+(destino==null?voltar:destino);
        }catch(IllegalArgumentException|ArithmeticException|java.time.DateTimeException erro){flash.addFlashAttribute("erro",erro.getMessage()==null?"Confira os campos informados.":erro.getMessage());if(Set.of("grupos/criar-endereco","intencoes/salvar").contains(secao+"/"+acao))flash.addFlashAttribute("formAnterior",new HashMap<>(p.toSingleValueMap()));return "redirect:"+voltar;}
    }
    @ExceptionHandler(IllegalArgumentException.class) public String acesso(IllegalArgumentException erro,RedirectAttributes flash){flash.addFlashAttribute("erro",erro.getMessage());return "redirect:/painel";}
}
