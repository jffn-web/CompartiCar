package br.edu.cesar.comparticar.dominio.viagens;

import br.edu.cesar.comparticar.dominio.entidades.Intencao;
import br.edu.cesar.comparticar.dominio.entidades.Trecho;
import java.time.LocalDateTime;
import java.util.*;
import static br.edu.cesar.comparticar.dominio.Regras.exigir;

public class Planejador {
    public record Etapa(Long ponto, int metros, int minutos) { }
    public record Plano(LocalDateTime saida, LocalDateTime limite, List<Etapa> etapas,
                        Map<Long, LocalDateTime> chegadas, long metros) { }

    /** Embarques individuais e destino comum; duração total informada pelo líder. */
    public Plano encontroComum(List<Intencao> intencoes, Long origem, Long destino, int minutos, LocalDateTime saida) {
        exigir(!intencoes.isEmpty() && intencoes.size()<=4,"O grupo comporta até quatro pessoas.");
        exigir(minutos>=1 && minutos<=720,"Informe uma duração estimada entre 1 e 720 minutos.");
        exigir(origem!=null && destino!=null && !origem.equals(destino),"Escolha endereços de encontro e destino diferentes.");
        exigir(intencoes.stream().map(Intencao::getEstudante).distinct().count()==intencoes.size(),"Estudante repetido no grupo.");
        exigir(intencoes.stream().allMatch(i -> destino.equals(i.getDestino())),
            "Este grupo tem um destino comum. Confira o destino da sua intenção.");
        LocalDateTime inicio=intencoes.stream().map(Intencao::getInicio).max(LocalDateTime::compareTo).orElseThrow();
        LocalDateTime fim=intencoes.stream().map(Intencao::getFim).min(LocalDateTime::compareTo).orElseThrow();
        exigir(!inicio.isAfter(fim),"Não existe intervalo de saída em comum.");
        exigir(!saida.isBefore(inicio) && !saida.isAfter(fim),"Horário fora do intervalo comum.");
        Map<Long,LocalDateTime> chegadas=new HashMap<>();
        for(Intencao i:intencoes)chegadas.put(i.getEstudante(),saida.plusMinutes(minutos));
        // Zero na etapa significa distância não medida neste modo; nunca usar em rateio por trechos.
        return new Plano(saida,fim,List.of(new Etapa(destino,0,minutos)),Map.copyOf(chegadas),-1);
    }

    public Plano calcular(List<Intencao> intencoes, List<Trecho> trechos, LocalDateTime horario) {
        exigir(!intencoes.isEmpty() && intencoes.size() <= 4, "O grupo comporta até quatro pessoas.");
        Long origem = intencoes.get(0).getOrigem();
        exigir(intencoes.stream().allMatch(i -> Objects.equals(i.getOrigem(), origem)), "As origens precisam ser iguais.");
        exigir(intencoes.stream().map(Intencao::getEstudante).distinct().count() == intencoes.size(), "Estudante repetido no grupo.");
        LocalDateTime inicio = intencoes.stream().map(Intencao::getInicio).max(LocalDateTime::compareTo).orElseThrow();
        LocalDateTime fim = intencoes.stream().map(Intencao::getFim).min(LocalDateTime::compareTo).orElseThrow();
        exigir(!inicio.isAfter(fim), "Não existe intervalo de saída em comum.");
        LocalDateTime saida = horario == null ? inicio : horario;
        exigir(!saida.isBefore(inicio) && !saida.isAfter(fim), "Horário fora do intervalo comum.");
        Map<String, Trecho> mapa = new HashMap<>();
        for (Trecho t : trechos) mapa.put(t.getOrigem() + ":" + t.getDestino(), t);
        List<Long> destinos = intencoes.stream().map(Intencao::getDestino).distinct().sorted().toList();
        List<List<Long>> ordens = new ArrayList<>();
        permutar(new ArrayList<>(), destinos, ordens);
        Plano melhor = null;
        for (List<Long> ordem : ordens) {
            Long atual = origem;
            long distancia = 0;
            LocalDateTime chegada = saida;
            List<Etapa> etapas = new ArrayList<>();
            Map<Long, LocalDateTime> chegadas = new TreeMap<>();
            boolean valido = true;
            for (int k = 0; k < ordem.size(); k++) {
                Long destino = ordem.get(k);
                Trecho t = mapa.get(atual + ":" + destino);
                if (t == null || t.getMetros() <= 0 || t.getMinutos() <= 0) { valido = false; break; }
                distancia += t.getMetros();
                chegada = chegada.plusMinutes(t.getMinutos());
                etapas.add(new Etapa(destino, t.getMetros(), t.getMinutos()));
                for (Intencao i : intencoes) if (i.getDestino().equals(destino)) {
                    Trecho direto = mapa.get(origem + ":" + destino);
                    if (direto == null || direto.getMetros() <= 0 || direto.getMinutos() <= 0 || distancia > (long) direto.getMetros() + i.getDesvioMetros()) { valido = false; break; }
                    chegadas.put(i.getEstudante(), chegada);
                }
                if (!valido) break;
                if (k < ordem.size() - 1) chegada = chegada.plusMinutes(5);
                atual = destino;
            }
            if (valido && (melhor == null || distancia < melhor.metros())) {
                melhor = new Plano(saida, fim, List.copyOf(etapas), Map.copyOf(chegadas), distancia);
            }
        }
        exigir(melhor != null, "Não há percurso conhecido que respeite os desvios aceitos.");
        return melhor;
    }
    private void permutar(List<Long> ordem, List<Long> destinos, List<List<Long>> resultado) {
        if (ordem.size() == destinos.size()) { resultado.add(List.copyOf(ordem)); return; }
        for (Long ponto : destinos) if (!ordem.contains(ponto)) {
            ordem.add(ponto); permutar(ordem, destinos, resultado); ordem.remove(ordem.size() - 1);
        }
    }
}
