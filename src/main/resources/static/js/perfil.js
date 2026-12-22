/* AnimeWorld — perfil personal: favoritos, vistos, progreso, reseñas y configuración */
(function () {
    'use strict';
    const AW = window.AnimeWorld;
    const { api, escapar, toast, etiquetaEstadoLista, etiquetaTipo, renderizarTarjetas, estadoVacio, formatearFecha } = AW;

    let usuario = null;
    let favoritos = [];
    let lista = [];
    let resenas = [];

    function numero(valor) {
        return Number(valor || 0).toLocaleString('es-PE');
    }

    function mostrarMensaje(mensaje, errores) {
        const contenedor = document.getElementById('perfil-mensaje');
        if (!contenedor) {
            return;
        }
        const listaErrores = errores && Object.keys(errores).length
            ? `<ul>${Object.values(errores).map(e => `<li>${escapar(e)}</li>`).join('')}</ul>` : '';
        contenedor.innerHTML = `<strong>${escapar(mensaje)}</strong>${listaErrores}`;
        contenedor.classList.remove('oculto');
    }

    function ocultarMensaje() {
        const contenedor = document.getElementById('perfil-mensaje');
        if (contenedor) {
            contenedor.classList.add('oculto');
            contenedor.innerHTML = '';
        }
    }

    function pintarCabecera() {
        const avatar = usuario.avatarUrl || '/img/avatar-default.svg';
        document.getElementById('perfil-avatar-img').src = avatar;
        document.getElementById('perfil-nombre-visible').textContent = usuario.nombre || usuario.username;
        document.getElementById('perfil-username').textContent = `@${usuario.username} · ${usuario.email || ''}`;
        document.getElementById('perfil-bio-visible').textContent = usuario.bio || 'Sin biografía todavía. Cuéntanos qué tipo de anime te gusta.';
        const favoritoPortada = favoritos[0] && (favoritos[0].bannerUrl || favoritos[0].imagenUrl);
        const fondo = document.getElementById('perfil-hero-fondo');
        fondo.style.backgroundImage = `url('${favoritoPortada || '/img/banners/default.svg'}')`;
        document.getElementById('perfil-nombre').value = usuario.nombre || '';
        document.getElementById('perfil-bio').value = usuario.bio || '';
        document.getElementById('perfil-avatar').value = usuario.avatarUrl || '';
    }

    function pintarEstadisticas() {
        const completados = lista.filter(e => e.estado === 'COMPLETADO').length;
        const episodiosVistos = lista.reduce((total, e) => total + Number(e.progreso || 0), 0);
        const misResenas = resenas.filter(r => r.usuarioUsername === usuario.username).length;
        const contenedor = document.getElementById('perfil-stats');
        const item = (icono, valor, etiqueta) => `
            <div class="stat" data-revelar><span class="stat-icono">${icono}</span><span class="stat-numero">${numero(valor)}</span><span class="stat-etiqueta">${etiqueta}</span></div>`;
        contenedor.innerHTML =
            item('♥', favoritos.length, 'Favoritos') +
            item('📚', lista.length, 'En mi lista') +
            item('✅', completados, 'Completados') +
            item('📺', episodiosVistos, 'Episodios vistos') +
            item('💬', misResenas, 'Mis reseñas');
        AW.revelarAlScroll(contenedor);
    }

    function pintarFavoritos() {
        renderizarTarjetas(document.getElementById('perfil-favoritos'), favoritos, {
            titulo: 'Todavía no tienes favoritos',
            mensaje: 'Explora el catálogo y pulsa el corazón de tus animes preferidos.',
            accion: '<a class="boton primario" href="/explorar.html">Explorar catálogo</a>'
        });
    }

    function pintarLista() {
        const contenedor = document.getElementById('perfil-lista');
        if (lista.length === 0) {
            contenedor.innerHTML = estadoVacio('Tu lista está vacía',
                'Agrega animes desde su ficha para registrar tu estado, episodios vistos y puntuación personal.',
                '<a class="boton primario" href="/explorar.html">Explorar catálogo</a>');
            return;
        }
        const iconos = { VIENDO: '▶️', COMPLETADO: '✅', PENDIENTE: '🕒', EN_PAUSA: '⏸️', ABANDONADO: '🚫' };
        contenedor.innerHTML = lista.map(entrada => {
            const anime = entrada.anime || {};
            const maximo = Number(anime.episodios || 0);
            const actual = Number(entrada.progreso || 0);
            const porcentaje = maximo > 0 ? Math.min(100, Math.round((actual / maximo) * 100)) : 0;
            return `<article class="perfil-lista-item" data-revelar>
                <a class="perfil-lista-portada" href="/anime.html?id=${anime.id}">
                    <img src="${escapar(anime.imagenUrl || '/img/portadas/default.svg')}" alt="Portada de ${escapar(anime.titulo)}" loading="lazy" decoding="async">
                </a>
                <div class="perfil-lista-info">
                    <h3><a href="/anime.html?id=${anime.id}">${escapar(anime.titulo || 'Anime')}</a></h3>
                    <div class="tarjeta-lista-meta">
                        <span class="badge">${iconos[entrada.estado] || ''} ${escapar(etiquetaEstadoLista(entrada.estado))}</span>
                        <span>${escapar(etiquetaTipo(anime.tipo))}</span>
                        <span>${escapar(anime.anio || '—')}</span>
                        ${entrada.puntuacionPersonal ? `<span class="badge ambar">Tu nota: ★ ${entrada.puntuacionPersonal}/10</span>` : ''}
                    </div>
                    <div class="tarjeta-lista-progreso">
                        <div class="progreso-texto">
                            <span>Progreso</span>
                            <span>${actual}/${maximo > 0 ? maximo : '—'} episodios · ${porcentaje}%</span>
                        </div>
                        <div class="barra-progreso"><span style="width:${porcentaje}%"></span></div>
                    </div>
                    <div class="perfil-lista-acciones">
                        <a class="boton secundario pequeno" href="/anime.html?id=${anime.id}">Ver ficha</a>
                        <a class="boton ghost pequeno" href="/mi-lista.html">Editar en mi lista</a>
                    </div>
                </div>
            </article>`;
        }).join('');
        AW.revelarAlScroll(contenedor);
    }

    function pintarResenas() {
        const contenedor = document.getElementById('perfil-resenas');
        const propias = resenas.filter(r => r.usuarioUsername === usuario.username);
        if (propias.length === 0) {
            contenedor.innerHTML = estadoVacio('Aún no has escrito reseñas',
                'Entra en la ficha de cualquier anime y comparte tu opinión con la comunidad.',
                '<a class="boton primario" href="/explorar.html">Buscar anime</a>');
            return;
        }
        contenedor.innerHTML = propias.map(r => `
            <article class="resena" data-revelar>
                <div class="resena-cabecera">
                    <span class="avatar-mini">${escapar(AW.iniciales(r.usuarioNombre))}</span>
                    <div>
                        <div class="resena-usuario"><a href="/anime.html?id=${r.animeId}">${escapar(r.animeTitulo)}</a></div>
                        <div class="resena-fecha">${escapar(formatearFecha(r.fecha))}</div>
                    </div>
                    <span class="resena-puntaje">★ ${r.puntuacion}/10</span>
                </div>
                <p class="resena-texto">${escapar(r.comentario)}</p>
                <div class="resena-acciones">
                    <a class="boton secundario pequeno" href="/anime.html?id=${r.animeId}">Ver ficha</a>
                </div>
            </article>`).join('');
        AW.revelarAlScroll(contenedor);
    }

    function activarPanel(nombre) {
        document.querySelectorAll('#perfil-tabs [data-panel]').forEach(boton => {
            const activo = boton.dataset.panel === nombre;
            boton.classList.toggle('activo', activo);
            boton.setAttribute('aria-selected', String(activo));
        });
        document.querySelectorAll('.perfil-panel').forEach(panel => {
            panel.hidden = panel.id !== 'panel-' + nombre;
        });
        const panelActivo = document.getElementById('panel-' + nombre);
        if (panelActivo) {
            AW.revelarAlScroll(panelActivo);
        }
    }

    function enlazarFormulario() {
        const form = document.getElementById('form-perfil');
        form.addEventListener('submit', async evento => {
            evento.preventDefault();
            ocultarMensaje();
            const cuerpo = {
                nombre: document.getElementById('perfil-nombre').value.trim(),
                bio: document.getElementById('perfil-bio').value.trim(),
                avatarUrl: document.getElementById('perfil-avatar').value.trim()
            };
            if (cuerpo.nombre.length < 2) {
                mostrarMensaje('El nombre debe tener al menos 2 caracteres.');
                return;
            }
            const boton = form.querySelector('button[type="submit"]');
            boton.disabled = true;
            try {
                const actualizado = await api('/api/auth/perfil', { method: 'PUT', body: cuerpo });
                usuario = actualizado;
                AW.estado.usuario = actualizado;
                await AW.cargarSesion(true);
                AW.actualizarCabecera();
                pintarCabecera();
                toast('Perfil actualizado correctamente', 'exito');
            } catch (error) {
                if (error.status === 401) {
                    AW.irALogin();
                    return;
                }
                mostrarMensaje(error.message || 'No se pudo actualizar el perfil', error.errores);
            } finally {
                boton.disabled = false;
            }
        });
    }

    async function cargarDatos() {
        try {
            const resultados = await Promise.allSettled([
                api('/api/favoritos'),
                api('/api/lista'),
                api('/api/resenas/recientes')
            ]);
            favoritos = resultados[0].status === 'fulfilled' ? resultados[0].value : [];
            lista = resultados[1].status === 'fulfilled' ? resultados[1].value : [];
            resenas = resultados[2].status === 'fulfilled' ? resultados[2].value : [];
        } catch (error) {
            toast('No se pudieron cargar todos los datos del perfil', 'info');
        }
        pintarCabecera();
        pintarEstadisticas();
        pintarFavoritos();
        pintarLista();
        pintarResenas();
    }

    document.addEventListener('animeworld:favorito', evento => {
        const detalle = evento.detail || {};
        if (detalle.favorito === false) {
            favoritos = favoritos.filter(a => Number(a.id) !== Number(detalle.animeId));
            pintarEstadisticas();
            pintarFavoritos();
        }
    });

    (async function iniciar() {
        usuario = await AW.inicializarComun();
        if (!usuario) {
            AW.irALogin();
            return;
        }
        document.getElementById('perfil-tabs').addEventListener('click', evento => {
            const boton = evento.target.closest('[data-panel]');
            if (boton) {
                activarPanel(boton.dataset.panel);
            }
        });
        document.getElementById('btn-ir-config').addEventListener('click', () => {
            activarPanel('config');
            document.getElementById('perfil-nombre').focus();
        });
        enlazarFormulario();
        pintarCabecera();
        await cargarDatos();
    })();
})();
