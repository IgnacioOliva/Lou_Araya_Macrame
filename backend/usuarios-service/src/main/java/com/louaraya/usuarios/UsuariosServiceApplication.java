package com.louaraya.usuarios;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import java.io.File;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(
    info = @Info(
        title = "Lou Araya Macramé - Usuarios Service",
        version = "1.0.0",
        description = "API REST para registro, autenticación y gestión de perfiles de usuario."
    )
)
@SpringBootApplication
public class UsuariosServiceApplication {
    public static void main(String[] args) {
        new File("data").mkdirs();
        SpringApplication.run(UsuariosServiceApplication.class, args);
    }
}
