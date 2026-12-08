package br.edu.cesar.comparticar.aplicacao;

import br.edu.cesar.comparticar.aplicacao.portas.*;
import br.edu.cesar.comparticar.dominio.entidades.*;
import java.time.Clock;
import java.util.*;
import static br.edu.cesar.comparticar.dominio.Regras.*;

public class Contas extends ServicoBase {
    private final Senhas senhas;
    public Contas(Repositorio banco, Clock relogio, Senhas senhas) { super(banco, relogio); this.senhas = senhas; }
    public Conta cadastrar(String nome, String email, String senha, String instituicao, String matricula, String comprovante) {
        Conta c = new Conta(); c.setNome(texto(nome, 100, "Nome"));
        c.setEmail(texto(email, 254, "E-mail").toLowerCase(Locale.ROOT));
        exigir(c.getEmail().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"), "E-mail inválido.");
        exigir(senha != null && senha.length() >= 8 && senha.length() <= 72, "A senha deve ter entre 8 e 72 caracteres.");
        c.setInstituicao(texto(instituicao, 100, "Instituição")); c.setMatricula(texto(matricula, 50, "Matrícula"));
        verificarUnicidade(c); c.setSenha(senhas.proteger(senha)); c.setAtiva(true); c.setPapel("ESTUDANTE");
        c.setComprovante(texto(comprovante, 2000, "Comprovação do vínculo")); c.setVinculo("PENDENTE"); banco.salvar(c);
        registrar(c.getId(), "CADASTRO", "Vínculo enviado para análise. Instituição: " + c.getInstituicao() + "; matrícula: " + c.getMatricula() + "; comprovante: " + c.getComprovante()); return c;
    }
    private void verificarUnicidade(Conta c) {
        for (Conta outra : banco.listar(Conta.class)) if (!Objects.equals(c.getId(), outra.getId())) {
            exigir(!outra.getEmail().equalsIgnoreCase(c.getEmail()), "E-mail já cadastrado. Recupere ou reative a conta existente.");
            exigir(!(outra.getInstituicao().equalsIgnoreCase(c.getInstituicao()) && outra.getMatricula().equalsIgnoreCase(c.getMatricula())), "Matrícula já cadastrada nesta instituição.");
        }
    }
    public void analisar(Long administrador, Long estudante, boolean aprovar, String motivo) {
        admin(administrador); Conta c = conta(estudante);
        exigir(c.getVinculo().equals("PENDENTE"), "Esta solicitação não está pendente.");
        c.setVinculo(aprovar ? "APROVADO" : "REJEITADO");
        c.setJustificativa(aprovar ? "Vínculo aprovado." : texto(motivo, 2000, "Justificativa")); banco.salvar(c);
        registrar(administrador, "ANÁLISE DE VÍNCULO", "Conta " + estudante + ": " + c.getVinculo() + ". " + c.getJustificativa());
    }
    private boolean emViagem(Long estudante) {
        return filtrar(Participacao.class, p -> p.getEstudante().equals(estudante) && p.getEstado().equals("CONFIRMADA")).stream().anyMatch(p -> {
            String e = banco.buscar(Grupo.class, p.getGrupo()).getEstado(); return Set.of("FORMACAO", "PRONTO", "EM_VIAGEM").contains(e);
        });
    }
    public void atualizar(Long usuario, String nome, String instituicao, String matricula, String comprovante) {
        Conta c = conta(usuario); c.setNome(texto(nome, 100, "Nome"));
        instituicao = texto(instituicao, 100, "Instituição"); matricula = texto(matricula, 50, "Matrícula");
        boolean mudou = !c.getInstituicao().equals(instituicao) || !c.getMatricula().equals(matricula) || !Objects.equals(c.getComprovante(),comprovante);
        exigir(!mudou || !emViagem(usuario), "Resolva as participações futuras ou em andamento antes de alterar os dados acadêmicos ou substituir o comprovante.");
        c.setInstituicao(instituicao); c.setMatricula(matricula); verificarUnicidade(c);
        if (mudou || !c.getVinculo().equals("APROVADO")) {
            c.setComprovante(texto(comprovante, 2000, "Comprovação")); c.setVinculo("PENDENTE"); c.setJustificativa("");
        }
        banco.salvar(c); registrar(usuario, "ATUALIZAÇÃO DE CONTA", "Dados atualizados; vínculo: " + c.getVinculo() + "; instituição: " + c.getInstituicao() + "; matrícula: " + c.getMatricula() + "; comprovante: " + c.getComprovante());
    }
    public void desativar(Long usuario) {
        exigir(!emViagem(usuario), "Há participação futura ou em andamento.");
        boolean pendente = banco.listar(Voto.class).stream().anyMatch(v -> {
            if (!v.getEstudante().equals(usuario) || !v.getEstado().equals("PENDENTE")) return false;
            if(v.getTipo().equals("REGISTRO")) return Set.of("PENDENTE", "CONTESTADO", "EM_ANALISE").contains(banco.buscar(RegistroViagem.class, v.getAlvo()).getEstado());
            return false;
        });
        exigir(!pendente, "Há confirmação de viagem pendente ou aguardando análise. Resolva o registro antes de desativar a conta.");
        for (Demonstrativo d : banco.listar(Demonstrativo.class)) {
            if (Set.of("QUITADO", "ARQUIVADO").contains(d.getEstado())) continue;
            Set<Long> envolvidos = new HashSet<>();
            for (VersaoRateio v : filtrar(VersaoRateio.class, v -> v.getDemonstrativo().equals(d.getId()))) {
                if(d.isAprovacaoAdministrativa())for(Presenca p:filtrar(Presenca.class,p->p.getRegistro().equals(v.getRegistro())&&p.getPresente()))envolvidos.add(p.getEstudante());
                for (Parcela p : filtrar(Parcela.class, p -> p.getVersao().equals(v.getId()))) envolvidos.add(p.getEstudante());
                for (Despesa desp : filtrar(Despesa.class, p -> p.getVersao().equals(v.getId())))
                    for (Adiantamento a : filtrar(Adiantamento.class, a -> a.getDespesa().equals(desp.getId()))) envolvidos.add(a.getEstudante());
            }
            exigir(!envolvidos.contains(usuario), "Há demonstrativo financeiro ativo. Resolva ou solicite mediação.");
        }
        Conta c = conta(usuario); c.setAtiva(false); banco.salvar(c); registrar(usuario, "DESATIVAÇÃO", "Histórico preservado.");
    }
    public void atualizarNomeAdministrador(Long usuario,String nome){admin(usuario);Conta c=conta(usuario);c.setNome(texto(nome,100,"Nome"));banco.salvar(c);registrar(usuario,"ATUALIZAÇÃO ADMINISTRATIVA","Nome da própria conta administrativa atualizado.");}
    public void reativar(Long usuario) { Conta c = conta(usuario); exigir(!c.getAtiva(),"Esta conta já está ativa."); c.setAtiva(true); banco.salvar(c); registrar(usuario, "REATIVAÇÃO", "Dados acadêmicos mantidos."); }
}
