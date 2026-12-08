package br.edu.cesar.comparticar.aplicacao;

import br.edu.cesar.comparticar.aplicacao.portas.Repositorio;
import br.edu.cesar.comparticar.dominio.entidades.*;
import java.time.*;
import java.util.*;
import java.util.function.Predicate;
import static br.edu.cesar.comparticar.dominio.Regras.*;

public abstract class ServicoBase {
    protected final Repositorio banco;
    protected final Clock relogio;
    protected ServicoBase(Repositorio banco, Clock relogio) { this.banco = banco; this.relogio = relogio; }
    public LocalDateTime agora() { return LocalDateTime.now(relogio); }
    protected <T extends Entidade> List<T> filtrar(Class<T> tipo, Predicate<T> regra) {
        return banco.listar(tipo).stream().filter(regra).toList();
    }
    public Conta conta(Long id) { return banco.buscar(Conta.class, id); }
    protected void ativa(Long id) { exigir(conta(id).getAtiva(), "Conta desativada."); }
    protected void aprovada(Long id) {
        ativa(id); exigir(conta(id).getVinculo().equals("APROVADO"), "O vínculo acadêmico precisa estar aprovado.");
    }
    protected void admin(Long id) { ativa(id); exigir(conta(id).getPapel().equals("ADMIN"), "Acesso exclusivo do administrador."); }
    protected void dono(Long usuario, Long dono) { exigir(Objects.equals(usuario, dono), "Esta ação pertence a outro usuário."); }
    protected void registrar(Long autor, String acao, String detalhes) {
        Historico h = new Historico(); h.setAutor(autor); h.setAcao(acao); h.setDetalhes(detalhes); h.setMomento(agora()); banco.salvar(h);
    }
    public List<Participacao> participantes(Long grupo) {
        return filtrar(Participacao.class, p -> p.getGrupo().equals(grupo) && p.getEstado().equals("CONFIRMADA"));
    }
    protected boolean participa(Long grupo, Long estudante) { return participantes(grupo).stream().anyMatch(p -> p.getEstudante().equals(estudante)); }
    protected Set<Long> efetivos(Long registro) {
        Set<Long> ids = new TreeSet<>();
        for (Presenca p : filtrar(Presenca.class, p -> p.getRegistro().equals(registro) && p.getPresente())) ids.add(p.getEstudante());
        return ids;
    }
    protected List<Voto> votos(String tipo, Long alvo) { return filtrar(Voto.class, v -> v.getTipo().equals(tipo) && v.getAlvo().equals(alvo)); }
    protected void prepararVotos(String tipo, Long alvo, Set<Long> pessoas) {
        for (Voto antigo : votos(tipo, alvo)) banco.excluir(Voto.class, antigo.getId());
        for (Long pessoa : pessoas) {
            Voto v = new Voto(); v.setTipo(tipo); v.setAlvo(alvo); v.setEstudante(pessoa); v.setEstado("PENDENTE"); banco.salvar(v);
        }
    }
    protected void votar(String tipo, Long alvo, Long pessoa, boolean aprovar, String motivo) {
        Voto voto = votos(tipo, alvo).stream().filter(v -> v.getEstudante().equals(pessoa)).findFirst().orElseThrow(() -> new IllegalArgumentException("Você não participa desta aprovação."));
        voto.setEstado(aprovar ? "APROVADO" : "CONTESTADO");
        voto.setMotivo(aprovar ? "" : texto(motivo, 2000, "Motivo")); banco.salvar(voto);
    }
    protected boolean unanimidade(String tipo, Long alvo) {
        List<Voto> votos = votos(tipo, alvo);
        return !votos.isEmpty() && votos.stream().allMatch(v -> v.getEstado().equals("APROVADO"));
    }
}
