package br.edu.cesar.comparticar.apresentacao.web;

import br.edu.cesar.comparticar.dominio.entidades.*;
import java.time.LocalDateTime;
import java.util.*;

/** Orienta a interface. As autorizações e revalidações continuam nos serviços. */
public final class EstadoTelaGrupo {
    private EstadoTelaGrupo() { }

    public static Map<String, Object> montar(Conta usuario, Grupo grupo,
            List<Participacao> pessoas, List<Intencao> intencoes,
            List<RegistroViagem> registros, LocalDateTime agora) {
        Map<String, Object> tela = new HashMap<>();
        boolean responsavel = Objects.equals(usuario.getId(), grupo.getResponsavel());
        boolean contaAprovada = usuario.getAtiva() && "APROVADO".equals(usuario.getVinculo());
        boolean antesDaViagem = Set.of("FORMACAO", "PRONTO").contains(grupo.getEstado())
                && (grupo.getLimite() == null || !agora.isAfter(grupo.getLimite()));
        Participacao minha = pessoas.stream()
                .filter(p -> Objects.equals(p.getEstudante(), usuario.getId()))
                .findFirst().orElse(null);
        boolean confirmado = minha != null && "CONFIRMADA".equals(minha.getEstado());
        boolean solicitado = minha != null && "SOLICITADA".equals(minha.getEstado());
        boolean jaAprovou = confirmado && minha.getAprovouVersao() == grupo.getVersaoPlano();
        var confirmados = pessoas.stream().filter(p -> "CONFIRMADA".equals(p.getEstado())).toList();
        long faltamAprovar = confirmados.stream()
                .filter(p -> p.getAprovouVersao() != grupo.getVersaoPlano()).count();
        int vagas = Math.max(0, grupo.getCapacidade() - confirmados.size());
        var disponiveis = intencoes.stream()
                .filter(i -> Objects.equals(i.getEstudante(), usuario.getId()))
                .filter(i -> "ATIVA".equals(i.getEstado()) && i.getFim() != null && !i.getFim().isBefore(agora))
                .toList();
        boolean mostrarSolicitacao = antesDaViagem && contaAprovada && !responsavel
                && !confirmado && !solicitado && vagas > 0;
        boolean registroAberto = registros.stream()
                .anyMatch(r -> Set.of("PENDENTE", "CONTESTADO", "EM_ANALISE").contains(r.getEstado()));
        boolean podeCorrigir = grupo.getRegistroVigente() != null && !registroAberto
                && ((minha != null && minha.getNoPlanoIniciado()) || "ADMIN".equals(usuario.getPapel()));
        boolean primeiroRegistro = responsavel && grupo.getRegistroVigente() == null && !registroAberto
                && ("EM_VIAGEM".equals(grupo.getEstado()) || (antesDaViagem && "PRONTO".equals(grupo.getEstado())));
        boolean podeIniciar = responsavel && contaAprovada && antesDaViagem
                && "PRONTO".equals(grupo.getEstado()) && confirmados.size() >= 2
                && faltamAprovar == 0 && grupo.getSaida() != null && !agora.isBefore(grupo.getSaida());

        tela.put("grupoAberto", antesDaViagem);
        tela.put("souResponsavel", responsavel);
        tela.put("souConfirmado", confirmado);
        tela.put("solicitacaoPendente", solicitado);
        tela.put("jaAproveiPlano", jaAprovou);
        tela.put("mostrarSolicitacao", mostrarSolicitacao);
        tela.put("podeSolicitar", mostrarSolicitacao);
        tela.put("intencoesDisponiveis", disponiveis);
        tela.put("mostrarMinhaParticipacao", antesDaViagem && (confirmado || solicitado));
        tela.put("podeAprovar", antesDaViagem && contaAprovada && confirmado && !jaAprovou);
        tela.put("podeSair", antesDaViagem && !responsavel && (confirmado || solicitado));
        tela.put("podeGerenciar", antesDaViagem && responsavel);
        tela.put("podeReplanejar", responsavel && confirmado && contaAprovada
                && Set.of("FORMACAO", "PRONTO", "EXPIRADO").contains(grupo.getEstado()));
        tela.put("podeIniciar", podeIniciar);
        String motivoInicio=confirmados.size()<2 ? "Falta pelo menos mais uma pessoa aceita pelo líder."
            : faltamAprovar>0 ? "Faltam "+faltamAprovar+" confirmação(ões). Cada pessoa deve entrar na própria conta e confirmar os combinados."
            : grupo.getSaida()!=null && agora.isBefore(grupo.getSaida()) ? "Todos confirmaram. O início será liberado no horário combinado: "+grupo.getSaida().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM HH:mm"))+". Atualize a situação quando chegar a hora."
            : "Confira a situação e atualize a página.";
        tela.put("motivoInicio",motivoInicio);
        tela.put("podeTransferir", antesDaViagem && responsavel && confirmados.size() > 1);
        tela.put("podeRegistrar", primeiroRegistro || podeCorrigir);
        tela.put("podeInformarRealizacao", podeCorrigir || "EM_VIAGEM".equals(grupo.getEstado()));
        tela.put("podeCorrigirRegistro", podeCorrigir);
        tela.put("exibirRegistros", primeiroRegistro || podeCorrigir || !registros.isEmpty());
        tela.put("vagasDisponiveis", vagas);
        tela.put("totalConfirmados", confirmados.size());
        tela.put("faltamAprovar", faltamAprovar);
        tela.put("situacaoUsuario", responsavel ? "Você organiza este grupo e já ocupa uma vaga."
                : confirmado ? "Sua participação foi aceita."
                : solicitado ? "Sua solicitação aguarda a resposta do responsável."
                : "Você está apenas consultando este grupo; ainda não participa dele.");
        tela.put("situacaoGrupo", switch (grupo.getEstado()) {
            case "FORMACAO" -> "Em formação";
            case "PRONTO" -> "Plano aprovado";
            case "EM_VIAGEM" -> "Em viagem";
            case "AGUARDANDO_REGISTRO" -> "Aguardando confirmação do registro";
            case "ENCERRADO" -> "Encerrado";
            case "CANCELADO" -> "Cancelado";
            case "EXPIRADO" -> "Expirado";
            default -> grupo.getEstado();
        });
        String orientacao;
        if ("EXPIRADO".equals(grupo.getEstado()) || (Set.of("FORMACAO", "PRONTO").contains(grupo.getEstado()) && !antesDaViagem)) {
            orientacao = "O prazo de saída deste grupo terminou. Ele não aceita novas participações nem aprovações. Para remarcar, cada participante confirmado deve atualizar seu trajeto em Planejar viagem; depois, o responsável propõe um novo horário compatível abaixo. Todos precisarão aprovar o novo plano.";
        } else if ("CANCELADO".equals(grupo.getEstado())) {
            orientacao = "Este grupo foi cancelado. O histórico permanece disponível; planeje uma nova saída para viajar.";
        } else if (!antesDaViagem) {
            orientacao = "EM_VIAGEM".equals(grupo.getEstado())
                    ? "A viagem foi iniciada. Ao terminar, o responsável informa o percurso e as presenças para confirmação."
                    : "Consulte o histórico abaixo. Este grupo não está recebendo novas participações.";
        } else if (!contaAprovada) {
            orientacao = "Seu vínculo precisa estar aprovado para solicitar uma vaga ou aprovar o plano. Confira Minha conta.";
        } else if (solicitado) {
            orientacao = "Aguarde o responsável aceitar sua solicitação. Depois, confira e aprove a versão atual do percurso.";
        } else if (!confirmado) {
            orientacao = vagas == 0 ? "Todas as vagas estão ocupadas. Procure outro grupo."
                    : "Peça uma vaga informando seu embarque e disponibilidade. Sua intenção será criada automaticamente. Depois do aceite do líder, confirme os combinados da viagem.";
        } else if (confirmados.size() < 2) {
            orientacao = "Há apenas você no grupo. É preciso pelo menos mais uma pessoa confirmada e a aprovação de todos para iniciar. Não é necessário ocupar todas as vagas.";
        } else if (faltamAprovar > 0) {
            orientacao = "Faltam " + faltamAprovar + " aprovação(ões) da versão atual. Cada participante precisa entrar na própria conta e aprovar.";
        } else {
            orientacao = podeIniciar ? "O grupo está pronto. Você já pode iniciar a viagem."
                    : "O plano foi aprovado. O responsável poderá iniciar a viagem a partir do horário combinado. Atualize a página quando chegar a hora.";
        }
        tela.put("orientacaoGrupo", orientacao);
        return tela;
    }
}
