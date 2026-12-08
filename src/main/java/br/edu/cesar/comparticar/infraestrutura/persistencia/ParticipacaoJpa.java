package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.Participacao;

@Entity
@Table(name="cc_participacao",uniqueConstraints=@UniqueConstraint(columnNames={"grupo","estudante"}))
public class ParticipacaoJpa {
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="grupo",insertable=false,updatable=false)
    private GrupoJpa grupoReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="estudante",insertable=false,updatable=false)
    private ContaJpa estudanteReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="intencao",insertable=false,updatable=false)
    private IntencaoJpa intencaoReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="origem",insertable=false,updatable=false)
    private PontoJpa origemReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="destino",insertable=false,updatable=false)
    private PontoJpa destinoReferencia;

    public Long origem;
    @Column(name="ordem_embarque") public Integer ordemEmbarque;
    public Long destino;
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    public Long grupo;
    public Long estudante;
    public Long intencao;
    @Column(length=4000)
    public String estado;
    public int aprovouVersao;
    public LocalDateTime chegada;
    public boolean noPlanoIniciado;
    public Participacao dominio() {
        Participacao d = new Participacao();
        d.setId(id);
        d.setOrigem(origem);
        d.setOrdemEmbarque(ordemEmbarque);
        d.setDestino(destino);
        d.setGrupo(grupo);
        d.setEstudante(estudante);
        d.setIntencao(intencao);
        d.setEstado(estado);
        d.setAprovouVersao(aprovouVersao);
        d.setChegada(chegada);
        d.setNoPlanoIniciado(noPlanoIniciado);
        return d;
    }
    public void copiar(Participacao d) {
        origem=d.getOrigem();
        ordemEmbarque=d.getOrdemEmbarque();
        destino=d.getDestino();
        grupo = d.getGrupo();
        estudante = d.getEstudante();
        intencao = d.getIntencao();
        estado = d.getEstado();
        aprovouVersao = d.getAprovouVersao();
        chegada = d.getChegada();
        noPlanoIniciado = d.getNoPlanoIniciado();
    }
}
