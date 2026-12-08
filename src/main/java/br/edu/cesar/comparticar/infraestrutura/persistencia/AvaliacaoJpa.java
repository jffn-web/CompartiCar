package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.Avaliacao;

@Entity
@Table(name="cc_avaliacao",uniqueConstraints=@UniqueConstraint(columnNames={"grupo","autor","avaliado"}))
public class AvaliacaoJpa {
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="grupo",insertable=false,updatable=false)
    private GrupoJpa grupoReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="autor",insertable=false,updatable=false)
    private ContaJpa autorReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="avaliado",insertable=false,updatable=false)
    private ContaJpa avaliadoReferencia;

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    public Long grupo;
    public Long autor;
    public Long avaliado;
    public int nota;
    @Column(length=4000)
    public String comentario;
    public Avaliacao dominio() {
        Avaliacao d = new Avaliacao();
        d.setId(id);
        d.setGrupo(grupo);
        d.setAutor(autor);
        d.setAvaliado(avaliado);
        d.setNota(nota);
        d.setComentario(comentario);
        return d;
    }
    public void copiar(Avaliacao d) {
        grupo = d.getGrupo();
        autor = d.getAutor();
        avaliado = d.getAvaliado();
        nota = d.getNota();
        comentario = d.getComentario();
    }
}
