# Holocrón Galáctico

Aplicación Android desarrollada con **Kotlin**, **Jetpack Compose** y arquitectura **MVVM**. Consume la API pública **Star Wars API (SWAPI)** para consultar personajes, sus datos relacionados y las películas del universo Star Wars.

El proyecto separa la interfaz de usuario y el acceso a datos mediante ViewModels, estados de pantalla, un Repository, DTOs y mappers. También utiliza corrutinas para realizar de forma concurrente las consultas relacionadas con el detalle de un personaje.

## 1. Requisitos y ejecución

### Requisitos

- Android Studio.
- JDK 17.
- Android SDK Platform 35 para compilar el proyecto.
- Emulador o dispositivo Android con **Android 8.0 (API 26) o superior**.
- Conexión a Internet para consultar SWAPI.

Configuración del módulo `app`:

- `applicationId`: `com.tunombre.holocron`
- `minSdk`: 26
- `targetSdk`: 35
- `compileSdk`: 35
- `versionName`: `1.0`

### Abrir y ejecutar

1. Descomprimir el proyecto.
2. Abrir Android Studio y seleccionar **Open**.
3. Seleccionar la carpeta `Holocron` que contiene `settings.gradle.kts`.
4. Esperar a que finalice la sincronización de Gradle.
5. Seleccionar el módulo o configuración de ejecución `app`.
6. Ejecutar la aplicación en un emulador o dispositivo conectado.

La aplicación consulta la API en tiempo de ejecución, por lo que necesita acceso a Internet para cargar personajes, planetas y películas. Si no hay conexión, muestra el estado de error correspondiente y permite reintentar la operación.

## 2. Tecnologías utilizadas

| Tecnología | Uso en el proyecto |
|---|---|
| Kotlin | Lenguaje de programación. |
| Jetpack Compose | Construcción declarativa de las interfaces. |
| Material 3 | Componentes visuales. |
| MVVM | Organización de la capa de presentación. |
| ViewModel | Administración del estado y de las operaciones de cada pantalla. |
| StateFlow | Exposición reactiva del estado de la interfaz. |
| Kotlin Coroutines | Ejecución de operaciones asíncronas y concurrentes. |
| Retrofit 2 | Consumo de los servicios REST. |
| Gson | Conversión de respuestas JSON a DTOs. |
| Navigation Compose | Navegación entre las pantallas. |

## 3. Arquitectura y organización del código

El proyecto está organizado por responsabilidades. La capa `data` contiene el acceso remoto, los DTOs, los mappers, los modelos y el Repository. La capa `ui` contiene las pantallas, sus estados, ViewModels y navegación.

### Estructura del código fuente

```text
app/src/main/java/com/carlosgiraldomejia/holocron/
│
├── HolocronApp.kt
├── MainActivity.kt
│
├── data/
│   ├── mapper/
│   │   └── StarWarsMappers.kt
│   ├── model/
│   │   ├── DetallePersonaje.kt
│   │   ├── Pelicula.kt
│   │   └── Personaje.kt
│   ├── remote/
│   │   ├── dto/
│   │   │   ├── PageDto.kt
│   │   │   ├── PeliculaDto.kt
│   │   │   ├── PersonajeDto.kt
│   │   │   └── PlanetaDto.kt
│   │   ├── RetrofitClient.kt
│   │   └── StarWarsApiService.kt
│   └── repository/
│       └── StarWarsRepository.kt
│
├── di/
│   └── AppContainer.kt
│
└── ui/
    ├── components/
    │   └── EstadosComunes.kt
    ├── detalle/
    │   ├── DetalleScreen.kt
    │   ├── DetalleUiState.kt
    │   └── DetalleViewModel.kt
    ├── home/
    │   └── HomeScreen.kt
    ├── navigation/
    │   └── HolocronNavHost.kt
    ├── peliculas/
    │   ├── PeliculasScreen.kt
    │   ├── PeliculasUiState.kt
    │   └── PeliculasViewModel.kt
    └── personajes/
        ├── PersonajesScreen.kt
        ├── PersonajesUiState.kt
        └── PersonajesViewModel.kt
```

### Responsabilidades principales

- **`data/remote`:** configura Retrofit y declara las operaciones disponibles en SWAPI, junto con los DTOs que representan las respuestas JSON.
- **`data/mapper`:** transforma los DTOs recibidos en modelos utilizados por la aplicación y adapta los valores de la API para presentarlos en la interfaz.
- **`data/model`:** contiene los modelos de datos utilizados por la aplicación.
- **`data/repository`:** centraliza las consultas, combina la información relacionada y devuelve los resultados mediante `Result`.
- **`di/AppContainer.kt`:** proporciona la instancia compartida del Repository y sus dependencias.
- **`ui`:** contiene las pantallas Compose, los estados de cada pantalla, los ViewModels y la navegación.

Los ViewModels exponen el estado mediante `StateFlow` de solo lectura. Las operaciones de red se ejecutan con corrutinas. El Repository vuelve a lanzar `CancellationException` para respetar la cancelación de las tareas.

## 4. Funcionalidades de la aplicación

La aplicación cuenta con cuatro pantallas principales:

### 4.1. Inicio (Home)

Presenta el título **Holocrón Galáctico** y permite acceder a las secciones de personajes y películas.

### 4.2. Personajes

Consulta los personajes mediante el endpoint de SWAPI. La pantalla permite:

- Mostrar el nombre y el género de cada personaje.
- Buscar personajes mediante una consulta enviada al servidor.
- Cargar páginas adicionales de resultados.
- Conservar los personajes ya cargados si falla una solicitud de paginación.
- Mostrar estados de carga, error y búsqueda sin coincidencias.

### 4.3. Detalle de personaje

Al seleccionar un personaje, la aplicación navega al detalle utilizando su identificador. La pantalla presenta:

- Nombre.
- Altura.
- Peso.
- Año de nacimiento.
- Género.
- Planeta natal.
- Títulos de las películas relacionadas.

Para completar el detalle, primero se obtiene el recurso del personaje y luego se consultan su planeta natal y las películas asociadas.

### 4.4. Películas

Consulta las películas disponibles y muestra el número de episodio, título, director y fecha de estreno. Los resultados se ordenan de forma ascendente por `episode_id`.

## 5. Contrato de la API SWAPI

La URL base configurada en `RetrofitClient.kt` es:

`https://swapi.dev/api/`

La aplicación utiliza los siguientes recursos:

| Operación | Endpoint | Propósito |
|---|---|---|
| Listar personajes | `GET /people/?page={pagina}` | Obtener una página de personajes. |
| Buscar personajes | `GET /people/?search={consulta}` | Buscar personajes por término. |
| Obtener personaje | `GET /people/{id}/` | Consultar los datos de un personaje. |
| Obtener planeta | `GET {URL del planeta}` | Consultar el planeta indicado por `homeworld`. |
| Obtener película relacionada | `GET {URL de la película}` | Consultar una película indicada en `films`. |
| Listar películas | `GET /films/` | Obtener las películas disponibles. |

Los recursos de planeta y película se consultan utilizando las URL que devuelve la propia API en los campos `homeworld` y `films`.

### Campos utilizados

| Recurso | Campo JSON | Tipo JSON | Uso |
|---|---|---|---|
| Respuesta paginada | `count` | Número | Cantidad total de resultados informada por la API. |
| Respuesta paginada | `next` | Cadena o `null` | URL de la página siguiente, si existe. |
| Respuesta paginada | `previous` | Cadena o `null` | URL de la página anterior, si existe. |
| Respuesta paginada | `results` | Arreglo | Registros de la página. |
| Personaje | `name` | Cadena | Nombre del personaje. |
| Personaje | `height` | Cadena | Altura reportada por la API. |
| Personaje | `mass` | Cadena | Peso reportado por la API. |
| Personaje | `birth_year` | Cadena | Año de nacimiento. |
| Personaje | `gender` | Cadena | Género. |
| Personaje | `homeworld` | Cadena (URL) | Recurso del planeta natal. |
| Personaje | `films` | Arreglo de cadenas (URL) | Recursos de las películas relacionadas. |
| Personaje | `url` | Cadena (URL) | URL del recurso del personaje; se utiliza para obtener su identificador. |
| Película | `episode_id` | Número | Número del episodio. |
| Película | `title` | Cadena | Título de la película. |
| Película | `director` | Cadena | Director. |
| Película | `release_date` | Cadena | Fecha de estreno. |

### Paginación, búsqueda e identificadores

La respuesta de personajes incluye `next` y `previous`. La aplicación utiliza la información de paginación para determinar si puede solicitar más resultados. Cuando se produce un error al cargar otra página, conserva la lista que ya se encuentra en pantalla.

La búsqueda se realiza mediante el parámetro `search` del endpoint `/people/`. La aplicación distingue una respuesta válida sin coincidencias de un error de conexión.

El identificador de un personaje se obtiene a partir de la URL de su recurso, en lugar de asumir que corresponde a su posición dentro de la lista. La navegación al detalle utiliza ese identificador.

Una respuesta HTTP 404 indica que el recurso solicitado no existe. Este caso se comprobó durante la prueba E4 utilizando temporalmente el identificador indicado en el taller; el acceso temporal se retiró de la pantalla principal después de la prueba.

Los valores de cantidad de resultados y coincidencias pueden variar según la respuesta disponible en el servicio. Las observaciones concretas de las pruebas realizadas se documentan en `ANALISIS.md`.

## 6. Estados de interfaz y manejo de errores

Las pantallas representan los estados de las operaciones de red:

- **Loading:** indica que la información se está cargando.
- **Success:** presenta los datos recibidos correctamente.
- **Error:** informa que ocurrió un problema durante la consulta y ofrece la posibilidad de reintentar.
- **Empty:** indica que una búsqueda válida no produjo coincidencias, cuando corresponde a esa pantalla.

El Repository encapsula los resultados mediante `Result`. Los ViewModels interpretan esos resultados y actualizan el estado que observa la interfaz. Las cancelaciones de corrutinas no se convierten en errores ordinarios, ya que `CancellationException` se vuelve a lanzar.

## 7. Consultas concurrentes y prueba E6

En el detalle de un personaje, después de obtener sus datos principales, se consultan el planeta natal y las películas relacionadas. Estas solicitudes independientes se ejecutan concurrentemente mediante `async` y se esperan con `await` y `awaitAll`.

La prueba E6 compara tres ejecuciones secuenciales con tres ejecuciones paralelas para el personaje Luke Skywalker (ID 1). Los tiempos individuales y los promedios obtenidos se registran en `ANALISIS.md`, junto con la captura de Logcat correspondiente.

## 8. Evidencias y pruebas de robustez

Las capturas se encuentran en la carpeta `screenshots/`.

### Pantallas principales

| Pantalla | Evidencia |
|---|---|
| Home | `screenshots/26f28025-e707-4329-bcc4-b56657ffec95.jpg` |
| Personajes | `screenshots/1af8d539-24b3-4617-88e6-fd99a74fd826.jpg` |
| Detalle | `screenshots/571d3efd-7383-4ca9-8386-b47293a3aaed.jpg` |
| Películas | `screenshots/e2be8e89-ccdf-4f22-9c60-508ea15addfa.jpg` |

### Pruebas E1–E6

| Prueba | Descripción | Evidencia |
|---|---|---|
| E1 | Sin conexión desde el inicio y recuperación mediante Reintentar. | `screenshots/image.png` |
| E2 | Pérdida de conexión durante la paginación, conservando los resultados existentes. | `screenshots/image-1.png` |
| E3 | Búsqueda sin resultados mediante el término `xyz`. | `screenshots/image-2.png` |
| E4 | Consulta de un recurso inexistente y manejo de respuesta 404. | `screenshots/image-3.png`, `screenshots/image-4.png` |
| E5 | Rotación del dispositivo durante la carga. | `screenshots/image-5.png` |
| E6 | Comparación de tiempos secuenciales y paralelos en Logcat. | `screenshots/image-6.png` |

El procedimiento, los resultados observados y el análisis de cada prueba se describen en `ANALISIS.md`.

## 9. Documentación incluida

- **`README.md`:** descripción del proyecto, requisitos, arquitectura, funcionalidades y contrato de la API.
- **`INVESTIGACION.md`:** fundamentos de arquitectura Android, MVVM, capa de datos, estados de interfaz, corrutinas y manejo de errores.
- **`ANALISIS.md`:** procedimientos, resultados y evidencias de las pruebas de robustez E1–E6.
- **`screenshots/`:** capturas de las pantallas principales y de las pruebas.

El video demostrativo se incorpora como archivo independiente en la entrega final.

## 10. Conclusión

Holocrón Galáctico integra el consumo de una API REST con una aplicación Android desarrollada en Kotlin y Jetpack Compose. La separación por capas, el uso de ViewModels y StateFlow, el manejo de errores y la ejecución concurrente de consultas permiten organizar el código y controlar los distintos estados de la interfaz.

Las pruebas documentadas permiten revisar el comportamiento de la aplicación ante problemas de conectividad, búsquedas sin coincidencias, recursos inexistentes, cambios de orientación y consultas concurrentes.
