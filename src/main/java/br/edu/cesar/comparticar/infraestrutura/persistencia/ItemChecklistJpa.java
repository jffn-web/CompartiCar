package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.ItemChecklist;

@Entity
@Table(name="cc_itemchecklist")
public class ItemChecklistJpa {
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="checklist",insertable=false,updatable=false)
    private ChecklistJpa checklistReferencia;

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    public Long checklist;
    @Column(length=4000)
    public String descricao;
    public boolean concluido;
    public ItemChecklist dominio() {
        ItemChecklist d = new ItemChecklist();
        d.setId(id);
        d.setChecklist(checklist);
        d.setDescricao(descricao);
        d.setConcluido(concluido);
        return d;
    }
    public void copiar(ItemChecklist d) {
        checklist = d.getChecklist();
        descricao = d.getDescricao();
        concluido = d.getConcluido();
    }
}
