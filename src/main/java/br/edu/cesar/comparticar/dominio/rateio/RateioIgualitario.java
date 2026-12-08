package br.edu.cesar.comparticar.dominio.rateio;

import java.util.*;

public class RateioIgualitario implements MetodoRateio {
    @Override public Map<Long, Long> calcular(long total, List<TrechoRateio> trechos) {
        Map<Long, Long> pesos = new TreeMap<>();
        for (TrechoRateio trecho : trechos) for (Long pessoa : trecho.passageiros()) pesos.put(pessoa, 1L);
        return Centavos.distribuir(total, pesos);
    }
}
