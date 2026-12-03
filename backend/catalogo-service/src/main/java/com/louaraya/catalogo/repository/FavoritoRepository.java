package com.louaraya.catalogo.repository;

import com.louaraya.catalogo.model.Favorito;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FavoritoRepository extends JpaRepository<Favorito, String> {
    List<Favorito> findByProfileIdIgnoreCaseOrderBySavedAtDesc(String profileId);
}
