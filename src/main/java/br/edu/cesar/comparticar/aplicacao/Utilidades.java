package br.edu.cesar.comparticar.aplicacao;

import br.edu.cesar.comparticar.aplicacao.portas.Repositorio;
import br.edu.cesar.comparticar.dominio.entidades.*;
import java.time.Clock;
import static br.edu.cesar.comparticar.dominio.Regras.*;

public class Utilidades extends ServicoBase {
    public final CadastroPessoal<Favorito> favoritos;
    public final CadastroPessoal<ModeloMensagem> mensagens;
    public Utilidades(Repositorio banco, Clock relogio) {
        super(banco, relogio);
        favoritos = new CadastroPessoal<>(banco, Favorito.class) {
            protected Long dono(Favorito f) { return f.getDono(); }
            protected void validar(Favorito f) {
                if(f.getPonto()!=null) banco.buscar(Ponto.class,f.getPonto());
                f.setNome(texto(f.getNome(), 60, "Nome")); f.setEndereco(texto(f.getEndereco(), 250, "Endereço"));
                String lat = f.getLatitude().trim(), lon = f.getLongitude().trim();
                exigir(lat.isEmpty() == lon.isEmpty(), "Informe latitude e longitude juntas.");
                if (!lat.isEmpty()) {
                    double a = Double.parseDouble(lat), b = Double.parseDouble(lon);
                    exigir(Double.isFinite(a) && Double.isFinite(b) && a >= -90 && a <= 90 && b >= -180 && b <= 180, "Coordenadas inválidas.");
                }
            }
        };
        mensagens = new CadastroPessoal<>(banco, ModeloMensagem.class) {
            protected Long dono(ModeloMensagem m) { return m.getDono(); }
            protected void validar(ModeloMensagem m) { m.setTitulo(texto(m.getTitulo(),60,"Título")); m.setConteudo(texto(m.getConteudo(),500,"Conteúdo")); }
        };
    }
    /** Coordenadas ausentes no formulário conservam os dados das versões anteriores. */
    public Favorito salvarFavorito(Long usuario, Long id, String nome, String endereco,
            Long ponto, String latitude, String longitude) {
        ativa(usuario);
        Favorito anterior = id == null ? null : banco.buscar(Favorito.class,id);
        if(anterior != null) dono(usuario,anterior.getDono());
        exigir((latitude == null) == (longitude == null), "Informe latitude e longitude juntas.");
        Favorito f = new Favorito();
        f.setId(id); f.setDono(usuario); f.setNome(nome); f.setEndereco(endereco); f.setPonto(ponto);
        if(latitude == null) {
            f.setLatitude(anterior == null ? "" : anterior.getLatitude());
            f.setLongitude(anterior == null ? "" : anterior.getLongitude());
        } else {
            f.setLatitude(latitude); f.setLongitude(longitude);
        }
        return favoritos.salvar(usuario,f);
    }
    /** Apenas o titular pode usar o favorito para preencher uma intenção. */
    public Long pontoFavorito(Long usuario, Long favorito) {
        ativa(usuario); Favorito f=banco.buscar(Favorito.class,favorito); dono(usuario,f.getDono());
        exigir(f.getPonto()!=null,"Escolha um ponto de encontro para este favorito antes de planejar a viagem.");
        return banco.buscar(Ponto.class,f.getPonto()).getId();
    }
    public String enderecoFavorito(Long usuario, Long favorito) {
        ativa(usuario);Favorito f=banco.buscar(Favorito.class,favorito);dono(usuario,f.getDono());
        return f.getEndereco();
    }
    public record Companheiro(Long grupo, Long pessoa, String nome, java.time.LocalDateTime saida, Avaliacao avaliacao) {}
    public java.util.List<Companheiro> companheirosAvaliaveis(Long usuario) {
        ativa(usuario); var resultado=new java.util.ArrayList<Companheiro>();
        for(Grupo g:banco.listar(Grupo.class)) {
            if(g.getRegistroVigente()==null)continue;
            RegistroViagem r=banco.buscar(RegistroViagem.class,g.getRegistroVigente());
            if(!r.getEstado().equals("ENCERRADO") || !r.getRealizada())continue;
            var presentes=efetivos(r.getId()); if(!presentes.contains(usuario))continue;
            for(Long pessoa:presentes) if(!pessoa.equals(usuario)) {
                Avaliacao a=filtrar(Avaliacao.class,v -> v.getGrupo().equals(g.getId()) && v.getAutor().equals(usuario) && v.getAvaliado().equals(pessoa)).stream().findFirst().orElse(null);
                resultado.add(new Companheiro(g.getId(),pessoa,conta(pessoa).getNome(),g.getSaida(),a));
            }
        }
        return java.util.List.copyOf(resultado);
    }
    public void checklist(Long usuario, Long id, String titulo) {
        ativa(usuario); Checklist c = id == null ? new Checklist() : banco.buscar(Checklist.class,id);
        if(id != null) dono(usuario,c.getDono()); c.setDono(usuario); c.setTitulo(texto(titulo,80,"Título")); banco.salvar(c);
    }
    public void item(Long usuario, Long lista, Long id, String descricao) {
        dono(usuario,banco.buscar(Checklist.class,lista).getDono());
        ItemChecklist i = id == null ? new ItemChecklist() : banco.buscar(ItemChecklist.class,id);
        if(id != null) exigir(i.getChecklist().equals(lista), "Item de outra lista.");
        i.setChecklist(lista); i.setDescricao(texto(descricao,150,"Descrição")); banco.salvar(i);
    }
    public void acaoItem(Long usuario, Long id, boolean excluir) {
        ItemChecklist i = banco.buscar(ItemChecklist.class,id); dono(usuario,banco.buscar(Checklist.class,i.getChecklist()).getDono());
        if(excluir) banco.excluir(ItemChecklist.class,id); else { i.setConcluido(!i.getConcluido()); banco.salvar(i); }
    }
    public void acaoLista(Long usuario, Long id, boolean excluir) {
        dono(usuario,banco.buscar(Checklist.class,id).getDono());
        for(ItemChecklist i: filtrar(ItemChecklist.class,i -> i.getChecklist().equals(id))) {
            if(excluir) banco.excluir(ItemChecklist.class,i.getId()); else { i.setConcluido(false); banco.salvar(i); }
        }
        if(excluir) banco.excluir(Checklist.class,id);
    }
    public void aviso(Long usuario, Long id, String titulo, String conteudo) {
        admin(usuario); Aviso a = id == null ? new Aviso() : banco.buscar(Aviso.class,id);
        exigir(!a.getPublicado(), "Retire o aviso de publicação antes de editar.");
        a.setAutor(usuario); a.setTitulo(texto(titulo,100,"Título")); a.setConteudo(texto(conteudo,2000,"Conteúdo")); banco.salvar(a);
        registrar(usuario,"AVISO SALVO","Aviso " + a.getId() + ": " + a.getTitulo());
    }
    public void acaoAviso(Long usuario, Long id, String acao) {
        admin(usuario); Aviso a = banco.buscar(Aviso.class,id);
        if(acao.equals("excluir")) { exigir(!a.getPublicado(),"Retire o aviso de publicação antes de excluir."); banco.excluir(Aviso.class,id); }
        else { exigir(acao.equals("publicar") || acao.equals("retirar"),"Ação inválida."); a.setPublicado(acao.equals("publicar")); banco.salvar(a); }
        registrar(usuario,"AVISO: " + acao.toUpperCase(java.util.Locale.ROOT),"Aviso " + id + ": " + a.getTitulo());
    }
    public void avaliar(Long usuario, Long grupo, Long avaliado, int nota, String comentario) {
        ativa(usuario); Grupo g = banco.buscar(Grupo.class,grupo); exigir(g.getRegistroVigente()!=null,"Viagem sem registro encerrado.");
        RegistroViagem r = banco.buscar(RegistroViagem.class,g.getRegistroVigente());
        exigir(r.getEstado().equals("ENCERRADO") && r.getRealizada(),"Registro não permite avaliações.");
        exigir(!usuario.equals(avaliado) && efetivos(r.getId()).contains(usuario) && efetivos(r.getId()).contains(avaliado),"Avalie somente outro participante efetivo.");
        exigir(nota>=1 && nota<=5 && comentario.length()<=500,"Nota deve ser de 1 a 5 e comentário até 500 caracteres.");
        Avaliacao a = filtrar(Avaliacao.class,v -> v.getGrupo().equals(grupo) && v.getAutor().equals(usuario) && v.getAvaliado().equals(avaliado)).stream().findFirst().orElseGet(Avaliacao::new);
        a.setAutor(usuario);a.setAvaliado(avaliado);a.setGrupo(grupo);a.setNota(nota);a.setComentario(comentario);banco.salvar(a);
    }
    public boolean elegivel(Avaliacao a) {
        Grupo g = banco.buscar(Grupo.class,a.getGrupo()); if(g.getRegistroVigente()==null)return false;
        RegistroViagem r = banco.buscar(RegistroViagem.class,g.getRegistroVigente());
        return r.getEstado().equals("ENCERRADO") && r.getRealizada() && efetivos(r.getId()).containsAll(java.util.List.of(a.getAutor(),a.getAvaliado()));
    }
    public record AvaliacaoAnonima(int nota,String comentario) { }
    public record PerfilResumo(Long id,String nome,String instituicao,String iniciais,double media,long quantidade,long viagens,String destaque) { }
    public PerfilResumo perfil(Long pessoa){
        Conta c=conta(pessoa);var avaliacoes=filtrar(Avaliacao.class,a->a.getAvaliado().equals(pessoa)&&elegivel(a));
        double media=avaliacoes.stream().mapToInt(Avaliacao::getNota).average().orElse(0);long quantidade=avaliacoes.size();
        long viagens=banco.listar(Grupo.class).stream().filter(g->g.getRegistroVigente()!=null).map(g->banco.buscar(RegistroViagem.class,g.getRegistroVigente())).filter(r->r.getRealizada()&&r.getEstado().equals("ENCERRADO")&&efetivos(r.getId()).contains(pessoa)).count();
        String[] partes=c.getNome().trim().split("\\s+");String iniciais=(partes[0].substring(0,1)+(partes.length>1?partes[partes.length-1].substring(0,1):"/")).replace("/","").toUpperCase(java.util.Locale.forLanguageTag("pt-BR"));
        String destaque=quantidade==0?"Ainda sem avaliações":quantidade<3?"Primeiras avaliações":media>=4.5?"Bem avaliado":media>=4?"Boa reputação":"Avaliações da comunidade";
        return new PerfilResumo(c.getId(),c.getNome(),c.getInstituicao(),iniciais,media,quantidade,viagens,destaque);
    }
    public java.util.List<AvaliacaoAnonima> recebidasAnonimas(Long pessoa){
        return filtrar(Avaliacao.class,a->a.getAvaliado().equals(pessoa)&&elegivel(a)).stream().map(a->new AvaliacaoAnonima(a.getNota(),a.getComentario())).toList();
    }
    public void excluirAvaliacao(Long usuario, Long id) { dono(usuario,banco.buscar(Avaliacao.class,id).getAutor()); banco.excluir(Avaliacao.class,id); }
}
