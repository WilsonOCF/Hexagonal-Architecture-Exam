package com.techlab.reservas.application;

import com.techlab.reservas.domain.command.CrearReservaCommand;
import com.techlab.reservas.domain.exception.HorarioNoDisponibleException;
import com.techlab.reservas.domain.exception.LimiteReservasActivasException;
import com.techlab.reservas.domain.exception.ReservaNoEncontradaException;
import com.techlab.reservas.domain.model.EstadoReserva;
import com.techlab.reservas.domain.model.Reserva;
import com.techlab.reservas.domain.port.in.ReservaUseCase;
import com.techlab.reservas.domain.port.out.ReservaRepositoryPort;
import com.techlab.reservas.domain.port.out.TimeProvider;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

// Clase plana a proposito: no conoce Spring. La conecta infrastructure
// mediante un @Bean para no ensuciar el modulo application con anotaciones.
public class ReservaService implements ReservaUseCase {

    private static final int MAXIMO_RESERVAS_ACTIVAS = 3;

    private final ReservaRepositoryPort repositorio;
    private final TimeProvider timeProvider;

    public ReservaService(ReservaRepositoryPort repositorio, TimeProvider timeProvider) {
        this.repositorio = repositorio;
        this.timeProvider = timeProvider;
    }

    @Override
    public Reserva crear(CrearReservaCommand comando) {
        LocalDateTime ahora = timeProvider.ahora();

        Reserva reserva = Reserva.crear(
                comando.codigoEquipo(),
                comando.solicitante(),
                comando.fechaInicio(),
                comando.fechaFin(),
                comando.tarifaPorHora(),
                ahora);

        if (repositorio.existeSuperposicion(reserva.getCodigoEquipo(), reserva.getFechaInicio(), reserva.getFechaFin())) {
            throw new HorarioNoDisponibleException(reserva.getCodigoEquipo(), reserva.getFechaInicio(), reserva.getFechaFin());
        }

        long reservasActivas = repositorio.contarReservasFuturasActivas(reserva.getSolicitante(), ahora);
        if (reservasActivas >= MAXIMO_RESERVAS_ACTIVAS) {
            throw new LimiteReservasActivasException(reserva.getSolicitante());
        }

        return repositorio.guardar(reserva);
    }

    @Override
    public Reserva buscarPorId(UUID id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new ReservaNoEncontradaException(id));
    }

    @Override
    public List<Reserva> listar(String codigoEquipo, EstadoReserva estado) {
        String codigoNormalizado = codigoEquipo == null || codigoEquipo.isBlank()
                ? null
                : codigoEquipo.trim().toUpperCase();
        return repositorio.buscar(codigoNormalizado, estado);
    }

    @Override
    public Reserva cancelar(UUID id) {
        Reserva reserva = repositorio.buscarPorId(id)
                .orElseThrow(() -> new ReservaNoEncontradaException(id));

        reserva.cancelar(timeProvider.ahora());

        return repositorio.guardar(reserva);
    }
}
