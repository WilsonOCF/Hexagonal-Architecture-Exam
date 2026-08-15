package com.techlab.reservas.infrastructure.persistence;

import com.techlab.reservas.domain.model.Reserva;
import org.springframework.stereotype.Component;

@Component
class ReservaEntityMapper {

    ReservaJpaEntity toEntity(Reserva reserva) {
        return new ReservaJpaEntity(
                reserva.getId(),
                reserva.getCodigoEquipo(),
                reserva.getSolicitante(),
                reserva.getFechaInicio(),
                reserva.getFechaFin(),
                reserva.getTarifaPorHora(),
                reserva.getCostoTotal(),
                reserva.getEstado(),
                reserva.getFechaCreacion());
    }

    Reserva toDomain(ReservaJpaEntity entidad) {
        return Reserva.reconstruir(
                entidad.getId(),
                entidad.getCodigoEquipo(),
                entidad.getSolicitante(),
                entidad.getFechaInicio(),
                entidad.getFechaFin(),
                entidad.getTarifaPorHora(),
                entidad.getCostoTotal(),
                entidad.getEstado(),
                entidad.getFechaCreacion());
    }
}
