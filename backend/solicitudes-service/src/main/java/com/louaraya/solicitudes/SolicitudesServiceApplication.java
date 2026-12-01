package com.louaraya.solicitudes;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import java.io.File;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(
    info = @Info(
        title = "Lou Araya Macramé - Solicitudes Service",
        version = "1.0.0",
        description = "API REST para gestión de cotizaciones y pedidos personalizados."
    )
)
@SpringBootApplication
public class SolicitudesServiceApplication {
    public static void main(String[] args) {
        new File("data").mkdirs();
        SpringApplication.run(SolicitudesServiceApplication.class, args);
    }
}
