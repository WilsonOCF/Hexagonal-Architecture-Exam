package com.techlab.reservas.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDateTime;

// Sigue el orden exacto pedido en el examen: bloques de 30 min, costo base,
// recargo de sabado, descuento LAB- y recien al final se redondea.
class CalculadoraCosto {

    private static final BigDecimal RECARGO_SABADO = new BigDecimal("1.20");
    private static final BigDecimal DESCUENTO_LAB = new BigDecimal("0.90");
    private static final BigDecimal MINUTOS_POR_HORA = new BigDecimal("60");

    private CalculadoraCosto() {
    }

    static BigDecimal calcular(LocalDateTime fechaInicio, LocalDateTime fechaFin, BigDecimal tarifaPorHora,
            String codigoEquipoNormalizado) {
        long bloquesDe30Min = Duration.between(fechaInicio, fechaFin).toMinutes() / 30;
        BigDecimal horas = BigDecimal.valueOf(bloquesDe30Min * 30).divide(MINUTOS_POR_HORA);

        BigDecimal costo = tarifaPorHora.multiply(horas);

        if (fechaInicio.getDayOfWeek() == DayOfWeek.SATURDAY) {
            costo = costo.multiply(RECARGO_SABADO);
        }
        if (codigoEquipoNormalizado.startsWith("LAB-")) {
            costo = costo.multiply(DESCUENTO_LAB);
        }

        return costo.setScale(2, RoundingMode.HALF_UP);
    }
}
