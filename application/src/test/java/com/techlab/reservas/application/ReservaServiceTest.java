package com.techlab.reservas.application;

import com.techlab.reservas.domain.command.CrearReservaCommand;
import com.techlab.reservas.domain.exception.HorarioNoDisponibleException;
import com.techlab.reservas.domain.exception.LimiteReservasActivasException;
import com.techlab.reservas.domain.exception.ReservaNoEncontradaException;
import com.techlab.reservas.domain.model.EstadoReserva;
import com.techlab.reservas.domain.model.Reserva;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReservaServiceTest {

    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 8, 10, 8, 0);

    private final FakeReservaRepositoryPort repositorio = new FakeReservaRepositoryPort();
    private final ReservaService service = new ReservaService(repositorio, () -> AHORA);

    private static LocalDateTime siguiente(DayOfWeek diaDeSemana, int hora) {
        return AHORA.toLocalDate().with(TemporalAdjusters.next(diaDeSemana)).atTime(hora, 0);
    }

    private static CrearReservaCommand comando(String codigoEquipo, String solicitante, LocalDateTime inicio, LocalDateTime fin) {
        return new CrearReservaCommand(codigoEquipo, solicitante, inicio, fin, new BigDecimal("10.00"));
    }

    @Test
    void rechazaHorariosSuperpuestosParaElMismoEquipo() {
        LocalDateTime inicio = siguiente(DayOfWeek.MONDAY, 9);
        service.crear(comando("EQ-01", "Juan", inicio, inicio.plusHours(2)));

        LocalDateTime inicioSolapado = inicio.plusHours(1);
        assertThatThrownBy(() -> service.crear(comando("EQ-01", "Pedro", inicioSolapado, inicioSolapado.plusHours(1))))
                .isInstanceOf(HorarioNoDisponibleException.class);
    }

    @Test
    void lanzaExcepcionAlConsultarUnaReservaInexistente() {
        assertThatThrownBy(() -> service.buscarPorId(UUID.randomUUID()))
                .isInstanceOf(ReservaNoEncontradaException.class);
    }

    @Test
    void rechazaLaCuartaReservaFuturaActivaDelMismoSolicitante() {
        service.crear(comando("EQ-10", "Carlos Ruiz", siguiente(DayOfWeek.MONDAY, 9), siguiente(DayOfWeek.MONDAY, 10)));
        service.crear(comando("EQ-11", "Carlos Ruiz", siguiente(DayOfWeek.TUESDAY, 9), siguiente(DayOfWeek.TUESDAY, 10)));
        service.crear(comando("EQ-12", "Carlos Ruiz", siguiente(DayOfWeek.WEDNESDAY, 9), siguiente(DayOfWeek.WEDNESDAY, 10)));

        assertThatThrownBy(() -> service.crear(
                comando("EQ-13", "Carlos Ruiz", siguiente(DayOfWeek.THURSDAY, 9), siguiente(DayOfWeek.THURSDAY, 10))))
                .isInstanceOf(LimiteReservasActivasException.class);
    }

    @Test
    void unaReservaCanceladaYaNoBloqueaElHorario() {
        LocalDateTime inicio = siguiente(DayOfWeek.MONDAY, 9);
        Reserva reserva = service.crear(comando("EQ-01", "Juan", inicio, inicio.plusHours(1)));

        service.cancelar(reserva.getId());

        Reserva nuevaReserva = service.crear(comando("EQ-01", "Pedro", inicio, inicio.plusHours(1)));

        assertThat(nuevaReserva.getEstado()).isEqualTo(EstadoReserva.ACTIVA);
    }
}
