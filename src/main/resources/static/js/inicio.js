/* AnimeWorld — portada principal: carrusel editorial, secciones, directorio de géneros y CTA */
(function () {
    'use strict';
    const AW = window.AnimeWorld;
    const { api, escapar, toast, esqueleto, renderizarTarjetas, etiquetaTipo, etiquetaEstadoAnime, revelarAlScroll } = AW;

    const hero = {
        slides: [],
        indice: 0,
        temporizador: null,
        pausado: false
    };

    const ICONO_ANTERIOR = '<svg viewBox="0 0 24 24" width="16" height="16" aria-hidden="true" focusable="false"><path d="M15 5l-7 7 7 7" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/></svg>';
    const ICONO_SIGUIENTE = '<svg viewBox="0 0 24 24" width="16" height="16" aria-hidden="true" focusable="false"><path d="M9 5l7 7-7 7" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/></svg>';

    function dosDigitos(numero) {
        return String(numero).padStart(2, '0');
    }

    function fondoHero(url) {
        const fondo = document.getElementById('hero-fondo');
        if (!fondo) {
            return;
        }
        fondo.style.backgroundImage = `url('${url || '/img/banners/default.svg'}')`;
    }

    function htmlSlide(anime) {
        const generos = (anime.generos || [])
            .slice(0, 4)
            .map(g => `<span class="chip-genero-mini">${escapar(g)}</span>`).join('');
        const favorito = Boolean(anime.favorito);
        const puntaje = Number(anime.puntuacion || 0).toFixed(1);
        const total = hero.slides.length;
        const actual = hero.indice + 1;
        const episodios = anime.tipo === 'PELICULA'
            ? `${anime.episodios || 1} película`
            : `${anime.episodios || '—'} episodios`;
        const meta = [
            `<span class="hero-nota">★ ${puntaje}</span>`,
            anime.anio ? `<span>${escapar(anime.anio)}</span>` : '',
            `<span>${escapar(etiquetaTipo(anime.tipo))}</span>`,
            `<span>${escapar(episodios)}</span>`,
            `<span>${escapar(etiquetaEstadoAnime(anime.estado))}</span>`,
            anime.estudio ? `<span>${escapar(anime.estudio)}</span>` : ''
        ].filter(Boolean).join('');

        return `
            <div class="hero-texto">
                <div class="hero-superior">
                    <span class="hero-etiqueta">Destacado AnimeWorld</span>
                    <span class="hero-indice" aria-hidden="true">${dosDigitos(actual)} <i>/</i> ${dosDigitos(total)}</span>
                </div>
                <h1 class="hero-titulo">${escapar(anime.titulo)}</h1>
                <div class="hero-meta">${meta}</div>
                <p class="hero-sinopsis">${escapar(anime.sinopsis || '')}</p>
                <div class="hero-generos">${generos}</div>
                <div class="hero-acciones">
                    <a class="boton primario" href="/anime.html?id=${anime.id}">
                        Ver ficha completa <span class="boton-flecha" aria-hidden="true">→</span>
                    </a>
                    <button class="boton secundario" type="button" data-favorito-id="${anime.id}"
                            aria-pressed="${favorito}" aria-label="${favorito ? 'Quitar de favoritos' : 'Agregar a favoritos'}">
                        <span class="icono-favorito" aria-hidden="true">♥</span>
                        <span class="texto-favorito">${favorito ? 'En favoritos' : 'Agregar a favoritos'}</span>
                    </button>
                    <a class="hero-enlace" href="/explorar.html">Explorar catálogo</a>
                </div>
            </div>
            <a class="hero-portada" href="/anime.html?id=${anime.id}" aria-label="Ver ficha de ${escapar(anime.titulo)}">
                <img src="${escapar(anime.imagenUrl || '/img/portadas/default.svg')}" alt="Portada de ${escapar(anime.titulo)}" decoding="async">
            </a>`;
    }

    function pintarControles() {
        const controles = document.getElementById('hero-controles');
        if (!controles) {
            return;
        }
        if (hero.slides.length <= 1) {
            controles.innerHTML = '';
            return;
        }
        const puntos = hero.slides.map((s, i) => `
            <button type="button" class="hero-punto ${i === hero.indice ? 'activo' : ''}"
                    data-hero-ir="${i}" aria-label="Mostrar destacado ${i + 1}: ${escapar(s.titulo)}"
                    aria-current="${i === hero.indice ? 'true' : 'false'}"></button>`).join('');
        controles.innerHTML = `
            <button type="button" class="hero-flecha" data-hero-mover="-1" aria-label="Destacado anterior">${ICONO_ANTERIOR}</button>
            <div class="hero-puntos" role="tablist" aria-label="Destacados">${puntos}</div>
            <button type="button" class="hero-flecha" data-hero-mover="1" aria-label="Siguiente destacado">${ICONO_SIGUIENTE}</button>`;
    }

    function mostrarSlide(indice, animar) {
        if (hero.slides.length === 0) {
            return;
        }
        hero.indice = ((indice % hero.slides.length) + hero.slides.length) % hero.slides.length;
        const anime = hero.slides[hero.indice];
        const contenedor = document.getElementById('hero-contenido');
        fondoHero(anime.bannerUrl || anime.imagenUrl);
        contenedor.innerHTML = htmlSlide(anime);
        if (animar && !AW.preferenciaMovimientoReducido()) {
            contenedor.classList.remove('hero-animado');
            void contenedor.offsetWidth;
            contenedor.classList.add('hero-animado');
        }
        pintarControles();
        revelarAlScroll(contenedor);
    }

    function detenerHero() {
        if (hero.temporizador) {
            window.clearInterval(hero.temporizador);
            hero.temporizador = null;
        }
    }

    function programarHero() {
        detenerHero();
        if (hero.slides.length <= 1 || AW.preferenciaMovimientoReducido()) {
            return;
        }
        hero.temporizador = window.setInterval(() => {
            if (!hero.pausado && !document.hidden) {
                mostrarSlide(hero.indice + 1, true);
            }
        }, 6500);
    }

    function crearHero(destacado, listaHero) {
        const contenedor = document.getElementById('hero-contenido');
        const candidatos = [];
        const vistos = new Set();
        const agregar = anime => {
            if (anime && anime.id != null && !vistos.has(anime.id)) {
                vistos.add(anime.id);
                candidatos.push(anime);
            }
        };
        (listaHero || []).forEach(agregar);
        agregar(destacado);
        hero.slides = candidatos.slice(0, 6);
        if (hero.slides.length === 0) {
            contenedor.innerHTML = `<div class="hero-cargando">Aún no hay animes publicados en el catálogo.</div>`;
            return;
        }
        mostrarSlide(0, false);
        programarHero();

        const seccionHero = document.getElementById('hero');
        const controles = document.getElementById('hero-controles');
        if (seccionHero && !seccionHero.dataset.heroListo) {
            seccionHero.dataset.heroListo = '1';
            seccionHero.addEventListener('mouseenter', () => { hero.pausado = true; });
            seccionHero.addEventListener('mouseleave', () => { hero.pausado = false; });
            seccionHero.addEventListener('focusin', () => { hero.pausado = true; });
            seccionHero.addEventListener('focusout', () => { hero.pausado = false; });
            controles.addEventListener('click', evento => {
                const mover = evento.target.closest('[data-hero-mover]');
                if (mover) {
                    mostrarSlide(hero.indice + Number(mover.dataset.heroMover), true);
                    return;
                }
                const ir = evento.target.closest('[data-hero-ir]');
                if (ir) {
                    mostrarSlide(Number(ir.dataset.heroIr), true);
                }
            });
            seccionHero.addEventListener('keydown', evento => {
                if (evento.key === 'ArrowLeft') {
                    mostrarSlide(hero.indice - 1, true);
                } else if (evento.key === 'ArrowRight') {
                    mostrarSlide(hero.indice + 1, true);
                }
            });
            let toqueX = null;
            seccionHero.addEventListener('touchstart', evento => {
                toqueX = evento.touches[0] ? evento.touches[0].clientX : null;
            }, { passive: true });
            seccionHero.addEventListener('touchend', evento => {
                if (toqueX == null || !evento.changedTouches[0]) {
                    return;
                }
                const delta = evento.changedTouches[0].clientX - toqueX;
                toqueX = null;
                if (Math.abs(delta) > 50) {
                    mostrarSlide(hero.indice + (delta < 0 ? 1 : -1), true);
                }
            }, { passive: true });
            document.addEventListener('visibilitychange', () => {
                if (!document.hidden) {
                    programarHero();
                }
            });
        }
    }

    function crearEstadisticas(estadisticas) {
        const contenedor = document.getElementById('estadisticas-inicio');
        if (!contenedor) {
            return;
        }
        const numero = valor => Number(valor || 0).toLocaleString('es-PE');
        const cifras = [
            ['Animes en catálogo', estadisticas.totalAnimes],
            ['En emisión', estadisticas.animesEnEmision],
            ['Episodios listados', estadisticas.totalEpisodios],
            ['Reseñas de la comunidad', estadisticas.totalResenas],
            ['Usuarios registrados', estadisticas.totalUsuarios]
        ];
        contenedor.innerHTML = cifras.map(([etiqueta, valor]) => `
            <div class="stat" data-revelar>
                <span class="stat-numero">${numero(valor)}</span>
                <span class="stat-etiqueta">${escapar(etiqueta)}</span>
            </div>`).join('');
        revelarAlScroll(contenedor);
    }

    function crearGeneros(generos) {
        const contenedor = document.getElementById('grid-generos');
        if (!contenedor) {
            return;
        }
        if (!generos || generos.length === 0) {
            contenedor.innerHTML = `<p class="subtitulo-seccion">Aún no hay géneros registrados.</p>`;
            return;
        }
        contenedor.innerHTML = generos.map((g, i) => `
            <a class="chip-genero" href="/explorar.html?genero=${g.id}"
               data-revelar style="--color-genero:${escapar(g.color || '#8b5cf6')}">
                <span class="chip-genero-num" aria-hidden="true">${dosDigitos(i + 1)}</span>
                <span class="chip-genero-texto">
                    <strong>${escapar(g.nombre)}</strong>
                    <small>${escapar(AW.recortar(g.descripcion || '', 62))}</small>
                </span>
                <span class="total-genero" title="${escapar(g.totalAnimes)} títulos en el catálogo">${escapar(g.totalAnimes)}</span>
            </a>`).join('');
        revelarAlScroll(contenedor);
    }

    function crearGenerosDestacados(secciones) {
        const contenedor = document.getElementById('generos-destacados');
        if (!contenedor) {
            return;
        }
        if (!secciones || secciones.length === 0) {
            contenedor.innerHTML = '';
            return;
        }
        contenedor.innerHTML = secciones.map((seccion, indice) => {
            const g = seccion.genero || {};
            const animes = seccion.animes || [];
            if (animes.length === 0) {
                return '';
            }
            const tarjetas = animes.map(anime => `
                <a class="mini-anime" href="/anime.html?id=${anime.id}">
                    <span class="mini-anime-portada">
                        <img src="${escapar(anime.imagenUrl || '/img/portadas/default.svg')}"
                             alt="Portada de ${escapar(anime.titulo)}" loading="lazy" decoding="async">
                        <span class="mini-anime-puntaje">★ ${Number(anime.puntuacion || 0).toFixed(1)}</span>
                    </span>
                    <span class="mini-anime-titulo">${escapar(anime.titulo)}</span>
                    <span class="mini-anime-meta">${escapar(anime.anio || '—')} · ${escapar(etiquetaTipo(anime.tipo))}</span>
                </a>`).join('');
            return `
                <article class="genero-bloque" style="--color-genero:${escapar(g.color || '#8b5cf6')}" data-revelar>
                    <header class="genero-bloque-cabecera">
                        <div class="genero-bloque-titulo">
                            <span class="genero-bloque-num" aria-hidden="true">${dosDigitos(indice + 1)}</span>
                            <div>
                                <h3>
                                    ${escapar(g.nombre || 'Género')}
                                    <span class="total-genero">${g.totalAnimes != null ? escapar(g.totalAnimes) : animes.length}</span>
                                </h3>
                                <p>${escapar(g.descripcion || '')}</p>
                            </div>
                        </div>
                        <a class="enlace-ver-todo" href="/explorar.html?genero=${g.id}">Ver todos</a>
                    </header>
                    <div class="genero-bloque-animes">${tarjetas}</div>
                </article>`;
        }).join('');
        revelarAlScroll(contenedor);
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
                <a class="boton primario" href="/mi-lista.html">Ir a mi lista <span class="boton-flecha" aria-hidden="true">→</span></a>
                <a class="boton secundario" href="/perfil.html">Ver mi perfil</a>`;
        }
    }

    function pintarSeccion(id, animes, vacio) {
        const grid = document.getElementById(id);
        if (!grid) {
            return;
        }
        renderizarTarjetas(grid, animes, vacio);
    }

    async function cargarInicio() {
        ['grid-populares', 'grid-valorados', 'grid-temporada', 'grid-recientes',
            'grid-proximos', 'grid-recomendados', 'grid-historicos'].forEach(id => {
            const grid = document.getElementById(id);
            if (grid) {
                grid.innerHTML = esqueleto(6, 330);
            }
        });

        try {
            const datos = await api('/api/animes/inicio');
            crearHero(datos.destacado, datos.hero);
            crearEstadisticas(datos.estadisticas);
            crearGeneros(datos.generos);
            crearGenerosDestacados(datos.generosDestacados);

            pintarSeccion('grid-populares', datos.tendencias && datos.tendencias.length ? datos.tendencias : datos.populares,
                { titulo: 'Aún no hay tendencias', mensaje: 'El catálogo se está preparando.' });
            pintarSeccion('grid-valorados', datos.mejorValorados,
                { titulo: 'Sin valoraciones todavía', mensaje: 'Muy pronto aparecerán los mejor puntuados.' });
            pintarSeccion('grid-temporada', datos.temporada,
                { titulo: 'Sin estrenos esta temporada', mensaje: 'Explora el catálogo completo mientras tanto.' });
            pintarSeccion('grid-recientes', datos.recientes,
                { titulo: 'Sin novedades', mensaje: 'Aún no se han agregado títulos recientes.' });
            pintarSeccion('grid-proximos', datos.proximosEstrenos,
                { titulo: 'Sin estrenos anunciados', mensaje: 'Vuelve pronto para descubrir las próximas novedades.' });
            pintarSeccion('grid-recomendados', datos.recomendados,
                { titulo: 'Sin recomendaciones', mensaje: 'Explora el catálogo para encontrar tu próximo anime.' });
            pintarSeccion('grid-historicos', datos.popularesHistoricos,
                { titulo: 'Sin históricos', mensaje: 'El catálogo se está preparando.' });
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
