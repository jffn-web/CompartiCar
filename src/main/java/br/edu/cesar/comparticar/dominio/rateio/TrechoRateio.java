package br.edu.cesar.comparticar.dominio.rateio;

import java.util.List;

public record TrechoRateio(long id, int metros, List<Long> passageiros) {
    public TrechoRateio { passageiros = List.copyOf(passageiros); }
}
