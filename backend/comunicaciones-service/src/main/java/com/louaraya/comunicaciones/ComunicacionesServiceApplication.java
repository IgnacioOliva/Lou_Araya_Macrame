package com.louaraya.comunicaciones;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import java.io.File;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(
    info = @Info(
        title = "Lou Araya Macramé - Comunicaciones Service",
        version = "1.0.0",
        description = "API REST para gestión de campañas de colecciones y notificaciones."
    )
)
@SpringBootApplication
public class ComunicacionesServiceApplication {
    public static void main(String[] args) {
        new File("data").mkdirs();
        SpringApplication.run(ComunicacionesServiceApplication.class, args);
    }
}
