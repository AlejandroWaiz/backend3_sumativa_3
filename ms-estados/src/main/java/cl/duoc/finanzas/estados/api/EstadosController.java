package cl.duoc.finanzas.estados.api;

import cl.duoc.finanzas.estados.domain.EstadoFinancieroAnual;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/estados")
public class EstadosController {

    private final List<EstadoFinancieroAnual> estadosStore;

    public EstadosController(List<EstadoFinancieroAnual> estadosStore) {
        this.estadosStore = estadosStore;
    }

    @GetMapping
    public ResponseEntity<List<EstadoFinancieroAnual>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long cuentaId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta
    ) {
        List<EstadoFinancieroAnual> all = estadosStore.stream()
                .sorted(Comparator.comparing(EstadoFinancieroAnual::getFecha)
                        .thenComparing(EstadoFinancieroAnual::getCuentaId))
                .filter(e -> cuentaId == null || e.getCuentaId().equals(cuentaId))
                .filter(e -> fechaDesde == null || !e.getFecha().isBefore(fechaDesde))
                .filter(e -> fechaHasta == null || !e.getFecha().isAfter(fechaHasta))
                .collect(Collectors.toList());

        int fromIndex = Math.min(page * size, all.size());
        int toIndex = Math.min(fromIndex + size, all.size());
        List<EstadoFinancieroAnual> pageContent = all.subList(fromIndex, toIndex);
        return ResponseEntity.ok(pageContent);
    }

    @GetMapping("/anomalies")
    public ResponseEntity<List<EstadoFinancieroAnual>> anomalies() {
        List<EstadoFinancieroAnual> anomalies = estadosStore.stream()
                .filter(EstadoFinancieroAnual::isAnomalous)
                .collect(Collectors.toList());
        return ResponseEntity.ok(anomalies);
    }
}

