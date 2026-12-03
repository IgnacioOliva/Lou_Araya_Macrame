package com.louaraya.catalogo.service;

import com.louaraya.catalogo.model.EventoMapa;
import com.louaraya.catalogo.model.EventoMapaDto;
import com.louaraya.catalogo.repository.EventoMapaRepository;
import jakarta.annotation.PostConstruct;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class EventoMapaService {

    private final EventoMapaRepository repository;

    public EventoMapaService(EventoMapaRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    public void sembrarEventosIniciales() {
        if (repository.count() > 0) {
            return;
        }
        repository.saveAll(List.of(
            new EventoMapa(1, "Feria Pueblo Artesanal", "FERIA", "12 - 14 Nov 2026",
                "Parque Bicentenario, Vitacura", "Feria,Artesanía local", -33.4004, -70.5993, "/imagenes/feria_artesanal.png"),
            new EventoMapa(2, "Showroom Macramé Hogar", "SHOWROOM", "20 Nov 2026",
                "Barrio Italia, Providencia", "Showroom,Decoración", -33.4425, -70.6260, "/imagenes/showroom.png"),
            new EventoMapa(3, "Expo Bodas de Ensueño", "EVENTO", "5 - 6 Dic 2026",
                "Centro de Eventos, Huechuraba", "Evento,Bodas", -33.3870, -70.6700, "/imagenes/expo.png"),
            new EventoMapa(4, "Feria de Diseño Las Condes", "FERIA", "28 Nov 2026",
                "Parque Araucano, Las Condes", "Feria,Diseño", -33.4046, -70.5742, "/imagenes/feria2.png"),
            new EventoMapa(5, "Showroom Taller Ñuñoa", "SHOWROOM", "Todo noviembre",
                "Plaza Ñuñoa, Ñuñoa", "Showroom,Taller abierto", -33.4570, -70.5990, "/imagenes/showroom2.png"),
            new EventoMapa(6, "Feria Navideña Santiago", "FERIA", "10 - 20 Dic 2026",
                "Barrio Lastarria, Santiago", "Feria,Navidad", -33.4380, -70.6410, "/imagenes/feria_nav.png")
        ));
    }

    public List<EventoMapaDto> listar() {
        return repository.findAll().stream().map(EventoMapaDto::from).toList();
    }

    public EventoMapaDto crear(EventoMapaDto dto) {
        EventoMapa entity = dto.toEntity();
        if (entity.getId() == null) {
            int nextId = repository.findAll().stream()
                .mapToInt(e -> e.getId() != null ? e.getId() : 0)
                .max()
                .orElse(0) + 1;
            entity.setId(nextId);
        }
        return EventoMapaDto.from(repository.save(entity));
    }
}
