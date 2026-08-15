package com.techlab.reservas.infrastructure.web;

import com.techlab.reservas.domain.exception.CancelacionFueraDePlazoException;
import com.techlab.reservas.domain.exception.HorarioNoDisponibleException;
import com.techlab.reservas.domain.exception.LimiteReservasActivasException;
import com.techlab.reservas.domain.exception.ReservaException;
import com.techlab.reservas.domain.exception.ReservaInvalidaException;
import com.techlab.reservas.domain.exception.ReservaNoEncontradaException;
import com.techlab.reservas.domain.exception.ReservaYaCanceladaException;
import com.techlab.reservas.infrastructure.web.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ReservaNoEncontradaException.class)
    public ResponseEntity<ErrorResponse> manejarNoEncontrada(ReservaNoEncontradaException ex) {
        return responder(HttpStatus.NOT_FOUND, ex);
    }

    @ExceptionHandler({HorarioNoDisponibleException.class, ReservaYaCanceladaException.class, LimiteReservasActivasException.class})
    public ResponseEntity<ErrorResponse> manejarConflicto(ReservaException ex) {
        return responder(HttpStatus.CONFLICT, ex);
    }

    @ExceptionHandler(CancelacionFueraDePlazoException.class)
    public ResponseEntity<ErrorResponse> manejarCancelacionFueraDePlazo(CancelacionFueraDePlazoException ex) {
        return responder(HttpStatus.UNPROCESSABLE_ENTITY, ex);
    }

    @ExceptionHandler(ReservaInvalidaException.class)
    public ResponseEntity<ErrorResponse> manejarReservaInvalida(ReservaInvalidaException ex) {
        return responder(HttpStatus.BAD_REQUEST, ex);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> manejarValidacionDeCampos(MethodArgumentNotValidException ex) {
        String mensaje = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .orElse("Datos de entrada invalidos");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of("DATOS_INVALIDOS", mensaje));
    }

    private ResponseEntity<ErrorResponse> responder(HttpStatus status, ReservaException ex) {
        return ResponseEntity.status(status).body(ErrorResponse.of(ex.getCodigo(), ex.getMessage()));
    }
}
