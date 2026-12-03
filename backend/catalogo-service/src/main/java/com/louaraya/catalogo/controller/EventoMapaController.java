package com.louaraya.catalogo.controller;

import com.louaraya.catalogo.model.EventoMapaDto;
import com.louaraya.catalogo.service.EventoMapaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/eventos")
@Tag(name = "Eventos del Mapa", description = "Ferias, showrooms y eventos georreferenciados")
public class EventoMapaController {

    private final EventoMapaService service;

    public EventoMapaController(EventoMapaService service) {
        this.service = service;
    }

    @Operation(summary = "Listar ferias y showrooms")
    @GetMapping
    public List<EventoMapaDto> listar() {
        return service.listar();
    }

    @Operation(summary = "Crear un nuevo evento en el mapa")
    @PostMapping
    public ResponseEntity<EventoMapaDto> crear(@RequestBody EventoMapaDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto));
    }
}
