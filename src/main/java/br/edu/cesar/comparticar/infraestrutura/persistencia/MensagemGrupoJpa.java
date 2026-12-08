package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.MensagemGrupo;

@Entity
@Table(name="cc_mensagem_grupo", uniqueConstraints=@UniqueConstraint(columnNames={"grupo","autor","chave"}))
public class MensagemGrupoJpa {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Version public long revisao;
    public Long grupo;
    public Long autor;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="grupo",insertable=false,updatable=false)
    private GrupoJpa grupoReferencia;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="autor",insertable=false,updatable=false)
    private ContaJpa autorReferencia;
    @Column(length=1000,nullable=false) public String conteudo;
    @Column(length=36,nullable=false) public String chave;
    @Column(nullable=false) public LocalDateTime enviada;
    public MensagemGrupo dominio() {
        MensagemGrupo d=new MensagemGrupo(); d.setId(id); d.setGrupo(grupo); d.setAutor(autor);
        d.setConteudo(conteudo); d.setChave(chave); d.setEnviada(enviada); return d;
    }
    public void copiar(MensagemGrupo d) {
        grupo=d.getGrupo(); autor=d.getAutor(); conteudo=d.getConteudo(); chave=d.getChave(); enviada=d.getEnviada();
    }
}
