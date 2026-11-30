# Lou Araya Macramé

Aplicación Android de demostración para explorar piezas de macramé, consultar sus detalles, guardar favoritos, leer códigos QR y solicitar cotizaciones personalizadas.

## Manual de uso

### Inicio y navegación

Al abrir la aplicación se muestra el **Catálogo**. La barra inferior permite navegar entre:

- **Catálogo:** explora las piezas disponibles.
- **Favoritos:** consulta las piezas que guardaste. Esta opción aparece en el perfil Cliente.
- **Escanear:** lee el código QR de una pieza o ingresa su código manualmente.

No se necesita crear una cuenta para probar la aplicación. El selector **Cliente / Administrador** del catálogo cambia el rol de demostración; no es un inicio de sesión ni un control de acceso real.

### Explorar el catálogo

1. En **Catálogo**, desplázate por las tarjetas de piezas.
2. Usa el campo de búsqueda para encontrar por nombre, material o colección.
3. Usa los filtros para ver todas las piezas o una categoría específica.
4. Toca una tarjeta para abrir el detalle. Ahí encontrarás descripción, colección, categoría, precio referencial en pesos chilenos, disponibilidad, dimensiones, materiales y código de etiqueta.
5. En el perfil **Cliente**, usa **Guardar en favoritos** o **Solicitar cotización**.
6. En el perfil **Administrador**, puedes abrir **Editar publicación** y guardar cambios en el dispositivo.

### Administrar favoritos

En el perfil Cliente, toca el corazón de una pieza o **Guardar en favoritos** en su detalle. Abre **Favoritos** desde la barra inferior para verlas, quitarlas o iniciar una cotización. Si quitas una pieza por error, puedes usar **Deshacer** en el aviso que aparece.

Los favoritos se guardan localmente en el dispositivo y están disponibles sin conexión.

### Solicitar una cotización

Puedes iniciar una cotización desde el detalle de una pieza o desde **Favoritos**. En esta versión, la pantalla para pedir un diseño personalizado sin asociarlo a una pieza no está enlazada desde la navegación principal.

Completa el tipo de evento, las medidas, el material, los colores y la fecha requerida. Las observaciones son opcionales y tienen un máximo de 400 caracteres. La fecha debe ser hoy o posterior. Al enviar, la aplicación muestra un identificador de solicitud; guárdalo para futuras consultas.

La solicitud se registra localmente. La conexión con un servicio remoto no está configurada en esta versión, por lo que enviarla no implica que el taller la haya recibido.

### Escanear códigos

1. Abre **Escanear**.
2. Si quieres leer un QR con la cámara, toca **Usar la cámara** y concede el permiso. También puedes escribir el código de la etiqueta y tocar **Buscar código**.
3. Un código reconocido abre la pieza o filtra el catálogo a la colección correspondiente. Si no se reconoce, verás un mensaje y podrás probar otro.

Códigos incluidos para probar:

- `LAM-001` a `LAM-008`: piezas del catálogo.
- `COL-FESTIVALES`: colección de Festivales.
- `LAM-000`: código de ejemplo no reconocido.

El permiso de cámara solo se necesita para escanear con la cámara; la búsqueda manual funciona sin él.

## Módulos de demostración

El proyecto también incluye pantallas de gestión de **Productos**, **Campañas**, **Solicitudes**, **Avisos** y **Perfil**. Actualmente forman parte de un módulo de demostración separado y no tienen una entrada en la navegación principal del catálogo. Sus datos de ejemplo se mantienen en memoria y pueden reiniciarse al cerrar la aplicación.

## Alcance y almacenamiento

- El catálogo inicial contiene piezas de ejemplo y se carga en una base de datos local del dispositivo.
- Favoritos, lecturas de códigos QR y solicitudes de cotización se guardan localmente.
- Los cambios de publicaciones del catálogo se guardan en la base de datos local del dispositivo.
- Los perfiles y roles actuales son de demostración; no hay autenticación real.
- Las campañas, notificaciones push y solicitudes del módulo de gestión son datos de muestra; no se envían notificaciones push reales ni se sincronizan con un servidor.
- La aplicación solicita permiso de cámara solo al usar el escáner. Necesita conexión a Internet únicamente si se configura posteriormente un servicio remoto.

## Instalación y ejecución

### Requisitos

- Android 8.0 (API 26) o superior.
- Android Studio y un emulador o dispositivo Android.
- Para compilar con Gradle, usa el JDK 25 completo configurado para Gradle (debe incluir `jlink`).

### Ejecutar desde Android Studio

1. Abre este proyecto en Android Studio.
2. Espera a que termine la sincronización de Gradle.
3. Selecciona un emulador o conecta un dispositivo con la depuración USB activada.
4. Ejecuta la configuración `app`.

También puedes compilar el APK de depuración desde la raíz del proyecto:

```powershell
.\gradlew.bat assembleDebug
```

El APK se genera en `app/build/outputs/apk/debug/`.
