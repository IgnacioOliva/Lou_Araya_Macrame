package com.louaraya.solicitudes.repository;

import com.louaraya.solicitudes.model.Solicitud;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitudRepository extends JpaRepository<Solicitud, String> {
    List<Solicitud> findByProfileIdIgnoreCase(String profileId);
}
