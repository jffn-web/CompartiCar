package br.edu.cesar.comparticar.dominio.rateio;

import java.util.List;
import java.util.Map;

public interface MetodoRateio {
    Map<Long, Long> calcular(long centavos, List<TrechoRateio> trechos);
}
