# Gestor de Tareas XML (SOA)

Proyecto Spring Boot sencillo que implementa un gestor de tareas en XML con una arquitectura SOA básica.

<p align="center">
    <img src="image-1.png" alt="Vista del sistema" width="900" />
</p>

## Funcionalidad

El sistema permite:

- Crear tareas con titulo y descripcion.
- Listar todas las tareas en XML.
- Ver una tarea por id.
- Marcar una tarea como completada o volverla a pendiente.
- Eliminar tareas.
- Ver solo las tareas pendientes.

La informacion vive en memoria, por lo que se reinicia cuando apagas la aplicacion.

## Como esta implementado (detalle tecnico)

### 1. Modelo de datos en memoria

La aplicacion no usa base de datos. El almacenamiento se hace en memoria dentro del service:

- Se usa una lista `List<TareaResponseDTO>` para guardar las tareas activas.
- Se usa `AtomicInteger` para generar ids consecutivos de forma segura.
- Cada nueva tarea se construye con:
    - `id` autoincremental
    - `titulo` y `descripcion` desde el request
    - `completada = false` al crear
    - `fechaCreacion` con fecha y hora (`yyyy-MM-dd HH:mm:ss`)

Esto permite que el sistema sea simple para practicar SOA y XML, pero implica que al reiniciar se pierde la informacion.

### 2. Capa Service (logica de negocio)

La clase `TareaService` concentra la logica principal:

- `crear(...)`: crea y guarda una nueva tarea.
- `listarTodas()`: devuelve las tareas ordenadas por id.
- `obtenerPorId(id)`: busca una tarea especifica.
- `listarPendientes()`: filtra solo las no completadas.
- `actualizar(id, request)`: modifica titulo, descripcion y estado si viene en el XML.
- `eliminar(id)`: borra por id.

Separar esto del controller es la parte clave del enfoque SOA en este ejercicio.

### 3. Capa Controller (API REST XML)

`TareaResource` expone endpoints REST y delega la logica al service.

Detalles importantes:

- `consumes = application/xml` para recibir XML.
- `produces = application/xml` para responder XML.
- Se retornan codigos HTTP correctos:
    - `201` al crear
    - `200` en consultas/actualizacion
    - `204` al eliminar
    - `404` cuando no existe el id

### 4. DTOs JAXB (transformacion XML <-> Java)

Los DTOs usan anotaciones JAXB para mapear etiquetas XML a atributos Java:

- `TareaRequestDTO`: entrada de datos (`titulo`, `descripcion`, `completada`).
- `TareaResponseDTO`: salida individual (`id`, `titulo`, `descripcion`, `completada`, `fechaCreacion`).
- `TareasResponseDTO`: envoltorio para listas en XML (`<tareasResponse><tarea>...</tarea></tareasResponse>`).

Sin este envoltorio, una lista directa puede dar problemas de serializacion XML en algunos escenarios.

### 5. Contrato XML (XSD)

El archivo `src/main/resources/xsd/tarea.xsd` define la estructura esperada para requests y responses.

Incluye:

- Elemento `tareaRequest`
- Elemento `tareaResponse`
- Elemento `tareasResponse`

Esto documenta formalmente el contrato de intercambio XML del sistema.

### 6. Frontend web y consumo de API

La interfaz en `static/` esta hecha con HTML + CSS + JavaScript puro:

- `index.html`: estructura visual (formulario, listado y botones).
- `style.css`: estilos, layout responsive y animacion del pie de pagina.
- `script.js`: toda la comunicacion HTTP.

Flujo en el frontend:

1. El usuario crea tarea en formulario.
2. JS construye XML manualmente.
3. Se envia `POST /api/tareas` con `Content-Type: application/xml`.
4. Luego se recarga la lista con `GET /api/tareas`.
5. Para marcar completada/pendiente se usa `PUT /api/tareas/{id}`.
6. Para borrar se usa `DELETE /api/tareas/{id}`.

### 7. CORS y puerto

- CORS se habilita para `/api/**` en `CorsConfig` para permitir consumo desde frontend sin bloqueo.
- El servidor corre en `8081` (configurado en `application.properties`) para evitar conflictos comunes con 8080.

### 8. Resumen del ciclo completo

`Formulario HTML -> XML en JavaScript -> Controller REST XML -> Service (logica + memoria) -> DTO JAXB -> XML de respuesta -> Render en pantalla`

## Arquitectura

- El Controller recibe y responde XML.
- El Service contiene la logica de negocio.
- Los DTOs estan anotados con JAXB para convertir objetos Java a XML y viceversa.
- El frontend consume la API con `fetch` y construye las peticiones XML.

## Requisitos

- Java 17+
- Maven 3.9+

## Ejecutar

1. Abrir terminal en la carpeta del proyecto.
2. Ejecutar:

./mvnw.cmd spring-boot:run

Alternativa (si ya tienes Maven en PATH):

mvn spring-boot:run

3. Abrir en navegador:

http://localhost:8081

## Interfaz

La pagina principal muestra un formulario para crear tareas, una lista con acciones rapidas y un pie con el credito del autor.

Cada tarea se guarda con fecha y hora de creacion, asi puedes ver cuando fue registrada.

## Endpoints

- POST /api/tareas
- GET /api/tareas
- GET /api/tareas/{id}
- PUT /api/tareas/{id}
- DELETE /api/tareas/{id}
- GET /api/tareas/pendientes

## Ejemplo XML para crear

<?xml version="1.0" encoding="UTF-8"?>
<tareaRequest>
    <titulo>Mi primera tarea</titulo>
    <descripcion>Practicar XML en SOA</descripcion>
</tareaRequest>

## cURL rapido

Crear:

curl -X POST http://localhost:8081/api/tareas -H "Content-Type: application/xml" -d "<?xml version='1.0' encoding='UTF-8'?><tareaRequest><titulo>T1</titulo><descripcion>Desc</descripcion></tareaRequest>"

Listar:

curl -X GET http://localhost:8081/api/tareas -H "Accept: application/xml"

## Notas

- El puerto configurado es `8081` porque `8080` suele estar ocupado en Windows.
- El proyecto incluye `mvnw.cmd` para ejecutar sin depender de Maven global.
