package com.louaraya.usuarios;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.louaraya.usuarios.service.UsuarioService;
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
@EmbeddedKafka(partitions = 1, topics = "usuarios.eventos")
class UsuarioControllerTest {

    private static Path tempDb;

    @DynamicPropertySource
    static void sqliteProps(DynamicPropertyRegistry registry) throws Exception {
        tempDb = Files.createTempFile("usuarios-test-", ".db");
        tempDb.toFile().deleteOnExit();
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + tempDb.toAbsolutePath());
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void semillaAdminRegistroLoginYActualizacionSobreSqlite() throws Exception {
        String adminHash = UsuarioService.sha256("Admin1234");
        mockMvc.perform(post("/usuarios/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"admin@louaraya.cl\",\"passwordHash\":\"" + adminHash + "\",\"selectedRole\":\"ADMIN\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.role").value("ADMIN"));

        String clienteHash = UsuarioService.sha256("Clave123");
        mockMvc.perform(post("/usuarios/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"María\",\"email\":\"maria@correo.cl\",\"phone\":\"+56911112222\",\"passwordHash\":\"" + clienteHash + "\",\"address\":\"Santiago\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.email").value("maria@correo.cl"));

        mockMvc.perform(get("/usuarios/maria@correo.cl"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("María"));

        mockMvc.perform(put("/usuarios/2")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"María Paz\",\"email\":\"maria@correo.cl\",\"phone\":\"+56933334444\",\"address\":\"Providencia\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("María Paz"));
    }

    @Test
    void exponeDocumentacionOpenApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.info.title").value("Lou Araya Macramé - Usuarios Service"))
            .andExpect(jsonPath("$.paths['/usuarios/login']").exists());
    }
}
