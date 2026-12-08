package br.edu.cesar.comparticar.infraestrutura.persistencia;
import jakarta.persistence.*;
import br.edu.cesar.comparticar.dominio.entidades.Anexo;
@Entity @Table(name="cc_anexo")
public class AnexoJpa {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public Long dono; public String nome; public String arquivo;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="dono",insertable=false,updatable=false) private ContaJpa donoReferencia;
    public Anexo dominio(){Anexo a=new Anexo();a.setId(id);a.setDono(dono);a.setNome(nome);a.setArquivo(arquivo);return a;}
    public void copiar(Anexo a){dono=a.getDono();nome=a.getNome();arquivo=a.getArquivo();}
}
