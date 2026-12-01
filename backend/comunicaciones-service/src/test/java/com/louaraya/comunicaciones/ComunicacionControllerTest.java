package com.louaraya.comunicaciones;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ComunicacionControllerTest {

    private static Path tempDb;

    @DynamicPropertySource
    static void sqliteProps(DynamicPropertyRegistry registry) throws Exception {
        tempDb = Files.createTempFile("comunicaciones-test-", ".db");
        tempDb.toFile().deleteOnExit();
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + tempDb.toAbsolutePath());
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void semillasYCreacionDeCampanasYNotificacionesSobreSqlite() throws Exception {
        mockMvc.perform(get("/campanas"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value("CAMP-001"));

        mockMvc.perform(get("/notificaciones"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value("NOT-001"));

        String nuevaNotificacion = """
            {
              "id": "NOT-TEST",
              "title": "Nueva Promoción",
              "message": "Descuento de prueba",
              "type": "PROMOCION",
              "timestamp": "Ahora",
              "isRead": false,
              "targetRole": "CLIENTE",
              "relatedEntityId": "CAMP-001"
            }
            """;

        mockMvc.perform(post("/notificaciones")
                .contentType(MediaType.APPLICATION_JSON)
                .content(nuevaNotificacion))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value("NOT-TEST"))
            .andExpect(jsonPath("$.isRead").value(false));
    }

    @Test
    void exponeDocumentacionOpenApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.info.title").value("Lou Araya Macramé - Comunicaciones Service"))
            .andExpect(jsonPath("$.paths['/campanas']").exists())
            .andExpect(jsonPath("$.paths['/notificaciones']").exists());
    }
}
