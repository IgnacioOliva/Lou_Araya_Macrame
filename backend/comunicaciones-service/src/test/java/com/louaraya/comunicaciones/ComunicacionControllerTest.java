package com.louaraya.comunicaciones;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.louaraya.comunicaciones.repository.NotificacionRepository;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
    "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
    "spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer",
    "spring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.StringSerializer"
})
@AutoConfigureMockMvc
@EmbeddedKafka(partitions = 1, topics = { "solicitudes.eventos", "usuarios.eventos", "catalogo.eventos" })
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

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private NotificacionRepository notificacionRepository;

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

    @Test
    void consumeEventoKafkaYCreaNotificacion() throws Exception {
        String evento = """
            {"tipo":"SOLICITUD_CREADA","solicitudId":"LAM-COT-KAFKA1","clientName":"Ignacio","eventType":"Matrimonio","status":"PENDIENTE"}
            """;
        kafkaTemplate.send("solicitudes.eventos", "LAM-COT-KAFKA1", evento).get();

        long deadline = System.currentTimeMillis() + Duration.ofSeconds(10).toMillis();
        boolean creada = false;
        while (System.currentTimeMillis() < deadline) {
            creada = notificacionRepository.findAll().stream()
                .anyMatch(n -> "LAM-COT-KAFKA1".equals(n.getRelatedEntityId()));
            if (creada) {
                break;
            }
            Thread.sleep(200);
        }
        assertThat(creada).isTrue();
    }
}
