package br.edu.cesar.comparticar.dominio.entidades;

/** Apresentação opcional do estudante; separada do vínculo e das avaliações. */
public class ApresentacaoPessoal extends Entidade {
    private Long dono;
    private String curso="",turno="",sobre="";
    public Long getDono(){return dono;} public void setDono(Long valor){dono=valor;}
    public String getCurso(){return curso;} public void setCurso(String valor){curso=valor==null?"":valor;}
    public String getTurno(){return turno;} public void setTurno(String valor){turno=valor==null?"":valor;}
    public String getSobre(){return sobre;} public void setSobre(String valor){sobre=valor==null?"":valor;}
}
