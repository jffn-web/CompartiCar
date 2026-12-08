package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.Parcela;

@Entity
@Table(name="cc_parcela",uniqueConstraints=@UniqueConstraint(columnNames={"versao","estudante"}))
public class ParcelaJpa {
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="versao",insertable=false,updatable=false)
    private VersaoRateioJpa versaoReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="estudante",insertable=false,updatable=false)
    private ContaJpa estudanteReferencia;

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    public Long versao;
    public Long estudante;
    public long centavos;
    public Parcela dominio() {
        Parcela d = new Parcela();
        d.setId(id);
        d.setVersao(versao);
        d.setEstudante(estudante);
        d.setCentavos(centavos);
        return d;
    }
    public void copiar(Parcela d) {
        versao = d.getVersao();
        estudante = d.getEstudante();
        centavos = d.getCentavos();
    }
}
