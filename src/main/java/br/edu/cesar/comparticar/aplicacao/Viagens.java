package br.edu.cesar.comparticar.aplicacao;

import br.edu.cesar.comparticar.aplicacao.portas.*;
import br.edu.cesar.comparticar.dominio.entidades.*;
import br.edu.cesar.comparticar.dominio.viagens.Planejador;
import java.time.*;
import java.util.*;
import static br.edu.cesar.comparticar.dominio.Regras.*;

public class Viagens extends ServicoBase {
    private final Planejador planejador = new Planejador();
    private final List<ObservadorRegistro> observadores;
    private final Mapas mapas;
    public Viagens(Repositorio banco, Clock relogio, List<ObservadorRegistro> observadores) {
        this(banco,relogio,observadores,null);
    }
    public Viagens(Repositorio banco, Clock relogio, List<ObservadorRegistro> observadores,Mapas mapas) {
        super(banco,relogio); this.observadores = List.copyOf(observadores);
        this.mapas=mapas;
    }
    public Mapas.Coordenada coordenada(Long ponto){
        var p=banco.buscar(Ponto.class,ponto);exigir(p.getLatitude()!=null&&p.getLongitude()!=null,"Escolha o endereço correto nas sugestões ou marque-o no mapa.");
        return new Mapas.Coordenada(p.getLatitude(),p.getLongitude());
    }
    private void proximidade(Grupo g,Long ponto){
        if(g.isRotaAutomatica())exigir(br.edu.cesar.comparticar.dominio.viagens.Geografia.metros(banco.buscar(Ponto.class,g.getReferenciaProximidade()),banco.buscar(Ponto.class,ponto))<=3000.01,
            "Seu ponto está além de 3 km do encontro. Escolha outra viagem ou um ponto de embarque dentro desse raio.");
    }
    public List<Long> pontosDaRota(Grupo g,List<Participacao> pessoas){
        List<Long> pontos=new ArrayList<>();pontos.add(g.getReferenciaProximidade());
        if(!g.isEncontroUnico())for(var p:pessoas.stream().sorted(Comparator.comparingInt((Participacao x)->x.getOrdemEmbarque()==null?Integer.MAX_VALUE:x.getOrdemEmbarque()).thenComparing(x->x.getId()==null?Long.MAX_VALUE:x.getId())).toList()){
            Long origem=banco.buscar(Intencao.class,p.getIntencao()).getOrigem();
            if(!coordenada(origem).equals(coordenada(pontos.get(pontos.size()-1))))pontos.add(origem);
        }
        pontos.add(g.getDestinoCombinado());return List.copyOf(pontos);
    }
    public Long criarGrupoAutomatico(Long usuario,Long intencao,int capacidade,String modo){
        exigir(mapas!=null,"O cálculo de rota não está disponível.");exigir(Set.of("PONTO","BUSCA").contains(modo),"Escolha como será o embarque.");
        Intencao i=intencaoDisponivel(usuario,intencao);
        var rota=mapas.calcular(List.of(coordenada(i.getOrigem()),coordenada(i.getDestino())));
        Long id=criarGrupo(usuario,intencao,capacidade,"IGUALITARIO",rota.minutos());
        Grupo g=banco.buscar(Grupo.class,id);g.setRotaAutomatica(true);g.setReferenciaProximidade(i.getOrigem());g.setModoEmbarque(modo);banco.salvar(g);recalcular(g,g.getSaida());return id;
    }
    public Long intencaoEndereco(Long usuario, Long id, String origem, String destino, LocalDateTime inicio, LocalDateTime fim, int desvio) {
        aprovada(usuario);
        if(id!=null)dono(usuario,banco.buscar(Intencao.class,id).getEstudante());
        return intencao(usuario,id,Enderecos.ponto(banco,origem),Enderecos.ponto(banco,destino),inicio,fim,desvio);
    }
    public Long intencao(Long usuario, Long id, Long origem, Long destino, LocalDateTime inicio, LocalDateTime fim, int desvio) {
        aprovada(usuario); intervalo(inicio,fim,agora()); exigir(desvio>=0,"Desvio não pode ser negativo.");
        banco.buscar(Ponto.class,origem);banco.buscar(Ponto.class,destino);exigir(!origem.equals(destino),"Escolha pontos de origem e destino diferentes.");
        Intencao i = id == null ? new Intencao() : banco.buscar(Intencao.class,id);
        if(id!=null) dono(usuario,i.getEstudante());
        List<Grupo> afetados = new ArrayList<>();
        if(id!=null) for(Participacao p:filtrar(Participacao.class,p -> p.getIntencao().equals(id) && p.getEstado().equals("CONFIRMADA"))) {
            Grupo g=banco.buscar(Grupo.class,p.getGrupo());
            exigir(!g.getEstado().equals("EM_VIAGEM"),"Não altere uma intenção durante a viagem.");
            if(Set.of("FORMACAO","PRONTO").contains(g.getEstado()))afetados.add(g);
        }
        i.setEstudante(usuario);i.setOrigem(origem);i.setDestino(destino);i.setInicio(inicio);i.setFim(fim);i.setDesvioMetros(desvio);i.setEstado("ATIVA");banco.salvar(i);
        for(Grupo g:afetados) recalcular(g,null);
        registrar(usuario,"INTENÇÃO", "Intenção " + i.getId() + " salva; planos afetados exigem nova aprovação.");
        return i.getId();
    }
    public void cancelarIntencao(Long usuario, Long id) {
        Intencao i=banco.buscar(Intencao.class,id);dono(usuario,i.getEstudante());
        for(Participacao p:filtrar(Participacao.class,p -> p.getIntencao().equals(id) && p.getEstado().equals("CONFIRMADA")))
            exigir(!Set.of("FORMACAO","PRONTO","EM_VIAGEM").contains(banco.buscar(Grupo.class,p.getGrupo()).getEstado()),"Saia do grupo antes de cancelar a intenção.");
        i.setEstado("CANCELADA");banco.salvar(i);
    }
    private Intencao intencaoDisponivel(Long usuario, Long id) {
        aprovada(usuario);Intencao i=banco.buscar(Intencao.class,id);dono(usuario,i.getEstudante());
        exigir(i.getEstado().equals("ATIVA") && !i.getFim().isBefore(agora()),"Intenção vencida ou cancelada.");return i;
    }
    public Long criarGrupo(Long usuario, Long intencao, int capacidade, String metodo) {
        return criarGrupo(usuario,intencao,capacidade,metodo,null);
    }
    public Long criarGrupoEndereco(Long usuario, String encontro, String destino, LocalDateTime inicio, LocalDateTime fim, int capacidade, int minutos) {
        Long intencao=intencaoEndereco(usuario,null,encontro,destino,inicio,fim,0);
        return criarGrupo(usuario,intencao,capacidade,"IGUALITARIO",minutos);
    }
    public Long criarGrupo(Long usuario, Long intencao, int capacidade, String metodo, Integer minutos) {
        Intencao i=intencaoDisponivel(usuario,intencao);exigir(capacidade>=2 && capacidade<=4,"Capacidade de duas a quatro pessoas.");
        exigir(Set.of("IGUALITARIO","TRECHOS").contains(metodo),"Método de rateio inválido.");
        Grupo g=new Grupo();g.setResponsavel(usuario);g.setCapacidade(capacidade);g.setMetodo(metodo);g.setEstado("FORMACAO");
        if(minutos!=null){
            exigir(metodo.equals("IGUALITARIO"),"Grupos por endereço usam rateio igualitário combinado entre os participantes.");
            exigir(minutos>=1 && minutos<=720,"Informe uma duração estimada entre 1 e 720 minutos.");
            g.setOrigemCombinada(i.getOrigem());g.setDestinoCombinado(i.getDestino());g.setDuracaoEstimadaMinutos(minutos);
        }
        banco.salvar(g);
        Participacao p=new Participacao();p.setGrupo(g.getId());p.setEstudante(usuario);p.setIntencao(intencao);p.setOrdemEmbarque(1);p.setEstado("CONFIRMADA");banco.salvar(p);
        recalcular(g,null);registrar(usuario,"GRUPO CRIADO","Grupo " + g.getId());return g.getId();
    }
    private void antesDaViagem(Grupo g) {
        exigir(Set.of("FORMACAO","PRONTO").contains(g.getEstado()),"O grupo não está em formação.");
        exigir(g.getLimite()==null || !g.getLimite().isBefore(agora()),"O plano expirou.");
    }
    private void conferirConflitos(Long grupo, Planejador.Plano plano) {
        for(var entrada:plano.chegadas().entrySet()) {
            aprovada(entrada.getKey());
            for(Participacao p:filtrar(Participacao.class,p -> p.getEstudante().equals(entrada.getKey()) && p.getEstado().equals("CONFIRMADA") && !p.getGrupo().equals(grupo))) {
                Grupo outro=banco.buscar(Grupo.class,p.getGrupo());
                if(Set.of("FORMACAO","PRONTO","EM_VIAGEM").contains(outro.getEstado()) && p.getChegada()!=null && outro.getSaida()!=null)
                    exigir(!sobrepoe(plano.saida(),entrada.getValue().plusMinutes(15),outro.getSaida(),p.getChegada().plusMinutes(15)),"Há conflito de horários para " + conta(p.getEstudante()).getNome());
            }
        }
    }
    private Planejador.Plano plano(Grupo g, List<Participacao> pessoas, LocalDateTime horario) {
        return plano(g,pessoas,horario,false);
    }
    private Planejador.Plano plano(Grupo g, List<Participacao> pessoas, LocalDateTime horario,boolean atualizarRota) {
        List<Intencao> intencoes=pessoas.stream().map(p -> banco.buscar(Intencao.class,p.getIntencao())).toList();
        exigir(intencoes.stream().allMatch(i -> i.getEstado().equals("ATIVA")),"Há intenção cancelada.");
        LocalDateTime inicio=intencoes.stream().map(Intencao::getInicio).max(LocalDateTime::compareTo).orElseThrow();
        LocalDateTime saida=horario==null ? (inicio.isBefore(agora()) ? agora().plusSeconds(10) : inicio) : horario;
        int minutos=g.isPorEndereco()?g.getDuracaoEstimadaMinutos():0;long metros=-1;
        if(g.isRotaAutomatica()) {
            for(Intencao i:intencoes)proximidade(g,i.getOrigem());
            if(atualizarRota){var rota=mapas.calcular(pontosDaRota(g,pessoas).stream().map(this::coordenada).toList());minutos=rota.minutos()+(g.isEncontroUnico()?0:Math.max(0,rota.trechos().size()-1)*3);metros=Math.round(rota.metros());}
        }
        Planejador.Plano plano=g.isPorEndereco()
            ? planejador.encontroComum(intencoes,g.getOrigemCombinada(),g.getDestinoCombinado(),minutos,saida)
            : planejador.calcular(intencoes,banco.listar(Trecho.class),saida);
        if(metros>=0)plano=new Planejador.Plano(plano.saida(),plano.limite(),List.of(new Planejador.Etapa(g.getDestinoCombinado(),(int)metros,minutos)),plano.chegadas(),metros);
        conferirConflitos(g.getId(),plano);return plano;
    }
    private void recalcular(Grupo g, LocalDateTime horario) {
        List<Participacao> pessoas=participantes(g.getId());exigir(!pessoas.isEmpty() && pessoas.size()<=g.getCapacidade(),"Capacidade excedida.");
        if(g.isRotaAutomatica())g.setOrigemCombinada(g.getReferenciaProximidade());
        else if(g.isPorEndereco()){
            Participacao primeiro=pessoas.stream().min(Comparator.comparingInt((Participacao p) -> p.getOrdemEmbarque()==null?Integer.MAX_VALUE:p.getOrdemEmbarque()).thenComparing(Participacao::getId)).orElseThrow();
            g.setOrigemCombinada(banco.buscar(Intencao.class,primeiro.getIntencao()).getOrigem());
        }
        Planejador.Plano plano=plano(g,pessoas,horario,true);
        if(g.isRotaAutomatica())g.setDuracaoEstimadaMinutos(plano.etapas().get(0).minutos());
        g.setVersaoPlano(g.getVersaoPlano()+1);g.setSaida(plano.saida());g.setLimite(plano.limite());g.setEstado("FORMACAO");banco.salvar(g);
        for(Parada p:filtrar(Parada.class,p -> p.getGrupo().equals(g.getId())))banco.excluir(Parada.class,p.getId());
        int ordem=0;for(Planejador.Etapa e:plano.etapas()) {
            Parada p=new Parada();p.setGrupo(g.getId());p.setOrdem(++ordem);p.setPonto(e.ponto());p.setMetros(e.metros());p.setMinutos(e.minutos());banco.salvar(p);
        }
        for(Participacao p:pessoas){Intencao i=banco.buscar(Intencao.class,p.getIntencao());p.setOrigem(i.getOrigem());p.setDestino(i.getDestino());p.setAprovouVersao(0);p.setChegada(plano.chegadas().get(p.getEstudante()));banco.salvar(p);}
    }
    public void solicitar(Long usuario, Long grupo, Long intencao) {
        intencaoDisponivel(usuario,intencao);Grupo g=banco.buscar(Grupo.class,grupo);antesDaViagem(g);
        proximidade(g,banco.buscar(Intencao.class,intencao).getOrigem());
        Participacao p=filtrar(Participacao.class,x -> x.getGrupo().equals(grupo) && x.getEstudante().equals(usuario)).stream().findFirst().orElseGet(Participacao::new);
        exigir(!Set.of("CONFIRMADA","SOLICITADA").contains(p.getEstado()),"Você já participa ou tem solicitação pendente.");
        p.setGrupo(grupo);p.setEstudante(usuario);p.setIntencao(intencao);p.setEstado("SOLICITADA");p.setAprovouVersao(0);banco.salvar(p);
    }
    public void solicitarEndereco(Long usuario, Long grupo, LocalDateTime inicio, LocalDateTime fim) {
        solicitarDireto(usuario,grupo,null,inicio,fim);
    }
    public void solicitarDireto(Long usuario, Long grupo, Long embarque, LocalDateTime inicio, LocalDateTime fim) {
        aprovada(usuario);Grupo g=banco.buscar(Grupo.class,grupo);antesDaViagem(g);
        exigir(participantes(grupo).size()<g.getCapacidade(),"Não há vagas.");
        exigir(filtrar(Participacao.class,p -> p.getGrupo().equals(grupo) && p.getEstudante().equals(usuario)
            && Set.of("CONFIRMADA","SOLICITADA").contains(p.getEstado())).isEmpty(),"Você já participa ou tem solicitação pendente.");
        Participacao lider=participantes(grupo).stream().filter(p -> p.getEstudante().equals(g.getResponsavel())).findFirst().orElseThrow();
        Intencao referencia=banco.buscar(Intencao.class,lider.getIntencao());
        Long origem=g.isPorEndereco() ? (embarque==null?g.getOrigemCombinada():embarque) : referencia.getOrigem();
        Long destino=g.isPorEndereco()?g.getDestinoCombinado():referencia.getDestino();
        Long id=intencao(usuario,null,origem,destino,inicio,fim,0);
        var pessoas=new ArrayList<>(participantes(grupo));Participacao p=new Participacao();p.setEstudante(usuario);p.setIntencao(id);pessoas.add(p);
        plano(g,pessoas,null,true); // Confere intervalo, proximidade, duração e conflitos antes de criar o pedido.
        solicitar(usuario,grupo,id);
    }
    public void decidirSolicitacao(Long usuario, Long id, boolean aceitar) {
        Participacao p=banco.buscar(Participacao.class,id);Grupo g=banco.buscar(Grupo.class,p.getGrupo());dono(usuario,g.getResponsavel());antesDaViagem(g);
        exigir(p.getEstado().equals("SOLICITADA"),"Solicitação não está pendente.");
        if(aceitar){intencaoDisponivel(p.getEstudante(),p.getIntencao());exigir(participantes(g.getId()).size()<g.getCapacidade(),"Não há vagas.");}
        if(aceitar)p.setOrdemEmbarque(participantes(g.getId()).stream().mapToInt(x -> x.getOrdemEmbarque()==null?0:x.getOrdemEmbarque()).max().orElse(0)+1);
        p.setEstado(aceitar ? "CONFIRMADA" : "RECUSADA");banco.salvar(p);
        // A sugestão considera o intervalo comum; a aceitação deve usar o mesmo cálculo.
        // A nova versão exige novamente a aprovação de todos, inclusive do responsável.
        if(aceitar)recalcular(g,null);
    }
    public void aprovarPlano(Long usuario, Long grupo, int versao) {
        aprovada(usuario);Grupo g=banco.buscar(Grupo.class,grupo);antesDaViagem(g);exigir(versao==g.getVersaoPlano(),"O plano mudou. Confira a nova versão.");
        plano(g,participantes(grupo),g.getSaida());
        Participacao p=participantes(grupo).stream().filter(x -> x.getEstudante().equals(usuario)).findFirst().orElseThrow(() -> new IllegalArgumentException("Você não participa do grupo."));
        p.setAprovouVersao(versao);banco.salvar(p);
        if(participantes(grupo).size()>=2 && participantes(grupo).stream().allMatch(x -> x.getAprovouVersao()==versao)){g.setEstado("PRONTO");banco.salvar(g);}
    }
    public void alterarPlano(Long usuario, Long grupo, LocalDateTime horario, String metodo) {
        alterarPlano(usuario,grupo,horario,metodo,null);
    }
    public void alterarPlano(Long usuario, Long grupo, LocalDateTime horario, String metodo, Integer minutos) {
        Grupo g=banco.buscar(Grupo.class,grupo);dono(usuario,g.getResponsavel());exigir(Set.of("FORMACAO","PRONTO","EXPIRADO").contains(g.getEstado()),"O plano não pode mais ser alterado.");exigir(horario.isAfter(agora()),"Escolha um horário futuro.");
        if(g.isPorEndereco()) {
            exigir(metodo.equals("IGUALITARIO"),"Grupos por endereço usam rateio igualitário combinado entre os participantes.");
            if(minutos!=null&&!g.isRotaAutomatica()){exigir(minutos>=1 && minutos<=720,"Informe uma duração estimada entre 1 e 720 minutos.");g.setDuracaoEstimadaMinutos(minutos);}
        }
        exigir(Set.of("IGUALITARIO","TRECHOS").contains(metodo),"Método inválido.");g.setMetodo(metodo);recalcular(g,horario);
    }
    public void ordenarEmbarques(Long usuario, Long grupo, List<Long> ordem, int minutos) {
        aprovada(usuario);Grupo g=banco.buscar(Grupo.class,grupo);dono(usuario,g.getResponsavel());antesDaViagem(g);
        exigir(g.isPorEndereco(),"Este grupo usa paradas previamente cadastradas.");
        var pessoas=participantes(grupo);
        exigir(ordem.size()==pessoas.size() && new HashSet<>(ordem).equals(new HashSet<>(pessoas.stream().map(Participacao::getId).toList())),
            "Escolha todos os participantes confirmados uma vez, na ordem de embarque.");
        exigir(g.isRotaAutomatica() || (minutos>=1 && minutos<=720),"Informe uma duração estimada entre 1 e 720 minutos.");
        for(int n=0;n<ordem.size();n++){Participacao p=banco.buscar(Participacao.class,ordem.get(n));p.setOrdemEmbarque(n+1);banco.salvar(p);}
        g.setOrigemCombinada(banco.buscar(Intencao.class,banco.buscar(Participacao.class,ordem.get(0)).getIntencao()).getOrigem());
        if(!g.isRotaAutomatica())g.setDuracaoEstimadaMinutos(minutos);recalcular(g,null);
        registrar(usuario,"ORDEM DE EMBARQUE","Grupo "+grupo+": ordem e duração propostas; todos precisam confirmar novamente.");
    }
    public void sair(Long usuario, Long grupo) {
        Grupo g=banco.buscar(Grupo.class,grupo);antesDaViagem(g);
        Participacao p=filtrar(Participacao.class,x -> x.getGrupo().equals(grupo) && x.getEstudante().equals(usuario) && Set.of("SOLICITADA","CONFIRMADA").contains(x.getEstado())).stream().findFirst().orElseThrow(() -> new IllegalArgumentException("Participação não encontrada."));
        exigir(!usuario.equals(g.getResponsavel()),"Transfira a responsabilidade e espere o aceite, ou cancele o grupo.");
        boolean confirmado=p.getEstado().equals("CONFIRMADA");p.setEstado("SAIU");banco.salvar(p);if(confirmado)recalcular(g,null);
    }
    public void transferir(Long usuario, Long grupo, Long novo) {
        Grupo g=banco.buscar(Grupo.class,grupo);dono(usuario,g.getResponsavel());antesDaViagem(g);
        exigir(participa(grupo,novo) && !usuario.equals(novo),"Escolha outro participante confirmado.");prepararVotos("TRANSFERENCIA",grupo,Set.of(novo));
    }
    public void aceitarResponsabilidade(Long usuario, Long grupo, boolean aceitar) {
        Grupo g=banco.buscar(Grupo.class,grupo);antesDaViagem(g);exigir(participa(grupo,usuario),"Você saiu do grupo.");
        votar("TRANSFERENCIA",grupo,usuario,aceitar,"Transferência recusada.");if(aceitar){g.setResponsavel(usuario);banco.salvar(g);registrar(usuario,"TRANSFERÊNCIA","Assumiu grupo " + grupo);}
    }
    public void cancelarGrupo(Long usuario, Long grupo) {
        Grupo g=banco.buscar(Grupo.class,grupo);dono(usuario,g.getResponsavel());antesDaViagem(g);g.setEstado("CANCELADO");banco.salvar(g);registrar(usuario,"CANCELAMENTO","Grupo " + grupo);
    }
    public void iniciar(Long usuario, Long grupo) {
        Grupo g=banco.buscar(Grupo.class,grupo);dono(usuario,g.getResponsavel());antesDaViagem(g);
        exigir(g.getEstado().equals("PRONTO") && participantes(grupo).size()>=2,"Todos precisam aprovar o plano.");
        exigir(!agora().isBefore(g.getSaida()),"Aguarde o horário de saída aprovado.");
        plano(g,participantes(grupo),g.getSaida());
        for(Participacao p:participantes(grupo)){exigir(p.getAprovouVersao()==g.getVersaoPlano(),"Plano desatualizado.");p.setNoPlanoIniciado(true);banco.salvar(p);}
        g.setEstado("EM_VIAGEM");banco.salvar(g);registrar(usuario,"INÍCIO","Grupo " + grupo + ", plano " + g.getVersaoPlano());
    }
    public Long registrarViagem(Long usuario, Long grupo, boolean realizada, Set<Long> presentes, List<Long> ordem, String evidencia, String motivo) {
        Grupo g=banco.buscar(Grupo.class,grupo);boolean correcao=g.getRegistroVigente()!=null;
        List<Participacao> originais=filtrar(Participacao.class,p -> p.getGrupo().equals(grupo) && p.getNoPlanoIniciado());
        if(correcao)exigir(originais.stream().anyMatch(p -> p.getEstudante().equals(usuario)) || conta(usuario).getPapel().equals("ADMIN"),"Apenas envolvidos ou administrador podem propor correção.");
        else dono(usuario,g.getResponsavel());
        exigir(correcao || Set.of("EM_VIAGEM","PRONTO").contains(g.getEstado()),"O grupo ainda não está pronto para registro.");
        exigir(!realizada || correcao || g.getEstado().equals("EM_VIAGEM"),"Inicie a viagem antes de registrar sua realização.");
        if(!correcao && g.getEstado().equals("PRONTO")){
            originais=participantes(grupo);for(Participacao p:originais){p.setNoPlanoIniciado(true);banco.salvar(p);}
        }
        exigir(filtrar(RegistroViagem.class,r -> r.getGrupo().equals(grupo) && Set.of("PENDENTE","CONTESTADO","EM_ANALISE").contains(r.getEstado())).isEmpty(),"Já existe um registro ou uma correção em aberto.");
        Set<Long> envolvidos=new TreeSet<>();for(Participacao p:originais)envolvidos.add(p.getEstudante());
        exigir(envolvidos.containsAll(presentes),"Presença de pessoa fora do plano original.");
        exigir(!realizada || !presentes.isEmpty(),"Informe participantes efetivos.");
        if(!realizada)presentes=Set.of();
        RegistroViagem r=new RegistroViagem();r.setGrupo(grupo);r.setAutor(usuario);r.setAnterior(g.getRegistroVigente());
        r.setVersao(filtrar(RegistroViagem.class,x -> x.getGrupo().equals(grupo)).size()+1);r.setEstado("PENDENTE");r.setRealizada(realizada);r.setPrazo(agora().plusHours(48));
        r.setEvidencia(evidencia);r.setMotivo(correcao?texto(motivo,2000,"Motivo da correção"):motivo);
        if(correcao)texto(evidencia,2000,"Evidências da correção");banco.salvar(r);
        Set<Long> destinos=new TreeSet<>();Long origem=null;
        for(Participacao p:originais){origem=p.getOrigem();Presenca presenca=new Presenca();presenca.setRegistro(r.getId());presenca.setEstudante(p.getEstudante());presenca.setDestino(p.getDestino());presenca.setPresente(presentes.contains(p.getEstudante()));banco.salvar(presenca);if(presenca.getPresente())destinos.add(p.getDestino());}
        if(realizada){
            exigir(new HashSet<>(ordem).equals(destinos) && ordem.size()==destinos.size(),"Informe cada destino efetivo uma única vez, na ordem realizada.");
            if(g.isPorEndereco()) {
                exigir(ordem.equals(List.of(g.getDestinoCombinado())),"Confirme o destino combinado pelo grupo.");
                PercursoRealizado p=new PercursoRealizado();p.setRegistro(r.getId());p.setOrdem(1);p.setPonto(g.getDestinoCombinado());
                p.setMetros(0);p.setMinutos(g.getDuracaoEstimadaMinutos());banco.salvar(p);
            } else {
                int indice=0;for(Long destino:ordem){Long de=origem;Trecho t=filtrar(Trecho.class,x -> x.getOrigem().equals(de) && x.getDestino().equals(destino)).stream().findFirst().orElseThrow(() -> new IllegalArgumentException("Trecho desconhecido."));PercursoRealizado p=new PercursoRealizado();p.setRegistro(r.getId());p.setOrdem(++indice);p.setPonto(destino);p.setMetros(t.getMetros());p.setMinutos(t.getMinutos());banco.salvar(p);origem=destino;}
            }
        }
        prepararVotos("REGISTRO",r.getId(),envolvidos);if(!correcao){g.setEstado("AGUARDANDO_REGISTRO");banco.salvar(g);}registrar(usuario,"REGISTRO PROPOSTO","Grupo " + grupo + ", versão " + r.getVersao());return r.getId();
    }
    public void confirmarRegistro(Long usuario, Long id, boolean aprovar, String motivo) {
        RegistroViagem r=banco.buscar(RegistroViagem.class,id);exigir(r.getEstado().equals("PENDENTE") && !agora().isAfter(r.getPrazo()),"Prazo encerrado ou registro em análise.");
        votar("REGISTRO",id,usuario,aprovar,motivo);
        if(!aprovar){r.setEstado("CONTESTADO");banco.salvar(r);}else if(unanimidade("REGISTRO",id))efetivar(r);
    }
    private void efetivar(RegistroViagem r){
        r.setEstado("ENCERRADO");banco.salvar(r);Grupo g=banco.buscar(Grupo.class,r.getGrupo());g.setRegistroVigente(r.getId());g.setEstado("ENCERRADO");banco.salvar(g);
        for(ObservadorRegistro o:observadores)o.registroRevisado(g.getId(),r.getId());
        registrar(r.getAutor(),"REGISTRO ENCERRADO","Grupo " + g.getId() + ", versão " + r.getVersao());
    }
    public void abrirAnalise(Long usuario, Long id){
        admin(usuario);RegistroViagem r=banco.buscar(RegistroViagem.class,id);
        exigir(r.getEstado().equals("CONTESTADO"),"Não existe pendência para análise.");
        exigir(votos("REGISTRO",id).stream().noneMatch(v -> v.getEstudante().equals(usuario)),"Outro administrador deve analisar um caso em que você participou.");
        r.setAdministrador(usuario);r.setEstado("EM_ANALISE");r.setPrazo(agora().plusHours(72));banco.salvar(r);
        registrar(usuario,"ANÁLISE DE REGISTRO ABERTA","Registro " + id + ": prazo de 72 horas para manifestações.");
    }
    public void manifestar(Long usuario,Long registro,String texto,String evidencia){
        RegistroViagem r=banco.buscar(RegistroViagem.class,registro);exigir(r.getEstado().equals("EM_ANALISE") && !agora().isAfter(r.getPrazo()),"Prazo de manifestação fechado.");
        exigir(votos("REGISTRO",registro).stream().anyMatch(v -> v.getEstudante().equals(usuario)),"Você não está envolvido no registro.");
        Manifestacao m=new Manifestacao();m.setRegistro(registro);m.setAutor(usuario);m.setTexto(texto(texto,2000,"Manifestação"));m.setEvidencia(evidencia);m.setMomento(agora());banco.salvar(m);
    }
    public void decidirRegistro(Long usuario,Long id,String decisao,String motivo){
        admin(usuario);RegistroViagem r=banco.buscar(RegistroViagem.class,id);dono(usuario,r.getAdministrador());
        exigir(r.getEstado().equals("EM_ANALISE") && !agora().isBefore(r.getPrazo()),"Aguarde as 72 horas para manifestação.");
        exigir(votos("REGISTRO",id).stream().noneMatch(v -> v.getEstudante().equals(usuario)),"Administrador envolvido no caso.");
        r.setDecisao(texto(motivo,2000,"Fundamentação"));
        if(decisao.equals("aprovar")){
            exigir(!r.getEvidencia().isBlank() || filtrar(Manifestacao.class,m -> m.getRegistro().equals(id) && !m.getEvidencia().isBlank()).size()>0,"O silêncio não é prova; registre evidências antes de aprovar.");efetivar(r);
        }else if(decisao.equals("rejeitar")){exigir(r.getAnterior()!=null,"Sem versão anterior, use inconclusivo.");r.setEstado("REJEITADO");banco.salvar(r);}
        else {exigir(decisao.equals("inconclusivo") && r.getAnterior()==null,"Decisão inválida.");r.setEstado("INCONCLUSIVO");banco.salvar(r);Grupo g=banco.buscar(Grupo.class,r.getGrupo());g.setRegistroVigente(id);g.setEstado("ENCERRADO");banco.salvar(g);}
        registrar(usuario,"DECISÃO DE REGISTRO","Registro " + id + ": " + decisao + ". " + motivo);
    }
    public void expirar(){
        for(Grupo g:banco.listar(Grupo.class))if(Set.of("FORMACAO","PRONTO").contains(g.getEstado()) && g.getLimite()!=null && agora().isAfter(g.getLimite())){g.setEstado("EXPIRADO");banco.salvar(g);}
        for(RegistroViagem r:banco.listar(RegistroViagem.class))if(r.getEstado().equals("PENDENTE") && agora().isAfter(r.getPrazo())){r.setEstado("CONTESTADO");banco.salvar(r);}
    }
    public List<Long> sugerir(Long usuario,Long intencao){
        Intencao i=intencaoDisponivel(usuario,intencao);Map<Long,Long> distancias=new HashMap<>();Map<Long,Integer> tamanhos=new HashMap<>();
        for(Grupo g:banco.listar(Grupo.class))if(Set.of("FORMACAO","PRONTO").contains(g.getEstado()) && participantes(g.getId()).size()<g.getCapacidade() && !participa(g.getId(),usuario)){
            List<Participacao> pessoas=new ArrayList<>(participantes(g.getId()));Participacao p=new Participacao();p.setEstudante(usuario);p.setIntencao(i.getId());p.setGrupo(g.getId());p.setEstado("CONFIRMADA");pessoas.add(p);
            try{antesDaViagem(g);Planejador.Plano plano=plano(g,pessoas,null);distancias.put(g.getId(),g.isPorEndereco()?Long.MAX_VALUE:plano.metros());tamanhos.put(g.getId(),pessoas.size());}catch(IllegalArgumentException incompatibilidade){ }
        }
        return distancias.keySet().stream().sorted(Comparator.<Long>comparingInt(tamanhos::get).reversed().thenComparingLong(distancias::get).thenComparingLong(Long::longValue)).toList();
    }
    public record Sugestao(List<Long> estudantes,List<Long> intencoes,long metros,LocalDateTime saida) { }
    public List<Sugestao> sugerirNovos(Long usuario,Long id){
        Intencao minha=intencaoDisponivel(usuario,id);
        List<Intencao> candidatas=filtrar(Intencao.class,i -> i.getEstado().equals("ATIVA") && !i.getEstudante().equals(usuario) && i.getOrigem().equals(minha.getOrigem()) && !i.getFim().isBefore(agora()) && conta(i.getEstudante()).getAtiva() && conta(i.getEstudante()).getVinculo().equals("APROVADO"));
        List<Sugestao> sugestoes=new ArrayList<>();combinar(new ArrayList<>(List.of(minha)),candidatas,0,sugestoes);
        return sugestoes.stream().sorted(Comparator.<Sugestao>comparingInt(x->x.estudantes().size()).reversed().thenComparingLong(Sugestao::metros).thenComparing(x->x.intencoes().toString())).toList();
    }
    private void combinar(List<Intencao> conjunto,List<Intencao> candidatas,int inicio,List<Sugestao> saida){
        if(conjunto.size()>=2){
            try{
                LocalDateTime primeira=conjunto.stream().map(Intencao::getInicio).max(LocalDateTime::compareTo).orElseThrow();
                if(primeira.isBefore(agora()))primeira=agora().plusSeconds(10);
                Planejador.Plano p=planejador.calcular(conjunto,banco.listar(Trecho.class),primeira);conferirConflitos(null,p);
                saida.add(new Sugestao(conjunto.stream().map(Intencao::getEstudante).toList(),conjunto.stream().map(Intencao::getId).sorted().toList(),p.metros(),p.saida()));
            }catch(IllegalArgumentException incompatibilidade){ }
        }
        if(conjunto.size()==4)return;
        for(int i=inicio;i<candidatas.size();i++){
            Intencao candidata=candidatas.get(i);
            if(conjunto.stream().anyMatch(x->x.getEstudante().equals(candidata.getEstudante())))continue;
            conjunto.add(candidata);combinar(conjunto,candidatas,i+1,saida);conjunto.remove(conjunto.size()-1);
        }
    }

}
