package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.Ponto;

@Entity
@Table(name="cc_ponto")
public class PontoJpa {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    @Column(length=4000)
    public String nome;
    public Double latitude;
    public Double longitude;
    public Ponto dominio() {
        Ponto d = new Ponto();
        d.setId(id);
        d.setNome(nome);
        d.setLatitude(latitude);d.setLongitude(longitude);
        return d;
    }
    public void copiar(Ponto d) {
        nome = d.getNome();
        latitude=d.getLatitude();longitude=d.getLongitude();
    }
}
