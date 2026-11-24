package com.louaraya.comunicaciones.controller;

import com.louaraya.comunicaciones.model.CampanaDto;
import com.louaraya.comunicaciones.model.Notificacion;
import com.louaraya.comunicaciones.service.ComunicacionService;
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
public class ComunicacionController {

    private final ComunicacionService service;

    public ComunicacionController(ComunicacionService service) {
        this.service = service;
    }

    @GetMapping("/campanas")
    public List<CampanaDto> listarCampanas() {
        return service.listarCampanas();
    }

    @PostMapping("/campanas")
    public ResponseEntity<CampanaDto> crearCampana(@RequestBody CampanaDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearCampana(dto));
    }

    @PutMapping("/campanas/{id}")
    public ResponseEntity<CampanaDto> actualizarCampana(@PathVariable String id, @RequestBody CampanaDto dto) {
        return service.actualizarCampana(id, dto)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/campanas/{id}")
    public ResponseEntity<Void> eliminarCampana(@PathVariable String id) {
        return service.eliminarCampana(id)
            ? ResponseEntity.noContent().build()
            : ResponseEntity.notFound().build();
    }

    @GetMapping("/notificaciones")
    public List<Notificacion> listarNotificaciones() {
        return service.listarNotificaciones();
    }

    @PostMapping("/notificaciones")
    public ResponseEntity<Notificacion> crearNotificacion(@RequestBody Notificacion notificacion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearNotificacion(notificacion));
    }

    @PutMapping("/notificaciones/{id}")
    public ResponseEntity<Notificacion> actualizarNotificacion(
        @PathVariable String id,
        @RequestBody Notificacion notificacion
    ) {
        return service.actualizarNotificacion(id, notificacion)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/notificaciones/{id}")
    public ResponseEntity<Void> eliminarNotificacion(@PathVariable String id) {
        return service.eliminarNotificacion(id)
            ? ResponseEntity.noContent().build()
            : ResponseEntity.notFound().build();
    }
}
