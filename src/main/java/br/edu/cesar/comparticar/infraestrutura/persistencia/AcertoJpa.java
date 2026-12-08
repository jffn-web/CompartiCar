package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.Acerto;

@Entity
@Table(name="cc_acerto")
public class AcertoJpa {
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="versao",insertable=false,updatable=false)
    private VersaoRateioJpa versaoReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="demonstrativo",insertable=false,updatable=false)
    private DemonstrativoJpa demonstrativoReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="pagador",insertable=false,updatable=false)
    private ContaJpa pagadorReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="recebedor",insertable=false,updatable=false)
    private ContaJpa recebedorReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="pediu_estorno",insertable=false,updatable=false)
    private ContaJpa pediuEstornoReferencia;

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    public Long versao;
    public Long demonstrativo;
    public Long pagador;
    public Long recebedor;
    public long centavos;
    @Column(length=4000)
    public String estado;
    public LocalDateTime prazo;
    @Column(name="pediu_estorno")
    public Long pediuEstorno;
    @Column(name="comprovante",length=4000) public String comprovante;
    @Column(name="administrador") public Long administrador;
    @Column(name="enviado_em") public LocalDateTime enviadoEm;
    @Column(name="analisado_em") public LocalDateTime analisadoEm;
    @Column(name="justificativa_analise",length=4000) public String justificativaAnalise;
    public Acerto dominio() {
        Acerto d = new Acerto();
        d.setId(id);
        d.setVersao(versao);
        d.setDemonstrativo(demonstrativo);
        d.setPagador(pagador);
        d.setRecebedor(recebedor);
        d.setCentavos(centavos);
        d.setEstado(estado);
        d.setPrazo(prazo);
        d.setPediuEstorno(pediuEstorno);
        d.setComprovante(comprovante);
        d.setAdministrador(administrador);
        d.setEnviadoEm(enviadoEm);
        d.setAnalisadoEm(analisadoEm);
        d.setJustificativaAnalise(justificativaAnalise);
        return d;
    }
    public void copiar(Acerto d) {
        comprovante=d.getComprovante();
        administrador=d.getAdministrador();
        enviadoEm=d.getEnviadoEm();
        analisadoEm=d.getAnalisadoEm();
        justificativaAnalise=d.getJustificativaAnalise();

        versao = d.getVersao();
        demonstrativo = d.getDemonstrativo();
        pagador = d.getPagador();
        recebedor = d.getRecebedor();
        centavos = d.getCentavos();
        estado = d.getEstado();
        prazo = d.getPrazo();
        pediuEstorno = d.getPediuEstorno();
    }
}
