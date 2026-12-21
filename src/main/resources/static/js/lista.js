/* AnimeWorld — Mi lista: seguimiento de estado, progreso y puntuación personal */
(function () {
    'use strict';
    const AW = window.AnimeWorld;
    const { api, escapar, toast, etiquetaEstadoLista, etiquetaTipo, confirmar, estadoVacio } = AW;

    const ORDEN_ESTADOS = ['VIENDO', 'COMPLETADO', 'PENDIENTE', 'EN_PAUSA', 'ABANDONADO'];
    const ICONOS = { VIENDO: '▶️', COMPLETADO: '✅', PENDIENTE: '🕒', EN_PAUSA: '⏸️', ABANDONADO: '🚫' };

    let entradas = [];
    let filtro = 'TODOS';
    let usuario = null;

    function contar(estado) {
        return entradas.filter(e => e.estado === estado).length;
    }

    function renderizarResumen() {
        const contenedor = document.getElementById('resumen-lista');
        const item = (icono, numero, etiqueta) => `
            <div class="stat">
                <span class="stat-icono">${icono}</span>
                <span class="stat-numero">${numero}</span>
                <span class="stat-etiqueta">${etiqueta}</span>
            </div>`;
        contenedor.innerHTML =
            item('📚', entradas.length, 'Animes en mi lista') +
            item('▶️', contar('VIENDO'), 'Viendo') +
            item('✅', contar('COMPLETADO'), 'Completados') +
            item('⏸️', contar('EN_PAUSA'), 'En pausa') +
            item('🕒', contar('PENDIENTE'), 'Pendientes');
    }

    function renderizarTabs() {
        const contenedor = document.getElementById('tabs-estado');
        const botones = [`<button type="button" role="tab" class="tab ${filtro === 'TODOS' ? 'activo' : ''}" data-filtro="TODOS" aria-selected="${filtro === 'TODOS'}">Todos (${entradas.length})</button>`];
        ORDEN_ESTADOS.forEach(estado => {
            botones.push(`<button type="button" role="tab" class="tab ${filtro === estado ? 'activo' : ''}" data-filtro="${estado}" aria-selected="${filtro === estado}">${ICONOS[estado]} ${escapar(etiquetaEstadoLista(estado))} (${contar(estado)})</button>`);
        });
        contenedor.innerHTML = botones.join('');
    }

    function tarjetaEntrada(entrada) {
        const anime = entrada.anime;
        const maximo = Number(anime.episodios || 0);
        const actual = Number(entrada.progreso || 0);
        const porcentaje = maximo > 0 ? Math.min(100, Math.round((actual / maximo) * 100)) : 0;
        const estados = ORDEN_ESTADOS.map(e => `<option value="${e}" ${e === entrada.estado ? 'selected' : ''}>${escapar(etiquetaEstadoLista(e))}</option>`).join('');
        const generos = (anime.generos || []).slice(0, 3).map(g => `<span class="chip-genero-mini">${escapar(g)}</span>`).join('');

        return `<article class="tarjeta-lista" data-entrada="${entrada.id}" data-anime="${anime.id}">
            <img class="tarjeta-lista-portada" src="${escapar(anime.imagenUrl || '/img/portadas/default.svg')}" alt="Portada de ${escapar(anime.titulo)}" loading="lazy">
            <div class="tarjeta-lista-info">
                <h3><a href="/anime.html?id=${anime.id}">${escapar(anime.titulo)}</a></h3>
                <div class="tarjeta-lista-meta">
                    <span class="badge">${escapar(etiquetaEstadoLista(entrada.estado))}</span>
                    <span>${escapar(etiquetaTipo(anime.tipo))}</span>
                    <span>${escapar(anime.anio || '—')}</span>
                    ${anime.estudio ? `<span>· ${escapar(anime.estudio)}</span>` : ''}
                    ${entrada.puntuacionPersonal ? `<span class="badge ambar">Tu nota: ★ ${entrada.puntuacionPersonal}/10</span>` : ''}
                </div>
                <div class="tarjeta-lista-progreso">
                    <div class="progreso-texto">
                        <span>Progreso</span>
                        <span>${actual}/${maximo > 0 ? maximo : '—'} episodios · ${porcentaje}%</span>
                    </div>
                    <div class="barra-progreso"><span style="width:${porcentaje}%"></span></div>
                </div>
                <div class="generos-chips">${generos}</div>
                <form class="form-edicion-lista" data-form-lista="${anime.id}" style="margin-top:0.9rem;display:none">
                    <div class="form-grid">
                        <div class="campo">
                            <label>Estado</label>
                            <select name="estado">${estados}</select>
                        </div>
                        <div class="campo">
                            <label>Episodios vistos</label>
                            <input type="number" name="progreso" min="0" max="${maximo || 9999}" value="${actual}">
                        </div>
                        <div class="campo">
                            <label>Tu nota (1-10)</label>
                            <input type="number" name="puntuacionPersonal" min="1" max="10" step="1" placeholder="Opcional" value="${entrada.puntuacionPersonal != null ? entrada.puntuacionPersonal : ''}">
                        </div>
                        <div class="campo" style="justify-content:flex-end">
                            <label>&nbsp;</label>
                            <div style="display:flex;gap:0.5rem">
                                <button type="submit" class="boton primario pequeno">Guardar</button>
                                <button type="button" class="boton secundario pequeno" data-cancelar-edicion>Cancelar</button>
                            </div>
                        </div>
                    </div>
                </form>
            </div>
            <div class="tarjeta-lista-acciones">
                <button type="button" class="boton secundario pequeno" data-editar-lista>Editar seguimiento</button>
                <a class="boton secundario pequeno" href="/anime.html?id=${anime.id}">Ver ficha</a>
                <button type="button" class="boton peligro pequeno" data-quitar-lista>Quitar</button>
            </div>
        </article>`;
    }

    function renderizarEntradas() {
        const contenedor = document.getElementById('lista-entradas');
        const visibles = filtro === 'TODOS' ? entradas : entradas.filter(e => e.estado === filtro);
        if (visibles.length === 0) {
            const mensaje = entradas.length === 0
                ? '<a class="boton primario" href="/explorar.html">Explorar catálogo</a>'
                : `<button type="button" class="boton secundario" id="btn-ver-todos">Ver todos mis animes</button>`;
            contenedor.innerHTML = estadoVacio(
                entradas.length === 0 ? 'Tu lista está vacía' : 'No tienes animes en este estado',
                entradas.length === 0
                    ? 'Agrega animes desde su ficha para llevar el control de lo que ves y de lo que quieres ver.'
                    : 'Prueba con otro estado o vuelve a ver tu lista completa.',
                mensaje);
            const btnTodos = document.getElementById('btn-ver-todos');
            if (btnTodos) {
                btnTodos.addEventListener('click', () => {
                    filtro = 'TODOS';
                    renderizarTabs();
                    renderizarEntradas();
                });
            }
            return;
        }
        contenedor.innerHTML = visibles.map(tarjetaEntrada).join('');

        contenedor.querySelectorAll('.tarjeta-lista').forEach(tarjeta => {
            const animeId = tarjeta.dataset.anime;
            const formulario = tarjeta.querySelector('[data-form-lista]');
            tarjeta.querySelector('[data-editar-lista]').addEventListener('click', () => {
                const abierto = formulario.style.display !== 'none';
                formulario.style.display = abierto ? 'none' : 'block';
                if (!abierto) {
                    formulario.querySelector('select').focus();
                }
            });
            formulario.querySelector('[data-cancelar-edicion]').addEventListener('click', () => {
                formulario.style.display = 'none';
            });
            formulario.addEventListener('submit', async evento => {
                evento.preventDefault();
                const datos = new FormData(formulario);
                const cuerpo = { estado: datos.get('estado') };
                const progreso = String(datos.get('progreso') || '').trim();
                const nota = String(datos.get('puntuacionPersonal') || '').trim();
                if (progreso !== '') {
                    cuerpo.progreso = Number(progreso);
                }
                if (nota !== '') {
                    cuerpo.puntuacionPersonal = Number(nota);
                }
                const boton = formulario.querySelector('button[type="submit"]');
                boton.disabled = true;
                try {
                    await api('/api/lista/' + animeId, { method: 'PUT', body: cuerpo });
                    toast('Seguimiento actualizado', 'exito');
                    await cargarLista();
                } catch (error) {
                    if (error.status === 401) {
                        AW.irALogin();
                        return;
                    }
                    toast(error.message || 'No se pudo actualizar el seguimiento', 'error');
                    boton.disabled = false;
                }
            });

            tarjeta.querySelector('[data-quitar-lista]').addEventListener('click', async () => {
                const titulo = tarjeta.querySelector('h3').textContent.trim();
                const confirmado = await confirmar(`¿Quitar "${titulo}" de tu lista?`, 'Quitar de mi lista');
                if (!confirmado) {
                    return;
                }
                try {
                    await api('/api/lista/' + animeId, { method: 'DELETE' });
                    toast('Anime quitado de tu lista', 'info');
                    await cargarLista();
                } catch (error) {
                    toast(error.message || 'No se pudo quitar de la lista', 'error');
                }
            });
        });
    }

    function mostrarCarga() {
        document.getElementById('lista-entradas').innerHTML = [1, 2, 3].map(() =>
            '<div class="esqueleto" style="min-height:170px"></div>').join('');
    }

    async function cargarLista() {
        mostrarCarga();
        try {
            entradas = await api('/api/lista');
            renderizarResumen();
            renderizarTabs();
            renderizarEntradas();
        } catch (error) {
            if (error.status === 401) {
                AW.irALogin();
                return;
            }
            document.getElementById('lista-entradas').innerHTML = estadoVacio(
                'No se pudo cargar tu lista', error.message || 'Revisa tu conexión e inténtalo de nuevo.',
                '<button type="button" class="boton primario" id="btn-reintentar">Reintentar</button>');
            const boton = document.getElementById('btn-reintentar');
            if (boton) {
                boton.addEventListener('click', cargarLista);
            }
            toast(error.message || 'No se pudo cargar tu lista', 'error');
        }
    }

    (async function iniciar() {
        usuario = await AW.inicializarComun();
        if (!usuario) {
            AW.irALogin();
            return;
        }
        const nombreVisible = document.getElementById('perfil-nombre-visible');
        if (nombreVisible) {
            nombreVisible.textContent = usuario.nombre || usuario.username || '';
        }
        document.getElementById('tabs-estado').addEventListener('click', evento => {
            const boton = evento.target.closest('[data-filtro]');
            if (!boton) {
                return;
            }
            filtro = boton.dataset.filtro;
            renderizarTabs();
            renderizarEntradas();
        });
        await cargarLista();
    })();
})();
