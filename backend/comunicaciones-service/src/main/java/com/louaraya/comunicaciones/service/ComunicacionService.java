package com.louaraya.comunicaciones.service;

import com.louaraya.comunicaciones.model.Campana;
import com.louaraya.comunicaciones.model.CampanaDto;
import com.louaraya.comunicaciones.model.Notificacion;
import com.louaraya.comunicaciones.repository.CampanaRepository;
import com.louaraya.comunicaciones.repository.NotificacionRepository;
import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ComunicacionService {

    private final CampanaRepository campanaRepository;
    private final NotificacionRepository notificacionRepository;

    public ComunicacionService(
        CampanaRepository campanaRepository,
        NotificacionRepository notificacionRepository
    ) {
        this.campanaRepository = campanaRepository;
        this.notificacionRepository = notificacionRepository;
    }

    @PostConstruct
    public void sembrarDatosIniciales() {
        if (campanaRepository.count() == 0) {
            campanaRepository.saveAll(List.of(
                new Campana("CAMP-001", "Colección Matrimonios Primavera 2026",
                    "Piezas exclusivas para bodas de campo, playa y salones bohemios. Arcos, caminos de mesa y recuerdos tejidos.",
                    "MATRIMONIOS", "01/10/2025", "30/11/2025", "PUBLICADA", "PROD-001,PROD-005",
                    "¡Descubre la nueva colección de arcos y detalles para tu matrimonio soñado!", 142),
                new Campana("CAMP-002", "Campaña Festivales & Encomiendas Culturales",
                    "Estructuras a gran escala y montaje de fotocalls textiles para producciones de eventos masivos.",
                    "FESTIVALES", "15/11/2025", "15/01/2026", "PUBLICADA", "PROD-003",
                    "Lleva la magia del macramé a tu escenario o festival con diseños gigantes.", 89),
                new Campana("CAMP-003", "Línea Hogar & Calidez de Otoño",
                    "Tapices de pared, mantas textiles y lámparas artesanales en tonos tierra y beige.",
                    "INTERIORES", "01/03/2026", "30/04/2026", "BORRADOR", "PROD-002,PROD-004",
                    "Renueva tus ambientes con la calidez del macramé hecho a mano.", 0)
            ));
        }
        if (notificacionRepository.count() == 0) {
            notificacionRepository.saveAll(List.of(
                new Notificacion("NOT-001", "¡Nueva Colección Matrimonios Primavera!",
                    "Conoce las piezas exclusivas de macramé para bodas y eventos al aire libre. Ya disponible en el catálogo.",
                    "PROMOCION", "Hace 2 horas", false, "CLIENTE", "CAMP-001"),
                new Notificacion("NOT-002", "Nueva Solicitud de Cotización Ingresada",
                    "Gonzalo Morales ha solicitado cotización para 'Festival de Música Folk' (REQ-102).",
                    "SOLICITUD", "Hace 5 horas", false, "ADMINISTRADOR", "REQ-102"),
                new Notificacion("NOT-003", "Actualización de Cotización REQ-101",
                    "Tu solicitud 'Matrimonio al Aire Libre' tiene una propuesta de presupuesto disponible.",
                    "SOLICITUD", "Ayer, 18:30", true, "CLIENTE", "REQ-101"),
                new Notificacion("NOT-004", "Próximo Showroom en Parque Araucano",
                    "Estaremos exponiendo nuestras piezas este fin de semana. ¡Escanéa códigos QR en el stand para sorpresas!",
                    "EVENTO", "Hace 2 días", true, "CLIENTE", null)
            ));
        }
    }

    public List<CampanaDto> listarCampanas() {
        return campanaRepository.findAll().stream().map(CampanaDto::from).toList();
    }

    public CampanaDto crearCampana(CampanaDto dto) {
        Campana entity = dto.toEntity();
        if (entity.getId() == null || entity.getId().isBlank()) {
            entity.setId("CAMP-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        }
        return CampanaDto.from(campanaRepository.save(entity));
    }

    public Optional<CampanaDto> actualizarCampana(String id, CampanaDto dto) {
        if (!campanaRepository.existsById(id)) {
            return Optional.empty();
        }
        Campana entity = dto.toEntity();
        entity.setId(id);
        return Optional.of(CampanaDto.from(campanaRepository.save(entity)));
    }

    public boolean eliminarCampana(String id) {
        if (!campanaRepository.existsById(id)) {
            return false;
        }
        campanaRepository.deleteById(id);
        return true;
    }

    public List<Notificacion> listarNotificaciones() {
        return notificacionRepository.findAll();
    }

    public Notificacion crearNotificacion(Notificacion notificacion) {
        if (notificacion.getId() == null || notificacion.getId().isBlank()) {
            notificacion.setId("NOT-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        }
        return notificacionRepository.save(notificacion);
    }

    public Optional<Notificacion> actualizarNotificacion(String id, Notificacion datos) {
        if (!notificacionRepository.existsById(id)) {
            return Optional.empty();
        }
        datos.setId(id);
        return Optional.of(notificacionRepository.save(datos));
    }

    public boolean eliminarNotificacion(String id) {
        if (!notificacionRepository.existsById(id)) {
            return false;
        }
        notificacionRepository.deleteById(id);
        return true;
    }
}
