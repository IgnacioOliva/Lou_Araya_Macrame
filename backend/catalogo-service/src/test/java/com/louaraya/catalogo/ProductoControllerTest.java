package com.louaraya.catalogo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import java.nio.file.Files;
import java.nio.file.Path;

@SpringBootTest(properties = "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}")
@AutoConfigureMockMvc
@EmbeddedKafka(partitions = 1, topics = "catalogo.eventos")
class ProductoControllerTest {

    private static Path tempDb;

    @DynamicPropertySource
    static void sqliteProps(DynamicPropertyRegistry registry) throws Exception {
        tempDb = Files.createTempFile("catalogo-test-", ".db");
        tempDb.toFile().deleteOnExit();
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + tempDb.toAbsolutePath());
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void semillaYCrudSobreSqlite() throws Exception {
        mockMvc.perform(get("/productos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value("p-aura"));

        mockMvc.perform(get("/productos/qr/LAM-001"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Arco nupcial Aura"));

        String nuevo = """
            {
              "id": "p-test",
              "name": "Tapiz de prueba",
              "description": "Prueba SQLite",
              "category": "INTERIORES",
              "priceClp": 55000,
              "widthCm": 50,
              "heightCm": 70,
              "materials": "Algodón",
              "availability": "DISPONIBLE",
              "qrCode": "LAM-999",
              "collectionName": "Prueba",
              "yarnColor": 1,
              "backgroundColor": 2,
              "imagePath": ""
            }
            """;

        mockMvc.perform(post("/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(nuevo))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value("p-test"));

        mockMvc.perform(put("/productos/p-test")
                .contentType(MediaType.APPLICATION_JSON)
                .content(nuevo.replace("55000", "60000")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.priceClp").value(60000));

        mockMvc.perform(delete("/productos/p-test"))
            .andExpect(status().isNoContent());
    }

    @Test
    void exponeDocumentacionOpenApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.info.title").value("Lou Araya Macramé - Catálogo Service"))
            .andExpect(jsonPath("$.paths['/productos']").exists());
    }

    @Test
    void sirveEventosFavoritosEImagenesDesdeBackend() throws Exception {
        mockMvc.perform(get("/eventos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].nombre").value("Feria Pueblo Artesanal"))
            .andExpect(jsonPath("$[0].imagenUrl").value("/imagenes/feria_artesanal.png"));

        mockMvc.perform(get("/imagenes/banner_bodas.png"))
            .andExpect(status().isOk());

        mockMvc.perform(post("/favoritos/ana@correo.cl/p-aura"))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/favoritos/ana@correo.cl"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0]").value("p-aura"));

        mockMvc.perform(delete("/favoritos/ana@correo.cl/p-aura"))
            .andExpect(status().isNoContent());
    }
}
