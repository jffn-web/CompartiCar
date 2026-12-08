package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.Demonstrativo;

@Entity
@Table(name="cc_demonstrativo",uniqueConstraints=@UniqueConstraint(columnNames={"grupo"}))
public class DemonstrativoJpa {
    @Column(name="acerto_em_mediacao")
    public Long acertoEmMediacao;
    @Column(length=4000) public String comprovanteMediacao;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="acerto_em_mediacao",insertable=false,updatable=false) private AcertoJpa acertoReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="grupo",insertable=false,updatable=false)
    private GrupoJpa grupoReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="vigente",insertable=false,updatable=false)
    private VersaoRateioJpa vigenteReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="proposta",insertable=false,updatable=false)
    private VersaoRateioJpa propostaReferencia;

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    public Long grupo;
    public Long vigente;
    public Long proposta;
    @Column(length=4000)
    public String estado;
    public LocalDateTime prazo;
    @Column(length=4000)
    public String mediacao;
    @Column(name="aprovacao_administrativa") public Boolean aprovacaoAdministrativa;
    public Demonstrativo dominio() {
        Demonstrativo d = new Demonstrativo();
        d.setId(id);d.setAcertoEmMediacao(acertoEmMediacao);d.setComprovanteMediacao(comprovanteMediacao);
        d.setGrupo(grupo);
        d.setVigente(vigente);
        d.setProposta(proposta);
        d.setEstado(estado);
        d.setPrazo(prazo);
        d.setMediacao(mediacao);
        d.setAprovacaoAdministrativa(aprovacaoAdministrativa);
        return d;
    }
    public void copiar(Demonstrativo d) {
        aprovacaoAdministrativa=d.getAprovacaoAdministrativa();

        acertoEmMediacao=d.getAcertoEmMediacao();comprovanteMediacao=d.getComprovanteMediacao();
        grupo = d.getGrupo();
        vigente = d.getVigente();
        proposta = d.getProposta();
        estado = d.getEstado();
        prazo = d.getPrazo();
        mediacao = d.getMediacao();
    }
}
