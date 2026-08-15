package com.techlab.reservas.domain.exception;

import java.util.UUID;

public class CancelacionFueraDePlazoException extends ReservaException {

    public CancelacionFueraDePlazoException(UUID id) {
        super("CANCELACION_FUERA_DE_PLAZO",
                "La reserva " + id + " debe cancelarse con al menos 2 horas de anticipacion");
    }
}
