package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.RegistroViagem;

@Entity
@Table(name="cc_registroviagem",uniqueConstraints=@UniqueConstraint(columnNames={"grupo","versao"}))
public class RegistroViagemJpa {
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="grupo",insertable=false,updatable=false)
    private GrupoJpa grupoReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="anterior",insertable=false,updatable=false)
    private RegistroViagemJpa anteriorReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="autor",insertable=false,updatable=false)
    private ContaJpa autorReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="administrador",insertable=false,updatable=false)
    private ContaJpa administradorReferencia;

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    public Long grupo;
    public int versao;
    @Column(length=4000)
    public String estado;
    public boolean realizada;
    public LocalDateTime prazo;
    public Long anterior;
    public Long autor;
    @Column(length=4000)
    public String motivo;
    public Long administrador;
    @Column(length=4000)
    public String decisao;
    @Column(length=4000)
    public String evidencia;
    public RegistroViagem dominio() {
        RegistroViagem d = new RegistroViagem();
        d.setId(id);
        d.setGrupo(grupo);
        d.setVersao(versao);
        d.setEstado(estado);
        d.setRealizada(realizada);
        d.setPrazo(prazo);
        d.setAnterior(anterior);
        d.setAutor(autor);
        d.setMotivo(motivo);
        d.setAdministrador(administrador);
        d.setDecisao(decisao);
        d.setEvidencia(evidencia);
        return d;
    }
    public void copiar(RegistroViagem d) {
        grupo = d.getGrupo();
        versao = d.getVersao();
        estado = d.getEstado();
        realizada = d.getRealizada();
        prazo = d.getPrazo();
        anterior = d.getAnterior();
        autor = d.getAutor();
        motivo = d.getMotivo();
        administrador = d.getAdministrador();
        decisao = d.getDecisao();
        evidencia = d.getEvidencia();
    }
}
