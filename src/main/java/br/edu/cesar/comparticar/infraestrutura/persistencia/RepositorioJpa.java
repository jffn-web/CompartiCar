package br.edu.cesar.comparticar.infraestrutura.persistencia;

import br.edu.cesar.comparticar.dominio.entidades.*;
import br.edu.cesar.comparticar.aplicacao.portas.Repositorio;
import jakarta.persistence.*;
import java.util.*;
import org.springframework.stereotype.Repository;

@Repository
public class RepositorioJpa implements Repositorio {
    @PersistenceContext private EntityManager em;

    // Associações lazy podem colocar proxies no contexto. Os adaptadores usam campos
    // públicos: desembrulhar antes da cópia evita ler id=null do objeto proxy.
    private <T> T encontrar(Class<T> tipo,Long id){
        T entidade=em.find(tipo,id);
        return entidade==null?null:tipo.cast(org.hibernate.Hibernate.unproxy(entidade));
    }

    @Override public <T extends Entidade> List<T> listar(Class<T> tipo) {
        if (tipo == ApresentacaoPessoal.class) return em.createQuery("from ApresentacaoPessoalJpa order by id",ApresentacaoPessoalJpa.class).getResultList().stream().map(e->tipo.cast(e.dominio())).toList();
        if (tipo == Conta.class) return em.createQuery("from ContaJpa order by id", ContaJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == Ponto.class) return em.createQuery("from PontoJpa order by id", PontoJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == Trecho.class) return em.createQuery("from TrechoJpa order by id", TrechoJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == Intencao.class) return em.createQuery("from IntencaoJpa order by id", IntencaoJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == Grupo.class) return em.createQuery("from GrupoJpa order by id", GrupoJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == Participacao.class) return em.createQuery("from ParticipacaoJpa order by id", ParticipacaoJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == Parada.class) return em.createQuery("from ParadaJpa order by id", ParadaJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == RegistroViagem.class) return em.createQuery("from RegistroViagemJpa order by id", RegistroViagemJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == Presenca.class) return em.createQuery("from PresencaJpa order by id", PresencaJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == PercursoRealizado.class) return em.createQuery("from PercursoRealizadoJpa order by id", PercursoRealizadoJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == Voto.class) return em.createQuery("from VotoJpa order by id", VotoJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == Demonstrativo.class) return em.createQuery("from DemonstrativoJpa order by id", DemonstrativoJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == VersaoRateio.class) return em.createQuery("from VersaoRateioJpa order by id", VersaoRateioJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == Despesa.class) return em.createQuery("from DespesaJpa order by id", DespesaJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == Adiantamento.class) return em.createQuery("from AdiantamentoJpa order by id", AdiantamentoJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == Parcela.class) return em.createQuery("from ParcelaJpa order by id", ParcelaJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == Acerto.class) return em.createQuery("from AcertoJpa order by id", AcertoJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == Avaliacao.class) return em.createQuery("from AvaliacaoJpa order by id", AvaliacaoJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == Favorito.class) return em.createQuery("from FavoritoJpa order by id", FavoritoJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == Checklist.class) return em.createQuery("from ChecklistJpa order by id", ChecklistJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == ItemChecklist.class) return em.createQuery("from ItemChecklistJpa order by id", ItemChecklistJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == ModeloMensagem.class) return em.createQuery("from ModeloMensagemJpa order by id", ModeloMensagemJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == Aviso.class) return em.createQuery("from AvisoJpa order by id", AvisoJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == Historico.class) return em.createQuery("from HistoricoJpa order by id", HistoricoJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if (tipo == Manifestacao.class) return em.createQuery("from ManifestacaoJpa order by id", ManifestacaoJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        if(tipo == Anexo.class) return em.createQuery("from AnexoJpa order by id",AnexoJpa.class).getResultList().stream().map(a->tipo.cast(a.dominio())).toList();
        if (tipo == MensagemGrupo.class) return em.createQuery("from MensagemGrupoJpa order by id", MensagemGrupoJpa.class).getResultList().stream().map(e -> tipo.cast(e.dominio())).toList();
        throw new IllegalArgumentException("Tipo desconhecido");
    }
    @Override public <T extends Entidade> T buscar(Class<T> tipo, Long id) {
        if (id == null) throw new IllegalArgumentException("Identificador obrigatório.");
        if(tipo==ApresentacaoPessoal.class){var e=encontrar(ApresentacaoPessoalJpa.class,id);if(e==null)throw new IllegalArgumentException("Apresentação não encontrada.");return tipo.cast(e.dominio());}
        if (tipo == Conta.class) { var e = encontrar(ContaJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == Ponto.class) { var e = encontrar(PontoJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == Trecho.class) { var e = encontrar(TrechoJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == Intencao.class) { var e = encontrar(IntencaoJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == Grupo.class) { var e = encontrar(GrupoJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == Participacao.class) { var e = encontrar(ParticipacaoJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == Parada.class) { var e = encontrar(ParadaJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == RegistroViagem.class) { var e = encontrar(RegistroViagemJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == Presenca.class) { var e = encontrar(PresencaJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == PercursoRealizado.class) { var e = encontrar(PercursoRealizadoJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == Voto.class) { var e = encontrar(VotoJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == Demonstrativo.class) { var e = encontrar(DemonstrativoJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == VersaoRateio.class) { var e = encontrar(VersaoRateioJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == Despesa.class) { var e = encontrar(DespesaJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == Adiantamento.class) { var e = encontrar(AdiantamentoJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == Parcela.class) { var e = encontrar(ParcelaJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == Acerto.class) { var e = encontrar(AcertoJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == Avaliacao.class) { var e = encontrar(AvaliacaoJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == Favorito.class) { var e = encontrar(FavoritoJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == Checklist.class) { var e = encontrar(ChecklistJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == ItemChecklist.class) { var e = encontrar(ItemChecklistJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == ModeloMensagem.class) { var e = encontrar(ModeloMensagemJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == Aviso.class) { var e = encontrar(AvisoJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == Historico.class) { var e = encontrar(HistoricoJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if (tipo == Manifestacao.class) { var e = encontrar(ManifestacaoJpa.class, id); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); return tipo.cast(e.dominio()); }
        if(tipo == Anexo.class){var a=encontrar(AnexoJpa.class,id);if(a==null)throw new IllegalArgumentException("Anexo não encontrado.");return tipo.cast(a.dominio());}
        if(tipo == MensagemGrupo.class){var e=encontrar(MensagemGrupoJpa.class,id);if(e==null)throw new IllegalArgumentException("Mensagem não encontrada.");return tipo.cast(e.dominio());}
        throw new IllegalArgumentException("Tipo desconhecido");
    }
    @Override public <T extends Entidade> T salvar(T d) {
        if(d instanceof ApresentacaoPessoal valor){var e=d.getId()==null?new ApresentacaoPessoalJpa():encontrar(ApresentacaoPessoalJpa.class,d.getId());if(e==null)throw new IllegalArgumentException("Apresentação não encontrada.");e.copiar(valor);if(e.id==null)em.persist(e);em.flush();d.setId(e.id);return d;}
        if (d instanceof Conta valor) { var e = d.getId() == null ? new ContaJpa() : encontrar(ContaJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof Ponto valor) { var e = d.getId() == null ? new PontoJpa() : encontrar(PontoJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof Trecho valor) { var e = d.getId() == null ? new TrechoJpa() : encontrar(TrechoJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof Intencao valor) { var e = d.getId() == null ? new IntencaoJpa() : encontrar(IntencaoJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof Grupo valor) { var e = d.getId() == null ? new GrupoJpa() : encontrar(GrupoJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof Participacao valor) { var e = d.getId() == null ? new ParticipacaoJpa() : encontrar(ParticipacaoJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof Parada valor) { var e = d.getId() == null ? new ParadaJpa() : encontrar(ParadaJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof RegistroViagem valor) { var e = d.getId() == null ? new RegistroViagemJpa() : encontrar(RegistroViagemJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof Presenca valor) { var e = d.getId() == null ? new PresencaJpa() : encontrar(PresencaJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof PercursoRealizado valor) { var e = d.getId() == null ? new PercursoRealizadoJpa() : encontrar(PercursoRealizadoJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof Voto valor) { var e = d.getId() == null ? new VotoJpa() : encontrar(VotoJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof Demonstrativo valor) { var e = d.getId() == null ? new DemonstrativoJpa() : encontrar(DemonstrativoJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof VersaoRateio valor) { var e = d.getId() == null ? new VersaoRateioJpa() : encontrar(VersaoRateioJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof Despesa valor) { var e = d.getId() == null ? new DespesaJpa() : encontrar(DespesaJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof Adiantamento valor) { var e = d.getId() == null ? new AdiantamentoJpa() : encontrar(AdiantamentoJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof Parcela valor) { var e = d.getId() == null ? new ParcelaJpa() : encontrar(ParcelaJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof Acerto valor) { var e = d.getId() == null ? new AcertoJpa() : encontrar(AcertoJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof Avaliacao valor) { var e = d.getId() == null ? new AvaliacaoJpa() : encontrar(AvaliacaoJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof Favorito valor) { var e = d.getId() == null ? new FavoritoJpa() : encontrar(FavoritoJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof Checklist valor) { var e = d.getId() == null ? new ChecklistJpa() : encontrar(ChecklistJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof ItemChecklist valor) { var e = d.getId() == null ? new ItemChecklistJpa() : encontrar(ItemChecklistJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof ModeloMensagem valor) { var e = d.getId() == null ? new ModeloMensagemJpa() : encontrar(ModeloMensagemJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof Aviso valor) { var e = d.getId() == null ? new AvisoJpa() : encontrar(AvisoJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof Historico valor) { var e = d.getId() == null ? new HistoricoJpa() : encontrar(HistoricoJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if (d instanceof Manifestacao valor) { var e = d.getId() == null ? new ManifestacaoJpa() : encontrar(ManifestacaoJpa.class, d.getId()); if(e == null) throw new IllegalArgumentException("Registro não encontrado."); e.copiar(valor); if(e.id == null) em.persist(e); em.flush(); d.setId(e.id); return d; }
        if(d instanceof Anexo a){var e=d.getId()==null?new AnexoJpa():encontrar(AnexoJpa.class,d.getId());e.copiar(a);if(e.id==null)em.persist(e);em.flush();d.setId(e.id);return d;}
        if(d instanceof MensagemGrupo m){var e=d.getId()==null?new MensagemGrupoJpa():encontrar(MensagemGrupoJpa.class,d.getId());if(e==null)throw new IllegalArgumentException("Mensagem não encontrada.");e.copiar(m);if(e.id==null)em.persist(e);em.flush();d.setId(e.id);return d;}
        throw new IllegalArgumentException("Tipo desconhecido");
    }
    @Override public <T extends Entidade> void excluir(Class<T> tipo, Long id) {
        if(tipo==ApresentacaoPessoal.class){var e=encontrar(ApresentacaoPessoalJpa.class,id);if(e!=null){em.remove(e);em.flush();}return;}
        if (tipo == Conta.class) { var e = encontrar(ContaJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == Ponto.class) { var e = encontrar(PontoJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == Trecho.class) { var e = encontrar(TrechoJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == Intencao.class) { var e = encontrar(IntencaoJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == Grupo.class) { var e = encontrar(GrupoJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == Participacao.class) { var e = encontrar(ParticipacaoJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == Parada.class) { var e = encontrar(ParadaJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == RegistroViagem.class) { var e = encontrar(RegistroViagemJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == Presenca.class) { var e = encontrar(PresencaJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == PercursoRealizado.class) { var e = encontrar(PercursoRealizadoJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == Voto.class) { var e = encontrar(VotoJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == Demonstrativo.class) { var e = encontrar(DemonstrativoJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == VersaoRateio.class) { var e = encontrar(VersaoRateioJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == Despesa.class) { var e = encontrar(DespesaJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == Adiantamento.class) { var e = encontrar(AdiantamentoJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == Parcela.class) { var e = encontrar(ParcelaJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == Acerto.class) { var e = encontrar(AcertoJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == Avaliacao.class) { var e = encontrar(AvaliacaoJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == Favorito.class) { var e = encontrar(FavoritoJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == Checklist.class) { var e = encontrar(ChecklistJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == ItemChecklist.class) { var e = encontrar(ItemChecklistJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == ModeloMensagem.class) { var e = encontrar(ModeloMensagemJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == Aviso.class) { var e = encontrar(AvisoJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == Historico.class) { var e = encontrar(HistoricoJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if (tipo == Manifestacao.class) { var e = encontrar(ManifestacaoJpa.class, id); if (e != null) { em.remove(e); em.flush(); } return; }
        if(tipo == Anexo.class){var a=encontrar(AnexoJpa.class,id);if(a!=null){em.remove(a);em.flush();}return;}
        if(tipo == MensagemGrupo.class){var e=encontrar(MensagemGrupoJpa.class,id);if(e!=null){em.remove(e);em.flush();}return;}
        throw new IllegalArgumentException("Tipo desconhecido");
    }
}
