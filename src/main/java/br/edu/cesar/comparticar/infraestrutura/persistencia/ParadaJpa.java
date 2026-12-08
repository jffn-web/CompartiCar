package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.Parada;

@Entity
@Table(name="cc_parada",uniqueConstraints=@UniqueConstraint(columnNames={"grupo","ordem"}))
public class ParadaJpa {
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="grupo",insertable=false,updatable=false)
    private GrupoJpa grupoReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="ponto",insertable=false,updatable=false)
    private PontoJpa pontoReferencia;

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    public Long grupo;
    public int ordem;
    public Long ponto;
    public int metros;
    public int minutos;
    public Parada dominio() {
        Parada d = new Parada();
        d.setId(id);
        d.setGrupo(grupo);
        d.setOrdem(ordem);
        d.setPonto(ponto);
        d.setMetros(metros);
        d.setMinutos(minutos);
        return d;
    }
    public void copiar(Parada d) {
        grupo = d.getGrupo();
        ordem = d.getOrdem();
        ponto = d.getPonto();
        metros = d.getMetros();
        minutos = d.getMinutos();
    }
}
