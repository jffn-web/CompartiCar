package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.Presenca;

@Entity
@Table(name="cc_presenca",uniqueConstraints=@UniqueConstraint(columnNames={"registro","estudante"}))
public class PresencaJpa {
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="registro",insertable=false,updatable=false)
    private RegistroViagemJpa registroReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="estudante",insertable=false,updatable=false)
    private ContaJpa estudanteReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="destino",insertable=false,updatable=false)
    private PontoJpa destinoReferencia;

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    public Long registro;
    public Long estudante;
    public Long destino;
    public boolean presente;
    public Presenca dominio() {
        Presenca d = new Presenca();
        d.setId(id);
        d.setRegistro(registro);
        d.setEstudante(estudante);
        d.setDestino(destino);
        d.setPresente(presente);
        return d;
    }
    public void copiar(Presenca d) {
        registro = d.getRegistro();
        estudante = d.getEstudante();
        destino = d.getDestino();
        presente = d.getPresente();
    }
}
