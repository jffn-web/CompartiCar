package br.edu.cesar.comparticar.aplicacao;

import br.edu.cesar.comparticar.aplicacao.portas.Repositorio;
import br.edu.cesar.comparticar.dominio.entidades.Entidade;
import java.util.Objects;
import static br.edu.cesar.comparticar.dominio.Regras.exigir;

// Template Method: o fluxo de salvar é fixo; cada cadastro define suas validações.
public abstract class CadastroPessoal<T extends Entidade> {
    protected final Repositorio banco;
    protected final Class<T> tipo;
    protected CadastroPessoal(Repositorio banco, Class<T> tipo) { this.banco = banco; this.tipo = tipo; }
    protected abstract Long dono(T objeto);
    protected abstract void validar(T objeto);
    public final T salvar(Long usuario, T objeto) {
        exigir(Objects.equals(usuario, dono(objeto)), "Cadastro de outro usuário.");
        if (objeto.getId() != null) exigir(Objects.equals(usuario, dono(banco.buscar(tipo, objeto.getId()))), "Cadastro de outro usuário.");
        validar(objeto); return banco.salvar(objeto);
    }
    public final void excluir(Long usuario, Long id) {
        exigir(Objects.equals(usuario, dono(banco.buscar(tipo, id))), "Cadastro de outro usuário."); banco.excluir(tipo, id);
    }
}
