package cl.duoc.finanzas.estados;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class MsEstadosApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsEstadosApplication.class, args);
    }
}

