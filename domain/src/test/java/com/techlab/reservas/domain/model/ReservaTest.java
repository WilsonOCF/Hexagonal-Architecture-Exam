package com.techlab.reservas.domain.model;

import com.techlab.reservas.domain.exception.CancelacionFueraDePlazoException;
import com.techlab.reservas.domain.exception.ReservaInvalidaException;
import com.techlab.reservas.domain.exception.ReservaYaCanceladaException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReservaTest {

    // Punto de referencia usado como "ahora" en todas las pruebas. Las fechas
    // de las reservas se calculan a partir de este punto para no depender de
    // que hoy sea un dia especifico de la semana.
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 8, 10, 8, 0);

    private static LocalDateTime siguiente(DayOfWeek diaDeSemana, int hora) {
        return AHORA.toLocalDate().with(TemporalAdjusters.next(diaDeSemana)).atTime(hora, 0);
    }

    private static LocalDateTime dentroDe31Dias() {
        LocalDate fecha = AHORA.toLocalDate().plusDays(31);
        while (fecha.getDayOfWeek() == DayOfWeek.SUNDAY) {
            fecha = fecha.plusDays(1);
        }
        return fecha.atTime(9, 0);
    }

    @Test
    void creaUnaReservaNormalCorrectamente() {
        LocalDateTime inicio = siguiente(DayOfWeek.MONDAY, 9);
        LocalDateTime fin = inicio.plusHours(4);

        Reserva reserva = Reserva.crear("PROY-01", "  Ana Torres  ", inicio, fin, new BigDecimal("50.00"), AHORA);

        assertThat(reserva.getCodigoEquipo()).isEqualTo("PROY-01");
        assertThat(reserva.getSolicitante()).isEqualTo("Ana Torres");
        assertThat(reserva.getEstado()).isEqualTo(EstadoReserva.ACTIVA);
        assertThat(reserva.getCostoTotal()).isEqualByComparingTo("200.00");
        assertThat(reserva.getId()).isNotNull();
        assertThat(reserva.getFechaCreacion()).isEqualTo(AHORA);
    }

    @Test
    void aplicaDescuentoDelDiezPorCientoParaCodigoLab() {
        LocalDateTime inicio = siguiente(DayOfWeek.TUESDAY, 9);
        LocalDateTime fin = inicio.plusHours(2);

        Reserva reserva = Reserva.crear("lab-cam-02", "Luis Perez", inicio, fin, new BigDecimal("50.00"), AHORA);

        assertThat(reserva.getCodigoEquipo()).isEqualTo("LAB-CAM-02");
        assertThat(reserva.getCostoTotal()).isEqualByComparingTo("90.00");
    }

    @Test
    void rechazaTarifaMenorOIgualACero() {
        LocalDateTime inicio = siguiente(DayOfWeek.WEDNESDAY, 9);
        LocalDateTime fin = inicio.plusHours(1);

        assertThatThrownBy(() -> Reserva.crear("EQ-01", "Juan", inicio, fin, BigDecimal.ZERO, AHORA))
                .isInstanceOf(ReservaInvalidaException.class);
    }

    @Test
    void rechazaDuracionMayorAOchoHoras() {
        LocalDateTime inicio = siguiente(DayOfWeek.WEDNESDAY, 8);
        LocalDateTime fin = inicio.plusHours(9);

        assertThatThrownBy(() -> Reserva.crear("EQ-01", "Juan", inicio, fin, new BigDecimal("10.00"), AHORA))
                .isInstanceOf(ReservaInvalidaException.class);
    }

    @Test
    void rechazaReservaEnDomingo() {
        LocalDateTime inicio = siguiente(DayOfWeek.SUNDAY, 9);
        LocalDateTime fin = inicio.plusHours(1);

        assertThatThrownBy(() -> Reserva.crear("EQ-01", "Juan", inicio, fin, new BigDecimal("10.00"), AHORA))
                .isInstanceOf(ReservaInvalidaException.class)
                .hasMessageContaining("domingo");
    }

    @Test
    void rechazaReservaFueraDelHorarioDeAtencion() {
        LocalDateTime inicio = siguiente(DayOfWeek.MONDAY, 19);
        LocalDateTime fin = inicio.plusHours(2); // termina 21:00, fuera de horario

        assertThatThrownBy(() -> Reserva.crear("EQ-01", "Juan", inicio, fin, new BigDecimal("10.00"), AHORA))
                .isInstanceOf(ReservaInvalidaException.class);
    }

    @Test
    void rechazaIntervalosQueNoSonDeTreintaMinutos() {
        LocalDateTime inicio = siguiente(DayOfWeek.MONDAY, 9).plusMinutes(15);
        LocalDateTime fin = inicio.plusHours(1);

        assertThatThrownBy(() -> Reserva.crear("EQ-01", "Juan", inicio, fin, new BigDecimal("10.00"), AHORA))
                .isInstanceOf(ReservaInvalidaException.class);
    }

    @Test
    void rechazaReservaConMasDeTreintaDiasDeAnticipacion() {
        LocalDateTime inicio = dentroDe31Dias();
        LocalDateTime fin = inicio.plusHours(1);

        assertThatThrownBy(() -> Reserva.crear("EQ-01", "Juan", inicio, fin, new BigDecimal("10.00"), AHORA))
                .isInstanceOf(ReservaInvalidaException.class);
    }

    @Test
    void calculaRecargoDeSabadoYDescuentoLabCombinados() {
        LocalDateTime inicio = siguiente(DayOfWeek.SATURDAY, 9);
        LocalDateTime fin = inicio.plusHours(2);

        Reserva reserva = Reserva.crear("LAB-LAPTOP-01", "Ana Torres", inicio, fin, new BigDecimal("50.00"), AHORA);

        // 2 * 50 = 100 -> recargo sabado 100 * 1.20 = 120 -> descuento LAB- 120 * 0.90 = 108
        assertThat(reserva.getCostoTotal()).isEqualByComparingTo("108.00");
    }

    @Test
    void cancelaUnaReservaActivaConAnticipacionSuficiente() {
        LocalDateTime inicio = siguiente(DayOfWeek.MONDAY, 9);
        LocalDateTime fin = inicio.plusHours(1);
        Reserva reserva = Reserva.crear("EQ-01", "Juan", inicio, fin, new BigDecimal("10.00"), AHORA);

        reserva.cancelar(inicio.minusHours(3));

        assertThat(reserva.getEstado()).isEqualTo(EstadoReserva.CANCELADA);
    }

    @Test
    void rechazaCancelacionConMenosDeDosHorasDeAnticipacion() {
        LocalDateTime inicio = siguiente(DayOfWeek.MONDAY, 9);
        LocalDateTime fin = inicio.plusHours(1);
        Reserva reserva = Reserva.crear("EQ-01", "Juan", inicio, fin, new BigDecimal("10.00"), AHORA);

        assertThatThrownBy(() -> reserva.cancelar(inicio.minusMinutes(30)))
                .isInstanceOf(CancelacionFueraDePlazoException.class);
    }

    @Test
    void rechazaCancelarUnaReservaQueYaEstaCancelada() {
        LocalDateTime inicio = siguiente(DayOfWeek.MONDAY, 9);
        LocalDateTime fin = inicio.plusHours(1);
        Reserva reserva = Reserva.crear("EQ-01", "Juan", inicio, fin, new BigDecimal("10.00"), AHORA);
        reserva.cancelar(inicio.minusHours(3));

        assertThatThrownBy(() -> reserva.cancelar(inicio.minusHours(3)))
                .isInstanceOf(ReservaYaCanceladaException.class);
    }
}
