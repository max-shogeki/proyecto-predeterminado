/* AnimeWorld — ficha detallada de anime, seguimiento personal y reseñas */
(function () {
    'use strict';
    const AW = window.AnimeWorld;
    const {
        api, escapar, toast, formatearFecha, etiquetaEstadoAnime, etiquetaTipo,
        etiquetaTemporada, etiquetaEstadoLista, claseEstadoAnime, renderizarTarjetas,
        estadoVacio, estado: estadoGlobal, confirmar
    } = AW;

    const estadosLista = ['VIENDO', 'COMPLETADO', 'PENDIENTE', 'EN_PAUSA', 'ABANDONADO'];
    let animeId = null;
    let anime = null;
    let usuario = null;

    function idDesdeUrl() {
        const valor = Number(AW.parametro('id'));
        return Number.isInteger(valor) && valor > 0 ? valor : null;
    }

    function mostrarError(mensaje) {
        document.getElementById('detalle-banner').style.display = 'none';
        document.getElementById('detalle-principal').innerHTML = estadoVacio(
            'No pudimos abrir esta ficha', mensaje || 'El anime solicitado no existe o fue retirado del catálogo.',
            '<a class="boton primario" href="/explorar.html">Volver al catálogo</a>');
        document.title = 'Anime no encontrado — AnimeWorld';
    }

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

        document.getElementById('detalle-principal').innerHTML = `
            <div class="detalle-portada">
                <img src="${escapar(anime.imagenUrl || '/img/portadas/default.svg')}" alt="Portada de ${escapar(anime.titulo)}">
            </div>
            <div class="detalle-info">
                <div class="detalle-badges">
                    <span class="badge ${anime.estado === 'EN_EMISION' ? 'verde' : (anime.estado === 'PROXIMAMENTE' ? 'ambar' : '')}">${escapar(etiquetaEstadoAnime(anime.estado))}</span>
                    <span class="badge cian">${escapar(etiquetaTipo(anime.tipo))}</span>
                    <span class="badge">${escapar(anime.anio)} · ${escapar(etiquetaTemporada(anime.temporada))}</span>
                    ${promedio}
                </div>
                <h1>${escapar(anime.titulo)}</h1>
                ${anime.tituloOriginal ? `<p class="detalle-original">${escapar(anime.tituloOriginal)}</p>` : ''}
                <div class="detalle-datos">
                    <span class="detalle-puntuacion">★ ${Number(anime.puntuacion || 0).toFixed(1)} <small>puntuación del catálogo</small></span>
                    <span><strong>${escapar(episodiosTexto)}</strong></span>
                    <span><strong>${escapar(anime.duracionMin || '—')} min</strong> por episodio</span>
                    ${anime.estudio ? `<span>Estudio: <strong>${escapar(anime.estudio.nombre)}</strong></span>` : ''}
                    <span>♥ <strong id="total-favoritos">${anime.totalFavoritos || 0}</strong> favoritos</span>
                    <span>💬 <strong>${anime.totalResenas || 0}</strong> reseñas</span>
                </div>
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

        const botonFavorito = document.querySelector('[data-favorito-id]');
        if (botonFavorito) {
            const observador = new MutationObserver(() => {
                botonFavorito.classList.toggle('primario', botonFavorito.getAttribute('aria-pressed') !== 'true');
                botonFavorito.classList.toggle('secundario', botonFavorito.getAttribute('aria-pressed') === 'true');
            });
            observador.observe(botonFavorito, { attributes: true, attributeFilter: ['aria-pressed'] });
        }
    }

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

        panel.innerHTML = `
            <h2><span aria-hidden="true">📌</span> Tu seguimiento</h2>
            ${anime.estadoLista ? `<div class="estado-lista-actual">Actualmente: ${escapar(etiquetaEstadoLista(anime.estadoLista))} · ${progreso}/${max || '—'} episodios</div>` : ''}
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

    function renderizarEpisodios() {
        const contenedor = document.getElementById('episodios-lista');
        const lista = anime.listaEpisodios || [];
        if (lista.length === 0) {
            contenedor.innerHTML = '<p class="subtitulo-seccion">Todavía no hay episodios registrados para este anime.</p>';
            return;
        }
        contenedor.innerHTML = lista.map(ep => `
            <article class="episodio-card">
                <div class="episodio-numero" aria-hidden="true">${anime.tipo === 'PELICULA' ? '★' : ep.numero}</div>
                <div class="episodio-info">
                    <h3>${escapar(ep.titulo || ('Episodio ' + ep.numero))}</h3>
                    <p>${ep.fechaEmision ? escapar(formatearFecha(ep.fechaEmision)) : 'Sin fecha'} · ${escapar(ep.duracionMin || anime.duracionMin || '—')} min</p>
                </div>
            </article>`).join('');
    }

    function renderizarResenas() {
        const contenedor = document.getElementById('resenas-contenedor');
        const resenas = anime.resenas || [];
        const lista = resenas.length === 0
            ? '<div class="estado-vacio" style="padding:2rem 1rem"><span class="icono-vacio" aria-hidden="true">💬</span><h3>Sé el primero en reseñarlo</h3><p>Todavía nadie ha compartido su opinión sobre este anime.</p></div>'
            : `<div class="resenas-lista">${resenas.map(r => `
                <article class="resena">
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
        contenedor.innerHTML = lista + formulario;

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
    }

    function renderizarSimilares() {
        const contenedor = document.getElementById('similares-grid');
        renderizarTarjetas(contenedor, anime.similares || [], {
            titulo: 'Sin títulos relacionados',
            mensaje: 'No encontramos animes con géneros similares en el catálogo.',
            accion: '<a class="boton secundario" href="/explorar.html">Explorar todo</a>'
        });
    }

    function construirContenido() {
        const raiz = document.getElementById('detalle-raiz');
        raiz.innerHTML = `
            <div class="detalle-banner" id="detalle-banner" aria-hidden="true"></div>
            <div class="detalle-principal" id="detalle-principal"></div>
            <div class="detalle-cuerpo">
                <div>
                    <section class="panel" aria-labelledby="titulo-episodios">
                        <h2 id="titulo-episodios"><span aria-hidden="true">📺</span> Episodios</h2>
                        <div class="episodios-lista" id="episodios-lista"></div>
                    </section>
                    <section class="panel" aria-labelledby="titulo-resenas">
                        <h2 id="titulo-resenas"><span aria-hidden="true">💬</span> Reseñas de la comunidad</h2>
                        <div id="resenas-contenedor"></div>
                    </section>
                    <section class="panel" aria-labelledby="titulo-similares">
                        <h2 id="titulo-similares"><span aria-hidden="true">✨</span> Animes similares</h2>
                        <div class="grid-animes" id="similares-grid"></div>
                    </section>
                </div>
                <aside class="panel panel-lista" id="panel-seguimiento" aria-label="Seguimiento personal"></aside>
            </div>`;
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
            renderizarPanelLista();
            renderizarEpisodios();
            renderizarResenas();
            renderizarSimilares();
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
