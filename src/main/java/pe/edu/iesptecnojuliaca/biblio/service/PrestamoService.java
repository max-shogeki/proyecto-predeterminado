package pe.edu.iesptecnojuliaca.biblio.service;

import org.springframework.stereotype.Service;
import pe.edu.iesptecnojuliaca.biblio.model.Estudiante;
import pe.edu.iesptecnojuliaca.biblio.model.EvaluacionPrestamo;
import pe.edu.iesptecnojuliaca.biblio.repository.EstudianteRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PrestamoService {

    public static final int MAX_PRESTAMOS_ACTIVOS = 3;

    private final EstudianteRepository estudianteRepository;

    // Inyectamos el repositorio
    public PrestamoService(EstudianteRepository estudianteRepository) {
        this.estudianteRepository = estudianteRepository;
    }

    // --- TU MÉTODO ORIGINAL (No cambia, tus pruebas JUnit siguen pasando) ---
    public boolean puedePrestar(int stock, boolean lectorActivo, int prestamosActivos) {
        if (stock <= 0) {
            return false;
        }
        if (!lectorActivo) {
            return false;
        }
        if (prestamosActivos >= MAX_PRESTAMOS_ACTIVOS) {
            return false;
        }
        return true;
    }

    // --- NUEVO MÉTODO QUE VALIDA LA EXISTENCIA ---
    public boolean evaluarPrestamoPorId(Long idEstudiante, int stock, int prestamosActivos) {
        // 1. Buscamos al estudiante en el repositorio
        Optional<Estudiante> estudianteOpt = estudianteRepository.buscarPorId(idEstudiante);

        // 2. Si no existe, denegamos el préstamo
        if (estudianteOpt.isEmpty()) {
            System.out.println("El estudiante con ID " + idEstudiante + " no existe.");
            return false;
        }

        // 3. Si existe, extraemos sus datos y llamamos al método original
        Estudiante estudiante = estudianteOpt.get();
        return puedePrestar(stock, estudiante.isActivo(), prestamosActivos);
    }

    /**
     * Evalúa el préstamo y devuelve el desglose de reglas para la interfaz.
     * La decisión es equivalente a {@link #evaluarPrestamoPorId(Long, int, int)}.
     */
    public EvaluacionPrestamo evaluarPrestamoDetallado(Long idEstudiante, int stock, int prestamosActivos) {
        Optional<Estudiante> estudianteOpt = estudianteRepository.buscarPorId(idEstudiante);
        boolean existe = estudianteOpt.isPresent();
        boolean activo = estudianteOpt.map(Estudiante::isActivo).orElse(false);

        List<String> incumplimientos = new ArrayList<>();
        if (!existe) {
            incumplimientos.add("El estudiante no existe o no está registrado.");
        } else if (!activo) {
            incumplimientos.add("El estudiante no está activo.");
        }
        if (stock <= 0) {
            incumplimientos.add("No hay stock disponible para el préstamo.");
        }
        if (prestamosActivos >= MAX_PRESTAMOS_ACTIVOS) {
            incumplimientos.add("El estudiante alcanzó el límite de "
                    + MAX_PRESTAMOS_ACTIVOS + " préstamos activos.");
        }

        boolean autorizado = incumplimientos.isEmpty();
        String mensaje = autorizado ? "✅ Préstamo AUTORIZADO" : "❌ Préstamo DENEGADO";
        String motivo = autorizado
                ? "Cumple todas las condiciones de préstamo."
                : String.join(" ", incumplimientos);

        return new EvaluacionPrestamo(
                autorizado,
                mensaje,
                idEstudiante,
                existe ? estudianteOpt.get().getNombre() : "No registrado",
                existe,
                activo,
                stock,
                prestamosActivos,
                MAX_PRESTAMOS_ACTIVOS,
                List.copyOf(incumplimientos),
                motivo);
    }
}
