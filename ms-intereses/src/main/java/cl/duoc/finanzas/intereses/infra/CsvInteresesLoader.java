package cl.duoc.finanzas.intereses.infra;

import cl.duoc.finanzas.intereses.domain.InteresTrimestral;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
public class CsvInteresesLoader {

    private static final Logger log = LoggerFactory.getLogger(CsvInteresesLoader.class);

    @Value("${app.data-path:/data}")
    private String dataPath;

    @Value("${app.intereses-file:semana_1/intereses_trimestrales.csv}")
    private String interesesFile;

    @Bean
    public Map<Long, InteresTrimestral> interesesStore() {
        return new ConcurrentHashMap<>();
    }

    @Bean
    public List<InteresTrimestral> anomalousIntereses() {
        return new ArrayList<>();
    }

    @Bean
    public ApplicationRunner loadIntereses(Map<Long, InteresTrimestral> interesesStore,
                                           List<InteresTrimestral> anomalousIntereses) {
        return args -> {
            String fullPath = dataPath.endsWith("/") || dataPath.endsWith("\\")
                    ? dataPath + interesesFile
                    : dataPath + "/" + interesesFile;
            log.info("Cargando intereses desde CSV: {}", fullPath);

            try (CSVReader reader = new CSVReader(new FileReader(fullPath))) {
                String[] row;
                boolean headerSkipped = false;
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
                        String nombre = row[1].trim();
                        String saldoRaw = row[2].trim();
                        String edadRaw = row[3].trim();
                        String tipo = row[4].trim();

                        if (saldoRaw.isEmpty()) {
                            log.warn("Saldo vacío para cuentaId={}, se marca como anómalo", cuentaId);
                        }

                        BigDecimal saldo = saldoRaw.isEmpty() ? BigDecimal.ZERO : new BigDecimal(saldoRaw);
                        Integer edad = Integer.parseInt(edadRaw);

                        boolean anomalous = saldo.compareTo(BigDecimal.ZERO) <= 0 || edad < 18 || edad > 75;

                        InteresTrimestral interes = new InteresTrimestral(
                                cuentaId, nombre, saldo, edad, tipo, anomalous
                        );

                        if (interesesStore.containsKey(cuentaId)) {
                            log.warn("Registro duplicado de intereses para cuentaId={}, se omite", cuentaId);
                            continue;
                        }

                        interesesStore.put(cuentaId, interes);
                        if (anomalous) {
                            anomalousIntereses.add(interes);
                        }
                    } catch (NumberFormatException ex) {
                        log.warn("Error parseando fila CSV de intereses, se omite. Datos={} error={}", row, ex.getMessage());
                    }
                }
                log.info("Carga de intereses completada. Total={} anomalos={}",
                        interesesStore.size(), anomalousIntereses.size());
            } catch (IOException | CsvValidationException e) {
                log.error("Error leyendo archivo de intereses en {}", fullPath, e);
            }
        };
    }
}

