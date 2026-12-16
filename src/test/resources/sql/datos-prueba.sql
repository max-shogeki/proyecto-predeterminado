-- Semana 16 — Datos de prueba reproducibles para cada método
INSERT INTO estudiante (id, nombre, activo) VALUES
    (1, 'Juan Perez', TRUE),
    (2, 'Maria Lopez', FALSE),
    (3, 'Carlos Ruiz', TRUE);

INSERT INTO libro (titulo, autor, categoria, anio, stock, isbn) VALUES
    ('Java desde cero', 'Carlos Pérez', 'Programación', 2026, 2, '978-0001'),
    ('Spring Boot básico', 'Ana Torres', 'Desarrollo Web', 2025, 1, '978-0002'),
    ('Testing de Software', 'Luis Ramos', 'Pruebas de Software', 2024, 3, '978-0003');

INSERT INTO prestamo (libro_id, estudiante_id, fecha_prestamo, fecha_devolucion) VALUES
    (1, 1, DATE '2026-03-02', DATE '2026-03-10');
