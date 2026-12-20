package pe.edu.iesptecnojuliaca.biblio.repository;

import org.springframework.stereotype.Repository;
import pe.edu.iesptecnojuliaca.biblio.model.Libro;

import java.util.List;

@Repository
public class LibroRepository {

    private final List<Libro> libros = List.of(
            new Libro(1, "Java desde cero", "Carlos Pérez", "Programación", 2026,
                    2, "978-0001",
                    "Guía práctica para aprender Java desde la sintaxis básica hasta la "
                            + "programación orientada a objetos, con ejercicios y proyectos aplicados.",
                    "Estante A-01 · Programación",
                    List.of("Java", "POO", "Principiante"), 320, "3.ª edición", "Español", true),
            new Libro(2, "Spring Boot básico", "Ana Torres", "Desarrollo Web", 2025,
                    1, "978-0002",
                    "Introducción al desarrollo de servicios web y aplicaciones con Spring Boot, "
                            + "enfocada en buenas prácticas y pruebas automatizadas.",
                    "Estante B-02 · Desarrollo Web",
                    List.of("Spring Boot", "API REST", "Web"), 240, "2.ª edición", "Español", false),
            new Libro(3, "Testing de Software", "Luis Ramos", "Pruebas de Software", 2024,
                    3, "978-0003",
                    "Fundamentos de pruebas funcionales y automatización: casos de prueba, "
                            + "Selenium WebDriver, TestNG y aseguramiento de la calidad.",
                    "Estante C-03 · Calidad",
                    List.of("Selenium", "TestNG", "Calidad"), 280, "1.ª edición", "Español", false)
    );

    public List<Libro> listar() {
        return libros;
    }

    public Libro buscarPorId(int id) {
        // Validación para evitar errores si el ID no existe
        if (id > 0 && id <= libros.size()) {
            return libros.get(id - 1);
        }
        return null; // Retorna null si no lo encuentra
    }
}
