-- Script de referencia. En desarrollo la tabla se crea sola con
-- spring.jpa.hibernate.ddl-auto=update, pero se deja este script para
-- entornos donde el DDL se aplique a mano.

CREATE TABLE IF NOT EXISTS reservas (
    id              UUID PRIMARY KEY,
    codigo_equipo   VARCHAR(50)     NOT NULL,
    solicitante     VARCHAR(150)    NOT NULL,
    fecha_inicio    TIMESTAMP       NOT NULL,
    fecha_fin       TIMESTAMP       NOT NULL,
    tarifa_por_hora NUMERIC(12, 2)  NOT NULL,
    costo_total     NUMERIC(12, 2)  NOT NULL,
    estado          VARCHAR(20)     NOT NULL,
    fecha_creacion  TIMESTAMP       NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_reservas_codigo_equipo ON reservas (codigo_equipo);
