package com.techlab.reservas.infrastructure.web.dto;

import com.techlab.reservas.domain.command.CrearReservaCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Las anotaciones de validation solo detectan solicitudes mal formadas.
// Las reglas de negocio de verdad las valida el dominio en Reserva.crear().
public record CrearReservaRequest(
        @NotBlank String codigoEquipo,
        @NotBlank String solicitante,
        @NotNull LocalDateTime fechaInicio,
        @NotNull LocalDateTime fechaFin,
        @NotNull @Positive BigDecimal tarifaPorHora) {

    public CrearReservaCommand toCommand() {
        return new CrearReservaCommand(codigoEquipo, solicitante, fechaInicio, fechaFin, tarifaPorHora);
    }
}
