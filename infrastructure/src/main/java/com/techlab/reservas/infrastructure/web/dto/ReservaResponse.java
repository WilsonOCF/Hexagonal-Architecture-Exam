package com.techlab.reservas.infrastructure.web.dto;

import com.techlab.reservas.domain.model.EstadoReserva;
import com.techlab.reservas.domain.model.Reserva;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ReservaResponse(
        UUID id,
        String codigoEquipo,
        String solicitante,
        LocalDateTime fechaInicio,
        LocalDateTime fechaFin,
        BigDecimal tarifaPorHora,
        BigDecimal costoTotal,
        EstadoReserva estado,
        LocalDateTime fechaCreacion) {

    public static ReservaResponse from(Reserva reserva) {
        return new ReservaResponse(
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
}
