/* AnimeWorld — ficha completa de anime, galería, personajes, episodios, seguimiento y reseñas */
(function () {
    'use strict';
    const AW = window.AnimeWorld;
    const {
        api, escapar, toast, formatearFecha, etiquetaEstadoAnime, etiquetaTipo,
        etiquetaTemporada, etiquetaEstadoLista, renderizarTarjetas,
        estadoVacio, estado: estadoGlobal, confirmar, recortar
    } = AW;

    const estadosLista = ['VIENDO', 'COMPLETADO', 'PENDIENTE', 'EN_PAUSA', 'ABANDONADO'];
    let animeId = null;
    let anime = null;
    let usuario = null;
    let galeriaActual = [];
    let indiceGaleria = 0;
    let episodiosVisibles = 24;

    function idDesdeUrl() {
        const valor = Number(AW.parametro('id'));
        return Number.isInteger(valor) && valor > 0 ? valor : null;
    }

    function numero(valor) {
        return Number(valor || 0).toLocaleString('es-PE');
    }

    function mostrarError(mensaje) {
        const banner = document.getElementById('detalle-banner');
        if (banner) {
            banner.style.display = 'none';
        }
        document.getElementById('detalle-principal').innerHTML = estadoVacio(
            'No pudimos abrir esta ficha', mensaje || 'El anime solicitado no existe o fue retirado del catálogo.',
            '<a class="boton primario" href="/explorar.html">Volver al catálogo</a>');
        document.title = 'Anime no encontrado — AnimeWorld';
    }

    /* ------------------------------ Cabecera ------------------------------ */

    function renderizarPrincipal() {
        const banner = document.getElementById('detalle-banner');
        banner.style.backgroundImage = `url('${anime.bannerUrl || '/img/banners/default.svg'}')`;
        banner.style.display = '';

        const generos = (anime.generos || [])
            .map(g => `<a class="badge" href="/explorar.html?genero=${g.id}" style="border-color:${escapar(g.color || '#8b5cf6')}66;background:${escapar(g.color || '#8b5cf6')}22">${escapar(g.icono || '')} ${escapar(g.nombre)}</a>`)
            .join('');
        const favorito = Boolean(anime.favorito);
        const estadoLista = anime.estadoLista;
        const promedio = anime.promedioResenas != null
            ? `<span class="badge ambar">★ ${Number(anime.promedioResenas).toFixed(1)} en reseñas</span>` : '';
        const episodiosTexto = anime.tipo === 'PELICULA'
            ? `${anime.episodios || 1} película`
            : `${anime.episodios || '—'} episodios`;
        const tituloJapones = anime.tituloJapones || anime.tituloOriginal;
        const extras = [
            anime.fechaEstreno ? `Estreno: <strong>${escapar(formatearFecha(anime.fechaEstreno))}</strong>` : '',
            anime.clasificacion ? `Clasificación: <strong>${escapar(anime.clasificacion)}</strong>` : '',
            anime.demografia ? `Demografía: <strong>${escapar(anime.demografia)}</strong>` : '',
            anime.fuente ? `Origen: <strong>${escapar(anime.fuente)}</strong>` : '',
            anime.duracionTexto ? `Duración: <strong>${escapar(anime.duracionTexto)}</strong>` : ''
        ].filter(Boolean).join('');

        document.getElementById('detalle-principal').innerHTML = `
            <div class="detalle-portada">
                <img src="${escapar(anime.imagenUrl || '/img/portadas/default.svg')}" alt="Portada de ${escapar(anime.titulo)}" decoding="async">
            </div>
            <div class="detalle-info">
                <div class="detalle-badges">
                    <span class="badge ${anime.estado === 'EN_EMISION' ? 'verde' : (anime.estado === 'PROXIMAMENTE' ? 'ambar' : '')}">${escapar(etiquetaEstadoAnime(anime.estado))}</span>
                    <span class="badge cian">${escapar(etiquetaTipo(anime.tipo))}</span>
                    <span class="badge">${escapar(anime.anio)} · ${escapar(etiquetaTemporada(anime.temporada))}</span>
                    ${promedio}
                </div>
                <h1>${escapar(anime.titulo)}</h1>
                ${tituloJapones ? `<p class="detalle-original">${escapar(tituloJapones)}${anime.tituloIngles && anime.tituloIngles !== anime.titulo ? ` · ${escapar(anime.tituloIngles)}` : ''}</p>` : ''}
                <div class="detalle-datos">
                    <span class="detalle-puntuacion">★ ${Number(anime.puntuacion || 0).toFixed(1)} <small>puntuación del catálogo</small></span>
                    <span><strong>${escapar(episodiosTexto)}</strong></span>
                    <span><strong>${escapar(anime.duracionMin || '—')} min</strong> por episodio</span>
                    ${anime.estudio ? `<span>Estudio: <strong>${escapar(anime.estudio.nombre)}</strong></span>` : ''}
                    <span>♥ <strong id="total-favoritos">${anime.totalFavoritos || 0}</strong> favoritos</span>
                    <span>💬 <strong>${anime.totalResenas || 0}</strong> reseñas</span>
                </div>
                ${extras ? `<div class="detalle-datos detalle-datos-extra">${extras}</div>` : ''}
                <div class="detalle-badges">${generos || '<span class="badge">Sin géneros</span>'}</div>
                <p class="detalle-sinopsis">${escapar(anime.sinopsis || 'Sin sinopsis disponible.')}</p>
                <div class="detalle-acciones">
                    <button class="boton ${favorito ? 'secundario' : 'primario'}" type="button"
                            data-favorito-id="${anime.id}" aria-pressed="${favorito}"
                            aria-label="${favorito ? 'Quitar de favoritos' : 'Agregar a favoritos'}">
                        <span aria-hidden="true">♥</span>
                        <span class="texto-favorito">${favorito ? 'En favoritos' : 'Agregar a favoritos'}</span>
                    </button>
                    ${estadoLista ? `<a class="boton cian" href="/mi-lista.html">En tu lista: ${escapar(etiquetaEstadoLista(estadoLista))}</a>` : ''}
                    <a class="boton secundario" href="/explorar.html">Seguir explorando</a>
                </div>
            </div>`;

        const botonFavorito = document.querySelector('.detalle-acciones [data-favorito-id]');
        if (botonFavorito) {
            const observador = new MutationObserver(() => {
                botonFavorito.classList.toggle('primario', botonFavorito.getAttribute('aria-pressed') !== 'true');
                botonFavorito.classList.toggle('secundario', botonFavorito.getAttribute('aria-pressed') === 'true');
            });
            observador.observe(botonFavorito, { attributes: true, attributeFilter: ['aria-pressed'] });
        }
    }

    /* ------------------------------ Ficha técnica ------------------------------ */

    function filaDato(etiqueta, valorHtml) {
        return `<div class="ficha-dato"><dt>${escapar(etiqueta)}</dt><dd>${valorHtml}</dd></div>`;
    }

    function renderizarFichaTecnica() {
        const panel = document.getElementById('panel-ficha');
        const contenedor = document.getElementById('ficha-tecnica');
        if (!panel || !contenedor) {
            return;
        }
        const filas = [];
        if (anime.tituloJapones) filas.push(filaDato('Título japonés', escapar(anime.tituloJapones)));
        if (anime.tituloIngles) filas.push(filaDato('Título en inglés', escapar(anime.tituloIngles)));
        if (anime.sinonimos && anime.sinonimos.length) filas.push(filaDato('Títulos alternativos', escapar(anime.sinonimos.join(' · '))));
        if (anime.fechaEstreno) filas.push(filaDato('Fecha de estreno', escapar(formatearFecha(anime.fechaEstreno))));
        if (anime.fechaFin) filas.push(filaDato('Fecha de finalización', escapar(formatearFecha(anime.fechaFin))));
        if (anime.demografia) filas.push(filaDato('Demografía', escapar(anime.demografia)));
        if (anime.clasificacion) filas.push(filaDato('Clasificación', escapar(anime.clasificacion)));
        if (anime.fuente) filas.push(filaDato('Origen', escapar(anime.fuente)));
        if (anime.duracionTexto) filas.push(filaDato('Duración', escapar(anime.duracionTexto)));
        if (anime.emision) filas.push(filaDato('Emisión', escapar(anime.emision)));
        if (anime.estudio) filas.push(filaDato('Estudio', escapar(anime.estudio.nombre)));
        if (anime.productoras && anime.productoras.length) filas.push(filaDato('Productoras', escapar(anime.productoras.join(', '))));
        if (anime.licenciantes && anime.licenciantes.length) filas.push(filaDato('Licenciantes', escapar(anime.licenciantes.join(', '))));
        if (anime.autores && anime.autores.length) filas.push(filaDato('Autor / creador', escapar(anime.autores.join(' · '))));
        if (anime.puntuacionMal != null) filas.push(filaDato('Puntuación MyAnimeList', `★ ${Number(anime.puntuacionMal).toFixed(2)}`));
        if (anime.rankingMal) filas.push(filaDato('Ranking MyAnimeList', `#${numero(anime.rankingMal)}`));
        if (anime.miembrosMal) filas.push(filaDato('Miembros en MAL', numero(anime.miembrosMal)));
        if (anime.favoritosMal) filas.push(filaDato('Favoritos en MAL', numero(anime.favoritosMal)));
        if (anime.etiquetas && anime.etiquetas.length) {
            filas.push(filaDato('Etiquetas', `<span class="etiquetas-lista">${anime.etiquetas.map(e => `<span class="badge">${escapar(e)}</span>`).join('')}</span>`));
        }
        if (anime.fondo) filas.push(filaDato('Contexto', escapar(anime.fondo)));
        if (filas.length === 0) {
            panel.hidden = true;
            return;
        }
        panel.hidden = false;
        contenedor.innerHTML = filas.join('');
    }

    /* ------------------------------ Galería ------------------------------ */

    function abrirLightbox(indice) {
        if (galeriaActual.length === 0) {
            return;
        }
        indiceGaleria = ((indice % galeriaActual.length) + galeriaActual.length) % galeriaActual.length;
        const item = galeriaActual[indiceGaleria];
        const caja = document.getElementById('lightbox');
        const imagen = document.getElementById('lightbox-img');
        const pie = document.getElementById('lightbox-caption');
        const contador = document.getElementById('lightbox-contador');
        imagen.src = item.url;
        imagen.alt = item.titulo || 'Imagen de la galería';
        pie.textContent = `${item.titulo || 'Imagen'}${item.descripcion ? ' — ' + item.descripcion : ''}`;
        contador.textContent = `${indiceGaleria + 1} / ${galeriaActual.length}`;
        caja.classList.add('abierto');
        caja.setAttribute('aria-hidden', 'false');
        document.body.style.overflow = 'hidden';
        document.getElementById('lightbox-cerrar').focus();
    }

    function cerrarLightbox() {
        const caja = document.getElementById('lightbox');
        if (!caja) {
            return;
        }
        caja.classList.remove('abierto');
        caja.setAttribute('aria-hidden', 'true');
        document.body.style.overflow = '';
    }

    function renderizarGaleria() {
        const panel = document.getElementById('panel-galeria');
        const grid = document.getElementById('galeria-grid');
        if (!panel || !grid) {
            return;
        }
        const vistos = new Set();
        galeriaActual = (anime.galeria || []).filter(item => {
            if (!item || !item.url || vistos.has(item.url)) {
                return false;
            }
            vistos.add(item.url);
            return true;
        });
        if (galeriaActual.length === 0) {
            panel.hidden = true;
            return;
        }
        panel.hidden = false;
        grid.innerHTML = galeriaActual.map((item, i) => `
            <button type="button" class="galeria-item" data-galeria="${i}" aria-label="Ampliar imagen: ${escapar(item.titulo || 'Galería')}">
                <img src="${escapar(item.url)}" alt="${escapar(item.titulo || 'Imagen de la galería')}" loading="lazy" decoding="async">
                <span class="galeria-item-info">
                    <strong>${escapar(item.titulo || 'Imagen')}</strong>
                    <span>Ampliar <span aria-hidden="true">⤢</span></span>
                </span>
            </button>`).join('');
        grid.querySelectorAll('[data-galeria]').forEach(boton => {
            boton.addEventListener('click', () => abrirLightbox(Number(boton.dataset.galeria)));
        });
    }

    function inicializarLightbox() {
        const caja = document.getElementById('lightbox');
        if (!caja) {
            return;
        }
        document.getElementById('lightbox-cerrar').addEventListener('click', cerrarLightbox);
        document.getElementById('lightbox-prev').addEventListener('click', () => abrirLightbox(indiceGaleria - 1));
        document.getElementById('lightbox-next').addEventListener('click', () => abrirLightbox(indiceGaleria + 1));
        caja.addEventListener('click', evento => {
            if (evento.target === caja) {
                cerrarLightbox();
            }
        });
        document.addEventListener('keydown', evento => {
            if (!caja.classList.contains('abierto')) {
                return;
            }
            if (evento.key === 'Escape') {
                cerrarLightbox();
            } else if (evento.key === 'ArrowLeft') {
                abrirLightbox(indiceGaleria - 1);
            } else if (evento.key === 'ArrowRight') {
                abrirLightbox(indiceGaleria + 1);
            }
        });
    }

    /* ------------------------------ Personajes ------------------------------ */

    function renderizarPersonajes() {
        const panel = document.getElementById('panel-personajes');
        const grid = document.getElementById('personajes-grid');
        if (!panel || !grid) {
            return;
        }
        const personajes = anime.personajes || [];
        if (personajes.length === 0) {
            panel.hidden = true;
            return;
        }
        panel.hidden = false;
        grid.innerHTML = personajes.map(p => {
            const iniciales = String(p.nombre || '?').split(/\s+/).slice(0, 2).map(x => x.charAt(0)).join('');
            const imagen = p.imagenUrl
                ? `<img src="${escapar(p.imagenUrl)}" alt="Retrato de ${escapar(p.nombre)}" loading="lazy" decoding="async">`
                : `<span class="personaje-placeholder" aria-hidden="true">${escapar(iniciales)}</span>`;
            const esPrincipal = (p.papel || '').toLowerCase().startsWith('principal');
            const descripcion = p.descripcion ? recortar(p.descripcion, 260) : '';
            return `<article class="personaje-card ${esPrincipal ? 'principal' : 'secundario'}" data-revelar>
                <div class="personaje-foto">${imagen}</div>
                <div class="personaje-info">
                    <span class="badge ${esPrincipal ? 'cian' : ''}">${escapar(p.papel || 'Secundario')}</span>
                    <h3>${escapar(p.nombre || 'Personaje')}</h3>
                    ${p.nombreJapones ? `<p class="personaje-japones">${escapar(p.nombreJapones)}</p>` : ''}
                    ${p.actorVoz ? `<p class="personaje-voz"><span aria-hidden="true">🎙️</span> ${escapar(p.actorVoz)}</p>` : ''}
                    ${p.personalidad ? `<p class="personaje-desc">${escapar(p.personalidad)}</p>` : ''}
                    ${descripcion ? `<p class="personaje-desc">${escapar(descripcion)}</p>` : ''}
                    ${p.favoritos != null ? `<p class="personaje-fav">♥ ${numero(p.favoritos)} favoritos</p>` : ''}
                </div>
            </article>`;
        }).join('');
    }

    /* ------------------------------ Temporadas y relaciones ------------------------------ */

    function tarjetaRelacion(item) {
        const portada = item.imagenUrl
            ? `<img src="${escapar(item.imagenUrl)}" alt="Portada de ${escapar(item.titulo)}" loading="lazy" decoding="async">`
            : `<span class="relacion-placeholder" aria-hidden="true">🎞️</span>`;
        const meta = [
            item.anio ? String(item.anio) : '',
            item.formato || '',
            item.episodios ? `${item.episodios} eps` : ''
        ].filter(Boolean).join(' · ');
        const contenido = `
            <span class="relacion-portada">${portada}</span>
            <span class="relacion-info">
                <strong>${escapar(item.titulo || 'Sin título')}</strong>
                ${item.tituloJapones ? `<small>${escapar(item.tituloJapones)}</small>` : ''}
                <span class="relacion-meta">${escapar(meta || 'Sin datos')}</span>
            </span>
            ${item.tipo ? `<span class="badge relacion-tipo">${escapar(item.tipo)}</span>` : ''}`;
        if (item.animeId) {
            return `<a class="relacion-item" href="/anime.html?id=${item.animeId}" data-revelar>${contenido}</a>`;
        }
        return `<div class="relacion-item solo-lectura" data-revelar>${contenido}</div>`;
    }

    function pintarBloqueRelacion(panel, id, lista) {
        const contenedor = document.getElementById(id);
        if (!contenedor) {
            return false;
        }
        const bloque = contenedor.closest('.relacion-bloque');
        if (!lista || lista.length === 0) {
            if (bloque) bloque.hidden = true;
            contenedor.innerHTML = '';
            return false;
        }
        if (bloque) bloque.hidden = false;
        contenedor.innerHTML = lista.map(tarjetaRelacion).join('');
        return true;
    }

    function renderizarRelaciones() {
        const panel = document.getElementById('panel-relaciones');
        if (!panel) {
            return;
        }
        const bloques = [
            pintarBloqueRelacion(panel, 'secuelas-lista', anime.secuelas),
            pintarBloqueRelacion(panel, 'peliculas-lista', anime.peliculas),
            pintarBloqueRelacion(panel, 'ovas-lista', anime.ovas),
            pintarBloqueRelacion(panel, 'especiales-lista', anime.especiales),
            pintarBloqueRelacion(panel, 'adaptaciones-lista', anime.adaptaciones),
            pintarBloqueRelacion(panel, 'manga-lista', anime.manga),
            pintarBloqueRelacion(panel, 'franquicia-lista', anime.franquicia),
            pintarBloqueRelacion(panel, 'relaciones-lista', anime.relaciones)
        ];
        panel.hidden = !bloques.some(Boolean);
    }

    function renderizarTemporadas() {
        const panel = document.getElementById('panel-temporadas');
        const contenedor = document.getElementById('temporadas-lista');
        if (!panel || !contenedor) {
            return;
        }
        const temporadas = anime.temporadas || [];
        if (temporadas.length <= 1) {
            panel.hidden = true;
            return;
        }
        panel.hidden = false;
        contenedor.innerHTML = temporadas.map(t => {
            const portada = t.imagenUrl
                ? `<img src="${escapar(t.imagenUrl)}" alt="Portada de ${escapar(t.titulo)}" loading="lazy" decoding="async">`
                : `<span class="relacion-placeholder" aria-hidden="true">📺</span>`;
            const meta = [
                t.anio ? String(t.anio) : '',
                t.formato || '',
                t.episodios ? `${t.episodios} episodios` : '',
                t.estado || ''
            ].filter(Boolean).join(' · ');
            const cuerpo = `
                <span class="temporada-numero">${t.numero || '•'}</span>
                <span class="temporada-portada">${portada}</span>
                <span class="temporada-info">
                    <span class="badge">${escapar(t.relacion || 'Entrega')}</span>
                    <strong>${escapar(t.titulo || 'Título desconocido')}</strong>
                    ${t.tituloJapones ? `<small>${escapar(t.tituloJapones)}</small>` : ''}
                    <span class="temporada-meta">${escapar(meta || 'Sin datos')}</span>
                    ${t.sinopsis ? `<span class="temporada-sinopsis">${escapar(recortar(t.sinopsis, 180))}</span>` : ''}
                </span>`;
            if (t.animeId) {
                return `<a class="temporada-item" href="/anime.html?id=${t.animeId}" data-revelar>${cuerpo}</a>`;
            }
            return `<div class="temporada-item solo-lectura" data-revelar>${cuerpo}</div>`;
        }).join('');
    }

    /* ------------------------------ Episodios ------------------------------ */

    function renderizarEpisodios() {
        const contenedor = document.getElementById('episodios-lista');
        const botonMas = document.getElementById('btn-mas-episodios');
        const lista = anime.listaEpisodios || [];
        if (lista.length === 0) {
            contenedor.innerHTML = '<p class="subtitulo-seccion">Todavía no hay episodios registrados para este anime.</p>';
            if (botonMas) botonMas.hidden = true;
            return;
        }
        const visibles = lista.slice(0, episodiosVisibles);
        contenedor.innerHTML = visibles.map(ep => `
            <article class="episodio-card" data-revelar>
                ${ep.imagenUrl ? `<div class="episodio-miniatura"><img src="${escapar(ep.imagenUrl)}" alt="Fotograma del episodio ${escapar(ep.numero)}" loading="lazy" decoding="async"></div>` : ''}
                <div class="episodio-numero" aria-hidden="true">${anime.tipo === 'PELICULA' ? '★' : ep.numero}</div>
                <div class="episodio-info">
                    <h3>${escapar(ep.titulo || ('Episodio ' + ep.numero))}</h3>
                    <p>${ep.fechaEmision ? escapar(formatearFecha(ep.fechaEmision)) : 'Sin fecha'} · ${escapar(ep.duracionMin || anime.duracionMin || '—')} min</p>
                    ${ep.sinopsis ? `<p class="episodio-sinopsis">${escapar(recortar(ep.sinopsis, 170))}</p>` : ''}
                </div>
            </article>`).join('');
        if (botonMas) {
            const restantes = lista.length - visibles.length;
            botonMas.hidden = restantes <= 0;
            botonMas.textContent = restantes > 0 ? `Mostrar más episodios (${restantes} restantes)` : '';
        }
        AW.revelarAlScroll(contenedor);
    }

    /* ------------------------------ Curiosidades, premios y recomendaciones ------------------------------ */

    function renderizarCuriosidades() {
        const panel = document.getElementById('panel-curiosidades');
        const contenedor = document.getElementById('curiosidades-lista');
        if (!panel || !contenedor) {
            return;
        }
        const curiosidades = anime.curiosidades || [];
        if (curiosidades.length === 0) {
            panel.hidden = true;
            return;
        }
        panel.hidden = false;
        contenedor.innerHTML = curiosidades.map((texto, i) => `
            <li class="curiosidad-item" data-revelar>
                <span class="curiosidad-numero" aria-hidden="true">${i + 1}</span>
                <p>${escapar(texto)}</p>
            </li>`).join('');
    }

    function renderizarPremios() {
        const panel = document.getElementById('panel-premios');
        const contenedor = document.getElementById('premios-lista');
        if (!panel || !contenedor) {
            return;
        }
        const premios = anime.premios || [];
        if (premios.length === 0) {
            panel.hidden = true;
            return;
        }
        panel.hidden = false;
        contenedor.innerHTML = premios.map(p => `
            <article class="premio-card" data-revelar>
                <span class="premio-icono" aria-hidden="true">🏆</span>
                <div>
                    <h3>${escapar(p.nombre || 'Reconocimiento')}</h3>
                    ${p.descripcion ? `<p>${escapar(p.descripcion)}</p>` : ''}
                    <span class="premio-fuente">${escapar(p.fuente || 'Fuente')}${p.anio ? ' · ' + escapar(p.anio) : ''}${p.posicion ? ' · #' + escapar(p.posicion) : ''}</span>
                </div>
            </article>`).join('');
    }

    function renderizarRecomendaciones() {
        const panel = document.getElementById('panel-recomendaciones');
        const grid = document.getElementById('recomendaciones-grid');
        if (!panel || !grid) {
            return;
        }
        const recomendaciones = anime.recomendaciones || [];
        if (recomendaciones.length === 0) {
            panel.hidden = true;
            return;
        }
        panel.hidden = false;
        renderizarTarjetas(grid, recomendaciones, {
            titulo: 'Sin recomendaciones',
            mensaje: 'No hay recomendaciones disponibles para este anime.'
        });
    }

    /* ------------------------------ Seguimiento personal ------------------------------ */

    function renderizarPanelLista() {
        const panel = document.getElementById('panel-seguimiento');
        if (!panel) {
            return;
        }
        if (!usuario) {
            const actual = encodeURIComponent('/anime.html?id=' + anime.id);
            panel.innerHTML = `
                <h2><span aria-hidden="true">📌</span> Tu seguimiento</h2>
                <div class="aviso-sesion">Inicia sesión para guardar este anime en tu lista, registrar episodios vistos y puntuarlo. <a href="/login.html?redirigir=${actual}">Iniciar sesión</a> o <a href="/registro.html">crear cuenta</a>.</div>`;
            return;
        }
        const actual = anime.estadoLista || 'VIENDO';
        const progreso = anime.progreso != null ? anime.progreso : 0;
        const puntuacion = anime.puntuacionPersonal != null ? anime.puntuacionPersonal : '';
        const max = anime.episodios || 0;
        const opciones = estadosLista.map(e => `<option value="${e}" ${e === actual ? 'selected' : ''}>${escapar(etiquetaEstadoLista(e))}</option>`).join('');
        const porcentaje = max > 0 ? Math.min(100, Math.round((progreso / max) * 100)) : 0;

        panel.innerHTML = `
            <h2><span aria-hidden="true">📌</span> Tu seguimiento</h2>
            ${anime.estadoLista ? `<div class="estado-lista-actual">Actualmente: ${escapar(etiquetaEstadoLista(anime.estadoLista))} · ${progreso}/${max || '—'} episodios</div>
                <div class="barra-progreso"><span style="width:${porcentaje}%"></span></div>` : ''}
            <form id="form-lista" class="campo" style="display:flex;flex-direction:column;gap:0.8rem" novalidate>
                <div class="campo">
                    <label for="lista-estado">Estado</label>
                    <select id="lista-estado" name="estado">${opciones}</select>
                </div>
                <div class="fila-dos">
                    <div class="campo">
                        <label for="lista-progreso">Episodios vistos</label>
                        <input type="number" id="lista-progreso" name="progreso" min="0" max="${max || 9999}" value="${progreso}">
                    </div>
                    <div class="campo">
                        <label for="lista-puntuacion">Tu nota (1-10)</label>
                        <input type="number" id="lista-puntuacion" name="puntuacionPersonal" min="1" max="10" step="1" placeholder="Opcional" value="${puntuacion}">
                    </div>
                </div>
                <button class="boton primario" type="submit" id="btn-guardar-lista">${anime.estadoLista ? 'Actualizar seguimiento' : 'Agregar a mi lista'}</button>
                ${anime.estadoLista ? '<button class="boton peligro pequeno" type="button" id="btn-quitar-lista">Quitar de mi lista</button>' : ''}
            </form>`;

        document.getElementById('form-lista').addEventListener('submit', async evento => {
            evento.preventDefault();
            const boton = document.getElementById('btn-guardar-lista');
            const estado = document.getElementById('lista-estado').value;
            const textoProgreso = document.getElementById('lista-progreso').value.trim();
            const textoPuntuacion = document.getElementById('lista-puntuacion').value.trim();
            const cuerpo = { estado };
            if (textoProgreso !== '') {
                cuerpo.progreso = Number(textoProgreso);
            }
            if (textoPuntuacion !== '') {
                cuerpo.puntuacionPersonal = Number(textoPuntuacion);
            }
            boton.disabled = true;
            try {
                await api('/api/lista/' + anime.id, { method: 'PUT', body: cuerpo });
                toast('Seguimiento guardado', 'exito');
                await cargarDetalle(false);
            } catch (error) {
                if (error.status === 401) {
                    AW.irALogin();
                    return;
                }
                toast(error.message || 'No se pudo guardar el seguimiento', 'error');
            } finally {
                boton.disabled = false;
            }
        });

        const quitar = document.getElementById('btn-quitar-lista');
        if (quitar) {
            quitar.addEventListener('click', async () => {
                const confirmado = await confirmar('¿Quitar este anime de tu lista? Podrás volver a agregarlo cuando quieras.', 'Quitar de mi lista');
                if (!confirmado) {
                    return;
                }
                try {
                    await api('/api/lista/' + anime.id, { method: 'DELETE' });
                    toast('Anime quitado de tu lista', 'info');
                    await cargarDetalle(false);
                } catch (error) {
                    toast(error.message || 'No se pudo quitar de la lista', 'error');
                }
            });
        }
    }

    /* ------------------------------ Reseñas ------------------------------ */

    function renderizarResenas() {
        const contenedor = document.getElementById('resenas-contenedor');
        const resenas = anime.resenas || [];
        const resumen = resenas.length > 0 ? `
            <div class="resenas-resumen">
                <span class="resenas-promedio">★ ${Number(anime.promedioResenas || 0).toFixed(1)}</span>
                <span>${anime.totalResenas || resenas.length} ${(anime.totalResenas || resenas.length) === 1 ? 'reseña' : 'reseñas'} de la comunidad</span>
            </div>` : '';
        const lista = resenas.length === 0
            ? '<div class="estado-vacio" style="padding:2rem 1rem"><span class="icono-vacio" aria-hidden="true">💬</span><h3>Sé el primero en reseñarlo</h3><p>Todavía nadie ha compartido su opinión sobre este anime.</p></div>'
            : `<div class="resenas-lista">${resenas.map(r => `
                <article class="resena" data-revelar>
                    <div class="resena-cabecera">
                        <span class="avatar-mini">${escapar(AW.iniciales(r.usuarioNombre))}</span>
                        <div>
                            <div class="resena-usuario">${escapar(r.usuarioNombre)} <span style="color:var(--texto-tenue);font-weight:500">@${escapar(r.usuarioUsername)}</span></div>
                            <div class="resena-fecha">${escapar(formatearFecha(r.fecha))}</div>
                        </div>
                        <span class="resena-puntaje">★ ${r.puntuacion}/10</span>
                    </div>
                    <p class="resena-texto">${escapar(r.comentario)}</p>
                    ${r.propia ? `<div class="resena-acciones"><button type="button" class="boton peligro pequeno" data-eliminar-resena="${r.id}">Eliminar mi reseña</button></div>` : ''}
                </article>`).join('')}</div>`;

        let formulario = '';
        if (usuario) {
            const propia = resenas.find(r => r.propia);
            const valorPuntuacion = propia ? propia.puntuacion : 8;
            const valorComentario = propia ? propia.comentario : '';
            formulario = `
                <form id="form-resena" class="form-resena" novalidate>
                    <h3 style="margin:0;font-size:1.05rem">${propia ? 'Editar tu reseña' : 'Escribe tu reseña'}</h3>
                    <div class="fila">
                        <div class="campo">
                            <label for="resena-puntuacion">Puntuación (1-10)</label>
                            <input type="number" id="resena-puntuacion" min="1" max="10" step="1" required value="${valorPuntuacion}">
                        </div>
                        <div class="campo">
                            <label for="resena-comentario">Comentario</label>
                            <textarea id="resena-comentario" minlength="5" maxlength="1200" required placeholder="Cuenta qué te pareció sin spoilers…">${escapar(valorComentario)}</textarea>
                        </div>
                    </div>
                    <div style="display:flex;justify-content:flex-end;gap:0.6rem">
                        <button type="submit" class="boton primario pequeno">${propia ? 'Guardar cambios' : 'Publicar reseña'}</button>
                    </div>
                </form>`;
        } else {
            const actual = encodeURIComponent('/anime.html?id=' + anime.id);
            formulario = `<div class="aviso-sesion">¿Ya lo viste? <a href="/login.html?redirigir=${actual}">Inicia sesión</a> para publicar tu reseña y puntuarlo.</div>`;
        }
        contenedor.innerHTML = resumen + lista + formulario;

        const form = document.getElementById('form-resena');
        if (form) {
            form.addEventListener('submit', async evento => {
                evento.preventDefault();
                const puntuacion = Number(document.getElementById('resena-puntuacion').value);
                const comentario = document.getElementById('resena-comentario').value.trim();
                if (!Number.isInteger(puntuacion) || puntuacion < 1 || puntuacion > 10) {
                    toast('La puntuación debe ser un número entero entre 1 y 10', 'error');
                    return;
                }
                if (comentario.length < 5) {
                    toast('El comentario debe tener al menos 5 caracteres', 'error');
                    return;
                }
                const boton = form.querySelector('button[type="submit"]');
                boton.disabled = true;
                try {
                    await api('/api/resenas/anime/' + anime.id, {
                        method: 'POST',
                        body: { puntuacion, comentario }
                    });
                    toast('Reseña publicada', 'exito');
                    await cargarDetalle(false);
                } catch (error) {
                    if (error.status === 401) {
                        AW.irALogin();
                        return;
                    }
                    const detalle = error.errores ? ' ' + Object.values(error.errores).join(' ') : '';
                    toast((error.message || 'No se pudo publicar la reseña') + detalle, 'error');
                } finally {
                    boton.disabled = false;
                }
            });
        }

        contenedor.querySelectorAll('[data-eliminar-resena]').forEach(boton => {
            boton.addEventListener('click', async () => {
                const confirmado = await confirmar('¿Eliminar tu reseña de este anime?', 'Eliminar reseña');
                if (!confirmado) {
                    return;
                }
                try {
                    await api('/api/resenas/anime/' + anime.id, { method: 'DELETE' });
                    toast('Reseña eliminada', 'info');
                    await cargarDetalle(false);
                } catch (error) {
                    toast(error.message || 'No se pudo eliminar la reseña', 'error');
                }
            });
        });
        AW.revelarAlScroll(contenedor);
    }

    function renderizarSimilares() {
        const contenedor = document.getElementById('similares-grid');
        renderizarTarjetas(contenedor, anime.similares || [], {
            titulo: 'Sin títulos relacionados',
            mensaje: 'No encontramos animes con géneros similares en el catálogo.',
            accion: '<a class="boton secundario" href="/explorar.html">Explorar todo</a>'
        });
    }

    /* ------------------------------ Construcción ------------------------------ */

    function construirContenido() {
        const raiz = document.getElementById('detalle-raiz');
        raiz.innerHTML = `
            <div class="detalle-banner" id="detalle-banner" aria-hidden="true"></div>
            <div class="detalle-principal" id="detalle-principal"></div>
            <div class="detalle-cuerpo">
                <div class="detalle-columna">
                    <section class="panel" id="panel-galeria" aria-labelledby="titulo-galeria" hidden>
                        <h2 id="titulo-galeria"><span aria-hidden="true">🖼️</span> Galería de imágenes</h2>
                        <p class="subtitulo-seccion" style="margin-bottom:1rem">Ilustraciones oficiales, fotogramas y arte promocional. Pulsa una imagen para ampliarla.</p>
                        <div class="galeria-grid" id="galeria-grid"></div>
                    </section>
                    <section class="panel" id="panel-ficha" aria-labelledby="titulo-ficha" hidden>
                        <h2 id="titulo-ficha"><span aria-hidden="true">📋</span> Ficha técnica</h2>
                        <dl class="ficha-tecnica" id="ficha-tecnica"></dl>
                    </section>
                    <section class="panel" id="panel-personajes" aria-labelledby="titulo-personajes" hidden>
                        <h2 id="titulo-personajes"><span aria-hidden="true">👥</span> Personajes</h2>
                        <div class="personajes-grid" id="personajes-grid"></div>
                    </section>
                    <section class="panel" id="panel-temporadas" aria-labelledby="titulo-temporadas" hidden>
                        <h2 id="titulo-temporadas"><span aria-hidden="true">📚</span> Temporadas y entregas</h2>
                        <div class="temporadas-lista" id="temporadas-lista"></div>
                    </section>
                    <section class="panel" aria-labelledby="titulo-episodios">
                        <h2 id="titulo-episodios"><span aria-hidden="true">📺</span> Episodios</h2>
                        <div class="episodios-lista" id="episodios-lista"></div>
                        <div style="display:flex;justify-content:center;margin-top:1rem">
                            <button type="button" class="boton secundario" id="btn-mas-episodios" hidden>Mostrar más episodios</button>
                        </div>
                    </section>
                    <section class="panel" id="panel-relaciones" aria-labelledby="titulo-relaciones" hidden>
                        <h2 id="titulo-relaciones"><span aria-hidden="true">🧩</span> Franquicia y obras relacionadas</h2>
                        <div class="relacion-bloque" hidden><h3>Secuelas</h3><div class="relaciones-lista" id="secuelas-lista"></div></div>
                        <div class="relacion-bloque" hidden><h3>Películas</h3><div class="relaciones-lista" id="peliculas-lista"></div></div>
                        <div class="relacion-bloque" hidden><h3>OVAs</h3><div class="relaciones-lista" id="ovas-lista"></div></div>
                        <div class="relacion-bloque" hidden><h3>Especiales</h3><div class="relaciones-lista" id="especiales-lista"></div></div>
                        <div class="relacion-bloque" hidden><h3>Adaptaciones</h3><div class="relaciones-lista" id="adaptaciones-lista"></div></div>
                        <div class="relacion-bloque" hidden><h3>Manga</h3><div class="relaciones-lista" id="manga-lista"></div></div>
                        <div class="relacion-bloque" hidden><h3>Franquicia</h3><div class="relaciones-lista" id="franquicia-lista"></div></div>
                        <div class="relacion-bloque" hidden><h3>Otras relaciones</h3><div class="relaciones-lista" id="relaciones-lista"></div></div>
                    </section>
                    <section class="panel" id="panel-curiosidades" aria-labelledby="titulo-curiosidades" hidden>
                        <h2 id="titulo-curiosidades"><span aria-hidden="true">💡</span> Curiosidades</h2>
                        <ul class="curiosidades-lista" id="curiosidades-lista"></ul>
                    </section>
                    <section class="panel" id="panel-premios" aria-labelledby="titulo-premios" hidden>
                        <h2 id="titulo-premios"><span aria-hidden="true">🏆</span> Premios y reconocimientos</h2>
                        <div class="premios-lista" id="premios-lista"></div>
                    </section>
                    <section class="panel" aria-labelledby="titulo-resenas">
                        <h2 id="titulo-resenas"><span aria-hidden="true">💬</span> Reseñas de la comunidad</h2>
                        <div id="resenas-contenedor"></div>
                    </section>
                    <section class="panel" id="panel-recomendaciones" aria-labelledby="titulo-recomendaciones" hidden>
                        <h2 id="titulo-recomendaciones"><span aria-hidden="true">🎯</span> Recomendaciones</h2>
                        <div class="grid-animes" id="recomendaciones-grid"></div>
                    </section>
                    <section class="panel" aria-labelledby="titulo-similares">
                        <h2 id="titulo-similares"><span aria-hidden="true">✨</span> Animes similares</h2>
                        <div class="grid-animes" id="similares-grid"></div>
                    </section>
                </div>
                <aside class="panel panel-lista" id="panel-seguimiento" aria-label="Seguimiento personal"></aside>
            </div>
            <div class="lightbox" id="lightbox" aria-hidden="true" role="dialog" aria-modal="true" aria-label="Visor de galería">
                <button type="button" class="lightbox-cerrar" id="lightbox-cerrar" aria-label="Cerrar visor">✕</button>
                <button type="button" class="lightbox-nav prev" id="lightbox-prev" aria-label="Imagen anterior">‹</button>
                <figure class="lightbox-figura">
                    <img id="lightbox-img" src="" alt="">
                    <figcaption><span id="lightbox-caption"></span><span class="lightbox-contador" id="lightbox-contador"></span></figcaption>
                </figure>
                <button type="button" class="lightbox-nav next" id="lightbox-next" aria-label="Imagen siguiente">›</button>
            </div>`;
        inicializarLightbox();
        const botonMas = document.getElementById('btn-mas-episodios');
        if (botonMas) {
            botonMas.addEventListener('click', () => {
                episodiosVisibles += 24;
                renderizarEpisodios();
            });
        }
    }

    async function cargarDetalle(primeraVez) {
        try {
            const datos = await api('/api/animes/' + animeId);
            anime = datos;
            document.title = `${anime.titulo} — AnimeWorld`;
            if (primeraVez) {
                construirContenido();
            }
            renderizarPrincipal();
            renderizarFichaTecnica();
            renderizarGaleria();
            renderizarPersonajes();
            renderizarTemporadas();
            renderizarRelaciones();
            renderizarEpisodios();
            renderizarCuriosidades();
            renderizarPremios();
            renderizarPanelLista();
            renderizarResenas();
            renderizarRecomendaciones();
            renderizarSimilares();
            AW.revelarAlScroll(document);
        } catch (error) {
            if (error.status === 404) {
                mostrarError(error.message);
            } else {
                toast(error.message || 'No se pudo cargar la ficha', 'error');
                if (primeraVez) {
                    mostrarError('Ocurrió un problema de conexión al cargar la ficha. Inténtalo de nuevo.');
                }
            }
        }
    }

    document.addEventListener('animeworld:favorito', evento => {
        const total = document.getElementById('total-favoritos');
        if (total && evento.detail && evento.detail.totalFavoritos != null) {
            total.textContent = evento.detail.totalFavoritos;
        }
    });

    (async function iniciar() {
        usuario = await AW.inicializarComun();
        animeId = idDesdeUrl();
        if (!animeId) {
            if (!estadoGlobal.sesionCargada) {
                await AW.cargarSesion(true);
            }
            mostrarError('No se indicó un anime válido en la dirección.');
            return;
        }
        await cargarDetalle(true);
    })();
})();
