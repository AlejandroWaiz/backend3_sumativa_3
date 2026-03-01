package cl.duoc.finanzas.estados.infra;

import cl.duoc.finanzas.estados.domain.EstadoFinancieroAnual;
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
public class CsvEstadosLoader {

    private static final Logger log = LoggerFactory.getLogger(CsvEstadosLoader.class);

    private final DateTimeFormatter formatterDash = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ROOT);
    private final DateTimeFormatter formatterSlash = DateTimeFormatter.ofPattern("yyyy/MM/dd", Locale.ROOT);

    @Value("${app.data-path:/data}")
    private String dataPath;

    @Value("${app.estados-file:semana_1/estados_financieros_anuales.csv}")
    private String estadosFile;

    @Bean
    public List<EstadoFinancieroAnual> estadosStore() {
        return new ArrayList<>();
    }

    @Bean
    public ApplicationRunner loadEstados(List<EstadoFinancieroAnual> estadosStore) {
        return args -> {
            String fullPath = dataPath.endsWith("/") || dataPath.endsWith("\\")
                    ? dataPath + estadosFile
                    : dataPath + "/" + estadosFile;
            log.info("Cargando estados financieros desde CSV: {}", fullPath);

            try (CSVReader reader = new CSVReader(new FileReader(fullPath))) {
                String[] row;
                boolean headerSkipped = false;
                Map<String, Boolean> duplicates = new ConcurrentHashMap<>();

                while ((row = reader.readNext()) != null) {
                    if (!headerSkipped) {
                        headerSkipped = true;
                        continue;
                    }
                    if (row.length < 5) {
                        log.warn("Fila inválida (columnas insuficientes): {}", (Object) row);
                        continue;
                    }
                    try {
                        Long cuentaId = Long.parseLong(row[0].trim());
                        LocalDate fecha = parseFecha(row[1].trim());
                        String transaccion = row[2].trim();
                        BigDecimal monto = new BigDecimal(row[3].trim());
                        String descripcion = row[4].trim();

                        boolean anomalous = monto.compareTo(BigDecimal.ZERO) <= 0 || descripcion.isEmpty();

                        String dupKey = cuentaId + "|" + fecha + "|" + transaccion + "|" + monto;
                        if (duplicates.putIfAbsent(dupKey, Boolean.TRUE) != null) {
                            log.warn("Registro duplicado de estado financiero para clave={}, se omite", dupKey);
                            continue;
                        }

                        EstadoFinancieroAnual estado = new EstadoFinancieroAnual(
                                cuentaId, fecha, transaccion, monto, descripcion, anomalous
                        );
                        estadosStore.add(estado);
                    } catch (NumberFormatException | DateTimeParseException ex) {
                        log.warn("Error parseando fila CSV de estados, se omite. Datos={} error={}", row, ex.getMessage());
                    }
                }
                long anomalies = estadosStore.stream().filter(EstadoFinancieroAnual::isAnomalous).count();
                log.info("Carga de estados completada. Total={} anomalos={}",
                        estadosStore.size(), anomalies);
            } catch (IOException | CsvValidationException e) {
                log.error("Error leyendo archivo de estados en {}", fullPath, e);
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

