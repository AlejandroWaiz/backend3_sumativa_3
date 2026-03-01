package cl.duoc.finanzas.reportes.api;

import cl.duoc.finanzas.reportes.domain.MovimientoEvent;
import cl.duoc.finanzas.reportes.domain.ReporteSummary;
import cl.duoc.finanzas.reportes.infra.MovimientoEventListener;
import cl.duoc.finanzas.reportes.service.EnrichmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reportes")
public class ReportesController {

    private final ReporteSummary reporteSummary;
    private final MovimientoEventListener eventListener;
    private final EnrichmentService enrichmentService;

    public ReportesController(ReporteSummary reporteSummary,
                              MovimientoEventListener eventListener,
                              EnrichmentService enrichmentService) {
        this.reporteSummary = reporteSummary;
        this.eventListener = eventListener;
        this.enrichmentService = enrichmentService;
    }

    @GetMapping("/resumen")
    public ResponseEntity<Map<String, Object>> resumen(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam(defaultValue = "false") boolean enriquecer
    ) {
        Map<String, Object> response = new HashMap<>();
        response.put("totalMovimientos", reporteSummary.getTotalMovimientos());
        response.put("conteoPorTipo", reporteSummary.getConteoPorTipo());
        response.put("sumaPorTipo", reporteSummary.getSumaPorTipo());

        if (enriquecer && authHeader != null) {
            response.put("intereses", enrichmentService.getInteresesSummary(authHeader));
            response.put("estados", enrichmentService.getEstadosSummary(authHeader));
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/ultimos")
    public ResponseEntity<List<MovimientoEvent>> ultimos(
            @RequestParam(defaultValue = "10") int limit
    ) {
        List<MovimientoEvent> result = eventListener.getUltimosMovimientos().stream()
                .limit(limit)
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }
}
