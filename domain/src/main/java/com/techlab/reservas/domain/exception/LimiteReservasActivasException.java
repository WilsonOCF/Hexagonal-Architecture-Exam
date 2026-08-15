package com.techlab.reservas.domain.exception;

public class LimiteReservasActivasException extends ReservaException {

    public LimiteReservasActivasException(String solicitante) {
        super("LIMITE_RESERVAS_ACTIVAS",
                solicitante + " ya tiene 3 reservas activas futuras, no puede crear otra");
    }
}
