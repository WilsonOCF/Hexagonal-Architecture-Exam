package com.techlab.reservas.domain.command;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CrearReservaCommand(
        String codigoEquipo,
        String solicitante,
        LocalDateTime fechaInicio,
        LocalDateTime fechaFin,
        BigDecimal tarifaPorHora) {
}
