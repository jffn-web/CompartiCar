package br.edu.cesar.comparticar.dominio.entidades;

import java.time.LocalDateTime;

public class Conta extends Entidade {
    private String nome = "";
    private String email = "";
    private String senha = "";
    private String instituicao = "";
    private String matricula = "";
    private String papel = "";
    private String vinculo = "";
    private String comprovante = "";
    private String justificativa = "";
    private boolean ativa;
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    public String getInstituicao() { return instituicao; }
    public void setInstituicao(String instituicao) { this.instituicao = instituicao; }
    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }
    public String getPapel() { return papel; }
    public void setPapel(String papel) { this.papel = papel; }
    public String getVinculo() { return vinculo; }
    public void setVinculo(String vinculo) { this.vinculo = vinculo; }
    public String getComprovante() { return comprovante; }
    public void setComprovante(String comprovante) { this.comprovante = comprovante; }
    public String getJustificativa() { return justificativa; }
    public void setJustificativa(String justificativa) { this.justificativa = justificativa; }
    public boolean getAtiva() { return ativa; }
    public void setAtiva(boolean ativa) { this.ativa = ativa; }
}
