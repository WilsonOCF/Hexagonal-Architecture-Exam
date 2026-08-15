package com.techlab.reservas.domain.exception;

// Se lanza cuando los datos de la reserva no cumplen alguna regla de negocio
// (campos vacios, fechas, horarios, tarifa, limite de reservas activas, etc).
public class ReservaInvalidaException extends ReservaException {

    public ReservaInvalidaException(String codigo, String mensaje) {
        super(codigo, mensaje);
    }
}
