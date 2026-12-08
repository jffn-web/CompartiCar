package br.edu.cesar.comparticar.dominio.entidades;
public class Anexo extends Entidade {
    private Long dono; private String nome; private String arquivo;
    public Long getDono(){return dono;} public void setDono(Long dono){this.dono=dono;}
    public String getNome(){return nome;} public void setNome(String nome){this.nome=nome;}
    public String getArquivo(){return arquivo;} public void setArquivo(String arquivo){this.arquivo=arquivo;}
}
