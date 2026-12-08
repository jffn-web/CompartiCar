package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.Grupo;

@Entity
@Table(name="cc_grupo")
public class GrupoJpa {
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="responsavel",insertable=false,updatable=false)
    private ContaJpa responsavelReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="registro_vigente",insertable=false,updatable=false)
    private RegistroViagemJpa registroVigenteReferencia;

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    public Long responsavel;
    public int capacidade;
    @Column(length=4000)
    public String estado;
    @Column(length=4000)
    public String metodo;
    public int versaoPlano;
    public LocalDateTime saida;
    public LocalDateTime limite;
    @Column(name="registro_vigente")
    public Long registroVigente;
    @Column(name="origem_combinada") public Long origemCombinada;
    @Column(name="destino_combinado") public Long destinoCombinado;
    @Column(name="duracao_estimada_minutos") public Integer duracaoEstimadaMinutos;
    @Column(name="rota_automatica") public Boolean rotaAutomatica;
    @Column(name="referencia_proximidade") public Long referenciaProximidade;
    @Column(name="modo_embarque") public String modoEmbarque;
    public Grupo dominio() {
        Grupo d = new Grupo();
        d.setId(id);
        d.setResponsavel(responsavel);
        d.setCapacidade(capacidade);
        d.setEstado(estado);
        d.setMetodo(metodo);
        d.setVersaoPlano(versaoPlano);
        d.setSaida(saida);
        d.setLimite(limite);
        d.setRegistroVigente(registroVigente);
        d.setOrigemCombinada(origemCombinada);
        d.setDestinoCombinado(destinoCombinado);
        d.setDuracaoEstimadaMinutos(duracaoEstimadaMinutos);
        d.setRotaAutomatica(rotaAutomatica);d.setReferenciaProximidade(referenciaProximidade);d.setModoEmbarque(modoEmbarque);
        return d;
    }
    public void copiar(Grupo d) {
        rotaAutomatica=d.getRotaAutomatica();referenciaProximidade=d.getReferenciaProximidade();modoEmbarque=d.getModoEmbarque();
        responsavel = d.getResponsavel();
        capacidade = d.getCapacidade();
        estado = d.getEstado();
        metodo = d.getMetodo();
        versaoPlano = d.getVersaoPlano();
        saida = d.getSaida();
        limite = d.getLimite();
        registroVigente = d.getRegistroVigente();
        origemCombinada=d.getOrigemCombinada();
        destinoCombinado=d.getDestinoCombinado();
        duracaoEstimadaMinutos=d.getDuracaoEstimadaMinutos();
    }
}
