package cl.duoc.finanzas.reportes.domain;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class ReporteSummary {

    private final Map<String, AtomicInteger> conteoPorTipo = new ConcurrentHashMap<>();
    private final Map<String, BigDecimal> sumaPorTipo = new ConcurrentHashMap<>();
    private int totalMovimientos;

    public void addMovimiento(String tipo, BigDecimal monto) {
        conteoPorTipo.computeIfAbsent(tipo, k -> new AtomicInteger(0)).incrementAndGet();
        sumaPorTipo.merge(tipo, monto, BigDecimal::add);
        totalMovimientos++;
    }

    public Map<String, Integer> getConteoPorTipo() {
        Map<String, Integer> result = new ConcurrentHashMap<>();
        conteoPorTipo.forEach((k, v) -> result.put(k, v.get()));
        return result;
    }

    public Map<String, BigDecimal> getSumaPorTipo() {
        return sumaPorTipo;
    }

    public int getTotalMovimientos() {
        return totalMovimientos;
    }
}
