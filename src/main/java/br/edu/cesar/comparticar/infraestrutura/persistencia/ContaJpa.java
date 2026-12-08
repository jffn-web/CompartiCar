package br.edu.cesar.comparticar.infraestrutura.persistencia;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import br.edu.cesar.comparticar.dominio.entidades.Conta;

@Entity
@Table(name="cc_conta")
public class ContaJpa {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Version public long revisao;
    @Column(length=4000)
    public String nome;
    @Column(length=4000, unique=true)
    public String email;
    @Column(length=4000)
    public String senha;
    @Column(length=4000)
    public String instituicao;
    @Column(length=4000)
    public String matricula;
    @Column(length=4000)
    public String papel;
    @Column(length=4000)
    public String vinculo;
    @Column(length=4000)
    public String comprovante;
    @Column(length=4000)
    public String justificativa;
    public boolean ativa;
    public Conta dominio() {
        Conta d = new Conta();
        d.setId(id);
        d.setNome(nome);
        d.setEmail(email);
        d.setSenha(senha);
        d.setInstituicao(instituicao);
        d.setMatricula(matricula);
        d.setPapel(papel);
        d.setVinculo(vinculo);
        d.setComprovante(comprovante);
        d.setJustificativa(justificativa);
        d.setAtiva(ativa);
        return d;
    }
    public void copiar(Conta d) {
        nome = d.getNome();
        email = d.getEmail();
        senha = d.getSenha();
        instituicao = d.getInstituicao();
        matricula = d.getMatricula();
        papel = d.getPapel();
        vinculo = d.getVinculo();
        comprovante = d.getComprovante();
        justificativa = d.getJustificativa();
        ativa = d.getAtiva();
    }
}
