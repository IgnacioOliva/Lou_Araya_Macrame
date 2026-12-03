package com.louaraya.comunicaciones.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.louaraya.comunicaciones.model.Notificacion;
import com.louaraya.comunicaciones.service.ComunicacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class EventosKafkaConsumer {

    public static final String TOPIC_SOLICITUDES = "solicitudes.eventos";
    public static final String TOPIC_USUARIOS = "usuarios.eventos";
    public static final String TOPIC_CATALOGO = "catalogo.eventos";

    private static final Logger log = LoggerFactory.getLogger(EventosKafkaConsumer.class);

    private final ComunicacionService comunicacionService;
    private final ObjectMapper objectMapper;

    public EventosKafkaConsumer(ComunicacionService comunicacionService, ObjectMapper objectMapper) {
        this.comunicacionService = comunicacionService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = TOPIC_SOLICITUDES, groupId = "comunicaciones-service-group")
    public void onSolicitudEvento(String payload) {
        try {
            JsonNode json = objectMapper.readTree(payload);
            String tipo = json.path("tipo").asText("SOLICITUD_CREADA");
            String solicitudId = json.path("solicitudId").asText("");
            String clientName = json.path("clientName").asText("Cliente");
            String eventType = json.path("eventType").asText("Cotización");
            String status = json.path("status").asText("PENDIENTE");

            if ("SOLICITUD_CREADA".equals(tipo)) {
                comunicacionService.crearNotificacion(new Notificacion(
                    null,
                    "Nueva Solicitud de Cotización (" + solicitudId + ")",
                    clientName + " ingresó una solicitud para '" + eventType + "'.",
                    "SOLICITUD",
                    "Ahora",
                    false,
                    "ADMINISTRADOR",
                    solicitudId
                ));
            } else {
                comunicacionService.crearNotificacion(new Notificacion(
                    null,
                    "Actualización de Solicitud " + solicitudId,
                    "Tu solicitud '" + eventType + "' cambió a estado " + status + ".",
                    "SOLICITUD",
                    "Ahora",
                    false,
                    "CLIENTE",
                    solicitudId
                ));
            }
        } catch (Exception e) {
            log.warn("No se pudo procesar evento Kafka en {}: {}", TOPIC_SOLICITUDES, e.getMessage());
        }
    }

    @KafkaListener(topics = TOPIC_USUARIOS, groupId = "comunicaciones-service-group")
    public void onUsuarioEvento(String payload) {
        try {
            JsonNode json = objectMapper.readTree(payload);
            String name = json.path("name").asText("Cliente");
            String email = json.path("email").asText("");
            comunicacionService.crearNotificacion(new Notificacion(
                null,
                "¡Bienvenido a Lou Araya Macramé, " + name + "!",
                "Tu cuenta (" + email + ") ya está activa. Explora el catálogo y solicita cotizaciones a medida.",
                "EVENTO",
                "Ahora",
                false,
                "CLIENTE",
                null
            ));
        } catch (Exception e) {
            log.warn("No se pudo procesar evento Kafka en {}: {}", TOPIC_USUARIOS, e.getMessage());
        }
    }

    @KafkaListener(topics = TOPIC_CATALOGO, groupId = "comunicaciones-service-group")
    public void onCatalogoEvento(String payload) {
        try {
            JsonNode json = objectMapper.readTree(payload);
            String tipo = json.path("tipo").asText("PRODUCTO_CREADO");
            String productoId = json.path("productoId").asText("");
            String name = json.path("name").asText("Nueva pieza");
            int priceClp = json.path("priceClp").asInt(0);

            String titulo = "PRODUCTO_CREADO".equals(tipo)
                ? "Nueva pieza en catálogo: " + name
                : "Pieza actualizada: " + name;
            comunicacionService.crearNotificacion(new Notificacion(
                null,
                titulo,
                "Disponible en Lou Araya Macramé por $" + priceClp + " CLP.",
                "PROMOCION",
                "Ahora",
                false,
                "CLIENTE",
                productoId
            ));
        } catch (Exception e) {
            log.warn("No se pudo procesar evento Kafka en {}: {}", TOPIC_CATALOGO, e.getMessage());
        }
    }
}
