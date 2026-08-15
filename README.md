# TechLab Reservas

API REST para gestionar reservas de equipos (laptops, proyectores, cámaras)
del centro tecnológico TechLab. Permite crear, consultar, listar y cancelar
reservas, evitando que un mismo equipo quede reservado dos veces en el mismo
horario.

Proyecto hecho como resolución del examen práctico de arquitectura hexagonal
([`EXAMEN.md`](EXAMEN.md)).

## Tecnologías

- Java 17
- Spring Boot 3
- Maven (multimódulo)
- Spring Data JPA + PostgreSQL (H2 para tests)

## Arquitectura

El proyecto está dividido en tres módulos, con la dependencia yendo siempre
hacia adentro (`infrastructure -> application -> domain`):

```text
techlab-reservas/
├── domain/           # Modelo de negocio, puertos y excepciones. Java puro, sin Spring.
├── application/       # Casos de uso (ReservaService). Solo depende de domain.
└── infrastructure/    # Controlador REST, JPA, configuración de Spring.
```

- **`domain`**: la clase `Reserva` con todas las reglas de negocio (validaciones,
  cálculo de costo, cancelación), el enum `EstadoReserva`, los puertos
  (`ReservaUseCase`, `ReservaRepositoryPort`, `TimeProvider`) y las excepciones.
  No conoce Spring, JPA ni HTTP.
- **`application`**: `ReservaService`, que orquesta el dominio con los puertos
  (busca superposición de horarios, cuenta reservas activas, guarda resultados).
- **`infrastructure`**: `ReservaController`, la entidad JPA, el repositorio
  Spring Data, el adaptador que implementa `ReservaRepositoryPort`, y el
  manejador global de excepciones.

Diagrama detallado en [`docs/arquitectura.md`](docs/arquitectura.md).

## Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/api/v1/reservas` | Crea una reserva |
| `GET` | `/api/v1/reservas/{id}` | Consulta una reserva por id |
| `GET` | `/api/v1/reservas?codigoEquipo=&estado=` | Lista reservas, con filtros opcionales |
| `PATCH` | `/api/v1/reservas/{id}/cancelacion` | Cancela una reserva |

Ejemplos completos con `curl` en [`docs/ejemplos-curl.md`](docs/ejemplos-curl.md).

## Reglas de negocio principales

- Duración de la reserva: entre 1 y 8 horas, en bloques de 30 minutos.
- Horario de atención: lunes a sábado, de 08:00 a 20:00 (cerrado los domingos).
- Anticipación: mínimo 2 horas y máximo 30 días antes del inicio.
- Costo: `horas * tarifaPorHora`, con recargo del 20% los sábados y descuento
  del 10% para equipos con código `LAB-` (el recargo se aplica antes que el
  descuento), redondeado a 2 decimales con `HALF_UP`.
- Un equipo no puede tener dos reservas activas superpuestas en el tiempo.
- Un solicitante no puede tener más de 3 reservas activas futuras a la vez.
- Cancelar una reserva requiere al menos 2 horas de anticipación y solo se
  puede hacer una vez.

## Cómo correr los tests

```bash
mvn test
```

Las pruebas de `domain` y `application` son Java puro: no levantan Spring ni
usan una base de datos real (`application` usa un repositorio falso en
memoria). Las de `infrastructure` usan `@WebMvcTest` con el caso de uso
mockeado. En total hay 22 pruebas automatizadas.

## Cómo levantar la aplicación

Necesita una base PostgreSQL corriendo y estas variables de entorno (no hay
credenciales por defecto escritas en el código, a propósito):

```bash
export DB_URL=jdbc:postgresql://localhost:5432/techlab
export DB_USERNAME=postgres
export DB_PASSWORD=tu_password

mvn spring-boot:run -pl infrastructure
```

Si no tenés Postgres instalado, con Docker alcanza:

```bash
docker run --name techlab-postgres -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=techlab -p 5432:5432 -d postgres:16
```

Las tablas se crean solas al arrancar (`spring.jpa.hibernate.ddl-auto=update`).
El script [`infrastructure/src/main/resources/db/schema.sql`](infrastructure/src/main/resources/db/schema.sql)
queda como referencia del esquema (tabla `reservas` + índice sobre `codigo_equipo`).

Si usás IntelliJ, las variables de entorno se configuran en
`Run → Edit Configurations → Environment variables` de la clase
`TechlabReservasApplication`, no en `application.properties`.

## Documentación

- [`docs/arquitectura.md`](docs/arquitectura.md): diagrama de puertos y adaptadores.
- [`docs/ejemplos-curl.md`](docs/ejemplos-curl.md): ejemplos de uso de la API.
- [`EXAMEN.md`](EXAMEN.md): enunciado original del examen.
