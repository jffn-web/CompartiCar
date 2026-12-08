package br.edu.cesar.comparticar.aplicacao;
import br.edu.cesar.comparticar.aplicacao.portas.*;
import br.edu.cesar.comparticar.dominio.entidades.Conta;
import static br.edu.cesar.comparticar.dominio.Regras.exigir;

// Proxy de proteção: a consulta real só ocorre depois da autorização.
public class ComprovanteProtegido implements ConsultaComprovante {
    private final Repositorio banco;
    private final ConsultaComprovante consulta;
    public ComprovanteProtegido(Repositorio banco,ConsultaComprovante consulta){this.banco=banco;this.consulta=consulta;}
    public String consultar(Long solicitante,Long titular){
        Conta c=banco.buscar(Conta.class,solicitante);
        exigir(c.getAtiva() && (solicitante.equals(titular) || c.getPapel().equals("ADMIN")),"Comprovante restrito ao titular e ao administrador.");
        return consulta.consultar(solicitante,titular);
    }
}
