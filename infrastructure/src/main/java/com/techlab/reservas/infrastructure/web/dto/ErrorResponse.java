package com.techlab.reservas.infrastructure.web.dto;

import java.time.LocalDateTime;

public record ErrorResponse(String codigo, String mensaje, LocalDateTime fecha) {

    public static ErrorResponse of(String codigo, String mensaje) {
        return new ErrorResponse(codigo, mensaje, LocalDateTime.now());
    }
}
