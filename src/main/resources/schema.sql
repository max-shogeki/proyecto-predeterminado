-- Semana 16 — Esquema relacional de Biblio (H2)
DROP TABLE IF EXISTS prestamo;
DROP TABLE IF EXISTS libro;
DROP TABLE IF EXISTS estudiante;

CREATE TABLE estudiante (
    id      BIGINT       PRIMARY KEY,
    nombre  VARCHAR(80)  NOT NULL,
    activo  BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE libro (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo     VARCHAR(120) NOT NULL,
    autor      VARCHAR(80)  NOT NULL,
    categoria  VARCHAR(60)  NOT NULL,
    anio       INT          NOT NULL CHECK (anio BETWEEN 1900 AND 2100),
    stock      INT          NOT NULL DEFAULT 1 CHECK (stock >= 0),
    isbn       VARCHAR(20)  NOT NULL UNIQUE
);

CREATE TABLE prestamo (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    libro_id          BIGINT NOT NULL,
    estudiante_id     BIGINT NOT NULL,
    fecha_prestamo    DATE   NOT NULL,
    fecha_devolucion  DATE,
    CONSTRAINT fk_prestamo_libro
        FOREIGN KEY (libro_id) REFERENCES libro (id),
    CONSTRAINT fk_prestamo_estudiante
        FOREIGN KEY (estudiante_id) REFERENCES estudiante (id),
    CONSTRAINT ck_fechas
        CHECK (fecha_devolucion IS NULL OR fecha_devolucion >= fecha_prestamo)
);
