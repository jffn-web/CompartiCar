package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.Manifestacao;

@Entity
@Table(name="cc_manifestacao")
public class ManifestacaoJpa {
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="registro",insertable=false,updatable=false)
    private RegistroViagemJpa registroReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="autor",insertable=false,updatable=false)
    private ContaJpa autorReferencia;

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    public Long registro;
    public Long autor;
    @Column(length=4000)
    public String texto;
    @Column(length=4000)
    public String evidencia;
    public LocalDateTime momento;
    public Manifestacao dominio() {
        Manifestacao d = new Manifestacao();
        d.setId(id);
        d.setRegistro(registro);
        d.setAutor(autor);
        d.setTexto(texto);
        d.setEvidencia(evidencia);
        d.setMomento(momento);
        return d;
    }
    public void copiar(Manifestacao d) {
        registro = d.getRegistro();
        autor = d.getAutor();
        texto = d.getTexto();
        evidencia = d.getEvidencia();
        momento = d.getMomento();
    }
}
