package com.techlab.reservas.infrastructure.persistence;

import com.techlab.reservas.domain.model.EstadoReserva;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "reservas", indexes = @Index(name = "idx_reservas_codigo_equipo", columnList = "codigo_equipo"))
public class ReservaJpaEntity {

    @Id
    private UUID id;

    @Column(name = "codigo_equipo", nullable = false)
    private String codigoEquipo;

    @Column(nullable = false)
    private String solicitante;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDateTime fechaFin;

    @Column(name = "tarifa_por_hora", nullable = false, precision = 12, scale = 2)
    private BigDecimal tarifaPorHora;

    @Column(name = "costo_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal costoTotal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoReserva estado;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    protected ReservaJpaEntity() {
        // constructor vacio requerido por JPA
    }

    public ReservaJpaEntity(UUID id, String codigoEquipo, String solicitante, LocalDateTime fechaInicio,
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
