/* AnimeWorld — portada principal: carrusel editorial, secciones, directorio de géneros y CTA */
(function () {
    'use strict';
    const AW = window.AnimeWorld;
    const { api, escapar, toast, renderizarTarjetas, etiquetaTipo, etiquetaEstadoAnime, revelarAlScroll } = AW;

    const hero = {
        slides: [],
        els: [],
        indice: 0,
        temporizador: null,
        sobre: false,
        enfocado: false,
        visible: true,
        iniciado: false,
        controlesListos: 0
    };

    const fondos = {
        capas: [],
        actual: 0,
        secuencia: 0,
        temporizador: null
    };

    const precargadas = new Map();

    const ICONO_ANTERIOR = '<svg viewBox="0 0 24 24" width="16" height="16" aria-hidden="true" focusable="false"><path d="M15 5l-7 7 7 7" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/></svg>';
    const ICONO_SIGUIENTE = '<svg viewBox="0 0 24 24" width="16" height="16" aria-hidden="true" focusable="false"><path d="M9 5l7 7-7 7" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/></svg>';

    const SECCIONES_CARGA = [
        ['grid-populares', 8],
        ['grid-valorados', 6],
        ['grid-temporada', 3],
        ['grid-recientes', 6],
        ['grid-proximos', 3],
        ['grid-recomendados', 8],
        ['grid-historicos', 10]
    ];

    function dosDigitos(numero) {
        return String(numero).padStart(2, '0');
    }

    /* ------------------------------ Imágenes y fondos ------------------------------ */

    function cssUrl(url) {
        const limpia = String(url || '/img/banners/default.svg').replace(/["'\\\n\r]/g, '');
        return `url("${limpia}")`;
    }

    function precargar(url) {
        if (!url) {
            return Promise.resolve();
        }
        if (precargadas.has(url)) {
            return precargadas.get(url);
        }
        const promesa = new Promise(resolve => {
            const imagen = new Image();
            imagen.decoding = 'async';
            imagen.onload = () => resolve();
            imagen.onerror = () => resolve();
            imagen.src = url;
            if (imagen.complete) {
                resolve();
            }
        });
        precargadas.set(url, promesa);
        return promesa;
    }

    function prepararFondos() {
        if (fondos.capas.length) {
            return fondos.capas;
        }
        fondos.capas = ['hero-fondo', 'hero-fondo-siguiente']
            .map(id => document.getElementById(id))
            .filter(Boolean);
        return fondos.capas;
    }

    function fondoInmediato(url) {
        const capas = prepararFondos();
        if (!capas.length) {
            return;
        }
        window.clearTimeout(fondos.temporizador);
        fondos.secuencia++;
        const fondo = cssUrl(url);
        capas.forEach((capa, i) => {
            capa.style.transition = 'none';
            capa.style.zIndex = i === 0 ? '1' : '0';
            capa.style.backgroundImage = fondo;
            capa.classList.toggle('visible', i === 0);
        });
        if (capas[0]) {
            void capas[0].offsetWidth;
        }
        capas.forEach(capa => {
            capa.style.transition = '';
        });
        fondos.actual = 0;
    }

    /* La capa nueva aparece encima de la actual con un fundido; la anterior
       se retira al terminar para que nunca se vea el fondo desnudo. */
    function cambiarFondo(url) {
        const capas = prepararFondos();
        if (capas.length < 2) {
            fondoInmediato(url);
            return;
        }
        const token = ++fondos.secuencia;
        const fondo = cssUrl(url);
        const aplicar = () => {
            if (token !== fondos.secuencia) {
                return;
            }
            window.clearTimeout(fondos.temporizador);
            const indiceActual = fondos.actual;
            const actual = capas[indiceActual];
            const destino = capas[1 - indiceActual];
            if (!actual || !destino) {
                fondoInmediato(url);
                return;
            }
            capas.forEach(capa => {
                if (capa !== actual) {
                    capa.classList.remove('visible');
                    capa.style.zIndex = '0';
                }
            });
            // Si había un fundido a medias, consolidamos la capa actual antes de continuar.
            actual.style.transition = 'none';
            actual.classList.add('visible');
            actual.style.zIndex = '1';
            void actual.offsetWidth;
            actual.style.transition = '';

            destino.style.backgroundImage = fondo;
            if (AW.preferenciaMovimientoReducido()) {
                destino.style.zIndex = '1';
                destino.classList.add('visible');
                actual.classList.remove('visible');
                actual.style.zIndex = '0';
                fondos.actual = 1 - indiceActual;
                return;
            }
            destino.style.zIndex = '2';
            void destino.offsetWidth;
            destino.classList.add('visible');
            fondos.actual = 1 - indiceActual;
            fondos.temporizador = window.setTimeout(() => {
                actual.classList.remove('visible');
                actual.style.zIndex = '0';
            }, 720);
        };
        if (!url || precargadas.has(url)) {
            aplicar();
        } else {
            precargar(url).then(aplicar);
        }
    }

    /* ------------------------------ Carrusel hero ------------------------------ */

    function htmlSlide(anime, indice, total) {
        const generos = (anime.generos || [])
            .slice(0, 4)
            .map(g => `<span class="chip-genero-mini">${escapar(g)}</span>`).join('');
        const favorito = Boolean(anime.favorito);
        const puntaje = Number(anime.puntuacion || 0).toFixed(1);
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
        const imagen = anime.imagenUrl || '/img/portadas/default.svg';
        const etiqueta = escapeAttr(`Destacado ${indice + 1} de ${total}: ${anime.titulo}`);
        const imagenTag = indice === 0
            ? `<img src="${escapar(imagen)}" alt="Portada de ${escapar(anime.titulo)}" decoding="async" fetchpriority="high">`
            : `<img src="/img/portadas/default.svg" data-src="${escapar(imagen)}" alt="Portada de ${escapar(anime.titulo)}" decoding="async">`;

        return `
            <article class="hero-slide" data-hero-slide="${indice}" role="group"
                     aria-roledescription="diapositiva" aria-label="${etiqueta}"
                     aria-hidden="true" inert>
                <div class="hero-texto">
                    <div class="hero-superior">
                        <span class="hero-etiqueta">Destacado AnimeWorld</span>
                        <span class="hero-indice" aria-hidden="true">${dosDigitos(indice + 1)} <i>/</i> ${dosDigitos(total)}</span>
                    </div>
                    <h1 class="hero-titulo">${escapar(anime.titulo)}</h1>
                    <div class="hero-meta">${meta}</div>
                    <p class="hero-sinopsis">${escapar(anime.sinopsis || '')}</p>
                    <div class="hero-generos">${generos}</div>
                    <div class="hero-acciones">
                        <a class="boton primario" href="/anime.html?id=${anime.id}" tabindex="-1">
                            Ver ficha completa <span class="boton-flecha" aria-hidden="true">→</span>
                        </a>
                        <button class="boton secundario" type="button" data-favorito-id="${anime.id}"
                                aria-pressed="${favorito}" aria-label="${favorito ? 'Quitar de favoritos' : 'Agregar a favoritos'}" tabindex="-1">
                            <span class="icono-favorito" aria-hidden="true">♥</span>
                            <span class="texto-favorito">${favorito ? 'En favoritos' : 'Agregar a favoritos'}</span>
                        </button>
                        <a class="hero-enlace" href="/explorar.html" tabindex="-1">Explorar catálogo</a>
                    </div>
                </div>
                <a class="hero-portada" href="/anime.html?id=${anime.id}" tabindex="-1"
                   aria-label="Ver ficha de ${etiqueta}">
                    ${imagenTag}
                </a>
            </article>`;
    }

    function escapeAttr(valor) {
        return escapar(valor).replace(/"/g, '&quot;');
    }

    function marcarControles() {
        const controles = document.getElementById('hero-controles');
        if (!controles) {
            return;
        }
        controles.querySelectorAll('[data-hero-ir]').forEach((punto, i) => {
            const activo = i === hero.indice;
            const titulo = hero.slides[i] ? hero.slides[i].titulo : '';
            punto.classList.toggle('activo', activo);
            punto.setAttribute('aria-current', activo ? 'true' : 'false');
            punto.setAttribute('aria-label', `${activo ? 'Destacado actual' : 'Mostrar destacado'} ${i + 1}: ${titulo}`);
        });
    }

    function prepararControles() {
        const controles = document.getElementById('hero-controles');
        if (!controles) {
            return;
        }
        if (hero.slides.length <= 1) {
            if (hero.controlesListos !== 0) {
                controles.innerHTML = '';
                hero.controlesListos = 0;
            }
            return;
        }
        if (hero.controlesListos === hero.slides.length && controles.querySelector('.hero-punto')) {
            marcarControles();
            return;
        }
        const puntos = hero.slides.map((s, i) => `
            <button type="button" class="hero-punto"
                    data-hero-ir="${i}" aria-label="Mostrar destacado ${i + 1}: ${escapeAttr(s.titulo)}"
                    aria-current="false"></button>`).join('');
        controles.innerHTML = `
            <button type="button" class="hero-flecha" data-hero-mover="-1" aria-label="Destacado anterior">${ICONO_ANTERIOR}</button>
            <div class="hero-puntos" role="group" aria-label="Elegir destacado">${puntos}</div>
            <button type="button" class="hero-flecha" data-hero-mover="1" aria-label="Siguiente destacado">${ICONO_SIGUIENTE}</button>`;
        hero.controlesListos = hero.slides.length;
        marcarControles();
    }

    function anunciarSlide(indice) {
        const anuncio = document.getElementById('hero-anuncio');
        const anime = hero.slides[indice];
        if (!anuncio || !anime) {
            return;
        }
        anuncio.textContent = `Destacado ${indice + 1} de ${hero.slides.length}: ${anime.titulo}`;
    }

    function precargarSlide(indice) {
        const total = hero.slides.length;
        if (!total) {
            return;
        }
        const idx = ((indice % total) + total) % total;
        const anime = hero.slides[idx];
        if (!anime) {
            return;
        }
        const banner = anime.bannerUrl || anime.imagenUrl;
        if (banner) {
            precargar(banner);
        }
        const elemento = hero.els[idx];
        const imagen = elemento && elemento.querySelector('.hero-portada img');
        if (imagen && imagen.dataset.src) {
            const src = imagen.dataset.src;
            precargar(src).then(() => {
                if (imagen.dataset.src === src) {
                    imagen.src = src;
                    imagen.removeAttribute('data-src');
                }
            });
        }
    }

    function programarRestoPrecarga() {
        const pendientes = hero.slides.map((_, i) => i).filter(i => i !== 0 && i !== 1);
        if (!pendientes.length) {
            return;
        }
        const ocioso = window.requestIdleCallback || (callback => window.setTimeout(callback, 300));
        const siguiente = () => {
            const indice = pendientes.shift();
            if (indice === undefined) {
                return;
            }
            precargarSlide(indice);
            if (pendientes.length) {
                ocioso(siguiente, { timeout: 1500 });
            }
        };
        ocioso(siguiente, { timeout: 1500 });
    }

    function uiPausada() {
        return hero.sobre || hero.enfocado;
    }

    function detenerHero() {
        if (hero.temporizador) {
            window.clearTimeout(hero.temporizador);
            hero.temporizador = null;
        }
    }

    function programarHero() {
        detenerHero();
        if (hero.slides.length <= 1 || AW.preferenciaMovimientoReducido()) {
            return;
        }
        if (uiPausada() || !hero.visible || document.hidden) {
            return;
        }
        hero.temporizador = window.setTimeout(() => {
            hero.temporizador = null;
            if (!uiPausada() && hero.visible && !document.hidden) {
                irASlide(hero.indice + 1, { animar: true, reiniciar: false });
            }
            programarHero();
        }, 6500);
    }

    function actualizarPausaHero() {
        if (uiPausada()) {
            detenerHero();
        } else {
            programarHero();
        }
    }

    function irASlide(indice, opciones) {
        if (!hero.slides.length || !hero.els.length) {
            return;
        }
        const op = opciones || {};
        const total = hero.slides.length;
        const nuevo = ((indice % total) + total) % total;
        const anterior = hero.indice;
        const cambio = nuevo !== anterior || !hero.iniciado;
        if (nuevo === anterior && hero.iniciado) {
            if (op.reiniciar !== false) {
                programarHero();
            }
            return;
        }
        hero.indice = nuevo;
        const anime = hero.slides[nuevo];
        hero.els.forEach((elemento, i) => {
            const activo = i === nuevo;
            elemento.classList.toggle('activo', activo);
            elemento.classList.remove('animado');
            elemento.setAttribute('aria-hidden', activo ? 'false' : 'true');
            if (activo) {
                elemento.removeAttribute('inert');
            } else {
                elemento.setAttribute('inert', '');
            }
            elemento.querySelectorAll('a, button').forEach(control => {
                control.tabIndex = activo ? 0 : -1;
            });
        });
        const actual = hero.els[nuevo];
        if (actual) {
            // El slide activo se coloca primero en el DOM para que selectores
            // como `#hero-contenido .hero-titulo` apunten siempre al visible.
            const contenedor = document.getElementById('hero-contenido');
            if (contenedor && contenedor.firstElementChild !== actual) {
                contenedor.insertBefore(actual, contenedor.firstElementChild);
            }
            const imagen = actual.querySelector('.hero-portada img');
            if (imagen && imagen.dataset.src) {
                imagen.src = imagen.dataset.src;
                imagen.removeAttribute('data-src');
            }
            if (op.animar !== false && hero.iniciado && !AW.preferenciaMovimientoReducido()) {
                void actual.offsetWidth;
                actual.classList.add('animado');
            }
        }
        const url = anime.bannerUrl || anime.imagenUrl;
        if (!hero.iniciado) {
            fondoInmediato(url);
        } else if (cambio) {
            cambiarFondo(url);
        }
        prepararControles();
        if (op.anunciar && hero.iniciado) {
            anunciarSlide(nuevo);
        }
        const eraInicial = !hero.iniciado;
        hero.iniciado = true;
        if (cambio || eraInicial) {
            precargarSlide(nuevo + 1);
            if (hero.iniciado && !eraInicial) {
                precargarSlide(nuevo - 1);
            }
        }
        if (op.reiniciar !== false) {
            programarHero();
        }
    }

    function conectarHero() {
        const seccion = document.getElementById('hero');
        const controles = document.getElementById('hero-controles');
        if (!seccion || !controles || seccion.dataset.heroListo) {
            return;
        }
        seccion.dataset.heroListo = '1';

        seccion.addEventListener('mouseenter', () => {
            hero.sobre = true;
            actualizarPausaHero();
        });
        seccion.addEventListener('mouseleave', () => {
            hero.sobre = false;
            actualizarPausaHero();
        });
        seccion.addEventListener('focusin', () => {
            hero.enfocado = true;
            actualizarPausaHero();
        });
        seccion.addEventListener('focusout', evento => {
            if (!seccion.contains(evento.relatedTarget)) {
                hero.enfocado = false;
                actualizarPausaHero();
            }
        });

        controles.addEventListener('click', evento => {
            const mover = evento.target.closest('[data-hero-mover]');
            if (mover) {
                irASlide(hero.indice + Number(mover.dataset.heroMover), { animar: true, anunciar: true });
                return;
            }
            const ir = evento.target.closest('[data-hero-ir]');
            if (ir) {
                irASlide(Number(ir.dataset.heroIr), { animar: true, anunciar: true });
            }
        });

        seccion.addEventListener('keydown', evento => {
            if (evento.defaultPrevented || evento.altKey || evento.ctrlKey || evento.metaKey) {
                return;
            }
            if (hero.slides.length <= 1) {
                return;
            }
            const interactivo = evento.target && evento.target.closest
                ? evento.target.closest('.hero-slide a, .hero-slide button, input, textarea, select, [contenteditable="true"]')
                : null;
            if (interactivo) {
                return;
            }
            if (evento.key === 'ArrowLeft') {
                evento.preventDefault();
                irASlide(hero.indice - 1, { animar: true, anunciar: true });
            } else if (evento.key === 'ArrowRight') {
                evento.preventDefault();
                irASlide(hero.indice + 1, { animar: true, anunciar: true });
            } else if (evento.key === 'Home') {
                evento.preventDefault();
                irASlide(0, { animar: true, anunciar: true });
            } else if (evento.key === 'End') {
                evento.preventDefault();
                irASlide(hero.slides.length - 1, { animar: true, anunciar: true });
            }
        });

        let toque = null;
        seccion.addEventListener('touchstart', evento => {
            const punto = evento.touches[0];
            toque = punto ? { x: punto.clientX, y: punto.clientY } : null;
        }, { passive: true });
        seccion.addEventListener('touchend', evento => {
            const punto = evento.changedTouches[0];
            if (!toque || !punto) {
                toque = null;
                return;
            }
            const dx = punto.clientX - toque.x;
            const dy = punto.clientY - toque.y;
            toque = null;
            if (Math.abs(dx) > 48 && Math.abs(dx) > Math.abs(dy) * 1.4) {
                irASlide(hero.indice + (dx < 0 ? 1 : -1), { animar: true, anunciar: true });
            }
        }, { passive: true });

        if (typeof IntersectionObserver !== 'undefined') {
            const observador = new IntersectionObserver(entradas => {
                entradas.forEach(entrada => {
                    if (entrada.target !== seccion) {
                        return;
                    }
                    hero.visible = entrada.isIntersecting && entrada.intersectionRatio >= 0.12;
                    seccion.classList.toggle('hero-pausado', !hero.visible);
                    if (hero.visible) {
                        programarHero();
                    } else {
                        detenerHero();
                    }
                });
            }, { threshold: [0, 0.12, 0.25] });
            observador.observe(seccion);
        }

        document.addEventListener('visibilitychange', () => {
            if (document.hidden) {
                detenerHero();
            } else {
                programarHero();
            }
        });
    }

    function crearHero(destacado, listaHero) {
        const contenedor = document.getElementById('hero-contenido');
        if (!contenedor) {
            return;
        }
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
        prepararFondos();
        contenedor.innerHTML = hero.slides
            .map((anime, i) => htmlSlide(anime, i, hero.slides.length))
            .join('');
        hero.els = Array.from(contenedor.querySelectorAll('.hero-slide'));
        hero.indice = 0;
        hero.iniciado = false;
        conectarHero();
        irASlide(0, { animar: false, reiniciar: false });
        programarHero();
        programarRestoPrecarga();
    }

    /* ------------------------------ Secciones de la portada ------------------------------ */

    function crearEstadisticas(estadisticas) {
        const contenedor = document.getElementById('estadisticas-inicio');
        if (!contenedor || !estadisticas) {
            return;
        }
        const cifras = [
            estadisticas.totalAnimes,
            estadisticas.animesEnEmision,
            estadisticas.totalEpisodios,
            estadisticas.totalResenas,
            estadisticas.totalUsuarios
        ];
        const numeros = contenedor.querySelectorAll('.stat-numero');
        numeros.forEach((elemento, i) => {
            if (i < cifras.length) {
                elemento.textContent = Number(cifras[i] || 0).toLocaleString('es-PE');
            }
        });
    }

    function crearGeneros(generos) {
        const contenedor = document.getElementById('grid-generos');
        if (!contenedor) {
            return;
        }
        if (!generos || generos.length === 0) {
            contenedor.innerHTML = `<p class="subtitulo-seccion">Aún no hay géneros registrados.</p>`;
            contenedor.setAttribute('aria-busy', 'false');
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
        contenedor.setAttribute('aria-busy', 'false');
        revelarAlScroll(contenedor);
    }

    function crearGenerosDestacados(secciones) {
        const contenedor = document.getElementById('generos-destacados');
        if (!contenedor) {
            return;
        }
        if (!secciones || secciones.length === 0) {
            contenedor.innerHTML = '';
            contenedor.setAttribute('aria-busy', 'false');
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
        contenedor.setAttribute('aria-busy', 'false');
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

    function esqueletoTarjetas(cantidad) {
        let html = '';
        for (let i = 0; i < cantidad; i++) {
            html += `
                <div class="esqueleto-tarjeta" aria-hidden="true">
                    <div class="esqueleto-portada"></div>
                    <div class="esqueleto-cuerpo">
                        <span class="esqueleto-linea titulo"></span>
                        <span class="esqueleto-linea"></span>
                        <span class="esqueleto-linea corta"></span>
                    </div>
                </div>`;
        }
        return html;
    }

    function esqueletoChips(cantidad) {
        let html = '';
        for (let i = 0; i < cantidad; i++) {
            html += `
                <div class="chip-genero chip-genero-esqueleto" aria-hidden="true">
                    <span class="esqueleto-linea titulo"></span>
                    <span class="esqueleto-linea"></span>
                    <span class="esqueleto-linea corta"></span>
                </div>`;
        }
        return html;
    }

    function esqueletoBloques(cantidad) {
        let html = '';
        const mini = `
            <div class="esqueleto-mini" aria-hidden="true">
                <div class="esqueleto-portada"></div>
                <span class="esqueleto-linea"></span>
                <span class="esqueleto-linea corta"></span>
            </div>`;
        for (let i = 0; i < cantidad; i++) {
            html += `
                <div class="genero-bloque genero-bloque-esqueleto" aria-hidden="true">
                    <header class="genero-bloque-cabecera">
                        <div class="esqueleto-bloque-texto">
                            <span class="esqueleto-linea titulo"></span>
                            <span class="esqueleto-linea corta"></span>
                        </div>
                    </header>
                    <div class="genero-bloque-animes">${mini.repeat(6)}</div>
                </div>`;
        }
        return html;
    }

    function mostrarEsqueletos() {
        SECCIONES_CARGA.forEach(([id, cantidad]) => {
            const grid = document.getElementById(id);
            if (grid) {
                grid.setAttribute('aria-busy', 'true');
                grid.innerHTML = esqueletoTarjetas(cantidad);
            }
        });
        const chips = document.getElementById('grid-generos');
        if (chips) {
            chips.setAttribute('aria-busy', 'true');
            chips.innerHTML = esqueletoChips(18);
        }
        const destacados = document.getElementById('generos-destacados');
        if (destacados) {
            destacados.setAttribute('aria-busy', 'true');
            destacados.innerHTML = esqueletoBloques(18);
        }
    }

    function pintarSeccion(id, animes, vacio) {
        const grid = document.getElementById(id);
        if (!grid) {
            return;
        }
        grid.setAttribute('aria-busy', 'false');
        renderizarTarjetas(grid, animes, vacio);
    }

    async function cargarInicio() {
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
            const vacio = { titulo: 'No se pudo cargar', mensaje: 'Revisa tu conexión y recarga la página.' };
            SECCIONES_CARGA.forEach(([id]) => {
                const grid = document.getElementById(id);
                if (grid) {
                    grid.setAttribute('aria-busy', 'false');
                    renderizarTarjetas(grid, [], vacio);
                }
            });
            const generos = document.getElementById('grid-generos');
            if (generos) {
                generos.setAttribute('aria-busy', 'false');
            }
            const destacados = document.getElementById('generos-destacados');
            if (destacados) {
                destacados.setAttribute('aria-busy', 'false');
            }
            toast(error.message || 'No se pudo cargar la portada', 'error');
        }
    }

    (function iniciar() {
        mostrarEsqueletos();
        const tareaSesion = AW.inicializarComun()
            .then(usuario => {
                actualizarCta(usuario);
                return usuario;
            })
            .catch(() => null);
        const tareaInicio = cargarInicio();
        Promise.allSettled([tareaSesion, tareaInicio]);
    })();
})();
