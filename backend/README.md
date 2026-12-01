# Backend de Microservicios Spring Boot (Lou Araya Macramé)

Backend multi-módulo en **Spring Boot 3.4** y **Java 21** con base de datos **SQLite** independiente por microservicio y un **API Gateway** en el puerto `8080`.

## Servicios y puertos

- `api-gateway` (`:8080`): Spring Cloud Gateway. Punto único de entrada para Android (`http://localhost:8080/`).
- `catalogo-service` (`:8081`, `backend/data/catalogo.db`): CRUD `/productos` y búsqueda QR `/productos/qr/{code}`. Siembra las 8 piezas base.
- `solicitudes-service` (`:8082`, `backend/data/solicitudes.db`): CRUD `/solicitudes` con filtro opcional `?profileId=...`.
- `usuarios-service` (`:8083`, `backend/data/usuarios.db`): `POST /usuarios/registro`, `POST /usuarios/login`, `GET /usuarios/{email}`, `PUT /usuarios/{id}`. Siembra `admin@louaraya.cl` / `Admin1234`.
- `comunicaciones-service` (`:8084`, `backend/data/comunicaciones.db`): CRUD `/campanas` y `/notificaciones`. Siembra campañas y avisos iniciales.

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

Para exponer el puerto `8080` al emulador o teléfono por USB manualmente:

```powershell
adb reverse tcp:8080 tcp:8080
```

## Cómo ejecutar las pruebas del backend

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.12.1"
cd backend
& "$env:USERPROFILE\.gradle\wrapper\dists\gradle-8.13-bin\5xuhj0ry160q40clulazy9h7d\gradle-8.13\bin\gradle.bat" test --console=plain
```
