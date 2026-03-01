package cl.duoc.finanzas.movimientos.infra;

import cl.duoc.finanzas.movimientos.domain.Movimiento;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
public class CsvMovimientoLoader {

    private static final Logger log = LoggerFactory.getLogger(CsvMovimientoLoader.class);

    private final DateTimeFormatter formatterDash = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ROOT);
    private final DateTimeFormatter formatterSlash = DateTimeFormatter.ofPattern("yyyy/MM/dd", Locale.ROOT);

    @Value("${app.data-path:/data}")
    private String dataPath;

    @Value("${app.movimientos-file:semana_1/movimientos_financieros_diarios.csv}")
    private String movimientosFile;

    @Bean
    public Map<Long, Movimiento> movimientosStore() {
        return new ConcurrentHashMap<>();
    }

    @Bean
    public List<Movimiento> anomalousMovimientos() {
        return new ArrayList<>();
    }

    @Bean
    public ApplicationRunner loadMovimientos(Map<Long, Movimiento> movimientosStore,
                                             List<Movimiento> anomalousMovimientos) {
        return args -> {
            String fullPath = dataPath.endsWith("/") || dataPath.endsWith("\\")
                    ? dataPath + movimientosFile
                    : dataPath + "/" + movimientosFile;
            log.info("Cargando movimientos desde CSV: {}", fullPath);

            try (CSVReader reader = new CSVReader(new FileReader(fullPath))) {
                String[] row;
                boolean headerSkipped = false;
                while ((row = reader.readNext()) != null) {
                    if (!headerSkipped) {
                        headerSkipped = true;
                        continue;
                    }
                    if (row.length < 4) {
                        log.warn("Fila inválida (columnas insuficientes): {}", (Object) row);
                        continue;
                    }
                    try {
                        Long id = Long.parseLong(row[0].trim());
                        LocalDate fecha = parseFecha(row[1].trim());
                        BigDecimal monto = new BigDecimal(row[2].trim());
                        String tipo = row[3].trim();

                        boolean anomalous = monto.compareTo(BigDecimal.ZERO) <= 0;
                        Movimiento movimiento = new Movimiento(id, fecha, monto, tipo, anomalous);

                        if (movimientosStore.containsKey(id)) {
                            log.warn("Movimiento duplicado por id={} - se omite", id);
                            continue;
                        }

                        movimientosStore.put(id, movimiento);
                        if (anomalous) {
                            anomalousMovimientos.add(movimiento);
                        }
                    } catch (NumberFormatException | DateTimeParseException ex) {
                        log.warn("Error parseando fila CSV, se omite. Datos={} error={}", row, ex.getMessage());
                    }
                }
                log.info("Carga de movimientos completada. Total={} anomalos={}",
                        movimientosStore.size(), anomalousMovimientos.size());
            } catch (IOException | CsvValidationException e) {
                log.error("Error leyendo archivo de movimientos en {}", fullPath, e);
            }
        };
    }

    private LocalDate parseFecha(String raw) {
        try {
            return LocalDate.parse(raw, formatterDash);
        } catch (DateTimeParseException ex) {
            return LocalDate.parse(raw, formatterSlash);
        }
    }
}

