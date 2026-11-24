package com.louaraya.comunicaciones.repository;

import com.louaraya.comunicaciones.model.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificacionRepository extends JpaRepository<Notificacion, String> {
}
