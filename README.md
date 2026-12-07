# AsisteSV — Asistencia en Faena

Aplicación móvil Android para el **registro de asistencia de trabajadores en faena**, con validación de ubicación por GPS, detección de ubicación simulada (fake GPS) y paneles diferenciados por rol (Operario, Capataz y Administrador).

> Proyecto académico — asignatura **DSY1105** (Duoc UC).
> Paquete: `com.js.smartvolt.asiste`

---

## Tabla de contenidos

- [Descripción](#descripción)
- [Características](#características)
- [Requisitos e instalación](#requisitos-e-instalación)
- [Cómo funciona la marca de asistencia](#cómo-funciona-la-marca-de-asistencia)
- [Roles y funcionalidades](#roles-y-funcionalidades)
- [Documentación de la API (Swagger / OpenAPI)](#documentación-de-la-api-swagger--openapi)
- [Cómo usar la aplicación](#cómo-usar-la-aplicación)
- [Usuarios de demostración](#usuarios-de-demostración)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Modelo de datos](#modelo-de-datos)
- [Tecnologías](#tecnologías)
- [Arquitectura](#arquitectura)
- [Permisos de Android](#permisos-de-android)
- [Notas y limitaciones](#notas-y-limitaciones)
- [Despliegue en Railway](#despliegue-en-railway)
- [Autoría](#autoría)

---

## Descripción

**AsisteSV** permite que los operarios registren su entrada y salida directamente desde el teléfono, y que solo se acepte la marca si se encuentran **físicamente dentro del radio de la faena**. Cuando se detecta un intento sospechoso (ubicación simulada o marca fuera de la faena), la marca queda **rechazada** y se genera una **alerta** para que capataz o administrador la revisen.

La app funciona **de forma local** (base de datos Room en el dispositivo), por lo que no requiere un backend para ejecutarse y demostrarse. Además, integra la **sincronización con el backend** (microservicio `ms-asiste-api` detrás de Eureka) mediante Retrofit, para que los datos registrados se envíen al servidor y se consulten desde los paneles de administración.

## Características

- Inicio de sesión con correo y contraseña (hash **SHA-256**) y flujo de "Olvidé mi contraseña".
- Marca de **entrada** y **salida** validada por GPS (radio configurable por faena).
- **Detección de ubicación simulada** (mock location).
- Estados de asistencia: `CUMPLIDA`, `ATRASADA`, `FALTA`, `EN_REVISION`, `RECHAZADA`.
- Tolerancia de atraso de **10 minutos** sobre el inicio del turno.
- **Calendario mensual** de asistencias y **historial** con resumen (cumplidas, atrasos, faltas).
- **Mapa** de la faena con OpenStreetMap (osmdroid).
- **Alertas** automáticas ante marcas rechazadas (ubicación simulada / fuera de faena).
- Gestión de **usuarios, turnos y horas extra** desde el panel de administración.
- **Reportes** de asistencia por faena y por día.
- Navegación con menú lateral, barras inferiores por rol y tema Material 3.
- Carga automática de **datos demo** (faenas y usuarios) en el primer arranque.
- **Sincronización con backend** vía Retrofit (`SyncRepository`): subida de cambios locales pendientes y descarga del estado del servidor.

## Requisitos e instalación

### Requisitos previos (qué se debe instalar)

**Para la app móvil (Android):**

1. **[Android Studio](https://developer.android.com/studio)** reciente (con soporte para AGP/Gradle 9.x). La instalación incluye JDK y SDK, aunque se recomienda revisar en el *SDK Manager*.
2. **JDK 21 LTS** (si no lo incluye Android Studio).
3. **Android SDK** con: `Platform android-37`, `Build-Tools`, `Platform-Tools` y `cmdline-tools`. (Android Studio → *SDK Manager* → *SDK Tools*).
4. **Dispositivo físico** o **emulador** con **Android 8.0 (API 26) o superior**, con **GPS** (físico) o fijación de ubicación (emulador).

**Para el backend (`backend/`):**

1. **Docker Desktop** (recomendado) **o** bien: **JDK 21**, **Maven 3.9+** y **PostgreSQL**.
2. Si no se usa Docker, se necesita PostgreSQL corriendo (host `localhost`, puerto `5433`, usuario `postgres`, password `123`, base de datos `asiste-api`).

### Pasos de instalación y ejecución

#### 1. Clonar el repositorio

```bash
git clone <URL-DEL-REPOSITORIO>
cd AsisteSV
```

#### 2. Ejecutar el backend

**Opción A — con Docker (recomendada):**

```bash
cd backend
docker compose up -d --build
```

Esto levanta automáticamente:

| Servicio | Contenedor | Puerto (host → container) | URL |
| --- | --- | --- | --- |
| PostgreSQL | `asiste-postgres` | `5433` → `5432` | — |
| Eureka Server | `asiste-eureka` | `8761` → `8761` | http://localhost:8761 |
| Microservicio `ms-asiste-api` | `asiste-ms-asiste-api` | `9001` → `9001` | http://localhost:9001 |

**Opción B — sin Docker (con Maven):**

```bash
cd backend
mvn -f eureka spring-boot:run
mvn -f ms-asiste-api spring-boot:run
```

(En esta opción se requiere PostgreSQL activo en `localhost:5433`.)

#### 3. Ejecutar la aplicación Android

1. Abrir el proyecto en **Android Studio**: `File → Open` y seleccionar la carpeta del repositorio.
2. Esperar a que termine la **sincronización de Gradle**.
3. Verificar que `local.properties` contenga la ruta del SDK:

   ```properties
   sdk.dir=RUTA/A/TU/Android/Sdk
   ```

4. Conectar un dispositivo físico o emular, y presionar el botón **▶ Run**.

Por línea de comandos:

```bash
# Windows
gradlew.bat assembleDebug

# Linux / macOS
./gradlew assembleDebug
```

#### 4. Configurar la URL del backend en la app

El cliente Retrofit se define en `app/src/main/java/com/js/smartvolt/asiste/data/remote/ApiConfig.kt` (`ApiConfig.BASE_URL`).

| Caso | URL base |
| --- | --- |
| Emulador Android | `http://10.0.2.2:9001/` |
| Teléfono físico (misma red) | `http://IP-LAN-DE-TU-PC:9001/` (ej. `http://192.168.1.50:9001/`) |
| Dispositivo físico con USB | `http://127.0.0.1:9001/` |

> La URL **siempre debe terminar en `/`**.

#### 5. Primer arranque

1. Abrir la app por primera vez y conceder el permiso de **ubicación precisa** y activar el **GPS**.
2. La app carga automáticamente los **datos demo** (faenas y usuarios) en el primer arranque.
3. Iniciar sesión con un usuario de demostración (ver [Usuarios de demostración](#usuarios-de-demostración)).

### Probar la marca de asistencia

La faena demo está centrada en **Santiago** (`-33.4489, -70.6693`) con un radio de **100 m**. Para probar:

- **Marca válida:** en un emulador, fija la ubicación en esas coordenadas (Extended controls → Location).
- **Marca rechazada por distancia:** fija una ubicación lejana a la faena.
- **Marca rechazada por fake GPS:** usa una app de ubicación simulada; la marca se rechaza y se genera una alerta visible para capataz/administrador.

## Cómo funciona la marca de asistencia

1. El operario presiona **MARCAR ENTRADA**.
2. `UbicacionProvider` obtiene la ubicación con *Fused Location Provider* (alta precisión, timeout de 12 s; si no llega una lectura nueva usa la última conocida).
3. Se calcula la distancia entre el teléfono y el centro de la faena y se compara con el radio permitido (por defecto **100 m**).
4. Se resuelve el resultado:

| Situación | Resultado | Efecto |
| --- | --- | --- |
| Sin permiso / GPS apagado / sin lectura | Marca no realizada | Se informa al usuario cómo corregirlo |
| Ubicación simulada detectada | `RECHAZADA` | Se crea una **alerta** (`REVISION`) |
| Fuera del radio de la faena | `RECHAZADA` | Se crea una **alerta** (`REVISION`) |
| Dentro de la faena y a tiempo | `CUMPLIDA` | Entrada registrada |
| Dentro de la faena pasada la tolerancia | `ATRASADA` | Entrada registrada con atraso |

5. La **salida** exige una entrada previa válida y repite las mismas validaciones de ubicación.
6. Si ya existe una entrada válida para el día, no se duplica la marca.

> La interfaz contempla también una validación por baliza BLE en la pantalla de inicio, pero la detección real de balizas no está implementada en esta versión.

## Roles y funcionalidades

| Rol | Funcionalidades principales |
| --- | --- |
| **Operario** | Marcar entrada/salida, ver estado de presencia (GPS), calendario, historial, perfil y configuración. |
| **Capataz** | Panel de su faena, reportes, revisión de alertas, listado de operarios, turnos y horas extra por operario. |
| **Administrador** | Panel general con filtros por día y faena, reportes, alertas con detalle, alta/edición de usuarios, turnos y aprobación de horas extra. |

## Documentación de la API (Swagger / OpenAPI)

El microservicio `ms-asiste-api` expone la documentación interactiva de su API mediante **springdoc-openapi** (OpenAPI 3 + Swagger UI):

| Recurso | URL |
| --- | --- |
| Swagger UI | http://localhost:9001/swagger-ui.html |
| Especificación OpenAPI (JSON) | http://localhost:9001/v3/api-docs |
| Especificación OpenAPI (YAML) | http://localhost:9001/v3/api-docs.yaml |

Con Swagger UI puedes explorar los endpoints (`/api/faenas`, `/api/usuarios`, `/api/asistencias`, `/api/alertas`, `/api/turnos`, `/api/hora-extra`, `/api/recuperar-usuario`), ver los modelos de request/response y probar los endpoints directamente con la opción **"Try it out"**.

## Cómo usar la aplicación

1. **Inicia sesión** con un usuario de demostración (tabla siguiente) o crea una cuenta nueva desde el panel de administrador.
2. Según el **rol**:
   - **Operario**: en la pantalla de inicio marca **ENTRADA** y luego **SALIDA** cuando finaliza la faena.
   - **Capataz / Administrador**: utilizan los paneles de gestión, reportes, alertas y configuración.
3. La marca se valida según las reglas de GPS descritas en [Cómo funciona la marca de asistencia](#cómo-funciona-la-marca-de-asistencia).
4. La información se registra en la **base local (Room)** y la app **sincroniza automáticamente con el backend** los cambios (subida de pendientes y descarga de estado).

## Usuarios de demostración

Se crean automáticamente en el primer arranque (datos solo para pruebas académicas):

| Rol | Correo | Contraseña | Código |
| --- | --- | --- | --- |
| Operario | `tecnico@serviciosvolt.cl` | `123456` | `OP-014` |
| Capataz | `capataz@serviciosvolt.cl` | `capataz123` | `CAP-001` |
| Administrador | `admin@serviciosvolt.cl` | `admin123` | `ADMIN-001` |

También se precargan tres faenas de ejemplo: **Ruta 5 Norte**, **Puente Maipo** y **Planta Industrial**.

## Estructura del proyecto

```text
app/src/main/java/com/js/smartvolt/asiste/
├── AsisteApp.kt                 # Application: init de osmdroid + datos demo
├── MainActivity.kt              # Navegación login → olvidé clave → vista por rol
├── data/
│   ├── location/                # UbicacionProvider (GPS + detección de mock)
│   └── remote/                  # ApiClient, ApiConfig, AsisteApiService, DTOs, mappers, SyncRepository
│   └── repository/              # Auth, Asistencia, Alerta, Faena, HoraExtra, Turno, Usuario
├── model/
│   ├── Asistencia.kt
│   ├── RecuperarUsuario.kt
│   ├── admin/                   # Alerta, Faena, HoraExtra, Turno, Usuario (+ relaciones)
│   └── data/local/              # AppDatabase, DAOs, Converters, Hash (SHA-256)
├── session/                     # SessionManager
├── ui/
│   ├── components/              # Barras inferiores, menú lateral, botones, mapa OSM, etc.
│   ├── theme/                   # Color, Theme, Type
│   └── view/
│       ├── (Login, Inicio, Calendario, Historial, Perfil, Configuración, ...)
│       ├── admin/               # Panel, usuarios, turnos, horas extra, alertas, reportes
│       └── capataz/             # Panel y vistas del capataz
└── viewmodel/                   # Asistencia, Login, OlvideClave, Faena, Perfil, Usuario
```

## Modelo de datos

Base de datos Room `asiste.db` (versión 6), con estas entidades:

| Entidad | Descripción | Relaciones |
| --- | --- | --- |
| `Faena` | Lugar de trabajo: nombre, presentes/total, latitud, longitud y radio en metros. | — |
| `Usuario` | Correo, nombre, hash de contraseña, código, rol (`OPERARIO`, `CAPATAZ`, `ADMIN`) y estado activo. | `faenaId` → `Faena` |
| `Asistencia` | Fecha, estado, horario de turno, hora de entrada/salida y coordenadas. | — |
| `Turno` | Día, horario y si está activo. | `usuarioId` → `Usuario` |
| `HoraExtra` | Fecha, horas, motivo, nota y estado (`PENDIENTE`, `APROBADO`, `RECHAZADO`). | `usuarioId` → `Usuario` |
| `Alerta` | Código de operario, tipo de marca (`ENTRADA`/`SALIDA`), hora, motivo y estado. | `faenaId` → `Faena` |

## Tecnologías

| Área | Tecnología |
| --- | --- |
| Lenguaje | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Persistencia local | Room `2.7.0` (SQLite local) con KSP |
| Backend | Spring Boot `4.1.0`, Spring Cloud `2025.1.5`, Spring Data JPA, PostgreSQL, springdoc-openapi, MapStruct, Lombok, Eureka |
| Sincronización | Retrofit + OkHttp + Gson (backend `ms-asiste-api`) |
| Asincronía | Kotlin Coroutines + Flow / StateFlow |
| Ubicación | Google Play Services — Fused Location Provider |
| Mapas | osmdroid `6.1.20` (OpenStreetMap) |
| Calendario | [kizitonwose/Calendar](https://github.com/kizitonwose/Calendar) (Compose) |
| Biometría | `androidx.biometric` `1.1.0` (dependencia y permiso declarados) |
| Build | Gradle `9.6.0`, JDK 21 LTS |
| Otros | Docker / Docker Compose (backend), PostgreSQL `17` |

## Arquitectura

El proyecto sigue un patrón **MVVM** con una capa de repositorios:

```
UI (Compose Views)
      │  observa StateFlow
      ▼
ViewModel  (AsistenciaViewModel, LoginViewModel, UsuarioViewModel, ...)
      │
      ├──► Repository local (AuthRepository, AsistenciaRepository, ...) ──► DAO (Room) ──► AppDatabase
      │
      └──► SyncRepository (Retrofit ──► ms-asiste-api)  ──► subida/descarga de datos
      │
      ▼
Navegación según rol (MainActivity)
```

- `DatabaseProvider` entrega una instancia única (singleton) de la base de datos.
- `SessionManager` mantiene al usuario autenticado en memoria.
- `MainActivity` decide el flujo de navegación según el rol del usuario tras el login.
- `SyncRepository` maneja la sincronización con el backend.

## Permisos de Android

| Permiso | Uso |
| --- | --- |
| `ACCESS_FINE_LOCATION` | Validar que el operario esté dentro de la faena (se exige ubicación precisa). |
| `ACCESS_COARSE_LOCATION` | Complemento de ubicación. |
| `INTERNET` / `ACCESS_NETWORK_STATE` | Descarga de teselas del mapa (OpenStreetMap) y estado de red; sincronización con el backend. |
| `USE_BIOMETRIC` | Declarado para autenticación biométrica. |

## Notas y limitaciones

- Es una **versión académica**: los datos viven en el dispositivo (Room); además se sincronizan con el backend.
- Las contraseñas se almacenan como hash **SHA-256 sin sal**. Para un entorno real se recomienda usar un algoritmo con sal y costo (bcrypt, Argon2) y autenticación en servidor.
- La recuperación de contraseña es una **simulación**: valida el formato del correo y responde con un mensaje genérico (evita la enumeración de usuarios), pero no envía correos.
- La base de datos usa `fallbackToDestructiveMigration`: al cambiar el esquema, los datos locales se reinician.
- La sesión (`SessionManager`) se guarda solo en memoria; al cerrar la app hay que iniciar sesión nuevamente.
- La validación por baliza BLE está contemplada en la interfaz pero aún no implementada.

## Despliegue en Railway

El backend (`backend/ms-asiste-api`) está preparado para desplegarse en [Railway](https://railway.app).

### Archivos de configuración

- `Dockerfile` (raíz del repositorio): build multi-stage que compila el microservicio `ms-asiste-api` con Maven y genera un JAR ejecutable para runtime.
- `backend/ms-asiste-api/src/main/resources/application.yml`: el servidor escucha en `${PORT:9001}` (el puerto que Railway asigna) y la base de datos se configura con variables de entorno (`SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`).

### Pasos para desplegar

1. Crear un proyecto en Railway y conectar el repositorio de GitHub (`AsisteSV`).
2. Railway detecta automáticamente el `Dockerfile` de la raíz y genera el build.
3. Agregar el plugin **PostgreSQL** de Railway al servicio (Storage → PostgreSQL).
4. Configurar las variables de entorno del servicio:
   - `SPRING_DATASOURCE_URL`: connection string de Railway (ej. `jdbc:postgresql://<host>:5432/<nombre_db>`).
   - `SPRING_DATASOURCE_USERNAME`: usuario de la base de datos.
   - `SPRING_DATASOURCE_PASSWORD`: contraseña de la base de datos.
5. Generar el dominio público del servicio (Networking → **Generate Domain**).
6. Actualizar la URL base del backend en la app Android: `app/src/main/java/com/js/smartvolt/asiste/data/remote/ApiConfig.kt` (`ApiConfig.BASE_URL`).

### Verificación

- Swagger UI: `https://<tu-servicio>.up.railway.app/swagger-ui.html`
- Especificación OpenAPI: `https://<tu-servicio>.up.railway.app/v3/api-docs`

> La app Android no se sube a Railway: Railway aloja el backend. La app debe apuntar al dominio público de Railway (HTTPS).

## Autoría

Desarrollado por **Sofía Arancibia y Jhaimar Altuve** como proyecto de la asignatura **DSY1105**, Duoc UC.

---

*Servicios Volt — AsisteSV*
