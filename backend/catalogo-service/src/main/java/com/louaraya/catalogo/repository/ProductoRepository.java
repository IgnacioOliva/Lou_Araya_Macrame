package com.louaraya.catalogo.repository;

import com.louaraya.catalogo.model.Producto;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, String> {
    Optional<Producto> findByQrCodeIgnoreCase(String qrCode);
}
