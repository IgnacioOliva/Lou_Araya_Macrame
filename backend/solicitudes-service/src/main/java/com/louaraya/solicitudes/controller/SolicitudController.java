package com.louaraya.solicitudes.controller;

import com.louaraya.solicitudes.model.Solicitud;
import com.louaraya.solicitudes.service.SolicitudService;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/solicitudes")
@Tag(name = "Solicitudes", description = "CRUD de cotizaciones y pedidos personalizados")
public class SolicitudController {

    private final SolicitudService service;

    public SolicitudController(SolicitudService service) {
        this.service = service;
    }

    @Operation(summary = "Listar solicitudes (opcionalmente filtradas por profileId)")
    @GetMapping
    public List<Solicitud> listar(@RequestParam(required = false) String profileId) {
        return service.listar(profileId);
    }

    @Operation(summary = "Obtener una solicitud por su ID")
    @GetMapping("/{id}")
    public ResponseEntity<Solicitud> obtener(@PathVariable String id) {
        return service.buscarPorId(id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Crear una nueva solicitud de cotización")
    @PostMapping
    public ResponseEntity<Solicitud> crear(@RequestBody Solicitud solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(solicitud));
    }

    @Operation(summary = "Actualizar estado, presupuesto o notas de una solicitud")
    @PutMapping("/{id}")
    public ResponseEntity<Solicitud> actualizar(@PathVariable String id, @RequestBody Solicitud solicitud) {
        return service.actualizar(id, solicitud)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar una solicitud por su ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        return service.eliminar(id)
            ? ResponseEntity.noContent().build()
            : ResponseEntity.notFound().build();
    }
}
