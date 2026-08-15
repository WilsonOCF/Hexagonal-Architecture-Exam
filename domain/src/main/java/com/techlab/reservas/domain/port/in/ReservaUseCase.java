package com.techlab.reservas.domain.port.in;

import com.techlab.reservas.domain.command.CrearReservaCommand;
import com.techlab.reservas.domain.model.EstadoReserva;
import com.techlab.reservas.domain.model.Reserva;

import java.util.List;
import java.util.UUID;

public interface ReservaUseCase {

    Reserva crear(CrearReservaCommand comando);

    Reserva buscarPorId(UUID id);

    List<Reserva> listar(String codigoEquipo, EstadoReserva estado);

    Reserva cancelar(UUID id);
}
