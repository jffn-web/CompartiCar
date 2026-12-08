package br.edu.cesar.comparticar.aplicacao;

import br.edu.cesar.comparticar.aplicacao.portas.Repositorio;
import br.edu.cesar.comparticar.dominio.entidades.*;
import br.edu.cesar.comparticar.dominio.rateio.*;
import java.time.Clock;
import java.util.*;
import static br.edu.cesar.comparticar.dominio.Regras.*;

/** Corrida e reembolsos comprovados, com decisões administrativas e histórico imutável. */
public class Cobrancas extends ServicoBase {
    private final Financas financas;
    public Cobrancas(Repositorio banco,Clock clock,Financas financas){super(banco,clock);this.financas=financas;}
    public Long criar(Long usuario,Long grupo){
        Grupo g=banco.buscar(Grupo.class,grupo);dono(usuario,g.getResponsavel());
        Long id=financas.criar(usuario,grupo);Demonstrativo d=banco.buscar(Demonstrativo.class,id);
        d.setAprovacaoAdministrativa(true);d.setEstado("AGUARDANDO_COMPROVANTE");banco.salvar(d);return id;
    }
    public VersaoRateio versao(Demonstrativo d){
        Long id=d.getProposta()!=null?d.getProposta():d.getVigente();return id==null?null:banco.buscar(VersaoRateio.class,id);
    }
    public long total(Demonstrativo d){var v=versao(d);return v==null?0:filtrar(Despesa.class,e->e.getVersao().equals(v.getId())).stream().map(Despesa::getCentavos).reduce(0L,Math::addExact);}
    public String comprovante(Demonstrativo d){var v=versao(d);return v==null?"":filtrar(Despesa.class,e->e.getVersao().equals(v.getId())).stream().findFirst().map(Despesa::getComprovante).orElse("");}
    public void podeEnviarCorrida(Long usuario,Long id){
        ativa(usuario);Demonstrativo d=banco.buscar(Demonstrativo.class,id);Grupo g=banco.buscar(Grupo.class,d.getGrupo());dono(usuario,g.getResponsavel());
        exigir(!d.getEstado().equals("EM_ANALISE"),"O comprovante da corrida já está com o administrador. Aguarde a análise.");
        RegistroViagem r=financas.registro(g);exigir(efetivos(r.getId()).contains(usuario),"O responsável precisa ter participado da corrida.");
        exigir(filtrar(Acerto.class,a->a.getDemonstrativo().equals(id)&&Set.of("PENDENTE","EM_ANALISE").contains(a.getEstado())).isEmpty(),"Aguarde a análise dos pagamentos enviados antes de alterar a corrida.");
    }
    private String arquivoProprio(Long usuario,String referencia){
        exigir(referencia!=null&&referencia.matches("anexo:[1-9][0-9]*"),"Envie o arquivo do comprovante em PDF, PNG ou JPEG.");
        Anexo a=banco.buscar(Anexo.class,Long.valueOf(referencia.substring(6)));dono(usuario,a.getDono());return referencia;
    }
    public void enviarCorrida(Long usuario,Long id,long valor,String referencia,String observacao){
        podeEnviarCorrida(usuario,id);exigir(valor>0,"Informe o valor total pago pela corrida.");referencia=arquivoProprio(usuario,referencia);
        Demonstrativo d=banco.buscar(Demonstrativo.class,id);Grupo g=banco.buscar(Grupo.class,d.getGrupo());RegistroViagem r=financas.registro(g);
        VersaoRateio v=versao(d);
        Long anterior=v==null?null:v.getId();
        if(v==null || !filtrar(Despesa.class,e->e.getVersao().equals(anterior)).isEmpty()){
            v=new VersaoRateio();v.setDemonstrativo(id);v.setNumero(filtrar(VersaoRateio.class,x->x.getDemonstrativo().equals(id)).size()+1);
        }
        if(anterior!=null&&Objects.equals(v.getId(),anterior))for(Parcela p:filtrar(Parcela.class,p->p.getVersao().equals(anterior)))banco.excluir(Parcela.class,p.getId());
        v.setRegistro(r.getId());v.setAutor(usuario);v.setMotivo(observacao==null?"":observacao.trim());exigir(v.getMotivo().length()<=1000,"A observação deve ter até 1000 caracteres.");
        v.setResultadoAnalise("PENDENTE");banco.salvar(v);
        Despesa desp=new Despesa();desp.setVersao(v.getId());desp.setDescricao("Corrida compartilhada");desp.setCentavos(valor);desp.setComprovante(referencia);desp.setRequisicao(UUID.randomUUID().toString());banco.salvar(desp);
        Adiantamento a=new Adiantamento();a.setDespesa(desp.getId());a.setEstudante(usuario);a.setCentavos(valor);banco.salvar(a);
        var valores=new RateioIgualitario().calcular(valor,List.of(new TrechoRateio(r.getId(),0,new ArrayList<>(efetivos(r.getId())))));
        for(var e:valores.entrySet()){Parcela p=new Parcela();p.setVersao(v.getId());p.setEstudante(e.getKey());p.setCentavos(e.getValue());banco.salvar(p);}
        d.setAprovacaoAdministrativa(true);d.setProposta(v.getId());d.setEstado("EM_ANALISE");d.setPrazo(null);banco.salvar(d);
        registrar(usuario,"COMPROVANTE DA CORRIDA","Grupo "+g.getId()+": valor e divisão igualitária enviados ao administrador; versão "+v.getNumero()+".");
    }
    private void revisor(Long usuario,Demonstrativo d){admin(usuario);exigir(!financas.envolvidos(d.getId()).contains(usuario),"Outro administrador deve analisar uma viagem em que você participou.");}
    public void analisarCorrida(Long usuario,Long id,Long versao,boolean aprovar,String motivo){
        Demonstrativo d=banco.buscar(Demonstrativo.class,id);revisor(usuario,d);
        exigir(d.isAprovacaoAdministrativa()&&d.getEstado().equals("EM_ANALISE")&&Objects.equals(d.getProposta(),versao),"Esta análise já terminou ou o comprovante foi substituído. Atualize a página.");
        VersaoRateio v=banco.buscar(VersaoRateio.class,versao);exigir(v.getRegistro().equals(banco.buscar(Grupo.class,d.getGrupo()).getRegistroVigente()),"O registro da viagem mudou. O responsável precisa atualizar a cobrança.");
        exigir(!comprovante(d).isBlank(),"A corrida não possui comprovante.");
        v.setAdministrador(usuario);v.setAnalisadaEm(agora());v.setResultadoAnalise(aprovar?"APROVADO":"REJEITADO");v.setJustificativaAnalise(aprovar?"Comprovante e valor aprovados.":texto(motivo,1000,"Motivo da recusa"));banco.salvar(v);
        if(aprovar){d.setVigente(versao);d.setProposta(null);d.setEstado("APROVADO");banco.salvar(d);financas.atualizarSituacao(d);}
        else {d.setEstado("RECUSADO");banco.salvar(d);}
        registrar(usuario,"ANÁLISE DA CORRIDA","Grupo "+d.getGrupo()+", versão "+v.getNumero()+": "+v.getResultadoAnalise()+". "+v.getJustificativaAnalise());
    }
    public List<Compensador.Transferencia> pagamentosDe(Long usuario,Long id){
        return new Compensador().propor(financas.saldos(id)).stream().filter(t->t.pagador().equals(usuario)).toList();
    }
    public void podeEnviarPagamento(Long usuario,Long id){
        ativa(usuario);Demonstrativo d=banco.buscar(Demonstrativo.class,id);exigir(d.isAprovacaoAdministrativa(),"Esta viagem usa o histórico financeiro anterior.");financas.aprovado(d);
        exigir(financas.envolvidos(id).contains(usuario),"Você não participa desta cobrança.");
        exigir(filtrar(Acerto.class,a->a.getDemonstrativo().equals(id)&&a.getPagador().equals(usuario)&&a.getEstado().equals("EM_ANALISE")).isEmpty(),"Seu comprovante já aguarda análise. Nenhum valor foi descontado ainda.");
        exigir(!pagamentosDe(usuario,id).isEmpty(),"Você não possui valor a pagar nesta viagem.");
    }
    public void enviarPagamento(Long usuario,Long id,Long recebedor,long valor,String referencia){
        podeEnviarPagamento(usuario,id);referencia=arquivoProprio(usuario,referencia);
        exigir(pagamentosDe(usuario,id).stream().anyMatch(t->t.recebedor().equals(recebedor)&&t.centavos()==valor),"O valor a pagar mudou. Atualize a página antes de enviar.");
        financas.validarValor(id,usuario,recebedor,valor);Demonstrativo d=banco.buscar(Demonstrativo.class,id);
        Acerto a=new Acerto();a.setDemonstrativo(id);a.setVersao(d.getVigente());a.setPagador(usuario);a.setRecebedor(recebedor);a.setCentavos(valor);a.setComprovante(referencia);a.setEnviadoEm(agora());a.setEstado("EM_ANALISE");banco.salvar(a);
        registrar(usuario,"COMPROVANTE DE PAGAMENTO","Pagamento "+a.getId()+" enviado ao administrador. A dívida só diminui após aprovação.");
    }
    public void analisarPagamento(Long usuario,Long id,boolean aprovar,String motivo){
        Acerto a=banco.buscar(Acerto.class,id);Demonstrativo d=banco.buscar(Demonstrativo.class,a.getDemonstrativo());revisor(usuario,d);
        exigir(d.isAprovacaoAdministrativa()&&a.getEstado().equals("EM_ANALISE"),"Este comprovante já foi analisado. Atualize a página.");
        if(aprovar){financas.aprovado(d);exigir(Objects.equals(a.getVersao(),d.getVigente()),"O valor da viagem mudou; recuse o comprovante antigo para permitir novo envio.");financas.validarValor(d.getId(),a.getPagador(),a.getRecebedor(),a.getCentavos());}
        a.setAdministrador(usuario);a.setAnalisadoEm(agora());a.setEstado(aprovar?"CONFIRMADO":"REJEITADO");a.setJustificativaAnalise(aprovar?"Comprovante de pagamento aprovado.":texto(motivo,1000,"Motivo da recusa"));banco.salvar(a);
        financas.atualizarSituacao(d);registrar(usuario,"ANÁLISE DE PAGAMENTO","Pagamento "+id+": "+a.getEstado()+". "+a.getJustificativaAnalise());
    }
}
