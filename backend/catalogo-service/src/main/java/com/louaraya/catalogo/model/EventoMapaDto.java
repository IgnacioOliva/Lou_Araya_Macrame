package com.louaraya.catalogo.model;

import java.util.Arrays;
import java.util.List;

public record EventoMapaDto(
    Integer id,
    String nombre,
    String tipo,
    String fecha,
    String lugar,
    List<String> etiquetas,
    double latitud,
    double longitud,
    String imagenUrl
) {
    public static EventoMapaDto from(EventoMapa entity) {
        List<String> tags = (entity.getEtiquetasCsv() == null || entity.getEtiquetasCsv().isBlank())
            ? List.of()
            : Arrays.stream(entity.getEtiquetasCsv().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        return new EventoMapaDto(
            entity.getId(),
            entity.getNombre(),
            entity.getTipo(),
            entity.getFecha(),
            entity.getLugar(),
            tags,
            entity.getLatitud(),
            entity.getLongitud(),
            entity.getImagenUrl()
        );
    }

    public EventoMapa toEntity() {
        String csv = etiquetas == null ? "" : String.join(",", etiquetas);
        return new EventoMapa(id, nombre, tipo, fecha, lugar, csv, latitud, longitud, imagenUrl);
    }
}
