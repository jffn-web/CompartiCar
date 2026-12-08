package br.edu.cesar.comparticar.aplicacao;

import br.edu.cesar.comparticar.aplicacao.portas.*;
import br.edu.cesar.comparticar.dominio.entidades.*;
import br.edu.cesar.comparticar.dominio.rateio.*;
import java.time.Clock;
import java.util.*;
import static br.edu.cesar.comparticar.dominio.Regras.*;

public class Financas extends ServicoBase implements ObservadorRegistro {
    public Financas(Repositorio banco, Clock relogio){super(banco,relogio);}
    public Set<Long> envolvidos(Long demonstrativo){
        Set<Long> pessoas=new TreeSet<>();
        for(VersaoRateio v:filtrar(VersaoRateio.class,v -> v.getDemonstrativo().equals(demonstrativo))){
            pessoas.addAll(efetivos(v.getRegistro()));
            for(Despesa d:filtrar(Despesa.class,d -> d.getVersao().equals(v.getId())))
                for(Adiantamento a:filtrar(Adiantamento.class,a -> a.getDespesa().equals(d.getId())))pessoas.add(a.getEstudante());
        }
        for(Acerto a:filtrar(Acerto.class,a -> a.getDemonstrativo().equals(demonstrativo))){pessoas.add(a.getPagador());pessoas.add(a.getRecebedor());}
        return pessoas;
    }
    RegistroViagem registro(Grupo g){
        exigir(g.getRegistroVigente()!=null,"Viagem sem registro encerrado.");RegistroViagem r=banco.buscar(RegistroViagem.class,g.getRegistroVigente());
        exigir(r.getEstado().equals("ENCERRADO") && r.getRealizada(),"Somente viagens realizadas e encerradas autorizam despesas.");return r;
    }
    public Long criar(Long usuario,Long grupo){
        Grupo g=banco.buscar(Grupo.class,grupo);RegistroViagem r=registro(g);exigir(efetivos(r.getId()).contains(usuario),"Apenas participantes efetivos podem criar demonstrativo.");
        exigir(filtrar(Demonstrativo.class,d -> d.getGrupo().equals(grupo)).isEmpty(),"Já existe um demonstrativo para esta viagem.");
        Demonstrativo d=new Demonstrativo();d.setGrupo(grupo);d.setEstado("RASCUNHO");d.setPrazo(agora().plusHours(48));banco.salvar(d);
        VersaoRateio v=new VersaoRateio();v.setDemonstrativo(d.getId());v.setRegistro(r.getId());v.setNumero(1);v.setAutor(usuario);v.setMotivo("Demonstrativo inicial");banco.salvar(v);
        d.setProposta(v.getId());banco.salvar(d);return d.getId();
    }
    public void revisar(Long usuario,Long id,String motivo){
        Demonstrativo d=banco.buscar(Demonstrativo.class,id);fluxoAnterior(d);exigir(envolvidos(id).contains(usuario),"Você não participa deste demonstrativo.");
        exigir(d.getProposta()==null,"Já há uma revisão pendente.");Grupo g=banco.buscar(Grupo.class,d.getGrupo());exigir(g.getRegistroVigente()!=null,"Registro ausente.");RegistroViagem r=banco.buscar(RegistroViagem.class,g.getRegistroVigente());exigir(r.getEstado().equals("ENCERRADO"),"Registro inconclusivo não autoriza revisão financeira.");
        VersaoRateio v=new VersaoRateio();v.setDemonstrativo(id);v.setRegistro(r.getId());v.setAutor(usuario);v.setMotivo(texto(motivo,2000,"Motivo"));
        v.setNumero(filtrar(VersaoRateio.class,x -> x.getDemonstrativo().equals(id)).size()+1);banco.salvar(v);
        if(d.getVigente()!=null && r.getRealizada())for(Despesa antiga:filtrar(Despesa.class,x -> x.getVersao().equals(d.getVigente()))){
            Despesa nova=new Despesa();nova.setVersao(v.getId());nova.setDescricao(antiga.getDescricao());nova.setCentavos(antiga.getCentavos());nova.setComprovante(antiga.getComprovante());nova.setRequisicao("copia-"+antiga.getId());banco.salvar(nova);
            for(Adiantamento anterior:filtrar(Adiantamento.class,a -> a.getDespesa().equals(antiga.getId()))){Adiantamento a=new Adiantamento();a.setDespesa(nova.getId());a.setEstudante(anterior.getEstudante());a.setCentavos(anterior.getCentavos());banco.salvar(a);}
        }
        d.setProposta(v.getId());d.setEstado("RASCUNHO");d.setPrazo(agora().plusHours(48));banco.salvar(d);recalcular(v);
        registrar(usuario,"REVISÃO FINANCEIRA","Demonstrativo " + id + ", versão " + v.getNumero());
    }
    private void fluxoAnterior(Demonstrativo d){exigir(!d.isAprovacaoAdministrativa(),"Esta cobrança usa comprovantes e aprovação do administrador.");}
    private VersaoRateio editavel(Long usuario,Long id){
        Demonstrativo d=banco.buscar(Demonstrativo.class,id);fluxoAnterior(d);exigir(d.getProposta()!=null,"Abra uma revisão para alterar despesas.");
        exigir(Set.of("RASCUNHO","PENDENTE","CONTESTADO").contains(d.getEstado()),"Demonstrativo está em mediação ou arquivado.");
        VersaoRateio v=banco.buscar(VersaoRateio.class,d.getProposta());dono(usuario,v.getAutor());
        exigir(v.getRegistro().equals(banco.buscar(Grupo.class,d.getGrupo()).getRegistroVigente()),"O registro da viagem mudou. Retire a proposta e abra uma revisão atualizada.");return v;
    }
    private void invalidar(Demonstrativo d){
        d.setEstado("RASCUNHO");d.setPrazo(agora().plusHours(48));banco.salvar(d);
        for(Voto v:votos("RATEIO",d.getProposta()))banco.excluir(Voto.class,v.getId());
    }
    public void despesa(Long usuario,Long id,String descricao,long valor,String comprovante,String chave,Map<Long,Long> pagadores){
        VersaoRateio v=editavel(usuario,id);exigir(banco.buscar(RegistroViagem.class,v.getRegistro()).getRealizada(),"Não se incluem despesas em viagem não realizada.");exigir(valor>0,"Valor deve ser positivo.");descricao=texto(descricao,200,"Descrição");comprovante=texto(comprovante,2000,"Comprovante");chave=texto(chave,100,"Identificador da requisição");
        long soma=pagadores.values().stream().reduce(0L,Math::addExact);exigir(!pagadores.isEmpty() && soma==valor && pagadores.values().stream().allMatch(x -> x>0),"Os adiantamentos precisam somar o valor da despesa.");
        String requisicao=chave;List<Despesa> iguais=filtrar(Despesa.class,x -> x.getVersao().equals(v.getId()) && x.getRequisicao().equals(requisicao));
        if(!iguais.isEmpty()){
            Despesa anterior=iguais.get(0);Map<Long,Long> mapa=new TreeMap<>();for(Adiantamento a:filtrar(Adiantamento.class,a -> a.getDespesa().equals(anterior.getId())))mapa.merge(a.getEstudante(),a.getCentavos(),Math::addExact);
            exigir(anterior.getCentavos()==valor && anterior.getDescricao().equals(descricao) && anterior.getComprovante().equals(comprovante) && mapa.equals(pagadores),"A mesma chave foi usada com dados diferentes.");return;
        }
        exigir(efetivos(v.getRegistro()).containsAll(pagadores.keySet()),"Novos pagadores devem ser participantes efetivos.");
        Despesa despesa=new Despesa();despesa.setVersao(v.getId());despesa.setDescricao(descricao);despesa.setCentavos(valor);despesa.setComprovante(comprovante);despesa.setRequisicao(chave);banco.salvar(despesa);
        for(var e:pagadores.entrySet()){Adiantamento a=new Adiantamento();a.setDespesa(despesa.getId());a.setEstudante(e.getKey());a.setCentavos(e.getValue());banco.salvar(a);}
        recalcular(v);invalidar(banco.buscar(Demonstrativo.class,id));
    }
    public void corrigirDespesa(Long usuario,Long despesa,String descricao,long valor,String comprovante,Map<Long,Long> pagadores){
        Despesa x=banco.buscar(Despesa.class,despesa);VersaoRateio v=banco.buscar(VersaoRateio.class,x.getVersao());
        exigir(editavel(usuario,v.getDemonstrativo()).getId().equals(v.getId()),"A despesa pertence ao histórico.");
        Set<Long> permitidos=new TreeSet<>(efetivos(v.getRegistro()));
        List<Adiantamento> antigos=filtrar(Adiantamento.class,a -> a.getDespesa().equals(despesa));
        for(Adiantamento a:antigos)permitidos.add(a.getEstudante());
        exigir(valor>0 && !pagadores.isEmpty() && pagadores.values().stream().allMatch(n -> n>0),"Valores devem ser positivos.");
        exigir(pagadores.values().stream().reduce(0L,Math::addExact)==valor && permitidos.containsAll(pagadores.keySet()),"Adiantamentos inconsistentes ou novo pagador sem participação efetiva.");
        x.setDescricao(texto(descricao,200,"Descrição"));x.setCentavos(valor);x.setComprovante(texto(comprovante,2000,"Comprovante"));banco.salvar(x);
        for(Adiantamento a:antigos)banco.excluir(Adiantamento.class,a.getId());
        for(var e:pagadores.entrySet()){Adiantamento a=new Adiantamento();a.setDespesa(despesa);a.setEstudante(e.getKey());a.setCentavos(e.getValue());banco.salvar(a);}
        recalcular(v);invalidar(banco.buscar(Demonstrativo.class,v.getDemonstrativo()));
    }
    public void removerDespesa(Long usuario,Long despesa){
        Despesa x=banco.buscar(Despesa.class,despesa);VersaoRateio v=banco.buscar(VersaoRateio.class,x.getVersao());
        exigir(editavel(usuario,v.getDemonstrativo()).getId().equals(v.getId()),"A despesa pertence a uma versão histórica.");
        for(Adiantamento a:filtrar(Adiantamento.class,a -> a.getDespesa().equals(despesa)))banco.excluir(Adiantamento.class,a.getId());banco.excluir(Despesa.class,despesa);
        recalcular(v);invalidar(banco.buscar(Demonstrativo.class,v.getDemonstrativo()));
    }
    public void retirar(Long usuario,Long id){
        Demonstrativo d=banco.buscar(Demonstrativo.class,id);fluxoAnterior(d);exigir(d.getProposta()!=null,"Não existe proposta.");VersaoRateio v=banco.buscar(VersaoRateio.class,d.getProposta());dono(usuario,v.getAutor());
        exigir(!Set.of("MEDIACAO","ARQUIVADO").contains(d.getEstado()),"Resolva a mediação primeiro.");
        if(d.getVigente()==null)exigir(filtrar(Acerto.class,a -> a.getDemonstrativo().equals(id)).isEmpty(),"Há acertos registrados.");
        d.setProposta(null);d.setEstado(d.getVigente()==null?"RETIRADO":(banco.buscar(VersaoRateio.class,d.getVigente()).getRegistro().equals(banco.buscar(Grupo.class,d.getGrupo()).getRegistroVigente())?"APROVADO":"REVISAO_NECESSARIA"));banco.salvar(d);atualizarSituacao(d);
    }
    public List<TrechoRateio> trechos(Long registro){
        List<TrechoRateio> resultado=new ArrayList<>();Set<Long> presentes=new TreeSet<>(efetivos(registro));
        List<Presenca> presencas=filtrar(Presenca.class,p -> p.getRegistro().equals(registro) && p.getPresente());
        for(PercursoRealizado trecho:filtrar(PercursoRealizado.class,p -> p.getRegistro().equals(registro)).stream().sorted(Comparator.comparingInt(PercursoRealizado::getOrdem)).toList()){
            resultado.add(new TrechoRateio(trecho.getId(),trecho.getMetros(),new ArrayList<>(presentes)));
            for(Presenca p:presencas)if(p.getDestino().equals(trecho.getPonto()))presentes.remove(p.getEstudante());
        }
        return resultado;
    }
    private void recalcular(VersaoRateio v){
        for(Parcela p:filtrar(Parcela.class,p -> p.getVersao().equals(v.getId())))banco.excluir(Parcela.class,p.getId());
        long total=filtrar(Despesa.class,d -> d.getVersao().equals(v.getId())).stream().map(Despesa::getCentavos).reduce(0L,Math::addExact);
        Demonstrativo d=banco.buscar(Demonstrativo.class,v.getDemonstrativo());Grupo g=banco.buscar(Grupo.class,d.getGrupo());
        MetodoRateio metodo=g.getMetodo().equals("TRECHOS")?new RateioPorTrechos():new RateioIgualitario();
        RegistroViagem registro=banco.buscar(RegistroViagem.class,v.getRegistro());exigir(registro.getRealizada() || total==0,"Viagem não realizada não pode gerar cobrança.");
        Map<Long,Long> valores=registro.getRealizada()?metodo.calcular(total,trechos(v.getRegistro())):Map.of();
        for(var e:valores.entrySet()){Parcela p=new Parcela();p.setVersao(v.getId());p.setEstudante(e.getKey());p.setCentavos(e.getValue());banco.salvar(p);}
    }
    public void submeter(Long usuario,Long id){
        VersaoRateio v=editavel(usuario,id);recalcular(v);Demonstrativo d=banco.buscar(Demonstrativo.class,id);
        prepararVotos("RATEIO",v.getId(),envolvidos(id));d.setEstado("PENDENTE");d.setPrazo(agora().plusHours(48));banco.salvar(d);
    }
    public void aprovar(Long usuario,Long id,Long versao,boolean aceitar,String motivo){
        Demonstrativo d=banco.buscar(Demonstrativo.class,id);fluxoAnterior(d);exigir(Objects.equals(d.getProposta(),versao),"A versão mudou.");
        exigir(Set.of("PENDENTE","CONTESTADO","MEDIACAO").contains(d.getEstado()),"Proposta indisponível para aprovação.");
        exigir(!agora().isAfter(d.getPrazo()),"O prazo expirou; solicite mediação ou reabertura.");
        VersaoRateio v=banco.buscar(VersaoRateio.class,versao);exigir(v.getRegistro().equals(banco.buscar(Grupo.class,d.getGrupo()).getRegistroVigente()),"O registro de viagem foi corrigido; atualize o demonstrativo.");
        votar("RATEIO",versao,usuario,aceitar,motivo);
        if(!aceitar){if(!d.getEstado().equals("MEDIACAO"))d.setEstado("CONTESTADO");banco.salvar(d);}
        else if(unanimidade("RATEIO",versao)){d.setVigente(versao);d.setProposta(null);d.setEstado("APROVADO");banco.salvar(d);atualizarSituacao(d);}
    }
    public Map<Long,Long> saldos(Long id){
        Demonstrativo d=banco.buscar(Demonstrativo.class,id);Map<Long,Long> saldos=new TreeMap<>();
        for(Long pessoa:envolvidos(id))saldos.put(pessoa,0L);
        if(d.getVigente()!=null){
            for(Parcela p:filtrar(Parcela.class,p -> p.getVersao().equals(d.getVigente())))saldos.merge(p.getEstudante(),-p.getCentavos(),Math::addExact);
            for(Despesa despesa:filtrar(Despesa.class,x -> x.getVersao().equals(d.getVigente())))
                for(Adiantamento a:filtrar(Adiantamento.class,a -> a.getDespesa().equals(despesa.getId())))saldos.merge(a.getEstudante(),a.getCentavos(),Math::addExact);
        }
        for(Acerto a:filtrar(Acerto.class,a -> a.getDemonstrativo().equals(id) && a.getEstado().equals("CONFIRMADO"))){saldos.merge(a.getPagador(),a.getCentavos(),Math::addExact);saldos.merge(a.getRecebedor(),-a.getCentavos(),Math::addExact);}
        exigir(saldos.values().stream().reduce(0L,Math::addExact)==0,"Saldos inconsistentes.");return saldos;
    }
    void aprovado(Demonstrativo d){
        exigir(d.getVigente()!=null && d.getProposta()==null && Set.of("APROVADO","QUITADO").contains(d.getEstado()),"Aguarde a aprovação do demonstrativo vigente.");
        exigir(banco.buscar(VersaoRateio.class,d.getVigente()).getRegistro().equals(banco.buscar(Grupo.class,d.getGrupo()).getRegistroVigente()),"O registro de viagem mudou; revise as despesas.");
    }
    void validarValor(Long id,Long pagador,Long recebedor,long valor){
        exigir(!pagador.equals(recebedor) && valor>0,"Pagador, destinatário ou valor inválidos.");Map<Long,Long> s=saldos(id);
        exigir(valor<=-s.getOrDefault(pagador,0L) && valor<=s.getOrDefault(recebedor,0L),"Valor supera a dívida ou o crédito atual.");
    }
    public void registrarAcerto(Long usuario,Long id,Long recebedor,long valor){
        Demonstrativo d=banco.buscar(Demonstrativo.class,id);fluxoAnterior(d);aprovado(d);validarValor(id,usuario,recebedor,valor);
        Acerto a=new Acerto();a.setDemonstrativo(id);a.setVersao(d.getVigente());a.setPagador(usuario);a.setRecebedor(recebedor);a.setCentavos(valor);a.setEstado("PENDENTE");a.setPrazo(agora().plusHours(48));banco.salvar(a);
    }
    public void decidirAcerto(Long usuario,Long id,String acao){
        Acerto a=banco.buscar(Acerto.class,id);Demonstrativo d=banco.buscar(Demonstrativo.class,a.getDemonstrativo());fluxoAnterior(d);
        if(acao.equals("cancelar")){dono(usuario,a.getPagador());exigir(a.getEstado().equals("PENDENTE"),"Acerto não está pendente.");a.setEstado("CANCELADO");}
        else if(acao.equals("confirmar") || acao.equals("rejeitar")){
            dono(usuario,a.getRecebedor());exigir(a.getEstado().equals("PENDENTE") && !agora().isAfter(a.getPrazo()),"Acerto não está pendente ou expirou.");
            if(acao.equals("confirmar")){aprovado(d);exigir(Objects.equals(a.getVersao(),d.getVigente()),"A versão do demonstrativo mudou.");validarValor(d.getId(),a.getPagador(),a.getRecebedor(),a.getCentavos());a.setEstado("CONFIRMADO");}else a.setEstado("REJEITADO");
        }else if(acao.equals("pedir-estorno")){
            exigir(a.getEstado().equals("CONFIRMADO") && (usuario.equals(a.getPagador()) || usuario.equals(a.getRecebedor())),"Acerto não pode ser estornado por você.");exigir(a.getPediuEstorno()==null,"Já existe pedido de estorno.");a.setPediuEstorno(usuario);
        }else if(acao.equals("aceitar-estorno") || acao.equals("recusar-estorno")){
            exigir(a.getEstado().equals("CONFIRMADO") && a.getPediuEstorno()!=null && !a.getPediuEstorno().equals(usuario) && (usuario.equals(a.getPagador()) || usuario.equals(a.getRecebedor())),"A outra parte precisa responder ao estorno.");
            if(acao.equals("aceitar-estorno"))a.setEstado("ESTORNADO");a.setPediuEstorno(null);
        }else throw new IllegalArgumentException("Ação inválida.");
        banco.salvar(a);atualizarSituacao(d);registrar(usuario,"ACERTO","Acerto " + id + ": " + acao);
    }
    void atualizarSituacao(Demonstrativo d){
        if(d.getVigente()==null || d.getProposta()!=null || !Set.of("APROVADO","QUITADO").contains(d.getEstado()))return;
        boolean pendente=filtrar(Acerto.class,a -> a.getDemonstrativo().equals(d.getId()) && (Set.of("PENDENTE","EM_ANALISE").contains(a.getEstado()) || a.getPediuEstorno()!=null)).size()>0;
        d.setEstado(!pendente && saldos(d.getId()).values().stream().allMatch(v -> v==0) ? "QUITADO" : "APROVADO");banco.salvar(d);
    }
    public void pedirMediacao(Long usuario,Long id,String motivo){
        Demonstrativo d=banco.buscar(Demonstrativo.class,id);fluxoAnterior(d);exigir(envolvidos(id).contains(usuario),"Você não está envolvido.");
        exigir(d.getProposta()!=null && Set.of("PENDENTE","CONTESTADO").contains(d.getEstado()) && !agora().isBefore(d.getPrazo()),"Mediação é solicitada após 48 horas sem acordo.");
        d.setEstado("AGUARDANDO_MEDIACAO");d.setMediacao(texto(motivo,2000,"Motivo"));banco.salvar(d);
    }
    public void pedirMediacaoAcerto(Long usuario,Long acerto,String motivo,String comprovante){
        Acerto a=banco.buscar(Acerto.class,acerto);dono(usuario,a.getPagador());
        exigir(Set.of("EXPIRADO","REJEITADO").contains(a.getEstado()),"A mediação do pagamento exige acerto expirado ou rejeitado.");
        Demonstrativo d=banco.buscar(Demonstrativo.class,a.getDemonstrativo());fluxoAnterior(d);aprovado(d);
        d.setAcertoEmMediacao(acerto);d.setEstado("AGUARDANDO_MEDIACAO");
        d.setMediacao("Acerto " + acerto + ": " + texto(motivo,2000,"Motivo"));d.setComprovanteMediacao(texto(comprovante,2000,"Comprovante do pagamento"));banco.salvar(d);
    }
    public void responderMediacaoAcerto(Long usuario,Long id,boolean aceitar,String motivo){
        Demonstrativo d=banco.buscar(Demonstrativo.class,id);fluxoAnterior(d);
        exigir(d.getEstado().equals("MEDIACAO") && d.getAcertoEmMediacao()!=null && !agora().isAfter(d.getPrazo()),"Não há mediação de acerto no prazo.");
        Acerto a=banco.buscar(Acerto.class,d.getAcertoEmMediacao());votar("MEDIACAO_ACERTO",a.getId(),usuario,aceitar,motivo);
        if(unanimidade("MEDIACAO_ACERTO",a.getId())){
            validarValor(id,a.getPagador(),a.getRecebedor(),a.getCentavos());
            a.setEstado("PENDENTE");a.setVersao(d.getVigente());a.setPrazo(agora().plusHours(48));banco.salvar(a);
            d.setAcertoEmMediacao(null);d.setEstado("APROVADO");banco.salvar(d);
            registrar(usuario,"MEDIAÇÃO DE ACERTO","Acerto " + a.getId() + " reaberto por acordo. Recebedor ainda precisa confirmar.");
        }
    }
    public void mediar(Long usuario,Long id,String proposta){
        admin(usuario);Demonstrativo d=banco.buscar(Demonstrativo.class,id);fluxoAnterior(d);exigir(d.getEstado().equals("AGUARDANDO_MEDIACAO"),"Não existe pedido pendente.");
        exigir(!envolvidos(id).contains(usuario),"Outro administrador deve mediar este caso.");
        if(d.getAcertoEmMediacao()!=null){Acerto a=banco.buscar(Acerto.class,d.getAcertoEmMediacao());prepararVotos("MEDIACAO_ACERTO",a.getId(),Set.of(a.getPagador(),a.getRecebedor()));}
        d.setEstado("MEDIACAO");d.setMediacao(texto(proposta,2000,"Proposta fundamentada"));d.setPrazo(agora().plusHours(72));banco.salvar(d);
        registrar(usuario,"MEDIAÇÃO", "Demonstrativo " + id + ": " + proposta);
    }
    public void reabrir(Long usuario,Long id){
        Demonstrativo d=banco.buscar(Demonstrativo.class,id);fluxoAnterior(d);exigir(envolvidos(id).contains(usuario) && d.getEstado().equals("ARQUIVADO"),"Apenas envolvidos podem reabrir disputa arquivada.");
        if(d.getAcertoEmMediacao()!=null){d.setEstado("AGUARDANDO_MEDIACAO");banco.salvar(d);return;}
        exigir(d.getProposta()!=null,"Não há proposta para reabrir.");prepararVotos("RATEIO",d.getProposta(),envolvidos(id));d.setEstado("PENDENTE");d.setPrazo(agora().plusHours(48));banco.salvar(d);
    }
    @Override public void registroRevisado(Long grupo,Long registro){
        for(Demonstrativo d:filtrar(Demonstrativo.class,d -> d.getGrupo().equals(grupo))) {
            d.setEstado("REVISAO_NECESSARIA");banco.salvar(d);
            // A revisão da viagem apenas sinaliza a pendência. Valores e pagamentos ficam preservados.
        }
    }
    public void expirar(){
        for(Acerto a:banco.listar(Acerto.class))if(a.getEstado().equals("PENDENTE") && agora().isAfter(a.getPrazo())){a.setEstado("EXPIRADO");banco.salvar(a);atualizarSituacao(banco.buscar(Demonstrativo.class,a.getDemonstrativo()));}
        for(Demonstrativo d:banco.listar(Demonstrativo.class))if(d.getEstado().equals("MEDIACAO") && agora().isAfter(d.getPrazo())){d.setEstado("ARQUIVADO");banco.salvar(d);}
    }
}
