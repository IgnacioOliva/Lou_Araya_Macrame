package com.louaraya.solicitudes.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.louaraya.solicitudes.model.Solicitud;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class SolicitudEventProducer {

    public static final String TOPIC = "solicitudes.eventos";
    private static final Logger log = LoggerFactory.getLogger(SolicitudEventProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public SolicitudEventProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publicarEvento(String tipo, Solicitud solicitud) {
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("tipo", tipo);
            payload.put("solicitudId", solicitud.getId());
            payload.put("profileId", solicitud.getProfileId());
            payload.put("clientName", solicitud.getClientName());
            payload.put("eventType", solicitud.getEventType());
            payload.put("status", solicitud.getStatus());
            payload.put("estimatedBudget", solicitud.getEstimatedBudget());
            String json = objectMapper.writeValueAsString(payload);
            kafkaTemplate.send(TOPIC, solicitud.getId(), json)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.warn("No se pudo publicar evento Kafka en {}: {}", TOPIC, ex.getMessage());
                    }
                });
        } catch (Exception e) {
            log.warn("Error serializando/publicando evento Kafka de solicitud {}: {}", solicitud.getId(), e.getMessage());
        }
    }
}
