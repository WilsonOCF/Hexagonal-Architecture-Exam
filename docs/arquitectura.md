# Arquitectura

Diagrama simple de puertos y adaptadores del proyecto.

```mermaid
flowchart LR
    subgraph infra[infrastructure]
        Controller[ReservaController]
        Handler[GlobalExceptionHandler]
        Adapter[ReservaRepositoryAdapter]
        JpaRepo[ReservaJpaRepository]
        TimeProviderImpl[SystemTimeProvider]
    end

    subgraph app[application]
        Service[ReservaService]
    end

    subgraph dom[domain]
        UseCasePort[[ReservaUseCase - puerto de entrada]]
        RepoPort[[ReservaRepositoryPort - puerto de salida]]
        TimePort[[TimeProvider - puerto de salida]]
        Model[Reserva / EstadoReserva]
    end

    Controller --> UseCasePort
    UseCasePort --> Service
    Service --> Model
    Service --> RepoPort
    Service --> TimePort
    RepoPort --> Adapter
    TimePort --> TimeProviderImpl
    Adapter --> JpaRepo
    Handler -.captura excepciones de.-> Service
```

- `domain` no depende de nada externo: define el modelo (`Reserva`), sus reglas
  y los puertos (`ReservaUseCase` de entrada, `ReservaRepositoryPort` y
  `TimeProvider` de salida).
- `application` implementa `ReservaUseCase` (`ReservaService`) orquestando el
  dominio y los puertos de salida. Solo depende de `domain`.
- `infrastructure` provee los adaptadores: `ReservaController` (adaptador de
  entrada HTTP) y `ReservaRepositoryAdapter` + `SystemTimeProvider` (adaptadores
  de salida hacia JPA y el reloj del sistema).
