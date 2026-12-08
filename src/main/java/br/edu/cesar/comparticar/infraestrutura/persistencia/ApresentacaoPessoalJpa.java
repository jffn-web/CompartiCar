package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import br.edu.cesar.comparticar.dominio.entidades.ApresentacaoPessoal;

@Entity @Table(name="cc_apresentacao_pessoal",uniqueConstraints=@UniqueConstraint(columnNames="dono"))
public class ApresentacaoPessoalJpa {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Version public long revisao;
    @Column(nullable=false) public Long dono;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="dono",insertable=false,updatable=false) private ContaJpa conta;
    @Column(length=100,nullable=false) public String curso;
    @Column(length=20,nullable=false) public String turno;
    @Column(length=300,nullable=false) public String sobre;
    public ApresentacaoPessoal dominio(){var p=new ApresentacaoPessoal();p.setId(id);p.setDono(dono);p.setCurso(curso);p.setTurno(turno);p.setSobre(sobre);return p;}
    public void copiar(ApresentacaoPessoal p){dono=p.getDono();curso=p.getCurso();turno=p.getTurno();sobre=p.getSobre();}
}
