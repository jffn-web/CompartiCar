package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.Intencao;

@Entity
@Table(name="cc_intencao")
public class IntencaoJpa {
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="estudante",insertable=false,updatable=false)
    private ContaJpa estudanteReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="origem",insertable=false,updatable=false)
    private PontoJpa origemReferencia;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="destino",insertable=false,updatable=false)
    private PontoJpa destinoReferencia;

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    public Long estudante;
    public Long origem;
    public Long destino;
    public LocalDateTime inicio;
    public LocalDateTime fim;
    public int desvioMetros;
    @Column(length=4000)
    public String estado;
    public Intencao dominio() {
        Intencao d = new Intencao();
        d.setId(id);
        d.setEstudante(estudante);
        d.setOrigem(origem);
        d.setDestino(destino);
        d.setInicio(inicio);
        d.setFim(fim);
        d.setDesvioMetros(desvioMetros);
        d.setEstado(estado);
        return d;
    }
    public void copiar(Intencao d) {
        estudante = d.getEstudante();
        origem = d.getOrigem();
        destino = d.getDestino();
        inicio = d.getInicio();
        fim = d.getFim();
        desvioMetros = d.getDesvioMetros();
        estado = d.getEstado();
    }
}
