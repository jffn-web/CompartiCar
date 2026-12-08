package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.VersaoRateio;

@Entity
@Table(name="cc_versaorateio",uniqueConstraints=@UniqueConstraint(columnNames={"demonstrativo","numero"}))
public class VersaoRateioJpa {
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="demonstrativo",insertable=false,updatable=false)
    private DemonstrativoJpa demonstrativoReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="registro",insertable=false,updatable=false)
    private RegistroViagemJpa registroReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="autor",insertable=false,updatable=false)
    private ContaJpa autorReferencia;

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    public Long demonstrativo;
    public Long registro;
    public int numero;
    @Column(length=4000)
    public String motivo;
    public Long autor;
    @Column(name="administrador") public Long administrador;
    @Column(name="analisada_em") public LocalDateTime analisadaEm;
    @Column(name="resultado_analise",length=4000) public String resultadoAnalise;
    @Column(name="justificativa_analise",length=4000) public String justificativaAnalise;
    public VersaoRateio dominio() {
        VersaoRateio d = new VersaoRateio();
        d.setId(id);
        d.setDemonstrativo(demonstrativo);
        d.setRegistro(registro);
        d.setNumero(numero);
        d.setMotivo(motivo);
        d.setAutor(autor);
        d.setAdministrador(administrador);
        d.setAnalisadaEm(analisadaEm);
        d.setResultadoAnalise(resultadoAnalise);
        d.setJustificativaAnalise(justificativaAnalise);
        return d;
    }
    public void copiar(VersaoRateio d) {
        administrador=d.getAdministrador();
        analisadaEm=d.getAnalisadaEm();
        resultadoAnalise=d.getResultadoAnalise();
        justificativaAnalise=d.getJustificativaAnalise();

        demonstrativo = d.getDemonstrativo();
        registro = d.getRegistro();
        numero = d.getNumero();
        motivo = d.getMotivo();
        autor = d.getAutor();
    }
}
