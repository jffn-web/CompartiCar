package br.edu.cesar.comparticar.aplicacao;

import br.edu.cesar.comparticar.aplicacao.portas.Repositorio;
import br.edu.cesar.comparticar.dominio.entidades.*;
import java.time.Clock;
import java.util.*;
import static br.edu.cesar.comparticar.dominio.Regras.*;

/** Conversa privada: a permissão é conferida a cada leitura e envio. */
public class Conversas extends ServicoBase {
    public Conversas(Repositorio banco, Clock relogio) { super(banco,relogio); }
    public boolean podeLer(Long usuario, Long grupo) {
        Conta c=conta(usuario);
        return "ESTUDANTE".equals(c.getPapel()) && c.getAtiva() && "APROVADO".equals(c.getVinculo()) && participa(grupo,usuario);
    }
    public boolean podeEnviar(Long usuario, Long grupo) {
        if(!podeLer(usuario,grupo))return false;
        Grupo g=banco.buscar(Grupo.class,grupo);
        if(Set.of("CANCELADO","EXPIRADO").contains(g.getEstado()))return false;
        return !Set.of("FORMACAO","PRONTO").contains(g.getEstado()) || g.getLimite()==null || !agora().isAfter(g.getLimite());
    }
    public List<MensagemGrupo> ler(Long usuario, Long grupo, Long depois) {
        exigir(podeLer(usuario,grupo),"O chat é exclusivo dos participantes confirmados deste grupo.");
        var mensagens=filtrar(MensagemGrupo.class,m -> m.getGrupo().equals(grupo)).stream()
            .sorted(Comparator.comparing(MensagemGrupo::getId)).toList();
        if(depois!=null) return mensagens.stream().filter(m -> m.getId()>depois).limit(100).toList();
        return mensagens.subList(Math.max(0,mensagens.size()-100),mensagens.size());
    }
    public void enviar(Long usuario, Long grupo, String conteudo, String chave) {
        exigir(podeEnviar(usuario,grupo),"Entre no grupo para conversar. Grupos cancelados ou expirados ficam somente para leitura.");
        String mensagem=texto(conteudo,1000,"Mensagem");
        exigir(chave!=null && chave.matches("[a-f0-9-]{36}"),"Identificador de envio inválido. Atualize a página.");
        var anterior=filtrar(MensagemGrupo.class,m -> m.getGrupo().equals(grupo) && m.getAutor().equals(usuario) && m.getChave().equals(chave));
        if(!anterior.isEmpty()) { exigir(anterior.get(0).getConteudo().equals(mensagem),"Envio já utilizado por outra mensagem."); return; }
        MensagemGrupo m=new MensagemGrupo(); m.setGrupo(grupo); m.setAutor(usuario); m.setConteudo(mensagem);
        m.setChave(chave); m.setEnviada(agora()); banco.salvar(m);
    }
}
