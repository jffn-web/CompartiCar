package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.Favorito;

@Entity
@Table(name="cc_favorito")
public class FavoritoJpa {
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="dono",insertable=false,updatable=false)
    private ContaJpa donoReferencia;

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    public Long dono;
    public Long ponto;
    @Column(length=4000)
    public String nome;
    @Column(length=4000)
    public String endereco;
    @Column(length=4000)
    public String latitude;
    @Column(length=4000)
    public String longitude;
    public Favorito dominio() {
        Favorito d = new Favorito();
        d.setId(id);
        d.setDono(dono);
        d.setPonto(ponto);
        d.setNome(nome);
        d.setEndereco(endereco);
        d.setLatitude(latitude);
        d.setLongitude(longitude);
        return d;
    }
    public void copiar(Favorito d) {
        dono = d.getDono();
        ponto = d.getPonto();
        nome = d.getNome();
        endereco = d.getEndereco();
        latitude = d.getLatitude();
        longitude = d.getLongitude();
    }
}
