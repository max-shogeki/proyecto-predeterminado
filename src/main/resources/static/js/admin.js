/* AnimeWorld — panel de administración (animes, géneros, usuarios, reseñas y Jikan) */
(function () {
    'use strict';
    const AW = window.AnimeWorld;
    const {
        api, escapar, toast, formatearFecha, etiquetaEstadoAnime, etiquetaTipo,
        etiquetaTemporada, confirmar, abrirModal, cerrarModal, estado: estadoGlobal
    } = AW;

    let usuarioActual = null;
    let animes = [];
    let generos = [];
    let usuarios = [];
    let resenas = [];
    let filtroAnimes = '';

    function mostrarError(contenedor, mensaje, errores) {
        const lista = errores && Object.keys(errores).length > 0
            ? `<ul>${Object.values(errores).map(e => `<li>${escapar(e)}</li>`).join('')}</ul>` : '';
        contenedor.innerHTML = `<strong>${escapar(mensaje || 'Ocurrió un error')}</strong>${lista}`;
        contenedor.classList.remove('oculto');
    }

    function ocultarError(contenedor) {
        contenedor.classList.add('oculto');
        contenedor.innerHTML = '';
    }

    function mensajeDeError(error, fallback) {
        if (error.errores && Object.keys(error.errores).length > 0) {
            return Object.values(error.errores).join(' · ');
        }
        return error.message || fallback;
    }

    /* ---------------------------- Estadísticas ---------------------------- */

    async function cargarEstadisticas() {
        try {
            const e = await api('/api/admin/estadisticas');
            const numero = valor => Number(valor || 0).toLocaleString('es-PE');
            document.getElementById('admin-stats').innerHTML = `
                <div class="stat"><span class="stat-icono">🎬</span><span class="stat-numero">${numero(e.totalAnimes)}</span><span class="stat-etiqueta">Animes</span></div>
                <div class="stat"><span class="stat-icono">🏷️</span><span class="stat-numero">${numero(e.totalGeneros)}</span><span class="stat-etiqueta">Géneros</span></div>
                <div class="stat"><span class="stat-icono">👥</span><span class="stat-numero">${numero(e.totalUsuarios)}</span><span class="stat-etiqueta">Usuarios</span></div>
                <div class="stat"><span class="stat-icono">💬</span><span class="stat-numero">${numero(e.totalResenas)}</span><span class="stat-etiqueta">Reseñas</span></div>
                <div class="stat"><span class="stat-icono">♥</span><span class="stat-numero">${numero(e.totalFavoritos)}</span><span class="stat-etiqueta">Favoritos</span></div>
                <div class="stat"><span class="stat-icono">📡</span><span class="stat-numero">${numero(e.animesEnEmision)}</span><span class="stat-etiqueta">En emisión</span></div>`;
        } catch (error) {
            toast(mensajeDeError(error, 'No se pudieron cargar las estadísticas'), 'error');
        }
    }

    /* ---------------------------- Animes ---------------------------- */

    async function cargarAnimes() {
        const todos = [];
        let pagina = 0;
        let totalPaginas = 1;
        do {
            const respuesta = await api(`/api/animes?orden=titulo&tamano=48&pagina=${pagina}`);
            todos.push(...respuesta.contenido);
            totalPaginas = respuesta.totalPaginas;
            pagina++;
        } while (pagina < totalPaginas && pagina < 50);
        animes = todos;
        renderizarTablaAnimes();
    }

    function renderizarTablaAnimes() {
        const cuerpo = document.getElementById('tbody-animes');
        const texto = filtroAnimes.trim().toLowerCase();
        const visibles = texto
            ? animes.filter(a => (a.titulo || '').toLowerCase().includes(texto) || (a.tituloOriginal || '').toLowerCase().includes(texto))
            : animes;
        if (visibles.length === 0) {
            cuerpo.innerHTML = '<tr><td colspan="7" style="text-align:center;color:var(--texto-suave);padding:2rem">No hay animes que coincidan con la búsqueda.</td></tr>';
            return;
        }
        cuerpo.innerHTML = visibles.map(a => `
            <tr>
                <td><img class="tabla-mini-portada" src="${escapar(a.imagenUrl || '/img/portadas/default.svg')}" alt="Portada de ${escapar(a.titulo)}" loading="lazy"></td>
                <td>
                    <strong>${escapar(a.titulo)}</strong>
                    <div style="color:var(--texto-tenue);font-size:0.76rem">${escapar(a.tituloOriginal || '—')}</div>
                </td>
                <td>${escapar(a.anio || '—')}<br><span style="color:var(--texto-tenue);font-size:0.76rem">${escapar(etiquetaTemporada(a.temporada))}</span></td>
                <td>${escapar(etiquetaTipo(a.tipo))}<br><span style="color:var(--texto-tenue);font-size:0.76rem">${escapar(etiquetaEstadoAnime(a.estado))}</span></td>
                <td>${escapar(a.episodios)}</td>
                <td>★ ${Number(a.puntuacion || 0).toFixed(1)}</td>
                <td>
                    <div class="celda-acciones">
                        <button type="button" class="boton secundario pequeno" data-editar-anime="${a.id}">Editar</button>
                        <a class="boton ghost pequeno" href="/anime.html?id=${a.id}" target="_blank" rel="noopener">Ver</a>
                        <button type="button" class="boton peligro pequeno" data-eliminar-anime="${a.id}">Eliminar</button>
                    </div>
                </td>
            </tr>`).join('');
    }

    function renderizarCheckboxesGeneros(seleccionados) {
        const contenedor = document.getElementById('anime-generos');
        const marcados = new Set((seleccionados || []).map(Number));
        contenedor.innerHTML = generos.map(g => `
            <label>
                <input type="checkbox" value="${g.id}" ${marcados.has(Number(g.id)) ? 'checked' : ''}>
                ${escapar(g.icono || '')} ${escapar(g.nombre)}
            </label>`).join('');
    }

    function abrirFormularioAnime(anime) {
        const modal = document.getElementById('modal-anime');
        const mensaje = document.getElementById('anime-mensaje');
        ocultarError(mensaje);
        document.getElementById('form-anime').reset();
        document.getElementById('anime-id').value = anime ? anime.id : '';
        document.getElementById('titulo-modal-anime').textContent = anime ? `Editar: ${anime.titulo}` : 'Nuevo anime';

        if (anime) {
            document.getElementById('anime-titulo').value = anime.titulo || '';
            document.getElementById('anime-titulo-original').value = anime.tituloOriginal || '';
            document.getElementById('anime-sinopsis').value = anime.sinopsis || '';
            document.getElementById('anime-imagen').value = anime.imagenUrl || '';
            document.getElementById('anime-banner').value = anime.bannerUrl || '';
            document.getElementById('anime-anio').value = anime.anio || 2026;
            document.getElementById('anime-temporada').value = anime.temporada || 'OTONO';
            document.getElementById('anime-estado').value = anime.estado || 'EN_EMISION';
            document.getElementById('anime-tipo').value = anime.tipo || 'TV';
            document.getElementById('anime-episodios').value = anime.episodios || 12;
            document.getElementById('anime-duracion').value = anime.duracionMin || 24;
            document.getElementById('anime-puntuacion').value = anime.puntuacion != null ? anime.puntuacion : 8;
            document.getElementById('anime-popularidad').value = anime.popularidad != null ? anime.popularidad : 0;
            document.getElementById('anime-estudio').value = anime.estudio ? anime.estudio.nombre : '';
            document.getElementById('anime-mal').value = anime.malId || '';
            document.getElementById('anime-trailer').value = anime.trailerUrl || '';
            renderizarCheckboxesGeneros((anime.generos || []).map(g => g.id));
        } else {
            document.getElementById('anime-anio').value = 2026;
            document.getElementById('anime-temporada').value = 'OTONO';
            document.getElementById('anime-estado').value = 'EN_EMISION';
            document.getElementById('anime-tipo').value = 'TV';
            document.getElementById('anime-episodios').value = 12;
            document.getElementById('anime-duracion').value = 24;
            document.getElementById('anime-puntuacion').value = 8;
            document.getElementById('anime-popularidad').value = 0;
            renderizarCheckboxesGeneros([]);
        }
        abrirModal(modal);
    }

    async function abrirEdicionAnime(id) {
        try {
            const detalle = await api('/api/animes/' + id);
            abrirFormularioAnime(detalle);
        } catch (error) {
            toast(mensajeDeError(error, 'No se pudo cargar el anime'), 'error');
        }
    }

    function inicializarFormularioAnime() {
        const modal = document.getElementById('modal-anime');
        const form = document.getElementById('form-anime');
        const mensaje = document.getElementById('anime-mensaje');

        modal.querySelectorAll('[data-cerrar-modal]').forEach(b => b.addEventListener('click', () => cerrarModal(modal)));
        modal.addEventListener('click', evento => {
            if (evento.target === modal) {
                cerrarModal(modal);
            }
        });

        form.addEventListener('submit', async evento => {
            evento.preventDefault();
            ocultarError(mensaje);
            const id = document.getElementById('anime-id').value;
            const numeroOpcional = valor => valor === '' ? null : Number(valor);
            const cuerpo = {
                titulo: document.getElementById('anime-titulo').value.trim(),
                tituloOriginal: document.getElementById('anime-titulo-original').value.trim() || null,
                sinopsis: document.getElementById('anime-sinopsis').value.trim(),
                imagenUrl: document.getElementById('anime-imagen').value.trim() || null,
                bannerUrl: document.getElementById('anime-banner').value.trim() || null,
                anio: Number(document.getElementById('anime-anio').value),
                temporada: document.getElementById('anime-temporada').value,
                estado: document.getElementById('anime-estado').value,
                tipo: document.getElementById('anime-tipo').value,
                episodios: Number(document.getElementById('anime-episodios').value),
                duracionMin: numeroOpcional(document.getElementById('anime-duracion').value),
                puntuacion: numeroOpcional(document.getElementById('anime-puntuacion').value),
                popularidad: numeroOpcional(document.getElementById('anime-popularidad').value),
                estudioNombre: document.getElementById('anime-estudio').value.trim() || null,
                malId: numeroOpcional(document.getElementById('anime-mal').value),
                trailerUrl: document.getElementById('anime-trailer').value.trim() || null,
                generoIds: Array.from(document.querySelectorAll('#anime-generos input:checked')).map(i => Number(i.value))
            };
            if (!cuerpo.titulo || !cuerpo.sinopsis) {
                mostrarError(mensaje, 'El título y la sinopsis son obligatorios.');
                return;
            }
            if (cuerpo.generoIds.length === 0) {
                mostrarError(mensaje, 'Selecciona al menos un género para el anime.');
                return;
            }
            const boton = document.getElementById('btn-guardar-anime');
            boton.disabled = true;
            try {
                if (id) {
                    await api('/api/admin/animes/' + id, { method: 'PUT', body: cuerpo });
                    toast('Anime actualizado correctamente', 'exito');
                } else {
                    await api('/api/admin/animes', { method: 'POST', body: cuerpo });
                    toast('Anime creado correctamente', 'exito');
                }
                cerrarModal(modal);
                await Promise.all([cargarAnimes(), cargarEstadisticas(), cargarGeneros()]);
            } catch (error) {
                if (error.status === 401 || error.status === 403) {
                    toast('Tu sesión ya no tiene permisos de administrador', 'error');
                    window.setTimeout(() => window.location.href = '/index.html', 700);
                    return;
                }
                mostrarError(mensaje, mensajeDeError(error, 'No se pudo guardar el anime'), error.errores);
            } finally {
                boton.disabled = false;
            }
        });

        document.getElementById('tbody-animes').addEventListener('click', async evento => {
            const editar = evento.target.closest('[data-editar-anime]');
            if (editar) {
                await abrirEdicionAnime(editar.dataset.editarAnime);
                return;
            }
            const eliminar = evento.target.closest('[data-eliminar-anime]');
            if (eliminar) {
                const id = eliminar.dataset.eliminarAnime;
                const anime = animes.find(a => String(a.id) === String(id));
                const confirmado = await confirmar(
                    `¿Eliminar "${anime ? anime.titulo : 'este anime'}" del catálogo? También se borrarán sus reseñas, favoritos y entradas en listas de usuarios.`,
                    'Eliminar anime');
                if (!confirmado) {
                    return;
                }
                try {
                    await api('/api/admin/animes/' + id, { method: 'DELETE' });
                    toast('Anime eliminado del catálogo', 'info');
                    await Promise.all([cargarAnimes(), cargarEstadisticas(), cargarGeneros()]);
                } catch (error) {
                    toast(mensajeDeError(error, 'No se pudo eliminar el anime'), 'error');
                }
            }
        });
    }

    /* ---------------------------- Géneros ---------------------------- */

    async function cargarGeneros() {
        try {
            generos = await api('/api/generos');
            renderizarListaGeneros();
        } catch (error) {
            toast(mensajeDeError(error, 'No se pudieron cargar los géneros'), 'error');
        }
    }

    function renderizarListaGeneros() {
        const contenedor = document.getElementById('lista-admin-generos');
        if (generos.length === 0) {
            contenedor.innerHTML = '<p style="color:var(--texto-suave)">Aún no hay géneros registrados.</p>';
            return;
        }
        contenedor.innerHTML = generos.map(g => `
            <div class="genero-fila">
                <span class="genero-muestra" style="background:${escapar(g.color || '#8b5cf6')}33;border:1px solid ${escapar(g.color || '#8b5cf6')}77">${escapar(g.icono || '🏷️')}</span>
                <div class="genero-fila-info">
                    <strong>${escapar(g.nombre)}</strong>
                    <span>${escapar(g.descripcion || 'Sin descripción')} · ${g.totalAnimes} anime(s)</span>
                </div>
                <button type="button" class="boton secundario pequeno" data-editar-genero="${g.id}">Editar</button>
                <button type="button" class="boton peligro pequeno" data-eliminar-genero="${g.id}">Eliminar</button>
            </div>`).join('');
    }

    function limpiarFormularioGenero() {
        document.getElementById('genero-id').value = '';
        document.getElementById('genero-nombre').value = '';
        document.getElementById('genero-descripcion').value = '';
        document.getElementById('genero-color').value = '#8b5cf6';
        document.getElementById('genero-icono').value = '';
        document.getElementById('titulo-form-genero').textContent = 'Nuevo género';
        document.getElementById('btn-guardar-genero').textContent = 'Crear género';
        document.getElementById('btn-cancelar-genero').classList.add('oculto');
        ocultarError(document.getElementById('genero-mensaje'));
    }

    function inicializarGeneros() {
        const form = document.getElementById('form-genero');
        const mensaje = document.getElementById('genero-mensaje');

        form.addEventListener('submit', async evento => {
            evento.preventDefault();
            ocultarError(mensaje);
            const id = document.getElementById('genero-id').value;
            const cuerpo = {
                nombre: document.getElementById('genero-nombre').value.trim(),
                descripcion: document.getElementById('genero-descripcion').value.trim() || null,
                color: document.getElementById('genero-color').value.trim() || null,
                icono: document.getElementById('genero-icono').value.trim() || null
            };
            if (!cuerpo.nombre) {
                mostrarError(mensaje, 'El nombre del género es obligatorio.');
                return;
            }
            if (cuerpo.color && !/^#([0-9a-fA-F]{3}|[0-9a-fA-F]{6})$/.test(cuerpo.color)) {
                mostrarError(mensaje, 'El color debe ser hexadecimal, por ejemplo #8b5cf6.');
                return;
            }
            const boton = document.getElementById('btn-guardar-genero');
            boton.disabled = true;
            try {
                if (id) {
                    await api('/api/admin/generos/' + id, { method: 'PUT', body: cuerpo });
                    toast('Género actualizado', 'exito');
                } else {
                    await api('/api/admin/generos', { method: 'POST', body: cuerpo });
                    toast('Género creado', 'exito');
                }
                limpiarFormularioGenero();
                await Promise.all([cargarGeneros(), cargarEstadisticas()]);
            } catch (error) {
                mostrarError(mensaje, mensajeDeError(error, 'No se pudo guardar el género'), error.errores);
            } finally {
                boton.disabled = false;
            }
        });

        document.getElementById('btn-cancelar-genero').addEventListener('click', limpiarFormularioGenero);

        document.getElementById('lista-admin-generos').addEventListener('click', async evento => {
            const editar = evento.target.closest('[data-editar-genero]');
            if (editar) {
                const genero = generos.find(g => String(g.id) === String(editar.dataset.editarGenero));
                if (!genero) {
                    return;
                }
                document.getElementById('genero-id').value = genero.id;
                document.getElementById('genero-nombre').value = genero.nombre || '';
                document.getElementById('genero-descripcion').value = genero.descripcion || '';
                document.getElementById('genero-color').value = genero.color || '#8b5cf6';
                document.getElementById('genero-icono').value = genero.icono || '';
                document.getElementById('titulo-form-genero').textContent = 'Editar género';
                document.getElementById('btn-guardar-genero').textContent = 'Guardar cambios';
                document.getElementById('btn-cancelar-genero').classList.remove('oculto');
                ocultarError(mensaje);
                document.getElementById('genero-nombre').focus();
                return;
            }
            const eliminar = evento.target.closest('[data-eliminar-genero]');
            if (eliminar) {
                const genero = generos.find(g => String(g.id) === String(eliminar.dataset.eliminarGenero));
                const confirmado = await confirmar(
                    `¿Eliminar el género "${genero ? genero.nombre : ''}"? Solo es posible si no tiene animes asociados.`,
                    'Eliminar género');
                if (!confirmado) {
                    return;
                }
                try {
                    await api('/api/admin/generos/' + eliminar.dataset.eliminarGenero, { method: 'DELETE' });
                    toast('Género eliminado', 'info');
                    await Promise.all([cargarGeneros(), cargarEstadisticas()]);
                } catch (error) {
                    toast(mensajeDeError(error, 'No se pudo eliminar el género'), 'error');
                }
            }
        });
    }

    /* ---------------------------- Usuarios ---------------------------- */

    async function cargarUsuarios() {
        try {
            usuarios = await api('/api/admin/usuarios');
            renderizarUsuarios();
        } catch (error) {
            toast(mensajeDeError(error, 'No se pudieron cargar los usuarios'), 'error');
        }
    }

    function renderizarUsuarios() {
        const cuerpo = document.getElementById('tbody-usuarios');
        cuerpo.innerHTML = usuarios.map(u => {
            const esYo = usuarioActual && u.id === usuarioActual.id;
            return `<tr>
                <td>
                    <strong>${escapar(u.nombre)}</strong> ${esYo ? '<span class="badge cian">Tú</span>' : ''}
                    <div style="color:var(--texto-tenue);font-size:0.76rem">@${escapar(u.username)}</div>
                </td>
                <td>${escapar(u.email)}</td>
                <td>
                    <select data-rol-usuario="${u.id}" aria-label="Rol de ${escapar(u.username)}" ${esYo ? 'disabled' : ''} style="padding:0.4rem;border-radius:8px;background:rgba(5,7,15,0.65);color:var(--texto);border:1px solid var(--borde)">
                        <option value="USER" ${u.rol === 'USER' ? 'selected' : ''}>USER</option>
                        <option value="ADMIN" ${u.rol === 'ADMIN' ? 'selected' : ''}>ADMIN</option>
                    </select>
                </td>
                <td>
                    <label style="display:inline-flex;align-items:center;gap:0.35rem;font-size:0.84rem;color:var(--texto-suave)">
                        <input type="checkbox" data-activo-usuario="${u.id}" ${u.activo ? 'checked' : ''} ${esYo ? 'disabled' : ''} style="accent-color:var(--primario)">
                        ${u.activo ? 'Activo' : 'Inactivo'}
                    </label>
                </td>
                <td style="font-size:0.8rem;color:var(--texto-suave)">${escapar(formatearFecha(u.fechaRegistro))}</td>
                <td>
                    <button type="button" class="boton primario pequeno" data-guardar-usuario="${u.id}" ${esYo ? 'disabled title="No puedes modificar tu propia cuenta"' : ''}>Guardar</button>
                </td>
            </tr>`;
        }).join('');
    }

    function inicializarUsuarios() {
        document.getElementById('tbody-usuarios').addEventListener('click', async evento => {
            const boton = evento.target.closest('[data-guardar-usuario]');
            if (!boton) {
                return;
            }
            const id = boton.dataset.guardarUsuario;
            const rol = document.querySelector(`[data-rol-usuario="${id}"]`).value;
            const activo = document.querySelector(`[data-activo-usuario="${id}"]`).checked;
            boton.disabled = true;
            try {
                await api('/api/admin/usuarios/' + id, { method: 'PUT', body: { rol, activo } });
                toast('Usuario actualizado correctamente', 'exito');
                await Promise.all([cargarUsuarios(), cargarEstadisticas()]);
            } catch (error) {
                toast(mensajeDeError(error, 'No se pudo actualizar el usuario'), 'error');
                boton.disabled = false;
            }
        });
    }

    /* ---------------------------- Reseñas ---------------------------- */

    async function cargarResenas() {
        try {
            resenas = await api('/api/admin/resenas');
            renderizarResenas();
        } catch (error) {
            toast(mensajeDeError(error, 'No se pudieron cargar las reseñas'), 'error');
        }
    }

    function renderizarResenas() {
        const contenedor = document.getElementById('lista-admin-resenas');
        if (resenas.length === 0) {
            contenedor.innerHTML = '<div class="estado-vacio"><span class="icono-vacio" aria-hidden="true">💬</span><h3>No hay reseñas</h3><p>Cuando los usuarios publiquen reseñas, aparecerán aquí para su moderación.</p></div>';
            return;
        }
        contenedor.innerHTML = resenas.map(r => `
            <article class="admin-resena">
                <div>
                    <div style="display:flex;flex-wrap:wrap;gap:0.5rem;align-items:center">
                        <strong>${escapar(r.usuarioNombre)}</strong>
                        <span style="color:var(--texto-tenue);font-size:0.8rem">@${escapar(r.usuarioUsername)}</span>
                        <span class="badge ambar">★ ${r.puntuacion}/10</span>
                        <a href="/anime.html?id=${r.animeId}" target="_blank" rel="noopener" style="font-size:0.82rem">${escapar(r.animeTitulo)}</a>
                        <span style="color:var(--texto-tenue);font-size:0.76rem;margin-left:auto">${escapar(formatearFecha(r.fecha))}</span>
                    </div>
                    <p>${escapar(r.comentario)}</p>
                </div>
                <div>
                    <button type="button" class="boton peligro pequeno" data-eliminar-resena-admin="${r.id}">Eliminar</button>
                </div>
            </article>`).join('');
    }

    function inicializarResenas() {
        document.getElementById('lista-admin-resenas').addEventListener('click', async evento => {
            const boton = evento.target.closest('[data-eliminar-resena-admin]');
            if (!boton) {
                return;
            }
            const confirmado = await confirmar('¿Eliminar esta reseña de forma permanente?', 'Moderar reseña');
            if (!confirmado) {
                return;
            }
            try {
                await api('/api/admin/resenas/' + boton.dataset.eliminarResenaAdmin, { method: 'DELETE' });
                toast('Reseña eliminada', 'info');
                await Promise.all([cargarResenas(), cargarEstadisticas()]);
            } catch (error) {
                toast(mensajeDeError(error, 'No se pudo eliminar la reseña'), 'error');
            }
        });
    }

    /* ---------------------------- Jikan ---------------------------- */

    function inicializarJikan() {
        const form = document.getElementById('form-jikan');
        const estado = document.getElementById('jikan-estado');
        const resultados = document.getElementById('jikan-resultados');
        form.addEventListener('submit', async evento => {
            evento.preventDefault();
            const q = document.getElementById('jikan-q').value.trim();
            if (q.length < 2) {
                estado.textContent = 'Escribe al menos 2 caracteres para consultar.';
                resultados.innerHTML = '';
                return;
            }
            const boton = document.getElementById('btn-jikan');
            boton.disabled = true;
            estado.textContent = 'Consultando Jikan…';
            resultados.innerHTML = '';
            try {
                const respuesta = await api('/api/jikan/buscar?q=' + encodeURIComponent(q) + '&limite=8');
                const fuente = respuesta.fuente === 'jikan' ? 'Jikan (MyAnimeList) en línea' : 'catálogo local de AnimeWorld (respaldo)';
                estado.innerHTML = `Respuesta obtenida desde: <strong>${escapar(fuente)}</strong> · ${respuesta.resultados.length} resultado(s).`;
                if (respuesta.resultados.length === 0) {
                    resultados.innerHTML = '<p style="color:var(--texto-suave)">No se encontraron coincidencias.</p>';
                    return;
                }
                resultados.innerHTML = respuesta.resultados.map(r => `
                    <article class="admin-resena">
                        <div style="display:flex;gap:0.9rem;align-items:flex-start">
                            ${r.imagenUrl ? `<img src="${escapar(r.imagenUrl)}" alt="Portada de ${escapar(r.titulo)}" style="width:58px;border-radius:8px;border:1px solid var(--borde)" loading="lazy">` : ''}
                            <div>
                                <strong>${escapar(r.titulo)}</strong>
                                ${r.tituloIngles ? `<span style="color:var(--texto-tenue);font-size:0.8rem"> · ${escapar(r.tituloIngles)}</span>` : ''}
                                <div style="color:var(--texto-suave);font-size:0.8rem">${escapar(r.anio || '—')} · ${escapar(r.tipo || '—')} · ${r.episodios != null ? r.episodios + ' eps' : '—'} · ★ ${r.puntuacion != null ? Number(r.puntuacion).toFixed(1) : '—'} ${r.malId ? '· MAL #' + r.malId : ''}</div>
                                ${r.generos && r.generos.length ? `<div class="generos-chips" style="margin-top:0.4rem">${r.generos.slice(0, 5).map(g => `<span class="chip-genero-mini">${escapar(g)}</span>`).join('')}</div>` : ''}
                                ${r.sinopsis ? `<p>${escapar(r.sinopsis.slice(0, 220))}${r.sinopsis.length > 220 ? '…' : ''}</p>` : ''}
                            </div>
                        </div>
                    </article>`).join('');
            } catch (error) {
                estado.textContent = 'No se pudo completar la consulta.';
                toast(mensajeDeError(error, 'Error al consultar Jikan'), 'error');
            } finally {
                boton.disabled = false;
            }
        });
    }

    /* ---------------------------- Pestañas e inicio ---------------------------- */

    function inicializarTabs() {
        const tabs = document.getElementById('admin-tabs');
        tabs.addEventListener('click', evento => {
            const boton = evento.target.closest('[data-tab]');
            if (!boton) {
                return;
            }
            const destino = boton.dataset.tab;
            tabs.querySelectorAll('[data-tab]').forEach(t => {
                const activo = t === boton;
                t.classList.toggle('activo', activo);
                t.setAttribute('aria-selected', String(activo));
            });
            document.querySelectorAll('.panel-admin').forEach(panel => {
                panel.classList.toggle('oculto', panel.id !== 'panel-' + destino);
            });
        });
    }

    function mostrarNoAutorizado() {
        document.getElementById('contenido-principal').innerHTML = `
            <div class="contenedor" style="padding:3rem 0">
                <div class="estado-vacio">
                    <span class="icono-vacio" aria-hidden="true">🔐</span>
                    <h3>Acceso restringido</h3>
                    <p>Esta sección requiere una cuenta con rol de administrador. Inicia sesión con <strong>admin</strong> / <code>Admin123!</code> para continuar.</p>
                    <a class="boton primario" href="/login.html?redirigir=%2Fadmin.html">Iniciar sesión como administrador</a>
                </div>
            </div>`;
    }

    (async function iniciar() {
        usuarioActual = await AW.inicializarComun();
        if (!usuarioActual || usuarioActual.rol !== 'ADMIN') {
            mostrarNoAutorizado();
            return;
        }
        inicializarTabs();
        inicializarFormularioAnime();
        inicializarGeneros();
        inicializarUsuarios();
        inicializarResenas();
        inicializarJikan();

        document.getElementById('btn-nuevo-anime').addEventListener('click', () => {
            if (generos.length === 0) {
                toast('Primero crea al menos un género', 'info');
                return;
            }
            abrirFormularioAnime(null);
        });
        document.getElementById('admin-buscar-anime').addEventListener('input', evento => {
            filtroAnimes = evento.target.value;
            renderizarTablaAnimes();
        });
        document.addEventListener('keydown', evento => {
            if (evento.key === 'Escape') {
                const modal = document.getElementById('modal-anime');
                if (modal.classList.contains('abierto')) {
                    cerrarModal(modal);
                }
            }
        });

        try {
            await Promise.all([cargarEstadisticas(), cargarGeneros()]);
            await cargarAnimes();
            await Promise.all([cargarUsuarios(), cargarResenas(), cargarEstadisticas()]);
        } catch (error) {
            toast(mensajeDeError(error, 'No se pudieron cargar todos los datos del panel'), 'error');
        }
    })();
})();
