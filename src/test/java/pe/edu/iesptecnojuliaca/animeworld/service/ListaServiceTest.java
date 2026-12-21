package pe.edu.iesptecnojuliaca.animeworld.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pe.edu.iesptecnojuliaca.animeworld.dto.EntradaListaDto;
import pe.edu.iesptecnojuliaca.animeworld.dto.ListaRequest;
import pe.edu.iesptecnojuliaca.animeworld.model.Anime;
import pe.edu.iesptecnojuliaca.animeworld.model.EntradaLista;
import pe.edu.iesptecnojuliaca.animeworld.model.EstadoLista;
import pe.edu.iesptecnojuliaca.animeworld.model.Usuario;
import pe.edu.iesptecnojuliaca.animeworld.repository.EntradaListaRepository;
import pe.edu.iesptecnojuliaca.animeworld.repository.UsuarioRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias de las reglas de progreso de la lista personal.
 */
class ListaServiceTest {

    private EntradaListaRepository entradas;
    private UsuarioRepository usuarios;
    private AnimeService animeService;
    private ListaService servicio;
    private Anime anime;

    @BeforeEach
    void preparar() {
        entradas = mock(EntradaListaRepository.class);
        usuarios = mock(UsuarioRepository.class);
        animeService = mock(AnimeService.class);
        servicio = new ListaService(entradas, usuarios, animeService);

        anime = new Anime();
        anime.setId(10L);
        anime.setTitulo("Anime de prueba");
        anime.setEpisodios(12);

        when(animeService.obtenerEntidad(10L)).thenReturn(anime);
        when(usuarios.getReferenceById(2L)).thenReturn(new Usuario());
        when(entradas.save(any(EntradaLista.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(animeService.resumen(eq(anime), eq(2L))).thenReturn(null);
    }

    @Test
    void completadoSinProgresoExplicitoMarcaTodosLosEpisodios() {
        when(entradas.findByUsuarioIdAndAnimeId(2L, 10L)).thenReturn(Optional.empty());

        EntradaListaDto dto = servicio.guardar(2L, 10L, new ListaRequest(EstadoLista.COMPLETADO, null, 9));

        assertEquals("COMPLETADO", dto.estado());
        assertEquals(12, dto.progreso());
        assertEquals(9, dto.puntuacionPersonal());
    }

    @Test
    void pendienteSinProgresoExplicitoReiniciaElProgresoACero() {
        EntradaLista existente = new EntradaLista();
        existente.setEstado(EstadoLista.VIENDO);
        existente.setProgreso(7);
        when(entradas.findByUsuarioIdAndAnimeId(2L, 10L)).thenReturn(Optional.of(existente));

        EntradaListaDto dto = servicio.guardar(2L, 10L, new ListaRequest(EstadoLista.PENDIENTE, null, null));

        assertEquals("PENDIENTE", dto.estado());
        assertEquals(0, dto.progreso());
    }

    @ParameterizedTest
    @CsvSource({
            "VIENDO, 5, 5",
            "VIENDO, 99, 12",
            "VIENDO, -4, 0",
            "COMPLETADO, 10, 10"
    })
    void elProgresoSeLimitaAlRangoValido(EstadoLista estado, int progresoPedido, int progresoEsperado) {
        when(entradas.findByUsuarioIdAndAnimeId(2L, 10L)).thenReturn(Optional.empty());

        EntradaListaDto dto = servicio.guardar(2L, 10L, new ListaRequest(estado, progresoPedido, null));

        assertEquals(estado.name(), dto.estado());
        assertEquals(progresoEsperado, dto.progreso());
    }

    @Test
    void conservaLaPuntuacionPersonalPreviaCuandoLaActualizacionNoLaIndica() {
        EntradaLista existente = new EntradaLista();
        existente.setEstado(EstadoLista.VIENDO);
        existente.setProgreso(3);
        existente.setPuntuacionPersonal(8);
        when(entradas.findByUsuarioIdAndAnimeId(2L, 10L)).thenReturn(Optional.of(existente));

        EntradaListaDto dto = servicio.guardar(2L, 10L, new ListaRequest(EstadoLista.EN_PAUSA, 4, null));

        assertEquals("EN_PAUSA", dto.estado());
        assertEquals(4, dto.progreso());
        assertEquals(8, dto.puntuacionPersonal());
    }

    @Test
    void eliminarUnAnimeQueNoEstaEnLaListaInformaRecursoNoEncontrado() {
        when(entradas.findByUsuarioIdAndAnimeId(2L, 10L)).thenReturn(Optional.empty());

        var error = assertThrows(RuntimeException.class, () -> servicio.eliminar(2L, 10L));

        assertEquals("El anime no está en tu lista", error.getMessage());
        verify(entradas, org.mockito.Mockito.never()).delete(any());
    }
}
