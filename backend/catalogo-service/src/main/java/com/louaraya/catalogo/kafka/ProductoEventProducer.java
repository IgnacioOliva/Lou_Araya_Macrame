package com.louaraya.catalogo.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.louaraya.catalogo.model.Producto;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class ProductoEventProducer {

    public static final String TOPIC = "catalogo.eventos";
    private static final Logger log = LoggerFactory.getLogger(ProductoEventProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public ProductoEventProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publicarEvento(String tipo, Producto producto) {
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("tipo", tipo);
            payload.put("productoId", producto.getId());
            payload.put("name", producto.getName());
            payload.put("category", producto.getCategory());
            payload.put("priceClp", producto.getPriceClp());
            payload.put("availability", producto.getAvailability());
            String json = objectMapper.writeValueAsString(payload);
            kafkaTemplate.send(TOPIC, producto.getId(), json)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.warn("No se pudo publicar evento Kafka en {}: {}", TOPIC, ex.getMessage());
                    }
                });
        } catch (Exception e) {
            log.warn("Error serializando/publicando evento Kafka de producto {}: {}", producto.getId(), e.getMessage());
        }
    }
}
