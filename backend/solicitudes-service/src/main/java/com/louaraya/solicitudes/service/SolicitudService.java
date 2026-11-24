package com.louaraya.solicitudes.service;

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

    public SolicitudService(SolicitudRepository repository) {
        this.repository = repository;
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
        return repository.save(solicitud);
    }

    public Optional<Solicitud> actualizar(String id, Solicitud datos) {
        if (!repository.existsById(id)) {
            return Optional.empty();
        }
        datos.setId(id);
        return Optional.of(repository.save(datos));
    }

    public boolean eliminar(String id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }
}
