package com.louaraya.catalogo;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import java.io.File;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(
    info = @Info(
        title = "Lou Araya Macramé - Catálogo Service",
        version = "1.0.0",
        description = "API REST para gestión de productos de macramé y búsqueda por código QR."
    )
)
@SpringBootApplication
public class CatalogoServiceApplication {
    public static void main(String[] args) {
        new File("data").mkdirs();
        SpringApplication.run(CatalogoServiceApplication.class, args);
    }
}
