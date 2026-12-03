package com.louaraya.usuarios.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.louaraya.usuarios.model.Usuario;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class UsuarioEventProducer {

    public static final String TOPIC = "usuarios.eventos";
    private static final Logger log = LoggerFactory.getLogger(UsuarioEventProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public UsuarioEventProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publicarRegistro(Usuario usuario) {
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("tipo", "USUARIO_REGISTRADO");
            payload.put("usuarioId", usuario.getId());
            payload.put("name", usuario.getName());
            payload.put("email", usuario.getEmail());
            payload.put("role", usuario.getRole());
            String json = objectMapper.writeValueAsString(payload);
            kafkaTemplate.send(TOPIC, usuario.getEmail(), json)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.warn("No se pudo publicar evento Kafka en {}: {}", TOPIC, ex.getMessage());
                    }
                });
        } catch (Exception e) {
            log.warn("Error serializando/publicando evento Kafka de usuario {}: {}", usuario.getEmail(), e.getMessage());
        }
    }
}
