package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.Aviso;

@Entity
@Table(name="cc_aviso")
public class AvisoJpa {
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="autor",insertable=false,updatable=false)
    private ContaJpa autorReferencia;

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    public Long autor;
    @Column(length=4000)
    public String titulo;
    @Column(length=4000)
    public String conteudo;
    public boolean publicado;
    public Aviso dominio() {
        Aviso d = new Aviso();
        d.setId(id);
        d.setAutor(autor);
        d.setTitulo(titulo);
        d.setConteudo(conteudo);
        d.setPublicado(publicado);
        return d;
    }
    public void copiar(Aviso d) {
        autor = d.getAutor();
        titulo = d.getTitulo();
        conteudo = d.getConteudo();
        publicado = d.getPublicado();
    }
}
