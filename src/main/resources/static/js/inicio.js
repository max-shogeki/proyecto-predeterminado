/* AnimeWorld — portada principal */
(function () {
    'use strict';
    const AW = window.AnimeWorld;
    const { api, escapar, toast, esqueleto, renderizarTarjetas, etiquetaTipo, etiquetaEstadoAnime } = AW;

    function crearHero(destacado) {
        const contenedor = document.getElementById('hero-contenido');
        const fondo = document.getElementById('hero-fondo');
        if (!destacado) {
            contenedor.innerHTML = `<div class="hero-cargando">Aún no hay animes publicados en el catálogo.</div>`;
            return;
        }
        fondo.style.backgroundImage = `url('${destacado.bannerUrl || '/img/banners/default.svg'}')`;

        const generos = (destacado.generos || [])
            .map(g => `<span class="chip-genero-mini">${escapar(g)}</span>`).join('');
        const favorito = Boolean(destacado.favorito);
        const puntaje = Number(destacado.puntuacion || 0).toFixed(1);

        contenedor.innerHTML = `
            <div class="hero-texto">
                <span class="hero-etiqueta">★ Destacado AnimeWorld</span>
                <h1 class="hero-titulo">${escapar(destacado.titulo)}</h1>
                <div class="hero-meta">
                    <span class="puntaje-grande">★ ${puntaje}</span>
                    <span>${escapar(destacado.anio)}</span>
                    <span>${escapar(etiquetaTipo(destacado.tipo))}</span>
                    <span>${escapar(destacado.episodios)} ${destacado.tipo === 'PELICULA' ? 'película' : 'episodios'}</span>
                    <span>${escapar(etiquetaEstadoAnime(destacado.estado))}</span>
                    ${destacado.estudio ? `<span>${escapar(destacado.estudio)}</span>` : ''}
                </div>
                <div class="hero-generos">${generos}</div>
                <p class="hero-sinopsis">${escapar(destacado.sinopsis || '')}</p>
                <div class="hero-acciones">
                    <a class="boton primario" href="/anime.html?id=${destacado.id}">Ver ficha completa</a>
                    <a class="boton secundario" href="/explorar.html">Explorar catálogo</a>
                    <button class="boton secundario" type="button" data-favorito-id="${destacado.id}"
                            aria-pressed="${favorito}" aria-label="${favorito ? 'Quitar de favoritos' : 'Agregar a favoritos'}">
                        <span class="icono-favorito" aria-hidden="true">♥</span>
                        <span class="texto-favorito">${favorito ? 'En favoritos' : 'Agregar a favoritos'}</span>
                    </button>
                </div>
            </div>
            <a class="hero-portada" href="/anime.html?id=${destacado.id}" aria-label="Ver ficha de ${escapar(destacado.titulo)}">
                <img src="${escapar(destacado.imagenUrl || '/img/portadas/default.svg')}" alt="Portada de ${escapar(destacado.titulo)}">
            </a>`;
    }

    function crearEstadisticas(estadisticas) {
        const contenedor = document.getElementById('estadisticas-inicio');
        const numero = valor => Number(valor || 0).toLocaleString('es-PE');
        contenedor.innerHTML = `
            <div class="stat"><span class="stat-icono">🎬</span><span class="stat-numero">${numero(estadisticas.totalAnimes)}</span><span class="stat-etiqueta">Animes en catálogo</span></div>
            <div class="stat"><span class="stat-icono">📡</span><span class="stat-numero">${numero(estadisticas.animesEnEmision)}</span><span class="stat-etiqueta">En emisión</span></div>
            <div class="stat"><span class="stat-icono">📺</span><span class="stat-numero">${numero(estadisticas.totalEpisodios)}</span><span class="stat-etiqueta">Episodios listados</span></div>
            <div class="stat"><span class="stat-icono">💬</span><span class="stat-numero">${numero(estadisticas.totalResenas)}</span><span class="stat-etiqueta">Reseñas de la comunidad</span></div>
            <div class="stat"><span class="stat-icono">👥</span><span class="stat-numero">${numero(estadisticas.totalUsuarios)}</span><span class="stat-etiqueta">Usuarios registrados</span></div>`;
    }

    function crearGeneros(generos) {
        const contenedor = document.getElementById('grid-generos');
        if (!generos || generos.length === 0) {
            contenedor.innerHTML = `<p class="subtitulo-seccion">Aún no hay géneros registrados.</p>`;
            return;
        }
        contenedor.innerHTML = generos.map(g => `
            <a class="chip-genero" href="/explorar.html?genero=${g.id}"
               style="border-left:3px solid ${escapar(g.color)}">
                <span class="icono-genero" style="background:${escapar(g.color)}22;color:${escapar(g.color)}">${escapar(g.icono)}</span>
                <span>${escapar(g.nombre)}</span>
                <span class="total-genero">${g.totalAnimes}</span>
            </a>`).join('');
    }

    function actualizarCta(usuario) {
        const acciones = document.getElementById('cta-acciones');
        const titulo = document.querySelector('#banda-cta h2');
        if (!acciones) {
            return;
        }
        if (usuario) {
            if (titulo) {
                titulo.textContent = `Hola, ${usuario.nombre}. ¿Qué verás hoy?`;
            }
            acciones.innerHTML = `
                <a class="boton primario" href="/mi-lista.html">Ir a mi lista</a>
                <a class="boton secundario" href="/explorar.html">Descubrir anime</a>`;
        }
    }

    async function cargarInicio() {
        ['grid-populares', 'grid-valorados', 'grid-temporada', 'grid-recientes'].forEach(id => {
            const grid = document.getElementById(id);
            if (grid) {
                grid.innerHTML = esqueleto(6, 330);
            }
        });

        try {
            const datos = await api('/api/animes/inicio');
            crearHero(datos.destacado);
            crearEstadisticas(datos.estadisticas);
            crearGeneros(datos.generos);
            renderizarTarjetas(document.getElementById('grid-populares'), datos.populares,
                { titulo: 'Aún no hay tendencias', mensaje: 'El catálogo se está preparando.' });
            renderizarTarjetas(document.getElementById('grid-valorados'), datos.mejorValorados,
                { titulo: 'Sin valoraciones todavía', mensaje: 'Muy pronto aparecerán los mejor puntuados.' });
            renderizarTarjetas(document.getElementById('grid-temporada'), datos.temporada,
                { titulo: 'Sin estrenos esta temporada', mensaje: 'Explora el catálogo completo mientras tanto.' });
            renderizarTarjetas(document.getElementById('grid-recientes'), datos.recientes,
                { titulo: 'Sin novedades', mensaje: 'Aún no se han agregado títulos recientes.' });
        } catch (error) {
            const contenedor = document.getElementById('hero-contenido');
            if (contenedor) {
                contenedor.innerHTML = `<div class="hero-cargando">No se pudo cargar el catálogo. Recarga la página o inténtalo más tarde.</div>`;
            }
            toast(error.message || 'No se pudo cargar la portada', 'error');
        }
    }

    (async function iniciar() {
        const usuario = await AW.inicializarComun();
        actualizarCta(usuario);
        await cargarInicio();
    })();
})();
