package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.Historico;

@Entity
@Table(name="cc_historico")
public class HistoricoJpa {
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="autor",insertable=false,updatable=false)
    private ContaJpa autorReferencia;

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    public Long autor;
    @Column(length=4000)
    public String acao;
    @Column(length=4000)
    public String detalhes;
    public LocalDateTime momento;
    public Historico dominio() {
        Historico d = new Historico();
        d.setId(id);
        d.setAutor(autor);
        d.setAcao(acao);
        d.setDetalhes(detalhes);
        d.setMomento(momento);
        return d;
    }
    public void copiar(Historico d) {
        autor = d.getAutor();
        acao = d.getAcao();
        detalhes = d.getDetalhes();
        momento = d.getMomento();
    }
}
