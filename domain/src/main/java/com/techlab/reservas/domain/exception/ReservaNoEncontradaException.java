package com.techlab.reservas.domain.exception;

import java.util.UUID;

public class ReservaNoEncontradaException extends ReservaException {

    public ReservaNoEncontradaException(UUID id) {
        super("RESERVA_NO_ENCONTRADA", "No existe una reserva con id " + id);
    }
}
