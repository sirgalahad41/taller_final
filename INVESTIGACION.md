# Investigación — Holocrón Galáctico

## Introducción

El desarrollo del Holocrón Galáctico permite aplicar diferentes conceptos de arquitectura y programación para Android utilizando Kotlin, Jetpack Compose, ViewModel, corrutinas y consumo de servicios web mediante Retrofit.

Esta investigación presenta seis conceptos fundamentales relacionados con la arquitectura de aplicaciones Android y explica cómo se aplican dentro del proyecto.

---

## Tema 1 — Arquitectura recomendada por Google

La arquitectura recomendada por Android establece que una aplicación debe separar sus responsabilidades en diferentes capas. Las principales son la capa de UI y la capa de datos. En aplicaciones más complejas también puede incorporarse una capa de dominio para organizar reglas de negocio que necesiten reutilizarse.

La **capa de UI** es responsable de mostrar la información al usuario y recibir sus interacciones. Dentro del Holocrón está formada por las pantallas desarrolladas con Jetpack Compose y sus respectivos ViewModels.

La **capa de datos** se encarga de obtener, procesar y proporcionar la información que necesita la aplicación. En este proyecto, el `StarWarsRepository` centraliza las consultas a SWAPI, mientras que `StarWarsApiService` define las operaciones de comunicación con el servicio web.

Otro principio importante es la fuente única de verdad (*Single Source of Truth*). Esto significa que cada dato debe tener una fuente responsable de administrarlo y actualizarlo. En el Holocrón, el Repository centraliza el acceso a los datos externos y los ViewModels administran el estado de sus respectivas pantallas.

Esta separación evita que los Composables realicen directamente peticiones HTTP o contengan responsabilidades propias de la capa de datos.

**Flujo general del proyecto:**

```text
HomeScreen / PersonajesScreen /
DetalleScreen / PeliculasScreen
                 |
                 v
             ViewModels
                 |
                 v
         StarWarsRepository
                 |
                 v
          StarWarsApiService
                 |
                 v
                SWAPI

DTOs ----> Mappers ----> Modelos de dominio
```

La dependencia debe mantenerse organizada: la capa de datos no debe importar componentes de la interfaz de usuario.

**Aplicación en el proyecto:** esta arquitectura permite que las pantallas trabajen con información preparada por el Repository sin conocer los detalles de las peticiones HTTP ni la estructura original de las respuestas JSON.

**Fuentes:**
- https://developer.android.com/topic/architecture
- https://developer.android.com/topic/architecture/data-layer

---

## Tema 2 — MVVM y Flujo de Datos Unidireccional

MVVM (*Model-View-ViewModel*) es un patrón de arquitectura que separa la presentación de los datos y de la lógica que prepara la información para la interfaz.

En el Holocrón, la **View** está representada por las funciones Composable que construyen las pantallas. El **ViewModel** administra el estado de cada pantalla y se comunica con el Repository para obtener los datos. El **Model** está representado principalmente por los modelos de dominio y la capa responsable de proporcionar los datos.

El flujo de datos es unidireccional porque las acciones del usuario llegan al ViewModel, este procesa la operación y posteriormente actualiza el estado que observa la interfaz.

Para administrar ese estado se utiliza `StateFlow`. El ViewModel mantiene un `MutableStateFlow` privado y expone una versión pública de solo lectura mediante `asStateFlow()`.

Por ejemplo:

```kotlin
private val _uiState =
    MutableStateFlow<DetalleUiState>(DetalleUiState.Loading)

val uiState: StateFlow<DetalleUiState> =
    _uiState.asStateFlow()
```

Esta separación impide que los Composables modifiquen directamente el estado interno del ViewModel.

Otro aspecto importante es el ciclo de vida. Un ViewModel asociado a una entrada de navegación puede sobrevivir a cambios de configuración, como la rotación del dispositivo. Aunque la función Composable se vuelva a crear, el ViewModel conserva su estado mientras siga asociado a esa entrada.

En el detalle del Holocrón se utiliza `LaunchedEffect(id)` para solicitar los datos. Como el ViewModel conserva el identificador cargado y comprueba si existe una operación en curso, puede ignorar una llamada repetida para el mismo personaje.

**Aplicación en el proyecto:** este patrón permite separar la presentación de la lógica de obtención de datos y conservar el estado de las pantallas durante cambios de configuración.

**Fuentes:**
- https://developer.android.com/topic/architecture/ui-layer
- https://developer.android.com/topic/architecture

---

## Tema 3 — Repository, DTO y Mapper

El patrón Repository permite centralizar el acceso a los datos y ocultar los detalles de su obtención. De esta manera, los ViewModels no necesitan conocer cómo funciona Retrofit ni cómo está organizado el JSON que devuelve SWAPI.

Los **DTO (Data Transfer Objects)** representan la estructura de los datos recibidos desde el servicio web. Su función es facilitar la conversión de las respuestas JSON a objetos que Kotlin pueda utilizar.

Los **Mappers** son responsables de transformar esos DTO en modelos de dominio, que representan la información que realmente necesita la aplicación.

Un ejemplo del Holocrón es el campo `mass` de los personajes. SWAPI puede devolver valores como:

- `"77"`: un peso expresado como texto numérico.
- `"unknown"`: un valor desconocido.
- `"1,358"`: un número que contiene un separador de miles.

La aplicación necesita transformar esos valores a un formato numérico que pueda utilizar. Por ejemplo, el valor `"77"` puede convertirse en `77.0`, mientras que `"unknown"` debe convertirse en `null`.

El Mapper realiza esta limpieza en la capa de datos, porque es allí donde se conocen las particularidades del formato externo.

Posteriormente, la interfaz presenta los valores nulos con un texto comprensible para el usuario, como "Desconocido".

Esta separación evita que los Composables tengan que interpretar directamente los formatos de la API.

**Aplicación en el proyecto:** `StarWarsRepository` centraliza las consultas, los DTO representan las respuestas de SWAPI y los Mappers convierten esos datos a los modelos utilizados por las pantallas.

**Fuentes:**
- https://developer.android.com/topic/architecture/data-layer
- https://square.github.io/retrofit/

---

## Tema 4 — Modelado de estados de UI

Una interfaz necesita representar diferentes situaciones durante su funcionamiento. Por ejemplo, puede estar cargando información, mostrar resultados, presentar un error o indicar que una búsqueda no encontró coincidencias.

Una forma de representar estas situaciones en Kotlin es mediante una `sealed interface`. Esta permite definir un conjunto limitado de estados posibles y obliga a considerar sus diferentes variantes al utilizar una expresión `when`.

En lugar de utilizar varios valores Boolean independientes, como `isLoading`, `hasError` e `isEmpty`, se pueden definir estados que representen situaciones específicas.

Por ejemplo, la pantalla de personajes contempla los siguientes estados:

- `Loading`: indica que la aplicación está obteniendo información.
- `Error`: representa un fallo al consultar los datos.
- `Empty`: indica que una búsqueda no produjo resultados.
- `Success`: contiene los personajes obtenidos correctamente.

El estado `Success` también puede incluir información adicional, como la lista de personajes, si existen más páginas, si se está realizando una carga adicional y si ocurrió un error al paginar.

Esto permite conservar los personajes que ya se habían cargado aunque falle una petición posterior.

Un estado imposible sería una combinación contradictoria, como indicar simultáneamente que una pantalla está vacía y que está mostrando resultados correctamente. El modelado mediante estados específicos ayuda a reducir estas situaciones.

**Aplicación en el proyecto:** los estados de UI permiten representar de manera organizada las diferentes respuestas de SWAPI y controlar qué componentes deben mostrarse en cada situación.

**Fuentes:**
- https://developer.android.com/topic/architecture/ui-layer

---

## Tema 5 — Coroutines: concurrencia estructurada y peticiones en paralelo

Las corrutinas de Kotlin permiten ejecutar operaciones que pueden tardar cierto tiempo, como las consultas a una API, sin bloquear el hilo principal de la aplicación.

La concurrencia estructurada consiste en organizar las corrutinas dentro de ámbitos definidos, de manera que las tareas tengan un ciclo de vida controlado.

En Android, `viewModelScope` permite iniciar operaciones asociadas al ciclo de vida del ViewModel. Cuando este se destruye, las corrutinas que pertenecen a su ámbito se cancelan.

Por otra parte, `coroutineScope {}` permite crear un ámbito para agrupar varias operaciones suspendidas. Este espera a que sus tareas hijas finalicen y propaga los errores y las cancelaciones.

Entre las funciones principales se encuentran:

- `launch`: inicia una corrutina sin devolver un resultado mediante un objeto `job`.
- `async`: inicia una corrutina que produce un resultado y devuelve un objeto `Deferred`.
- `await()`: espera el resultado de una operación iniciada con `async`.
- `awaitAll()`: espera los resultados de varias operaciones suspendidas.

En el detalle del Holocrón primero se consulta el personaje, porque su respuesta contiene las direcciones del planeta natal y de las películas.

Una vez obtenida esa información, las consultas del planeta y de las películas pueden realizarse concurrentemente mediante `async`. Después, `await()` y `awaitAll()` permiten esperar sus resultados antes de construir el detalle completo.

En el caso de Luke Skywalker (ID 1), se consulta su planeta natal y los títulos de sus cuatro películas. Estas operaciones relacionadas pueden ejecutarse en paralelo después de obtener los datos iniciales del personaje.

La ejecución paralela puede reducir el tiempo total de espera, ya que varias consultas se realizan simultáneamente en lugar de esperar a que termine cada una para iniciar la siguiente.

Sin embargo, el tiempo real depende de factores como la conexión a Internet, la latencia, la disponibilidad del servidor y el dispositivo utilizado.

Por esta razón, el proyecto incluye el experimento E6, que compara tres ejecuciones secuenciales con tres ejecuciones paralelas. Los resultados se registraron en milisegundos y se analizaron mediante los promedios de las tres ejecuciones secuenciales y las tres paralelas. Los valores obtenidos se presentan en ANALISIS.md.

**Aplicación en el proyecto:** el Repository utiliza `coroutineScope`, `async` y `awaitAll` para obtener concurrentemente los datos relacionados con el detalle de un personaje. El experimento E6 permite observar la diferencia de rendimiento entre ambos métodos.

**Fuentes:**
- https://developer.android.com/kotlin/coroutines
- https://developer.android.com/kotlin/coroutines/coroutines-best-practices
- https://kotlinlang.org/docs/composing-suspending-functions.html

---

## Tema 6 — Manejo de errores de red

Cuando una aplicación consume un servicio web, pueden presentarse diferentes errores durante las consultas. Algunos ejemplos son la falta de conexión a Internet, una respuesta HTTP con código de error, un recurso inexistente o un problema al procesar la información recibida.

La aplicación debe manejar estas situaciones para evitar que un problema de comunicación provoque el cierre inesperado de la interfaz.

En el Holocrón, el Repository utiliza una función genérica llamada `safeCall`, que ejecuta una operación suspendida y devuelve un objeto `Result`.

Si la operación termina correctamente, se obtiene `Result.success`. Si ocurre una excepción, se devuelve `Result.failure`, permitiendo que el ViewModel decida cómo actualizar el estado de la pantalla.

Es importante diferenciar los tipos de errores:

- **Errores de conexión:** pueden ocurrir cuando el dispositivo no tiene acceso a Internet o no puede comunicarse con el servidor.
- **Errores HTTP:** se producen cuando el servidor responde con un código que indica que la petición no se pudo completar correctamente. Por ejemplo, un código 404 indica que el recurso solicitado no existe.
- **Errores inesperados:** corresponden a otras excepciones que pueden aparecer durante el procesamiento de los datos.

El ViewModel recibe el resultado de la operación y actualiza el estado de la pantalla. Si ocurre un error, puede mostrar un mensaje comprensible y ofrecer una opción para reintentar la consulta.

También existe una excepción especialmente importante: `CancellationException`. Esta representa la cancelación de una corrutina, por ejemplo, cuando el usuario abandona una pantalla mientras se está realizando una petición.

No debe tratarse como un error normal ni convertirse en un mensaje para el usuario. Por esta razón, el Repository la captura de manera independiente y la vuelve a lanzar, respetando el mecanismo de cancelación de Kotlin.

**Aplicación en el proyecto:** el manejo de errores permite que las pantallas presenten mensajes adecuados, ofrezcan la opción de reintentar y continúen funcionando cuando una petición a SWAPI falla.

**Fuentes:**
- https://developer.android.com/kotlin/coroutines
- https://square.github.io/retrofit/

---

## Conclusión

Los seis temas investigados representan conceptos fundamentales para desarrollar aplicaciones Android organizadas y mantenibles.

La separación por capas permite distribuir responsabilidades, MVVM facilita la comunicación entre la interfaz y los datos, los DTO y Mappers organizan la transformación de información externa, y los estados de UI permiten representar correctamente las diferentes situaciones de la aplicación.

Por otra parte, las corrutinas permiten realizar operaciones de red de forma eficiente y el manejo de errores ayuda a evitar cierres inesperados cuando ocurren problemas de comunicación.

El desarrollo del Holocrón Galáctico permitió aplicar estos conceptos en un proyecto funcional que consume una API externa y presenta información mediante Jetpack Compose.
