package com.louaraya.catalogo.controller;

import com.louaraya.catalogo.model.Favorito;
import com.louaraya.catalogo.repository.FavoritoRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/favoritos")
@Tag(name = "Favoritos", description = "Gestión remota de piezas favoritas por perfil de usuario")
public class FavoritoController {

    private final FavoritoRepository repository;

    public FavoritoController(FavoritoRepository repository) {
        this.repository = repository;
    }

    @Operation(summary = "Obtener los IDs de productos favoritos de un perfil")
    @GetMapping("/{profileId}")
    public List<String> listarPorPerfil(@PathVariable String profileId) {
        return repository.findByProfileIdIgnoreCaseOrderBySavedAtDesc(profileId)
            .stream()
            .map(Favorito::getProductId)
            .toList();
    }

    @Operation(summary = "Agregar un producto a favoritos")
    @PostMapping("/{profileId}/{productId}")
    public ResponseEntity<Void> agregar(@PathVariable String profileId, @PathVariable String productId) {
        repository.save(new Favorito(profileId, productId, System.currentTimeMillis()));
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "Eliminar un producto de favoritos")
    @DeleteMapping("/{profileId}/{productId}")
    public ResponseEntity<Void> eliminar(@PathVariable String profileId, @PathVariable String productId) {
        String id = Favorito.buildId(profileId, productId);
        if (repository.existsById(id)) {
            repository.deleteById(id);
        }
        return ResponseEntity.noContent().build();
    }
}
