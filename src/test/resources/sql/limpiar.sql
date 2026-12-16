-- Semana 16 — Limpieza previa a cada prueba (aislamiento de datos)
DELETE FROM prestamo;
DELETE FROM libro;
DELETE FROM estudiante;

ALTER TABLE libro ALTER COLUMN id RESTART WITH 1;
ALTER TABLE prestamo ALTER COLUMN id RESTART WITH 1;
