# Lou Araya Macramé — App Móvil y Microservicios

> **Evaluación Parcial 4 — Desarrollo de Aplicaciones Móviles (`DSY1105`)**  
> Aplicación móvil nativa en **Kotlin + Jetpack Compose** (arquitectura **MVVM**), integrada en tiempo real con una arquitectura propia de **4 microservicios Spring Boot + API Gateway + Apache Kafka**, consumo de **API externa (`mindicador.cl`) vía Retrofit**, pruebas unitarias JVM con cobertura **≥ 80%** y generación de **APK firmado digitalmente (`.jks`)**.

---

## 1. Nombre del proyecto y contexto

**Lou Araya Macramé** es una plataforma móvil para la gestión y comercialización de piezas artesanales de macramé hechas a mano (tapices, cortinas, arcos de boda, lámparas, colgantes y diseños a medida), que conecta a clientes finales con el taller y el equipo administrador.

La aplicación depende al **100% del backend** (datos, autenticación, favoritos, eventos del mapa e imágenes de piezas y banners servidos desde `catalogo-service` a través del API Gateway): si el backend no está activo, la aplicación muestra estados de error de conexión claros con opción de **Reintentar** en lugar de mostrar datos de respaldo locales.

---

## 2. Integrantes

- **Alexander Misetich**
- **Leonardo Bravo**
- **Ignacio Oliva**

---

## 3. Funcionalidades y arquitectura

### 3.1 Funcionalidades de la aplicación móvil

| Perfil | Funcionalidades implementadas |
|---|---|
| **Cliente** | Bienvenida y autenticación (Login / Registro contra `usuarios-service`), edición de perfil de usuario, pantalla de inicio con piezas destacadas, catálogo filtrable por categoría y búsqueda, visualización de precios en **CLP** y precio referencial en **USD** en tiempo real (`mindicador.cl`), detalle de producto, favoritos persistidos en el backend, solicitud de cotización personalizada con validación de formulario y listado de solicitudes propias, escáner QR con CameraX + ML Kit para resolver productos vía `/productos/qr/{code}`, mapa interactivo (OpenStreetMap / `osmdroid`) con ferias y showrooms obtenidos desde `/eventos`, campañas y notificaciones. |
| **Administrador** | Acceso con cuenta administradora (`admin@louaraya.cl` / `Admin1234`), gestión CRUD completa de productos del catálogo (crear, editar, activar/desactivar, eliminar), gestión de solicitudes de cotización con cambio de estado (`Pendiente`, `En diseño`, `Aprobada`, `Rechazada`, `Completada`), creación y gestión de campañas promocionales y panel de notificaciones (incluyendo avisos generados automáticamente vía **Apache Kafka**). |

### 3.2 Arquitectura del sistema

```mermaid
flowchart TB
    subgraph androidApp [App Android - Kotlin + Jetpack Compose + MVVM]
        Views[Pantallas Compose]
        VMs[ViewModels StateFlow]
        Repos[Repositorios Retrofit]
        ExtApi[MindicadorApiService Retrofit]
        Views --> VMs
        VMs --> Repos
        VMs --> ExtApi
    end

    ExtApi -->|"GET /api/dolar"| Mindicador["mindicador.cl (API Externa)"]
    Repos -->|"HTTP :8080 (adb reverse)"| Gateway["api-gateway :8080"]

    subgraph backendCluster [Backend Spring Boot 3.4 + SQLite + Apache Kafka]
        Gateway -->|"/productos/** /imagenes/** /eventos/** /favoritos/**"| Catalogo["catalogo-service :8081"]
        Gateway -->|"/solicitudes/**"| Solicitudes["solicitudes-service :8082"]
        Gateway -->|"/usuarios/**"| Usuarios["usuarios-service :8083"]
        Gateway -->|"/campanas/** /notificaciones/**"| Comunicaciones["comunicaciones-service :8084"]

        Kafka["Apache Kafka KRaft :9092"]
        Catalogo -->|"Publica catalogo.eventos"| Kafka
        Solicitudes -->|"Publica solicitudes.eventos"| Kafka
        Usuarios -->|"Publica usuarios.eventos"| Kafka
        Kafka -->|"Consume y persiste notificaciones"| Comunicaciones
    end
```

### 3.3 Tecnologías principales

- **Frontend Android:** Kotlin, Jetpack Compose (Material 3), Navigation Compose, ViewModel + StateFlow, Coroutines, Retrofit 2 + Gson, OkHttp, CameraX + ML Kit Barcode Scanning, OSMDroid, JUnit 4, MockK, Kotest, `kotlinx-coroutines-test`, JaCoCo `0.8.13`.
- **Backend Microservicios:** Java 21, Spring Boot `3.4.5`, Spring Cloud Gateway, Spring Data JPA + SQLite (base de datos independiente por servicio), Spring Kafka (`spring-kafka`), Apache Kafka (modo KRaft sin Zookeeper), Springdoc OpenAPI / Swagger UI.

---

## 4. Endpoints utilizados

### 4.1 API externa (Retrofit — `IE 3.1.4`)

Integrada de forma independiente mediante `MindicadorApiService` + `IndicadorRepository` (sin interferir con los microservicios propios) y visible en `CatalogScreen`, `ProductCard` y `ProductDetailScreen`:

| Método | URL completa | Uso en la app |
|---|---|---|
| `GET` | `https://mindicador.cl/api/dolar` | Obtiene el tipo de cambio vigente del dólar en CLP para mostrar la insignia **Dólar hoy** y calcular el precio referencial en **USD** de cada pieza de macramé. |

### 4.2 Microservicios propios (a través de `api-gateway` en `http://localhost:8080`)

| Microservicio (puerto) | Método | Endpoint | Descripción |
|---|---|---|---|
| **catalogo-service** (`:8081`) | `GET` | `/productos` | Lista el catálogo completo de productos (con filtro opcional `?soloActivos=true`). |
| | `GET` | `/productos/{id}` | Obtiene el detalle de un producto por ID. |
| | `GET` | `/productos/qr/{code}` | Resuelve un producto a partir del código QR escaneado. |
| | `POST` | `/productos` | Crea un nuevo producto y publica evento en Kafka (`catalogo.eventos`). |
| | `PUT` | `/productos/{id}` | Actualiza un producto y publica evento en Kafka (`catalogo.eventos`). |
| | `DELETE` | `/productos/{id}` | Elimina un producto del catálogo. |
| | `GET` | `/imagenes/{archivo}` | Sirve las imágenes estáticas (`.png`) de productos, banners y eventos. |
| | `GET` / `POST` | `/eventos` | Lista o crea ferias, exposiciones y showrooms para el mapa interactivo. |
| | `GET` / `POST` / `DELETE` | `/favoritos/{profileId}` y `/favoritos/{profileId}/{productId}` | Gestiona los favoritos persistidos por usuario. |
| **solicitudes-service** (`:8082`) | `GET` | `/solicitudes` | Lista cotizaciones (opcional `?profileId=...`). |
| | `POST` | `/solicitudes` | Registra una cotización y publica evento en Kafka (`solicitudes.eventos`). |
| | `PUT` | `/solicitudes/{id}` | Actualiza el estado de una solicitud y publica evento en Kafka (`solicitudes.eventos`). |
| | `DELETE` | `/solicitudes/{id}` | Elimina una solicitud de cotización. |
| **usuarios-service** (`:8083`) | `POST` | `/usuarios/registro` | Registra un nuevo cliente y publica evento en Kafka (`usuarios.eventos`). |
| | `POST` | `/usuarios/login` | Autentica credenciales de cliente o administrador. |
| | `GET` | `/usuarios/{email}` | Obtiene el perfil del usuario por correo. |
| | `PUT` | `/usuarios/{id}` | Actualiza datos de perfil del usuario. |
| **comunicaciones-service** (`:8084`) | `GET` / `POST` / `PUT` / `DELETE` | `/campanas`, `/campanas/{id}` | CRUD de campañas promocionales. |
| | `GET` / `POST` / `PATCH` / `DELETE` | `/notificaciones`, `/notificaciones/{id}/leida`, `/notificaciones/{id}` | Consulta, creación, marcado de lectura y eliminación de notificaciones (alimentado también por eventos Kafka). |

### 4.3 Comunicación asíncrona con Apache Kafka

| Topic | Productor | Consumidor | Efecto de negocio |
|---|---|---|---|
| `catalogo.eventos` | `catalogo-service` (`ProductoEventProducer`) | `comunicaciones-service` (`EventosKafkaConsumer`) | Genera notificación automática al crear o actualizar una pieza del catálogo. |
| `solicitudes.eventos` | `solicitudes-service` (`SolicitudEventProducer`) | `comunicaciones-service` (`EventosKafkaConsumer`) | Notifica al administrador ante nuevas cotizaciones y al cliente cuando cambia el estado de su solicitud. |
| `usuarios.eventos` | `usuarios-service` (`UsuarioEventProducer`) | `comunicaciones-service` (`EventosKafkaConsumer`) | Genera notificación automática de bienvenida al registrarse un nuevo usuario. |

### 4.4 Documentación interactiva Swagger / OpenAPI

- **Catálogo:** `http://localhost:8081/swagger-ui.html`
- **Solicitudes:** `http://localhost:8082/swagger-ui.html`
- **Usuarios:** `http://localhost:8083/swagger-ui.html`
- **Comunicaciones:** `http://localhost:8084/swagger-ui.html`

---

## 5. Pasos para ejecutar el proyecto

### 5.1 Requisitos previos

- **JDK 21** instalado (para Spring Boot y Kafka) y **Android Studio** (con Android SDK y `adb`).
- Emulador Android (`minSdk = 26`, Android 8.0+) o dispositivo físico conectado por USB con **Depuración USB** habilitada.
- (Opcional) **Docker Desktop** o **Apache Kafka** en modo KRaft extraído en `backend/kafka` para ejecutar el broker en `localhost:9092`.

### 5.2 Levantar Apache Kafka y los 5 módulos del Backend

**Opción A — Script automatizado en PowerShell (recomendado en Windows):**

El script detecta automáticamente Kafka (en `backend/kafka` en modo KRaft local o mediante `backend/docker-compose.yml` si Docker está disponible), inicia los 4 microservicios + el API Gateway y configura `adb reverse`:

```powershell
.\backend\iniciar-microservicios.ps1 -ConfigurarAdbReverse
```

> Si en un equipo puntual deseas levantar los microservicios sin iniciar el broker externo de Kafka, agrega `-SinKafka`.

**Opción B — Levantar Apache Kafka manualmente con Docker (laboratorio):**

```powershell
cd backend
docker compose up -d
```

**Exponer el API Gateway (`:8080`) al emulador o teléfono por USB:**

```powershell
adb reverse tcp:8080 tcp:8080
```

Puedes verificar que el Gateway responde abriendo `http://localhost:8080/productos` o `http://localhost:8080/eventos`.

### 5.3 Ejecutar la aplicación Android

1. Abre la carpeta raíz `Lou_Araya_Macrame` en **Android Studio**.
2. Espera a que finalice **Gradle Sync**.
3. Asegúrate de tener corriendo el backend y `adb reverse tcp:8080 tcp:8080`.
4. Selecciona el emulador o dispositivo físico y presiona **Run ▶** (o ejecuta `.\gradlew.bat installDebug`).
5. **Credenciales de administrador precargadas:** `admin@louaraya.cl` / `Admin1234` (o crea una cuenta cliente desde **Registrarse**).

### 5.4 Ejecutar pruebas unitarias y reporte de cobertura (≥ 80%)

**Desde Android Studio:**
- Clic derecho sobre `app/src/test/java/com/example/lou_araya_macram` → **Run 'Tests in ...' with Coverage**.

**Desde terminal (Android — JUnit4 + MockK + Kotest + JaCoCo):**

```powershell
.\gradlew.bat testDebugUnitTest jacocoTestReport --console=plain
```

Resultados verificados en esta entrega:
- **Pruebas unitarias Android:** **58 pruebas en 26 suites — 0 fallos, 0 errores**.
- **Cobertura JaCoCo sobre la lógica del proyecto** (`viewmodel`, `data/repository`, `data/remote`, `data/session`, `model`, `util`, `mappers`):
  - **Líneas (LINE):** **95,32%** (`1.648 / 1.729`)
  - **Instrucciones (INSTRUCTION):** **88,12%** (`11.435 / 12.977`)
  - **Métodos (METHOD):** **86,56%** (`554 / 640`)
  - **Clases (CLASS):** **99,23%** (`129 / 130`)
- Reporte HTML interactivo: `app/build/reports/jacoco/jacocoTestReport/html/index.html`

**Desde terminal (Backend — Spring Boot + `@EmbeddedKafka`):**

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.12.1"
cd backend
& "$env:USERPROFILE\.gradle\wrapper\dists\gradle-9.6.0-bin\42k10rwplmzkhuboz9kdazi7s\gradle-9.6.0\bin\gradle.bat" test --console=plain
```

Resultados verificados en el backend:
- **11 pruebas de integración en 5 módulos** (`api-gateway`, `catalogo-service`, `solicitudes-service`, `usuarios-service`, `comunicaciones-service`, incluyendo publicación y consumo real con `@EmbeddedKafka`) — **0 fallos, 0 errores**.

---

## 6. Evidencia del APK firmado y configuración `.jks` (`IE 3.3.1` y `IE 3.3.2`)

### 6.1 Configuración de firma en `app/build.gradle.kts`

El proyecto carga las credenciales del almacén de llaves desde `keystore.properties` (archivo local excluido de Git por seguridad, junto con el binario `.jks` en `keystore/lou-araya-release.jks`) y firma automáticamente la variante `release`:

```kotlin
signingConfigs {
    create("release") {
        if (keystorePropertiesFile.exists()) {
            storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
            storePassword = keystoreProperties.getProperty("storePassword")
            keyAlias = keystoreProperties.getProperty("keyAlias")
            keyPassword = keystoreProperties.getProperty("keyPassword")
        }
    }
}
```

### 6.2 Generación y verificación del APK firmado

```powershell
# Compilar y firmar el APK de release
.\gradlew.bat assembleRelease --console=plain

# Verificar firma criptográfica v2/v3 con apksigner
& "$env:LOCALAPPDATA\Android\Sdk\build-tools\<version>\apksigner.bat" verify --verbose --print-certs app\build\outputs\apk\release\app-release.apk
```

- **APK generado:** `app/build/outputs/apk/release/app-release.apk`
- **Almacén de llaves (`.jks`):** `keystore/lou-araya-release.jks` (alias `louaraya`)
- **Configuración:** `app/build.gradle.kts` + `keystore.properties`

### 6.3 Capturas de evidencia (APK firmado, `.jks` y Trello)

> Espacios listos para adjuntar las capturas finales del equipo en el repositorio / informe:
> - **Captura APK firmado y verificación `apksigner` / `.jks`:** `docs/evidencias/apk-firmado-jks.png`
> - **Captura tablero Trello con planificación distribuida:** `docs/evidencias/trello-planificacion.png`
> - **Captura reporte de cobertura JaCoCo (95,32% líneas / 88,12% instrucciones):** `docs/evidencias/jacoco-cobertura.png`
