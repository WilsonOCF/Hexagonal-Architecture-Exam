package com.techlab.reservas.infrastructure.persistence;

import com.techlab.reservas.domain.model.EstadoReserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

interface ReservaJpaRepository extends JpaRepository<ReservaJpaEntity, UUID> {

    @Query("""
            SELECT r FROM ReservaJpaEntity r
            WHERE (:codigoEquipo IS NULL OR r.codigoEquipo = :codigoEquipo)
            AND (:estado IS NULL OR r.estado = :estado)
            """)
    List<ReservaJpaEntity> buscar(@Param("codigoEquipo") String codigoEquipo, @Param("estado") EstadoReserva estado);

    @Query("""
            SELECT COUNT(r) > 0 FROM ReservaJpaEntity r
            WHERE r.codigoEquipo = :codigoEquipo
            AND r.estado = 'ACTIVA'
            AND r.fechaInicio < :fechaFin
            AND r.fechaFin > :fechaInicio
            """)
    boolean existeSuperposicion(@Param("codigoEquipo") String codigoEquipo, @Param("fechaInicio") LocalDateTime fechaInicio,
            @Param("fechaFin") LocalDateTime fechaFin);

    @Query("""
            SELECT COUNT(r) FROM ReservaJpaEntity r
            WHERE LOWER(r.solicitante) = LOWER(:solicitante)
            AND r.estado = 'ACTIVA'
            AND r.fechaInicio > :fechaActual
            """)
    long contarReservasFuturasActivas(@Param("solicitante") String solicitante, @Param("fechaActual") LocalDateTime fechaActual);
}
