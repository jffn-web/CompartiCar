package br.edu.cesar.comparticar.dominio.rateio;

import java.util.*;
import static br.edu.cesar.comparticar.dominio.Regras.exigir;

public class RateioPorTrechos implements MetodoRateio {
    @Override public Map<Long, Long> calcular(long total, List<TrechoRateio> trechos) {
        Map<Long, Long> pesos = new TreeMap<>();
        for (TrechoRateio trecho : trechos) {
            exigir(trecho.metros() > 0 && !trecho.passageiros().isEmpty(), "Trecho sem distância ou passageiros válidos.");
            exigir(!pesos.containsKey(trecho.id()), "Trecho repetido.");
            pesos.put(trecho.id(), (long) trecho.metros());
        }
        Map<Long, Long> valores = Centavos.distribuir(total, pesos);
        Map<Long, Long> parcelas = new TreeMap<>();
        for (TrechoRateio trecho : trechos) {
            Map<Long, Long> passageiros = new TreeMap<>();
            for (Long pessoa : trecho.passageiros()) passageiros.put(pessoa, 1L);
            Centavos.distribuir(valores.get(trecho.id()), passageiros).forEach((id, valor) -> parcelas.merge(id, valor, Math::addExact));
        }
        return parcelas;
    }
}
