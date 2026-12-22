/* AnimeWorld — comunidad: reseñas recientes, calificaciones y favoritos de la comunidad */
(function () {
    'use strict';
    const AW = window.AnimeWorld;
    const { api, escapar, toast, esqueleto, formatearFecha, renderizarTarjetas, estadoVacio, iniciales } = AW;

    function numero(valor) {
        return Number(valor || 0).toLocaleString('es-PE');
    }

    function estrellas(puntuacion) {
        const nota = Math.max(0, Math.min(10, Number(puntuacion || 0)));
        const llenas = Math.round(nota / 2);
        return '★'.repeat(llenas) + '☆'.repeat(5 - llenas);
    }

    function pintarEstadisticas(resenas, inicio) {
        const contenedor = document.getElementById('comunidad-stats');
        if (!contenedor) {
            return;
        }
        const total = resenas.length;
        const media = total > 0
            ? (resenas.reduce((suma, r) => suma + Number(r.puntuacion || 0), 0) / total).toFixed(1)
            : '—';
        const estadisticas = (inicio && inicio.estadisticas) || {};
        const item = (icono, valor, etiqueta) => `
            <div class="stat" data-revelar><span class="stat-icono">${icono}</span><span class="stat-numero">${valor}</span><span class="stat-etiqueta">${etiqueta}</span></div>`;
        contenedor.innerHTML =
            item('💬', numero(estadisticas.totalResenas != null ? estadisticas.totalResenas : total), 'Reseñas publicadas') +
            item('👥', numero(estadisticas.totalUsuarios), 'Usuarios registrados') +
            item('⭐', media === '—' ? '—' : '★ ' + media, 'Nota media de reseñas') +
            item('🎬', numero(estadisticas.totalAnimes), 'Animes reseñables');
        AW.revelarAlScroll(contenedor);
    }

    function pintarResenas(resenas) {
        const contenedor = document.getElementById('comunidad-resenas');
        if (!contenedor) {
            return;
        }
        if (!resenas || resenas.length === 0) {
            contenedor.innerHTML = estadoVacio('Aún no hay reseñas públicas',
                'Sé la primera persona en compartir tu opinión desde la ficha de un anime.',
                '<a class="boton primario" href="/explorar.html">Elegir un anime</a>');
            return;
        }
        contenedor.innerHTML = resenas.map(r => {
            const animeId = r.animeId;
            const enlace = animeId ? `/anime.html?id=${animeId}` : '/explorar.html';
            return `<article class="resena comunidad-resena" data-revelar>
                <div class="resena-cabecera">
                    <span class="avatar-mini">${escapar(iniciales(r.usuarioNombre || r.usuarioUsername))}</span>
                    <div>
                        <div class="resena-usuario">${escapar(r.usuarioNombre || 'Usuario')} <span style="color:var(--texto-tenue);font-weight:500">@${escapar(r.usuarioUsername || '')}</span></div>
                        <div class="resena-fecha">${escapar(formatearFecha(r.fecha))}</div>
                    </div>
                    <span class="resena-puntaje" title="${r.puntuacion} de 10">★ ${escapar(r.puntuacion)}/10</span>
                </div>
                <a class="comunidad-anime" href="${enlace}">
                    <span class="comunidad-anime-icono" aria-hidden="true">🎬</span>
                    <span>
                        <strong>${escapar(r.animeTitulo || 'Anime')}</strong>
                        <small>${estrellas(r.puntuacion)} · Ver ficha y opiniones</small>
                    </span>
                    <span aria-hidden="true">→</span>
                </a>
                <p class="resena-texto">${escapar(r.comentario)}</p>
                <div class="resena-acciones">
                    <a class="boton secundario pequeno" href="${enlace}">Ver ficha y reseñar</a>
                </div>
            </article>`;
        }).join('');
        AW.revelarAlScroll(contenedor);
    }

    async function cargarComunidad() {
        const resenasCont = document.getElementById('comunidad-resenas');
        const topCont = document.getElementById('comunidad-top');
        if (resenasCont) {
            resenasCont.innerHTML = esqueleto(4, 190);
        }
        if (topCont) {
            topCont.innerHTML = esqueleto(6, 330);
        }
        const resultados = await Promise.allSettled([
            api('/api/resenas/recientes'),
            api('/api/animes/inicio')
        ]);
        const resenas = resultados[0].status === 'fulfilled' ? (resultados[0].value || []) : [];
        const inicio = resultados[1].status === 'fulfilled' ? resultados[1].value : null;
        if (resultados[0].status === 'rejected') {
            toast('No se pudieron cargar las reseñas de la comunidad', 'error');
            if (resenasCont) {
                resenasCont.innerHTML = estadoVacio('No se pudieron cargar las reseñas',
                    'Comprueba tu conexión e inténtalo de nuevo.',
                    '<button type="button" class="boton primario" id="btn-reintentar-comunidad">Reintentar</button>');
                const boton = document.getElementById('btn-reintentar-comunidad');
                if (boton) {
                    boton.addEventListener('click', cargarComunidad);
                }
            }
        } else {
            pintarResenas(resenas);
        }
        pintarEstadisticas(resenas, inicio);
        const top = inicio ? (inicio.mejorValorados || []) : [];
        renderizarTarjetas(topCont, top, {
            titulo: 'Sin animes valorados todavía',
            mensaje: 'El catálogo se está preparando.',
            accion: '<a class="boton primario" href="/explorar.html">Explorar catálogo</a>'
        });
    }

    (async function iniciar() {
        await AW.inicializarComun();
        await cargarComunidad();
    })();
})();
