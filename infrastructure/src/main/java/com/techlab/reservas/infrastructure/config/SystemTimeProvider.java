package com.techlab.reservas.infrastructure.config;

import com.techlab.reservas.domain.port.out.TimeProvider;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;

@Component
class SystemTimeProvider implements TimeProvider {

    private final Clock clock;

    SystemTimeProvider(Clock clock) {
        this.clock = clock;
    }

    @Override
    public LocalDateTime ahora() {
        return LocalDateTime.now(clock);
    }
}
