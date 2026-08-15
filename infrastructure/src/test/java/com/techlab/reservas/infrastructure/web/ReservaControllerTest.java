package com.techlab.reservas.infrastructure.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.techlab.reservas.domain.exception.HorarioNoDisponibleException;
import com.techlab.reservas.domain.exception.ReservaNoEncontradaException;
import com.techlab.reservas.domain.model.Reserva;
import com.techlab.reservas.domain.port.in.ReservaUseCase;
import com.techlab.reservas.infrastructure.web.dto.CrearReservaRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReservaController.class)
class ReservaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ReservaUseCase reservaUseCase;

    private static LocalDateTime proximoLunesALas9() {
        return LocalDateTime.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY)).withHour(9).withMinute(0)
                .withSecond(0).withNano(0);
    }

    private Reserva reservaDeEjemplo() {
        LocalDateTime inicio = proximoLunesALas9();
        return Reserva.crear("EQ-01", "Ana Torres", inicio, inicio.plusHours(2), new BigDecimal("50.00"),
                LocalDateTime.now());
    }

    @Test
    void creaUnaReservaYRespondeConCreated() throws Exception {
        Reserva reserva = reservaDeEjemplo();
        when(reservaUseCase.crear(any())).thenReturn(reserva);

        CrearReservaRequest request = new CrearReservaRequest("EQ-01", "Ana Torres", reserva.getFechaInicio(),
                reserva.getFechaFin(), new BigDecimal("50.00"));

        mockMvc.perform(post("/api/v1/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    void rechazaLaCreacionConDatosMalFormados() throws Exception {
        CrearReservaRequest request = new CrearReservaRequest("", "", null, null, null);

        mockMvc.perform(post("/api/v1/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void devuelveConflictoCuandoElHorarioNoEstaDisponible() throws Exception {
        when(reservaUseCase.crear(any())).thenThrow(
                new HorarioNoDisponibleException("EQ-01", LocalDateTime.now(), LocalDateTime.now().plusHours(1)));
        Reserva reserva = reservaDeEjemplo();

        CrearReservaRequest request = new CrearReservaRequest("EQ-01", "Ana Torres", reserva.getFechaInicio(),
                reserva.getFechaFin(), new BigDecimal("50.00"));

        mockMvc.perform(post("/api/v1/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void consultaUnaReservaExistente() throws Exception {
        Reserva reserva = reservaDeEjemplo();
        when(reservaUseCase.buscarPorId(reserva.getId())).thenReturn(reserva);

        mockMvc.perform(get("/api/v1/reservas/{id}", reserva.getId()))
                .andExpect(status().isOk());
    }

    @Test
    void devuelveNotFoundCuandoLaReservaNoExiste() throws Exception {
        UUID id = UUID.randomUUID();
        when(reservaUseCase.buscarPorId(id)).thenThrow(new ReservaNoEncontradaException(id));

        mockMvc.perform(get("/api/v1/reservas/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void cancelaUnaReservaYRespondeConOk() throws Exception {
        Reserva reserva = reservaDeEjemplo();
        reserva.cancelar(reserva.getFechaInicio().minusHours(3));
        when(reservaUseCase.cancelar(reserva.getId())).thenReturn(reserva);

        mockMvc.perform(patch("/api/v1/reservas/{id}/cancelacion", reserva.getId()))
                .andExpect(status().isOk());
    }
}
