package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.Adiantamento;

@Entity
@Table(name="cc_adiantamento",uniqueConstraints=@UniqueConstraint(columnNames={"despesa","estudante"}))
public class AdiantamentoJpa {
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="despesa",insertable=false,updatable=false)
    private DespesaJpa despesaReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="estudante",insertable=false,updatable=false)
    private ContaJpa estudanteReferencia;

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    public Long despesa;
    public Long estudante;
    public long centavos;
    public Adiantamento dominio() {
        Adiantamento d = new Adiantamento();
        d.setId(id);
        d.setDespesa(despesa);
        d.setEstudante(estudante);
        d.setCentavos(centavos);
        return d;
    }
    public void copiar(Adiantamento d) {
        despesa = d.getDespesa();
        estudante = d.getEstudante();
        centavos = d.getCentavos();
    }
}
