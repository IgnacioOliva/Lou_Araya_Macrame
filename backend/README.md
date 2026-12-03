# Backend de Microservicios Spring Boot + Apache Kafka (Lou Araya Macramé)

Backend multi-módulo en **Spring Boot 3.4.5** y **Java 21** con base de datos **SQLite** independiente por microservicio, comunicación asíncrona mediante **Apache Kafka (KRaft)** y un **API Gateway** en el puerto `8080`.

## Servicios y puertos

- `api-gateway` (`:8080`): Spring Cloud Gateway. Punto único de entrada para Android (`http://localhost:8080/`). Enruta `/productos/**`, `/imagenes/**`, `/eventos/**`, `/favoritos/**`, `/solicitudes/**`, `/usuarios/**`, `/campanas/**` y `/notificaciones/**`.
- `catalogo-service` (`:8081`, `backend/data/catalogo.db`):
  - CRUD `/productos` y búsqueda QR `/productos/qr/{code}` (siembra las 8 piezas base con rutas `/imagenes/...`).
  - Recursos estáticos `/imagenes/**` (11 imágenes `.png` de productos, banners y eventos).
  - CRUD `/eventos` para el mapa interactivo (siembra 6 ferias y showrooms).
  - Favoritos persistidos en `/favoritos/{profileId}` y `/favoritos/{profileId}/{productId}`.
  - Productor Kafka en el topic `catalogo.eventos`.
- `solicitudes-service` (`:8082`, `backend/data/solicitudes.db`):
  - CRUD `/solicitudes` con filtro opcional `?profileId=...`.
  - Productor Kafka en el topic `solicitudes.eventos`.
- `usuarios-service` (`:8083`, `backend/data/usuarios.db`):
  - `POST /usuarios/registro`, `POST /usuarios/login`, `GET /usuarios/{email}`, `PUT /usuarios/{id}` (siembra `admin@louaraya.cl` / `Admin1234`).
  - Productor Kafka en el topic `usuarios.eventos`.
- `comunicaciones-service` (`:8084`, `backend/data/comunicaciones.db`):
  - CRUD `/campanas` y `/notificaciones`.
  - Consumidor `@KafkaListener` en los topics `catalogo.eventos`, `solicitudes.eventos` y `usuarios.eventos` que persiste automáticamente notificaciones en `comunicaciones.db`.

## Apache Kafka (KRaft sin Zookeeper)

- **Opción 1 (Docker / laboratorio):** ejecutar `docker compose up -d` dentro de `backend/` (usa `backend/docker-compose.yml` con `apache/kafka:3.9.0` en `localhost:9092`).
- **Opción 2 (KRaft local en Windows):** extraer Apache Kafka en `backend/kafka`; el script `iniciar-microservicios.ps1` lo detecta, formatea el almacenamiento KRaft si hace falta y lo arranca automáticamente en `localhost:9092`.

## Documentación Swagger / OpenAPI

Cada microservicio expone su interfaz interactiva Swagger UI y su especificación OpenAPI:

- `catalogo-service`: `http://localhost:8081/swagger-ui.html` (`http://localhost:8081/v3/api-docs`)
- `solicitudes-service`: `http://localhost:8082/swagger-ui.html` (`http://localhost:8082/v3/api-docs`)
- `usuarios-service`: `http://localhost:8083/swagger-ui.html` (`http://localhost:8083/v3/api-docs`)
- `comunicaciones-service`: `http://localhost:8084/swagger-ui.html` (`http://localhost:8084/v3/api-docs`)

## Cómo iniciar todos los microservicios

Desde PowerShell en la raíz del proyecto:

```powershell
.\backend\iniciar-microservicios.ps1 -ConfigurarAdbReverse
```

Para iniciar sin levantar un broker Kafka externo (por ejemplo, si ya tienes uno corriendo o solo pruebas HTTP):

```powershell
.\backend\iniciar-microservicios.ps1 -ConfigurarAdbReverse -SinKafka
```

Para exponer el puerto `8080` al emulador o teléfono por USB manualmente:

```powershell
adb reverse tcp:8080 tcp:8080
```

## Cómo ejecutar las pruebas del backend (incluye `@EmbeddedKafka`)

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.12.1"
cd backend
& "$env:USERPROFILE\.gradle\wrapper\dists\gradle-9.6.0-bin\42k10rwplmzkhuboz9kdazi7s\gradle-9.6.0\bin\gradle.bat" test --console=plain
```
