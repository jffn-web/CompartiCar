package verificacao;
import br.edu.cesar.comparticar.aplicacao.portas.Repositorio;
import br.edu.cesar.comparticar.dominio.entidades.Entidade;
import java.util.*;
import java.lang.reflect.*;
import java.util.function.Supplier;

public class RepositorioMemoria implements Repositorio {
    private Map<Class<?>,LinkedHashMap<Long,Entidade>> dados=new HashMap<>();
    private Map<Class<?>,Long> sequencias=new HashMap<>();
    @SuppressWarnings("unchecked") private <T extends Entidade> T copia(T original){
        try{T copia=(T)original.getClass().getConstructor().newInstance();
            for(Method m:original.getClass().getMethods())if(m.getName().startsWith("get") && m.getParameterCount()==0 && !m.getName().equals("getClass")){
                Method setter=original.getClass().getMethod("set"+m.getName().substring(3),m.getReturnType());setter.invoke(copia,m.invoke(original));
            }return copia;
        }catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
    }
    public <T extends Entidade> List<T> listar(Class<T> tipo){return dados.getOrDefault(tipo,new LinkedHashMap<>()).values().stream().map(e->tipo.cast(copia(e))).toList();}
    public <T extends Entidade> T buscar(Class<T> tipo,Long id){Entidade e=dados.getOrDefault(tipo,new LinkedHashMap<>()).get(id);if(e==null)throw new IllegalArgumentException("Registro não encontrado.");return tipo.cast(copia(e));}
    public <T extends Entidade> T salvar(T e){if(e.getId()==null)e.setId(sequencias.merge(e.getClass(),1L,Long::sum));dados.computeIfAbsent(e.getClass(),k->new LinkedHashMap<>()).put(e.getId(),copia(e));return e;}
    public <T extends Entidade> void excluir(Class<T> tipo,Long id){dados.getOrDefault(tipo,new LinkedHashMap<>()).remove(id);}
    public <T> T transacao(Supplier<T> acao){Map<Class<?>,LinkedHashMap<Long,Entidade>> antes=new HashMap<>();dados.forEach((k,v)->antes.put(k,new LinkedHashMap<>(v)));Map<Class<?>,Long> seq=new HashMap<>(sequencias);try{return acao.get();}catch(RuntimeException e){dados=antes;sequencias=seq;throw e;}}
}
