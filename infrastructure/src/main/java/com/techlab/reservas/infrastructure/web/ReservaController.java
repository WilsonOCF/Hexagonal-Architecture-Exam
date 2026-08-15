package com.techlab.reservas.infrastructure.web;

import com.techlab.reservas.domain.model.EstadoReserva;
import com.techlab.reservas.domain.model.Reserva;
import com.techlab.reservas.domain.port.in.ReservaUseCase;
import com.techlab.reservas.infrastructure.web.dto.CrearReservaRequest;
import com.techlab.reservas.infrastructure.web.dto.ReservaResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

// Solo traduce HTTP <-> caso de uso. Nunca toca el repositorio JPA
// directamente ni decide reglas de negocio.
@RestController
@RequestMapping("/api/v1/reservas")
public class ReservaController {

    private final ReservaUseCase reservaUseCase;

    public ReservaController(ReservaUseCase reservaUseCase) {
        this.reservaUseCase = reservaUseCase;
    }

    @PostMapping
    public ResponseEntity<ReservaResponse> crear(@Valid @RequestBody CrearReservaRequest request) {
        Reserva reserva = reservaUseCase.crear(request.toCommand());
        return ResponseEntity.status(HttpStatus.CREATED).body(ReservaResponse.from(reserva));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservaResponse> buscarPorId(@PathVariable UUID id) {
        Reserva reserva = reservaUseCase.buscarPorId(id);
        return ResponseEntity.ok(ReservaResponse.from(reserva));
    }

    @GetMapping
    public ResponseEntity<List<ReservaResponse>> listar(
            @RequestParam(required = false) String codigoEquipo,
            @RequestParam(required = false) EstadoReserva estado) {
        List<ReservaResponse> reservas = reservaUseCase.listar(codigoEquipo, estado).stream()
                .map(ReservaResponse::from)
                .toList();
        return ResponseEntity.ok(reservas);
    }

    @PatchMapping("/{id}/cancelacion")
    public ResponseEntity<ReservaResponse> cancelar(@PathVariable UUID id) {
        Reserva reserva = reservaUseCase.cancelar(id);
        return ResponseEntity.ok(ReservaResponse.from(reserva));
    }
}
