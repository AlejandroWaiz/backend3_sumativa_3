package cl.duoc.finanzas.intereses;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class MsInteresesApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsInteresesApplication.class, args);
    }
}

