package cl.duoc.finanzas.reportes.infra;

import cl.duoc.finanzas.reportes.domain.MovimientoEvent;
import cl.duoc.finanzas.reportes.domain.ReporteSummary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Deque;
import java.util.concurrent.ConcurrentLinkedDeque;

@Component
public class MovimientoEventListener {

    private static final Logger log = LoggerFactory.getLogger(MovimientoEventListener.class);
    private static final int MAX_ULTIMOS = 50;

    private final ReporteSummary reporteSummary;
    private final Deque<MovimientoEvent> ultimosMovimientos = new ConcurrentLinkedDeque<>();

    public MovimientoEventListener(ReporteSummary reporteSummary) {
        this.reporteSummary = reporteSummary;
    }

    @KafkaListener(topics = "movimientos.v1", groupId = "reportes")
    public void onMovimientoEvent(MovimientoEvent event) {
        log.info("Recibido evento de movimiento: id={} tipo={} monto={}", event.getId(), event.getTipo(), event.getMonto());
        reporteSummary.addMovimiento(event.getTipo(), event.getMonto());

        ultimosMovimientos.addFirst(event);
        while (ultimosMovimientos.size() > MAX_ULTIMOS) {
            ultimosMovimientos.removeLast();
        }
    }

    public Deque<MovimientoEvent> getUltimosMovimientos() {
        return ultimosMovimientos;
    }
}
