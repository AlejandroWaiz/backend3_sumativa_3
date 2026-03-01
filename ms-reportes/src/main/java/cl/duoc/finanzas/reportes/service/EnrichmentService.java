package cl.duoc.finanzas.reportes.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class EnrichmentService {

    private static final Logger log = LoggerFactory.getLogger(EnrichmentService.class);

    private final WebClient.Builder webClientBuilder;

    public EnrichmentService(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    @CircuitBreaker(name = "intereses", fallbackMethod = "fallbackIntereses")
    @Retry(name = "intereses")
    public List<Map<String, Object>> getInteresesSummary(String token) {
        log.info("Llamando a ms-intereses para obtener resumen de intereses");
        return webClientBuilder.build()
                .get()
                .uri("http://MS-INTERESES/api/intereses?size=100")
                .header("Authorization", token)
                .retrieve()
                .bodyToFlux(Map.class)
                .cast(Map.class)
                .map(m -> (Map<String, Object>) m)
                .collectList()
                .block();
    }

    public List<Map<String, Object>> fallbackIntereses(String token, Throwable t) {
        log.warn("Fallback activado para ms-intereses: {}", t.getMessage());
        return Collections.singletonList(Map.of(
                "error", true,
                "message", "Servicio de intereses no disponible, datos parciales"
        ));
    }

    @CircuitBreaker(name = "estados", fallbackMethod = "fallbackEstados")
    @Retry(name = "estados")
    public List<Map<String, Object>> getEstadosSummary(String token) {
        log.info("Llamando a ms-estados para obtener resumen de estados");
        return webClientBuilder.build()
                .get()
                .uri("http://MS-ESTADOS/api/estados?size=100")
                .header("Authorization", token)
                .retrieve()
                .bodyToFlux(Map.class)
                .cast(Map.class)
                .map(m -> (Map<String, Object>) m)
                .collectList()
                .block();
    }

    public List<Map<String, Object>> fallbackEstados(String token, Throwable t) {
        log.warn("Fallback activado para ms-estados: {}", t.getMessage());
        return Collections.singletonList(Map.of(
                "error", true,
                "message", "Servicio de estados no disponible, datos parciales"
        ));
    }
}
