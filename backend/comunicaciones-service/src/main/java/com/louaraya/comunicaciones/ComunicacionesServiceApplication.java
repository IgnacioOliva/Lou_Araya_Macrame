package com.louaraya.comunicaciones;

import java.io.File;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ComunicacionesServiceApplication {
    public static void main(String[] args) {
        new File("data").mkdirs();
        SpringApplication.run(ComunicacionesServiceApplication.class, args);
    }
}
