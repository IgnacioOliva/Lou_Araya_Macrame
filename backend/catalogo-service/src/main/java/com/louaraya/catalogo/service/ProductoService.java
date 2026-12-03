package com.louaraya.catalogo.service;

import com.louaraya.catalogo.kafka.ProductoEventProducer;
import com.louaraya.catalogo.model.Producto;
import com.louaraya.catalogo.repository.ProductoRepository;
import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ProductoService {

    private final ProductoRepository repository;
    private final ProductoEventProducer eventProducer;

    public ProductoService(ProductoRepository repository, ProductoEventProducer eventProducer) {
        this.repository = repository;
        this.eventProducer = eventProducer;
    }

    @PostConstruct
    public void sembrarCatalogoInicial() {
        List<Producto> semillas = List.of(
            new Producto("p-aura", "Arco nupcial Aura",
                "Arco de nudos abiertos para ceremonias al aire libre. El algodón crudo se sostiene en un marco de madera y deja pasar la luz.",
                "MATRIMONIOS", 189000, 180, 220, "Algodón crudo y madera", "A_PEDIDO", "LAM-001", "Colección Votos", 0xFFF3E6D4, 0xFF6E3B2E, "/imagenes/producto_arco.png"),
            new Producto("p-olivo", "Camino de mesa Olivo",
                "Camino de nudos planos para mesas largas. El ritmo del algodón aporta textura sin tapar la vajilla.",
                "INTERIORES", 64000, 40, 180, "Algodón", "DISPONIBLE", "LAM-002", "Colección Casa", 0xFFE7E1C8, 0xFF3E4A32, "/imagenes/producto_tapiz.png"),
            new Producto("p-sol", "Atrapasol Festival",
                "Pieza liviana para colgar sobre escenarios y puestos. El yute y las cuentas marcan el paso de la luz.",
                "FESTIVALES", 42000, 30, 90, "Yute y cuentas de madera", "DISPONIBLE", "LAM-003", "Colección Aire", 0xFFF6D27A, 0xFF8A4B2F, "/imagenes/producto_colgante.png"),
            new Producto("p-duna", "Lámpara colgante Duna",
                "Pantalla tejida que suaviza la luz. Los aros de madera mantienen la forma del lino.",
                "INTERIORES", 98000, 45, 70, "Lino y aros de madera", "DISPONIBLE", "LAM-004", "Colección Casa", 0xFFEAD7C2, 0xFF8C5A3C, "/imagenes/producto_colgante.png"),
            new Producto("p-luma", "Telón ceremonial Luma",
                "Fondo de gran formato para el altar o el muro de fotos. Se confecciona a pedido e incorpora flores secas en los extremos.",
                "MATRIMONIOS", 240000, 200, 250, "Algodón y flores secas", "A_PEDIDO", "LAM-005", "Colección Votos", 0xFFF7F1EA, 0xFF4E3B46, "/imagenes/banner_bodas.png"),
            new Producto("p-guirnalda", "Guirnalda de escenario",
                "Guirnalda larga para bordes de tarima. El yute resiste el uso en exteriores y se arma según el ancho del escenario.",
                "FESTIVALES", 76000, 15, 300, "Yute", "A_PEDIDO", "LAM-006", "Colección Aire", 0xFFE6C07B, 0xFF2F3D38, "/imagenes/fondo_macrame.png"),
            new Producto("p-bosque", "Tapiz mural Bosque",
                "Tapiz de nudos densos y flecos largos. La lana aporta volumen sobre una base de algodón.",
                "INTERIORES", 112000, 80, 120, "Algodón y lana", "DISPONIBLE", "LAM-007", "Colección Casa", 0xFFD7CBB8, 0xFF3F4F3A, "/imagenes/producto_tapiz.png"),
            new Producto("p-ritual", "Centro de mesa Ritual",
                "Centro pequeño para mesas de invitados. El lino se anuda en círculo y puede repetirse a lo largo del salón.",
                "MATRIMONIOS", 38000, 25, 25, "Lino", "DISPONIBLE", "LAM-008", "Colección Votos", 0xFFF4E4D4, 0xFF7A5344, "/imagenes/producto_arco.png")
        );
        if (repository.count() == 0) {
            repository.saveAll(semillas);
            return;
        }
        for (Producto semilla : semillas) {
            repository.findById(semilla.getId()).ifPresent(existente -> {
                if (existente.getImagePath() == null || existente.getImagePath().isBlank()) {
                    existente.setImagePath(semilla.getImagePath());
                    repository.save(existente);
                }
            });
        }
    }

    public List<Producto> listar() {
        return repository.findAll();
    }

    public Optional<Producto> buscarPorId(String id) {
        return repository.findById(id);
    }

    public Optional<Producto> buscarPorQr(String code) {
        return repository.findByQrCodeIgnoreCase(code);
    }

    public Producto crear(Producto producto) {
        if (producto.getId() == null || producto.getId().isBlank()) {
            producto.setId("p-" + UUID.randomUUID().toString().substring(0, 8));
        }
        if (producto.getImagePath() == null) {
            producto.setImagePath("");
        }
        Producto guardado = repository.save(producto);
        eventProducer.publicarEvento("PRODUCTO_CREADO", guardado);
        return guardado;
    }

    public Optional<Producto> actualizar(String id, Producto datos) {
        if (!repository.existsById(id)) {
            return Optional.empty();
        }
        datos.setId(id);
        if (datos.getImagePath() == null) {
            datos.setImagePath("");
        }
        Producto actualizado = repository.save(datos);
        eventProducer.publicarEvento("PRODUCTO_ACTUALIZADO", actualizado);
        return Optional.of(actualizado);
    }

    public boolean eliminar(String id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }
}
