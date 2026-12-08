package br.edu.cesar.comparticar.dominio.rateio;

import java.math.BigInteger;
import java.util.*;
import static br.edu.cesar.comparticar.dominio.Regras.exigir;

public final class Centavos {
    private Centavos() { }
    public static Map<Long, Long> distribuir(long total, Map<Long, Long> pesos) {
        exigir(total >= 0 && !pesos.isEmpty(), "Valor ou participantes inválidos.");
        exigir(pesos.values().stream().allMatch(p -> p > 0), "Todo peso precisa ser positivo.");
        BigInteger soma = pesos.values().stream().map(BigInteger::valueOf).reduce(BigInteger.ZERO, BigInteger::add);
        Map<Long, Long> partes = new TreeMap<>();
        Map<Long, BigInteger> restos = new HashMap<>();
        long usados = 0;
        for (var entrada : pesos.entrySet()) {
            BigInteger produto = BigInteger.valueOf(total).multiply(BigInteger.valueOf(entrada.getValue()));
            BigInteger[] divisao = produto.divideAndRemainder(soma);
            long valor = divisao[0].longValueExact();
            partes.put(entrada.getKey(), valor);
            restos.put(entrada.getKey(), divisao[1]);
            usados = Math.addExact(usados, valor);
        }
        List<Long> ordem = new ArrayList<>(pesos.keySet());
        ordem.sort(Comparator.<Long, BigInteger>comparing(restos::get).reversed().thenComparingLong(Long::longValue));
        for (int i = 0; i < total - usados; i++) {
            Long id = ordem.get(i);
            partes.put(id, partes.get(id) + 1);
        }
        return partes;
    }
}
