package com.louaraya.catalogo;

import java.io.File;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CatalogoServiceApplication {
    public static void main(String[] args) {
        new File("data").mkdirs();
        SpringApplication.run(CatalogoServiceApplication.class, args);
    }
}
