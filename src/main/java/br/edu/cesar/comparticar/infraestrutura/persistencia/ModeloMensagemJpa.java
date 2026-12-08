package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.ModeloMensagem;

@Entity
@Table(name="cc_modelomensagem")
public class ModeloMensagemJpa {
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="dono",insertable=false,updatable=false)
    private ContaJpa donoReferencia;

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    public Long dono;
    @Column(length=4000)
    public String titulo;
    @Column(length=4000)
    public String conteudo;
    public ModeloMensagem dominio() {
        ModeloMensagem d = new ModeloMensagem();
        d.setId(id);
        d.setDono(dono);
        d.setTitulo(titulo);
        d.setConteudo(conteudo);
        return d;
    }
    public void copiar(ModeloMensagem d) {
        dono = d.getDono();
        titulo = d.getTitulo();
        conteudo = d.getConteudo();
    }
}
