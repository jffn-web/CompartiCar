package br.edu.cesar.comparticar.aplicacao;
import br.edu.cesar.comparticar.aplicacao.portas.*;
import br.edu.cesar.comparticar.dominio.entidades.Conta;
public class ComprovanteDoCadastro implements ConsultaComprovante {
    private final Repositorio banco;
    public ComprovanteDoCadastro(Repositorio banco){this.banco=banco;}
    public String consultar(Long solicitante,Long titular){return banco.buscar(Conta.class,titular).getComprovante();}
}
