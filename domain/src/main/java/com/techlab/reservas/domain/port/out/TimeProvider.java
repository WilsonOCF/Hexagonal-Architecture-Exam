package com.techlab.reservas.domain.port.out;

import java.time.LocalDateTime;

// Puerto de tiempo: reemplaza el uso directo de LocalDateTime.now() para que
// las reglas de negocio sean determinísticas y faciles de probar.
@FunctionalInterface
public interface TimeProvider {

    LocalDateTime ahora();
}
