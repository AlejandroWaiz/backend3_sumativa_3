package cl.duoc.finanzas.reportes.config;

import cl.duoc.finanzas.reportes.domain.ReporteSummary;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeansConfig {

    @Bean
    public ReporteSummary reporteSummary() {
        return new ReporteSummary();
    }
}
