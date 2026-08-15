package com.techlab.reservas.domain.exception;

import java.time.LocalDateTime;

public class HorarioNoDisponibleException extends ReservaException {

    public HorarioNoDisponibleException(String codigoEquipo, LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        super("HORARIO_NO_DISPONIBLE",
                "El equipo " + codigoEquipo + " ya esta reservado entre " + fechaInicio + " y " + fechaFin);
    }
}
