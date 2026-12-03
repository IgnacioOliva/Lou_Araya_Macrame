package com.louaraya.solicitudes;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}")
@AutoConfigureMockMvc
@EmbeddedKafka(partitions = 1, topics = "solicitudes.eventos")
class SolicitudControllerTest {

    private static Path tempDb;

    @DynamicPropertySource
    static void sqliteProps(DynamicPropertyRegistry registry) throws Exception {
        tempDb = Files.createTempFile("solicitudes-test-", ".db");
        tempDb.toFile().deleteOnExit();
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + tempDb.toAbsolutePath());
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void crudYFiltradoPorPerfilSobreSqlite() throws Exception {
        String nueva = """
            {
              "id": "LAM-COT-001",
              "profileId": "ana@correo.cl",
              "productId": "p-aura",
              "eventType": "Matrimonio",
              "measurements": "180 x 220",
              "material": "Algodón",
              "colors": "Crudo",
              "requiredDate": "2026-12-15",
              "notes": "Ceremonia al aire libre",
              "status": "PENDIENTE",
              "clientName": "Ana",
              "estimatedBudget": null,
              "adminNotes": ""
            }
            """;

        mockMvc.perform(post("/solicitudes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(nueva))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value("LAM-COT-001"));

        mockMvc.perform(get("/solicitudes").param("profileId", "ana@correo.cl"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].eventType").value("Matrimonio"));

        mockMvc.perform(put("/solicitudes/LAM-COT-001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(nueva.replace("PENDIENTE", "APROBADA").replace("null", "195000.0")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("APROBADA"))
            .andExpect(jsonPath("$.estimatedBudget").value(195000.0));

        mockMvc.perform(delete("/solicitudes/LAM-COT-001"))
            .andExpect(status().isNoContent());
    }

    @Test
    void exponeDocumentacionOpenApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.info.title").value("Lou Araya Macramé - Solicitudes Service"))
            .andExpect(jsonPath("$.paths['/solicitudes']").exists());
    }
}
