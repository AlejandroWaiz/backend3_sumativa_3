package cl.duoc.finanzas.intereses.api;

import cl.duoc.finanzas.intereses.domain.InteresTrimestral;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/intereses")
public class InteresesController {

    private final Map<Long, InteresTrimestral> interesesStore;

    public InteresesController(Map<Long, InteresTrimestral> interesesStore) {
        this.interesesStore = interesesStore;
    }

    @GetMapping
    public ResponseEntity<List<InteresTrimestral>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long cuentaId,
            @RequestParam(required = false) String nombre
    ) {
        List<InteresTrimestral> all = interesesStore.values().stream()
                .sorted(Comparator.comparing(InteresTrimestral::getCuentaId))
                .filter(i -> cuentaId == null || i.getCuentaId().equals(cuentaId))
                .filter(i -> nombre == null || i.getNombre().toLowerCase().contains(nombre.toLowerCase()))
                .collect(Collectors.toList());

        int fromIndex = Math.min(page * size, all.size());
        int toIndex = Math.min(fromIndex + size, all.size());
        List<InteresTrimestral> pageContent = all.subList(fromIndex, toIndex);
        return ResponseEntity.ok(pageContent);
    }

    @GetMapping("/anomalies")
    public ResponseEntity<List<InteresTrimestral>> anomalies() {
        List<InteresTrimestral> anomalies = interesesStore.values().stream()
                .filter(InteresTrimestral::isAnomalous)
                .collect(Collectors.toList());
        return ResponseEntity.ok(anomalies);
    }
}

