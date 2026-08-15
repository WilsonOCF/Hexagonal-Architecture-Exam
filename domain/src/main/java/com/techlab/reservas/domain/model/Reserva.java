package com.techlab.reservas.domain.model;

import com.techlab.reservas.domain.exception.CancelacionFueraDePlazoException;
import com.techlab.reservas.domain.exception.ReservaInvalidaException;
import com.techlab.reservas.domain.exception.ReservaYaCanceladaException;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public class Reserva {

    private static final LocalTime HORA_APERTURA = LocalTime.of(8, 0);
    private static final LocalTime HORA_CIERRE = LocalTime.of(20, 0);
    private static final int DURACION_MINIMA_MINUTOS = 60;
    private static final int DURACION_MAXIMA_MINUTOS = 8 * 60;
    private static final int ANTICIPACION_MINIMA_HORAS = 2;
    private static final int ANTICIPACION_MAXIMA_DIAS = 30;

    private final UUID id;
    private final String codigoEquipo;
    private final String solicitante;
    private final LocalDateTime fechaInicio;
    private final LocalDateTime fechaFin;
    private final BigDecimal tarifaPorHora;
    private final BigDecimal costoTotal;
    private EstadoReserva estado;
    private final LocalDateTime fechaCreacion;

    private Reserva(UUID id, String codigoEquipo, String solicitante, LocalDateTime fechaInicio,
            LocalDateTime fechaFin, BigDecimal tarifaPorHora, BigDecimal costoTotal, EstadoReserva estado,
            LocalDateTime fechaCreacion) {
        this.id = id;
        this.codigoEquipo = codigoEquipo;
        this.solicitante = solicitante;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.tarifaPorHora = tarifaPorHora;
        this.costoTotal = costoTotal;
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
    }

    public static Reserva crear(String codigoEquipo, String solicitante, LocalDateTime fechaInicio,
            LocalDateTime fechaFin, BigDecimal tarifaPorHora, LocalDateTime ahora) {
        String codigo = normalizarCodigo(codigoEquipo);
        String nombre = normalizarSolicitante(solicitante);

        validarObligatorios(codigo, nombre, fechaInicio, fechaFin, tarifaPorHora);
        validarOrdenYDuracion(fechaInicio, fechaFin);
        validarIntervalosDe30Minutos(fechaInicio, fechaFin);
        validarDiaYHorarioDeAtencion(fechaInicio, fechaFin);
        validarAnticipacion(fechaInicio, ahora);

        BigDecimal costoTotal = CalculadoraCosto.calcular(fechaInicio, fechaFin, tarifaPorHora, codigo);

        return new Reserva(UUID.randomUUID(), codigo, nombre, fechaInicio, fechaFin, tarifaPorHora, costoTotal,
                EstadoReserva.ACTIVA, ahora);
    }

    // Reconstruye una reserva ya existente (por ejemplo desde la base de datos)
    // sin volver a validar, porque reglas como la anticipacion minima ya no
    // tienen sentido para una reserva creada en el pasado.
    public static Reserva reconstruir(UUID id, String codigoEquipo, String solicitante, LocalDateTime fechaInicio,
            LocalDateTime fechaFin, BigDecimal tarifaPorHora, BigDecimal costoTotal, EstadoReserva estado,
            LocalDateTime fechaCreacion) {
        return new Reserva(id, codigoEquipo, solicitante, fechaInicio, fechaFin, tarifaPorHora, costoTotal, estado,
                fechaCreacion);
    }

    public void cancelar(LocalDateTime ahora) {
        if (estado == EstadoReserva.CANCELADA) {
            throw new ReservaYaCanceladaException(id);
        }
        if (ahora.isAfter(fechaInicio.minusHours(ANTICIPACION_MINIMA_HORAS))) {
            throw new CancelacionFueraDePlazoException(id);
        }
        this.estado = EstadoReserva.CANCELADA;
    }

    private static String normalizarCodigo(String codigoEquipo) {
        return codigoEquipo == null ? "" : codigoEquipo.trim().toUpperCase();
    }

    private static String normalizarSolicitante(String solicitante) {
        return solicitante == null ? "" : solicitante.trim();
    }

    private static void validarObligatorios(String codigo, String nombre, LocalDateTime fechaInicio,
            LocalDateTime fechaFin, BigDecimal tarifaPorHora) {
        if (codigo.isEmpty()) {
            throw new ReservaInvalidaException("CODIGO_EQUIPO_OBLIGATORIO", "El codigo del equipo es obligatorio");
        }
        if (nombre.isEmpty()) {
            throw new ReservaInvalidaException("SOLICITANTE_OBLIGATORIO", "El nombre del solicitante es obligatorio");
        }
        if (fechaInicio == null || fechaFin == null) {
            throw new ReservaInvalidaException("FECHAS_OBLIGATORIAS", "La fecha de inicio y fin son obligatorias");
        }
        if (tarifaPorHora == null || tarifaPorHora.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ReservaInvalidaException("TARIFA_INVALIDA", "La tarifa por hora debe ser mayor que cero");
        }
    }

    private static void validarOrdenYDuracion(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        if (!fechaInicio.isBefore(fechaFin)) {
            throw new ReservaInvalidaException("FECHAS_INVALIDAS", "La fecha de inicio debe ser anterior a la fecha de fin");
        }
        long minutos = Duration.between(fechaInicio, fechaFin).toMinutes();
        if (minutos < DURACION_MINIMA_MINUTOS || minutos > DURACION_MAXIMA_MINUTOS) {
            throw new ReservaInvalidaException("DURACION_INVALIDA", "La reserva debe durar entre 1 y 8 horas");
        }
    }

    private static void validarIntervalosDe30Minutos(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        if (!esMultiploDe30(fechaInicio) || !esMultiploDe30(fechaFin)) {
            throw new ReservaInvalidaException("INTERVALO_INVALIDO",
                    "Los minutos de inicio y fin solo pueden ser 00 o 30");
        }
    }

    private static boolean esMultiploDe30(LocalDateTime fecha) {
        return (fecha.getMinute() == 0 || fecha.getMinute() == 30) && fecha.getSecond() == 0 && fecha.getNano() == 0;
    }

    private static void validarDiaYHorarioDeAtencion(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        if (fechaInicio.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new ReservaInvalidaException("CENTRO_CERRADO", "El centro permanece cerrado los domingos");
        }
        if (!fechaInicio.toLocalDate().equals(fechaFin.toLocalDate())) {
            throw new ReservaInvalidaException("FUERA_DE_HORARIO", "La reserva no puede extenderse al dia siguiente");
        }
        LocalTime horaInicio = fechaInicio.toLocalTime();
        LocalTime horaFin = fechaFin.toLocalTime();
        if (horaInicio.isBefore(HORA_APERTURA) || horaFin.isAfter(HORA_CIERRE)) {
            throw new ReservaInvalidaException("FUERA_DE_HORARIO", "La reserva debe estar entre las 08:00 y las 20:00");
        }
    }

    private static void validarAnticipacion(LocalDateTime fechaInicio, LocalDateTime ahora) {
        if (fechaInicio.isBefore(ahora.plusHours(ANTICIPACION_MINIMA_HORAS))) {
            throw new ReservaInvalidaException("ANTICIPACION_MINIMA",
                    "La reserva debe hacerse con al menos 2 horas de anticipacion");
        }
        if (fechaInicio.isAfter(ahora.plusDays(ANTICIPACION_MAXIMA_DIAS))) {
            throw new ReservaInvalidaException("ANTICIPACION_MAXIMA",
                    "No se puede reservar con mas de 30 dias de anticipacion");
        }
    }

    public UUID getId() {
        return id;
    }

    public String getCodigoEquipo() {
        return codigoEquipo;
    }

    public String getSolicitante() {
        return solicitante;
    }

    public LocalDateTime getFechaInicio() {
        return fechaInicio;
    }

    public LocalDateTime getFechaFin() {
        return fechaFin;
    }

    public BigDecimal getTarifaPorHora() {
        return tarifaPorHora;
    }

    public BigDecimal getCostoTotal() {
        return costoTotal;
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
}
