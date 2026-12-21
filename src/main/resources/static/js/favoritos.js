/* AnimeWorld — Mis favoritos */
(function () {
    'use strict';
    const AW = window.AnimeWorld;
    const { api, toast, esqueleto, renderizarTarjetas, estadoVacio } = AW;

    let favoritos = [];
    let usuario = null;

    function actualizarResumen() {
        const resumen = document.getElementById('resumen-favoritos');
        if (!resumen) {
            return;
        }
        if (favoritos.length === 0) {
            resumen.textContent = 'Aún no tienes animes marcados como favoritos.';
            return;
        }
        resumen.innerHTML = `Tienes <strong>${favoritos.length}</strong> ${favoritos.length === 1 ? 'anime favorito' : 'animes favoritos'}. Pulsa el corazón de una tarjeta para quitar o volver a agregar títulos.`;
    }

    function pintar() {
        actualizarResumen();
        const grid = document.getElementById('grid-favoritos');
        renderizarTarjetas(grid, favoritos, {
            titulo: 'Todavía no tienes favoritos',
            mensaje: 'Explora el catálogo y pulsa el corazón de los animes que más te gusten para verlos aquí.',
            accion: '<a class="boton primario" href="/explorar.html">Explorar catálogo</a>'
        });
    }

    async function cargar() {
        const grid = document.getElementById('grid-favoritos');
        grid.innerHTML = esqueleto(6, 330);
        try {
            favoritos = await api('/api/favoritos');
            pintar();
        } catch (error) {
            if (error.status === 401) {
                AW.irALogin();
                return;
            }
            grid.innerHTML = estadoVacio('No se pudieron cargar tus favoritos',
                error.message || 'Revisa tu conexión e inténtalo de nuevo.',
                '<button type="button" class="boton primario" id="btn-reintentar">Reintentar</button>');
            const boton = document.getElementById('btn-reintentar');
            if (boton) {
                boton.addEventListener('click', cargar);
            }
            toast(error.message || 'No se pudieron cargar tus favoritos', 'error');
        }
    }

    document.addEventListener('animeworld:favorito', evento => {
        const detalle = evento.detail || {};
        if (detalle.favorito === false) {
            favoritos = favoritos.filter(a => Number(a.id) !== Number(detalle.animeId));
            pintar();
        }
    });

    (async function iniciar() {
        usuario = await AW.inicializarComun();
        if (!usuario) {
            AW.irALogin();
            return;
        }
        await cargar();
    })();
})();
