package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.Checklist;

@Entity
@Table(name="cc_checklist")
public class ChecklistJpa {
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="dono",insertable=false,updatable=false)
    private ContaJpa donoReferencia;

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    public Long dono;
    @Column(length=4000)
    public String titulo;
    public Checklist dominio() {
        Checklist d = new Checklist();
        d.setId(id);
        d.setDono(dono);
        d.setTitulo(titulo);
        return d;
    }
    public void copiar(Checklist d) {
        dono = d.getDono();
        titulo = d.getTitulo();
    }
}
