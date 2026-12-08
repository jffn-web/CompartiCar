package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.Trecho;

@Entity
@Table(name="cc_trecho",uniqueConstraints=@UniqueConstraint(columnNames={"origem","destino"}))
public class TrechoJpa {
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="origem",insertable=false,updatable=false)
    private PontoJpa origemReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="destino",insertable=false,updatable=false)
    private PontoJpa destinoReferencia;

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    public Long origem;
    public Long destino;
    public int metros;
    public int minutos;
    public Trecho dominio() {
        Trecho d = new Trecho();
        d.setId(id);
        d.setOrigem(origem);
        d.setDestino(destino);
        d.setMetros(metros);
        d.setMinutos(minutos);
        return d;
    }
    public void copiar(Trecho d) {
        origem = d.getOrigem();
        destino = d.getDestino();
        metros = d.getMetros();
        minutos = d.getMinutos();
    }
}
