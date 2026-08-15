package com.techlab.reservas.domain.exception;

// Clase base de todas las excepciones de negocio. El codigo sirve para armar
// la respuesta de error en infraestructura sin que el dominio conozca HTTP.
public abstract class ReservaException extends RuntimeException {

    private final String codigo;

    protected ReservaException(String codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }
}
