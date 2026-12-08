package br.edu.cesar.comparticar.aplicacao.portas;

import br.edu.cesar.comparticar.dominio.entidades.Entidade;
import java.util.List;

public interface Repositorio {
    <T extends Entidade> List<T> listar(Class<T> tipo);
    <T extends Entidade> T buscar(Class<T> tipo, Long id);
    <T extends Entidade> T salvar(T entidade);
    <T extends Entidade> void excluir(Class<T> tipo, Long id);
}
