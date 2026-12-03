package com.louaraya.solicitudes.service;

import com.louaraya.solicitudes.kafka.SolicitudEventProducer;
import com.louaraya.solicitudes.model.Solicitud;
import com.louaraya.solicitudes.repository.SolicitudRepository;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class SolicitudService {

    private final SolicitudRepository repository;
    private final SolicitudEventProducer eventProducer;

    public SolicitudService(SolicitudRepository repository, SolicitudEventProducer eventProducer) {
        this.repository = repository;
        this.eventProducer = eventProducer;
    }

    public List<Solicitud> listar(String profileId) {
        if (profileId != null && !profileId.isBlank()) {
            return repository.findByProfileIdIgnoreCase(profileId.trim());
        }
        return repository.findAll();
    }

    public Optional<Solicitud> buscarPorId(String id) {
        return repository.findById(id);
    }

    public Solicitud crear(Solicitud solicitud) {
        if (solicitud.getId() == null || solicitud.getId().isBlank()) {
            String sufijo = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase(Locale.ROOT);
            solicitud.setId("LAM-COT-" + sufijo);
        }
        Solicitud guardada = repository.save(solicitud);
        eventProducer.publicarEvento("SOLICITUD_CREADA", guardada);
        return guardada;
    }

    public Optional<Solicitud> actualizar(String id, Solicitud datos) {
        if (!repository.existsById(id)) {
            return Optional.empty();
        }
        datos.setId(id);
        Solicitud actualizada = repository.save(datos);
        eventProducer.publicarEvento("SOLICITUD_ACTUALIZADA", actualizada);
        return Optional.of(actualizada);
    }

    public boolean eliminar(String id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }
}
