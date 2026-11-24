package com.louaraya.solicitudes;

import java.io.File;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SolicitudesServiceApplication {
    public static void main(String[] args) {
        new File("data").mkdirs();
        SpringApplication.run(SolicitudesServiceApplication.class, args);
    }
}
