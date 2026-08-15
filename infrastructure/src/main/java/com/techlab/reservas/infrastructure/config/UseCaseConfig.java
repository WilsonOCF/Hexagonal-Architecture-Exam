package com.techlab.reservas.infrastructure.config;

import com.techlab.reservas.application.ReservaService;
import com.techlab.reservas.domain.port.in.ReservaUseCase;
import com.techlab.reservas.domain.port.out.ReservaRepositoryPort;
import com.techlab.reservas.domain.port.out.TimeProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// ReservaService no tiene anotaciones de Spring (el modulo application no
// depende de Spring), asi que se arma aca como un bean comun.
@Configuration
public class UseCaseConfig {

    @Bean
    public ReservaUseCase reservaUseCase(ReservaRepositoryPort reservaRepositoryPort, TimeProvider timeProvider) {
        return new ReservaService(reservaRepositoryPort, timeProvider);
    }
}
