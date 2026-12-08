package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.Despesa;

@Entity
@Table(name="cc_despesa",uniqueConstraints=@UniqueConstraint(columnNames={"versao","requisicao"}))
public class DespesaJpa {
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="versao",insertable=false,updatable=false)
    private VersaoRateioJpa versaoReferencia;

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    public Long versao;
    @Column(length=4000)
    public String descricao;
    public long centavos;
    @Column(length=4000)
    public String comprovante;
    @Column(length=4000)
    public String requisicao;
    public Despesa dominio() {
        Despesa d = new Despesa();
        d.setId(id);
        d.setVersao(versao);
        d.setDescricao(descricao);
        d.setCentavos(centavos);
        d.setComprovante(comprovante);
        d.setRequisicao(requisicao);
        return d;
    }
    public void copiar(Despesa d) {
        versao = d.getVersao();
        descricao = d.getDescricao();
        centavos = d.getCentavos();
        comprovante = d.getComprovante();
        requisicao = d.getRequisicao();
    }
}
