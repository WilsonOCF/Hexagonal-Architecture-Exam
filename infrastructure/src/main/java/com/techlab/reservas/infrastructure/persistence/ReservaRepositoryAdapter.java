package com.techlab.reservas.infrastructure.persistence;

import com.techlab.reservas.domain.model.EstadoReserva;
import com.techlab.reservas.domain.model.Reserva;
import com.techlab.reservas.domain.port.out.ReservaRepositoryPort;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Unica clase que conoce Spring Data en toda la solucion. El controlador y
// el caso de uso solo conocen ReservaRepositoryPort.
@Component
class ReservaRepositoryAdapter implements ReservaRepositoryPort {

    private final ReservaJpaRepository jpaRepository;
    private final ReservaEntityMapper mapper;

    ReservaRepositoryAdapter(ReservaJpaRepository jpaRepository, ReservaEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Reserva guardar(Reserva reserva) {
        ReservaJpaEntity guardada = jpaRepository.save(mapper.toEntity(reserva));
        return mapper.toDomain(guardada);
    }

    @Override
    public Optional<Reserva> buscarPorId(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Reserva> buscar(String codigoEquipo, EstadoReserva estado) {
        return jpaRepository.buscar(codigoEquipo, estado).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existeSuperposicion(String codigoEquipo, LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        return jpaRepository.existeSuperposicion(codigoEquipo, fechaInicio, fechaFin);
    }

    @Override
    public long contarReservasFuturasActivas(String solicitante, LocalDateTime fechaActual) {
        return jpaRepository.contarReservasFuturasActivas(solicitante, fechaActual);
    }
}
