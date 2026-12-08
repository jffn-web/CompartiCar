package br.edu.cesar.comparticar.dominio.rateio;

import java.util.*;
import static br.edu.cesar.comparticar.dominio.Regras.exigir;

public class Compensador {
    public record Transferencia(Long pagador, Long recebedor, long centavos) { }
    public List<Transferencia> propor(Map<Long, Long> saldos) {
        long soma = saldos.values().stream().reduce(0L, Math::addExact);
        exigir(soma == 0, "A soma dos saldos precisa ser zero.");
        Map<Long, Long> restante = new HashMap<>(saldos);
        List<Long> devedores = saldos.keySet().stream().filter(id -> saldos.get(id) < 0)
            .sorted(Comparator.<Long>comparingLong(saldos::get).thenComparingLong(Long::longValue)).toList();
        List<Long> credores = saldos.keySet().stream().filter(id -> saldos.get(id) > 0)
            .sorted(Comparator.<Long>comparingLong(saldos::get).reversed().thenComparingLong(Long::longValue)).toList();
        List<Transferencia> propostas = new ArrayList<>();
        int d = 0, c = 0;
        while (d < devedores.size() && c < credores.size()) {
            Long pagador = devedores.get(d), recebedor = credores.get(c);
            long valor = Math.min(Math.negateExact(restante.get(pagador)), restante.get(recebedor));
            propostas.add(new Transferencia(pagador, recebedor, valor));
            restante.put(pagador, restante.get(pagador) + valor);
            restante.put(recebedor, restante.get(recebedor) - valor);
            if (restante.get(pagador) == 0) d++;
            if (restante.get(recebedor) == 0) c++;
        }
        return propostas;
    }
}
