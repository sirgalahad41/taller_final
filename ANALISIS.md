# Análisis de pruebas y robustez


## E1 — Sin internet desde el inicio
- **Procedimiento:** activar modo avión antes de abrir la app; entrar a Personajes.
- **Resultado esperado:** mensaje de conexión; al reactivar red y pulsar Reintentar, carga la lista.
- **Resultado observado:** La prueba se completó satisfactoriamente. La aplicación detectó que no había conexión a internet, mostró el mensaje de error correspondiente y, después de desactivar el modo avión y seleccionar Reintentar, logró cargar los personajes.
- **Corrección / observaciones:** Se comprobó que el manejo de errores permite informar al usuario sobre los problemas de conectividad sin provocar el cierre inesperado de la aplicación. También se verificó que la opción Reintentar permite recuperar la consulta cuando vuelve a estar disponible la conexión.
- ![alt text](image.png)

## E2 — Se cae la red al paginar
- **Procedimiento:** cargar la primera página, desactivar red y pulsar Cargar más.
- **Resultado esperado:** la lista actual permanece y aparece un error de paginación.
- **Resultado observado:** La prueba se completó satisfactoriamente. Al perder la conexión durante la paginación, la lista de personajes previamente obtenida permaneció visible y la aplicación informó que no fue posible cargar más resultados.
- **Corrección / observaciones:** Se comprobó que un error durante la paginación no elimina los datos que ya se encuentran disponibles. Esto permite mantener la información en pantalla y evita que un problema temporal de red afecte toda la experiencia de usuario.
- ![alt text](image-1.png)

## E3 — Búsqueda sin resultados
- **Procedimiento:** buscar `xyz`.
- **Resultado esperado:** EmptyView indica que no hay coincidencias.
- **Resultado observado:** La prueba se completó satisfactoriamente. Al realizar la búsqueda, la aplicación mostró el mensaje correspondiente indicando que no se encontraron personajes relacionados con el término ingresado.
- **Corrección / observaciones:** Se verificó el funcionamiento del estado Empty, que permite diferenciar una búsqueda válida sin coincidencias de un problema de conexión o de una falla en la consulta a la API.
- ![alt text](image-2.png)

## E4 — Recurso inexistente
- **Procedimiento:** durante la prueba, navegar temporalmente a `detalle/17` y luego retirar cualquier acceso temporal.
- **Resultado esperado:** mensaje 404 amable, sin crash.
- **Resultado observado:** La prueba se completó satisfactoriamente. La API respondió que el recurso solicitado no existía y la aplicación presentó el mensaje de error correspondiente, manteniendo su funcionamiento normal y sin producir un cierre inesperado.
- **Corrección / observaciones:** Se comprobó que la aplicación puede manejar respuestas de recursos inexistentes y comunicar el problema al usuario. El acceso utilizado para esta prueba fue temporal y se retiró después de obtener las evidencias.
- ![alt text](image-3.png)
- ![alt text](image-4.png)
- **Verificación de entrega:** no se incluye botón temporal en Home.

## E5 — Rotación durante la carga
- **Procedimiento:** abrir un personaje, rotar mientras se muestra la carga y revisar Logcat con filtro `Holocron`.
- **Resultado esperado:** no se repite la petición del mismo id al rotar.
- **Resultado observado:** La prueba se completó satisfactoriamente. Después de rotar el dispositivo, la pantalla conservó el comportamiento esperado y no se produjo una repetición innecesaria de la petición para el mismo personaje.
- **Corrección / observaciones:** Se comprobó que la gestión del estado mediante ViewModel y StateFlow permite conservar el estado de la interfaz durante los cambios de configuración. Además, la lógica de control de carga evita solicitar nuevamente la información del mismo identificador cuando ya existe una carga o un resultado asociado.
- ![alt text](image-5.png)

## E6 — Secuencial frente a paralelo
- **Procedimiento:** Se realizaron mediciones utilizando a Luke Skywalker (ID 1). Se ejecutaron tres mediciones secuenciales y tres paralelas para obtener la información del personaje, su planeta natal y las películas relacionadas. Los tiempos se registraron en Logcat mediante el filtro `E6`.

- **Resultado esperado:** Comparar el tiempo necesario para completar las consultas secuenciales frente a las paralelas y comprobar si la ejecución concurrente reduce el tiempo total.

- **Resultado observado:** La prueba se completó satisfactoriamente. Los resultados obtenidos fueron los siguientes:

  | Ejecución | Secuencial | Paralela |
  |---|---:|---:|
  | 1 | 664 ms | 309 ms |
  | 2 | 812 ms | 531 ms |
  | 3 | 825 ms | 812 ms |
  | **Promedio** | **767 ms** | **550,67 ms** |

  El promedio de las ejecuciones paralelas fue aproximadamente un 28,2 % menor que el promedio de las secuenciales.

- **Corrección / observaciones:** Se comprobó el funcionamiento de las corrutinas mediante `async`, `await` y `awaitAll`, que permiten ejecutar simultáneamente las consultas independientes del planeta natal y las películas. Los resultados muestran una reducción del tiempo promedio en este experimento, aunque los tiempos individuales pueden variar según la conexión, la latencia y la disponibilidad del servidor.
!![alt text](image-6.png)


