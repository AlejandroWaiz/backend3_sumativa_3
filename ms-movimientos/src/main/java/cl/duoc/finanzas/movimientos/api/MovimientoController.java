package cl.duoc.finanzas.movimientos.api;

import cl.duoc.finanzas.movimientos.domain.Movimiento;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/movimientos")
@Validated
public class MovimientoController {

    private static final Logger log = LoggerFactory.getLogger(MovimientoController.class);
    private static final String TOPIC = "movimientos.v1";

    private final Map<Long, Movimiento> movimientosStore;
    private final List<Movimiento> anomalousMovimientos;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public MovimientoController(Map<Long, Movimiento> movimientosStore,
                                List<Movimiento> anomalousMovimientos,
                                KafkaTemplate<String, Object> kafkaTemplate) {
        this.movimientosStore = movimientosStore;
        this.anomalousMovimientos = anomalousMovimientos;
        this.kafkaTemplate = kafkaTemplate;
    }

    @GetMapping
    public ResponseEntity<List<Movimiento>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
            @RequestParam(required = false) String tipo
    ) {
        List<Movimiento> all = movimientosStore.values().stream()
                .sorted(Comparator.comparing(Movimiento::getFecha).thenComparing(Movimiento::getId))
                .filter(m -> fechaDesde == null || !m.getFecha().isBefore(fechaDesde))
                .filter(m -> fechaHasta == null || !m.getFecha().isAfter(fechaHasta))
                .filter(m -> tipo == null || m.getTipo().equalsIgnoreCase(tipo))
                .collect(Collectors.toList());

        int fromIndex = Math.min(page * size, all.size());
        int toIndex = Math.min(fromIndex + size, all.size());
        List<Movimiento> pageContent = all.subList(fromIndex, toIndex);
        return ResponseEntity.ok(pageContent);
    }

    @GetMapping("/anomalies")
    public ResponseEntity<List<Movimiento>> anomalies() {
        return ResponseEntity.ok(anomalousMovimientos);
    }

    @PostMapping
    public ResponseEntity<Movimiento> create(@Validated @RequestBody MovimientoDto dto) {
        if (movimientosStore.containsKey(dto.getId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        boolean anomalous = dto.getMonto().compareTo(BigDecimal.ZERO) <= 0;
        Movimiento movimiento = new Movimiento(
                dto.getId(),
                dto.getFecha(),
                dto.getMonto(),
                dto.getTipo(),
                anomalous
        );
        movimientosStore.put(movimiento.getId(), movimiento);
        if (anomalous) {
            anomalousMovimientos.add(movimiento);
        }

        MovementEvent event = MovementEvent.from(movimiento);
        kafkaTemplate.send(TOPIC, movimiento.getId().toString(), event);
        log.info("Publicado evento MovementCreated en Kafka para movimiento id={}", movimiento.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(movimiento);
    }

    public static class MovementEvent {
        private Long id;
        private LocalDate fecha;
        private BigDecimal monto;
        private String tipo;

        public static MovementEvent from(Movimiento movimiento) {
            MovementEvent e = new MovementEvent();
            e.id = movimiento.getId();
            e.fecha = movimiento.getFecha();
            e.monto = movimiento.getMonto();
            e.tipo = movimiento.getTipo();
            return e;
        }

        public Long getId() {
            return id;
        }

        public LocalDate getFecha() {
            return fecha;
        }

        public BigDecimal getMonto() {
            return monto;
        }

        public String getTipo() {
            return tipo;
        }
    }
}

