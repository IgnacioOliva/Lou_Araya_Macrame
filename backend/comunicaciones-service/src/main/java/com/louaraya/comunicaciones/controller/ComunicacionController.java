package com.louaraya.comunicaciones.controller;

import com.louaraya.comunicaciones.model.CampanaDto;
import com.louaraya.comunicaciones.model.Notificacion;
import com.louaraya.comunicaciones.service.ComunicacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Comunicaciones", description = "CRUD de campañas de colecciones y notificaciones")
public class ComunicacionController {

    private final ComunicacionService service;

    public ComunicacionController(ComunicacionService service) {
        this.service = service;
    }

    @Operation(summary = "Listar todas las campañas")
    @GetMapping("/campanas")
    public List<CampanaDto> listarCampanas() {
        return service.listarCampanas();
    }

    @Operation(summary = "Crear una nueva campaña")
    @PostMapping("/campanas")
    public ResponseEntity<CampanaDto> crearCampana(@RequestBody CampanaDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearCampana(dto));
    }

    @Operation(summary = "Actualizar una campaña existente")
    @PutMapping("/campanas/{id}")
    public ResponseEntity<CampanaDto> actualizarCampana(@PathVariable String id, @RequestBody CampanaDto dto) {
        return service.actualizarCampana(id, dto)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar una campaña por su ID")
    @DeleteMapping("/campanas/{id}")
    public ResponseEntity<Void> eliminarCampana(@PathVariable String id) {
        return service.eliminarCampana(id)
            ? ResponseEntity.noContent().build()
            : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Listar todas las notificaciones")
    @GetMapping("/notificaciones")
    public List<Notificacion> listarNotificaciones() {
        return service.listarNotificaciones();
    }

    @Operation(summary = "Crear una nueva notificación")
    @PostMapping("/notificaciones")
    public ResponseEntity<Notificacion> crearNotificacion(@RequestBody Notificacion notificacion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearNotificacion(notificacion));
    }

    @Operation(summary = "Actualizar una notificación (ej. marcar como leída)")
    @PutMapping("/notificaciones/{id}")
    public ResponseEntity<Notificacion> actualizarNotificacion(
        @PathVariable String id,
        @RequestBody Notificacion notificacion
    ) {
        return service.actualizarNotificacion(id, notificacion)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar una notificación por su ID")
    @DeleteMapping("/notificaciones/{id}")
    public ResponseEntity<Void> eliminarNotificacion(@PathVariable String id) {
        return service.eliminarNotificacion(id)
            ? ResponseEntity.noContent().build()
            : ResponseEntity.notFound().build();
    }
}
