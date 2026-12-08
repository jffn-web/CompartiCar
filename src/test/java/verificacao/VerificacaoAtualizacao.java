package verificacao;

/** Executa as ações/assertivas dos cenários novos sem afirmar execução do motor Cucumber. */
public class VerificacaoAtualizacao {
    public static void main(String[] args) {
        int total=0;
        for(String perfil:new String[]{"confirmado","responsavel","solicitante","visitante","administrador","saiu","inativo"}) {
            var c=new CenariosAtualizacao();c.prepararChat(perfil);c.consultar();
            c.consultaResultado(perfil.equals("confirmado")||perfil.equals("responsavel")?"permitida":"recusada");total++;
        }
        var c=new CenariosAtualizacao();c.prepararChat("solicitante");c.mudarParticipacao("CONFIRMADA");c.lerEnviar();
        c.mudarParticipacao("SAIU");c.negarAmbos();c.historicoPreservado();total++;
        for(String tipo:new String[]{"so espacos","mil letras","mil e uma"}) {
            c=new CenariosAtualizacao();c.prepararChat("confirmado");c.enviar(tipo);c.envioResultado(tipo.equals("mil letras")?"permitido":"recusado");total++;
        }
        c=new CenariosAtualizacao();c.prepararChat("confirmado");c.enviar("texto literal");c.envioResultado("permitido");c.autoria();total++;
        c=new CenariosAtualizacao();c.prepararChat("confirmado");c.repetir();c.unica();c.reutilizar();c.envioResultado("recusado");total++;
        for(String estado:new String[]{"CANCELADO","EXPIRADO","PRAZO_ESGOTADO","ENCERRADO"}) {
            c=new CenariosAtualizacao();c.prepararChat("confirmado");c.situacao(estado);c.enviar("normal");
            c.envioResultado(estado.equals("ENCERRADO")?"permitido":"recusado");c.consultar();c.consultaResultado("permitida");total++;
        }
        c=new CenariosAtualizacao();c.prepararFavorito(true);c.usarFavorito();c.pontoCorreto();c.negarFavoritoAlheio();total++;
        c=new CenariosAtualizacao();c.prepararFavorito(false);c.usarFavorito();c.enderecoMantido();total++;
        c=new CenariosAtualizacao();c.prepararAvaliacao();c.avaliarConsulta();c.unicoCompanheiro();total++;
        c=new CenariosAtualizacao();c.prepararConta();c.trocarComprovante();c.contaPendente();total++;
        System.out.println(total+" casos novos passaram no núcleo (sem executar o motor Cucumber).");
    }
}
