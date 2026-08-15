package com.techlab.reservas.domain.exception;

import java.util.UUID;

public class ReservaYaCanceladaException extends ReservaException {

    public ReservaYaCanceladaException(UUID id) {
        super("RESERVA_YA_CANCELADA", "La reserva " + id + " ya se encuentra cancelada");
    }
}
