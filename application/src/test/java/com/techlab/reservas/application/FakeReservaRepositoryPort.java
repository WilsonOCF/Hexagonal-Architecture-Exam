package com.techlab.reservas.application;

import com.techlab.reservas.domain.model.EstadoReserva;
import com.techlab.reservas.domain.model.Reserva;
import com.techlab.reservas.domain.port.out.ReservaRepositoryPort;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

// Repositorio en memoria usado solo en tests, para probar ReservaService
// sin levantar Spring ni una base de datos real.
class FakeReservaRepositoryPort implements ReservaRepositoryPort {

    private final Map<UUID, Reserva> reservas = new LinkedHashMap<>();

    @Override
    public Reserva guardar(Reserva reserva) {
        reservas.put(reserva.getId(), reserva);
        return reserva;
    }

    @Override
    public Optional<Reserva> buscarPorId(UUID id) {
        return Optional.ofNullable(reservas.get(id));
    }

    @Override
    public List<Reserva> buscar(String codigoEquipo, EstadoReserva estado) {
        List<Reserva> resultado = new ArrayList<>();
        for (Reserva reserva : reservas.values()) {
            boolean coincideCodigo = codigoEquipo == null || reserva.getCodigoEquipo().equals(codigoEquipo);
            boolean coincideEstado = estado == null || reserva.getEstado() == estado;
            if (coincideCodigo && coincideEstado) {
                resultado.add(reserva);
            }
        }
        return resultado;
    }

    @Override
    public boolean existeSuperposicion(String codigoEquipo, LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        for (Reserva reserva : reservas.values()) {
            boolean mismoEquipo = reserva.getCodigoEquipo().equals(codigoEquipo);
            boolean activa = reserva.getEstado() == EstadoReserva.ACTIVA;
            boolean seSuperponen = fechaInicio.isBefore(reserva.getFechaFin()) && fechaFin.isAfter(reserva.getFechaInicio());
            if (mismoEquipo && activa && seSuperponen) {
                return true;
            }
        }
        return false;
    }

    @Override
    public long contarReservasFuturasActivas(String solicitante, LocalDateTime fechaActual) {
        long contador = 0;
        for (Reserva reserva : reservas.values()) {
            boolean mismoSolicitante = reserva.getSolicitante().equalsIgnoreCase(solicitante);
            boolean activa = reserva.getEstado() == EstadoReserva.ACTIVA;
            boolean esFutura = reserva.getFechaInicio().isAfter(fechaActual);
            if (mismoSolicitante && activa && esFutura) {
                contador++;
            }
        }
        return contador;
    }
}
