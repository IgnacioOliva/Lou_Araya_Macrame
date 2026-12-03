package com.louaraya.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.RouteLocator;

@SpringBootTest
class ApiGatewayApplicationTests {

    @Autowired
    private RouteLocator routeLocator;

    @Test
    void cargaRutasDeTodosLosMicroservicios() {
        var ids = routeLocator.getRoutes().map(r -> r.getId()).collectList().block();
        assertThat(ids).contains(
            "catalogo-service",
            "catalogo-imagenes",
            "catalogo-eventos",
            "catalogo-favoritos",
            "solicitudes-service",
            "usuarios-service",
            "comunicaciones-campanas",
            "comunicaciones-notificaciones"
        );
    }
}
