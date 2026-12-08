package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.Voto;

@Entity
@Table(name="cc_voto",uniqueConstraints=@UniqueConstraint(columnNames={"tipo","alvo","estudante"}))
public class VotoJpa {
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="estudante",insertable=false,updatable=false)
    private ContaJpa estudanteReferencia;

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    @Column(length=4000)
    public String tipo;
    public Long alvo;
    public Long estudante;
    @Column(length=4000)
    public String estado;
    @Column(length=4000)
    public String motivo;
    public Voto dominio() {
        Voto d = new Voto();
        d.setId(id);
        d.setTipo(tipo);
        d.setAlvo(alvo);
        d.setEstudante(estudante);
        d.setEstado(estado);
        d.setMotivo(motivo);
        return d;
    }
    public void copiar(Voto d) {
        tipo = d.getTipo();
        alvo = d.getAlvo();
        estudante = d.getEstudante();
        estado = d.getEstado();
        motivo = d.getMotivo();
    }
}
