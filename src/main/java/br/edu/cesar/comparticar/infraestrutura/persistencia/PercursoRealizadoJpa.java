package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.PercursoRealizado;

@Entity
@Table(name="cc_percursorealizado",uniqueConstraints=@UniqueConstraint(columnNames={"registro","ordem"}))
public class PercursoRealizadoJpa {
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="registro",insertable=false,updatable=false)
    private RegistroViagemJpa registroReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="ponto",insertable=false,updatable=false)
    private PontoJpa pontoReferencia;

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    public Long registro;
    public int ordem;
    public Long ponto;
    public int metros;
    public int minutos;
    public PercursoRealizado dominio() {
        PercursoRealizado d = new PercursoRealizado();
        d.setId(id);
        d.setRegistro(registro);
        d.setOrdem(ordem);
        d.setPonto(ponto);
        d.setMetros(metros);
        d.setMinutos(minutos);
        return d;
    }
    public void copiar(PercursoRealizado d) {
        registro = d.getRegistro();
        ordem = d.getOrdem();
        ponto = d.getPonto();
        metros = d.getMetros();
        minutos = d.getMinutos();
    }
}
