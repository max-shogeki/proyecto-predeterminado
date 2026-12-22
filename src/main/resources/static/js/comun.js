/* AnimeWorld — núcleo compartido de la interfaz (API, sesión, CSRF, componentes). */
(function () {
    'use strict';

    const estado = {
        usuario: null,
        sesionCargada: false,
        csrf: null,
        csrfHeader: 'X-XSRF-TOKEN',
        csrfParameter: '_csrf'
    };

    const ETIQUETAS_ESTADO_ANIME = {
        EN_EMISION: 'En emisión',
        FINALIZADO: 'Finalizado',
        PROXIMAMENTE: 'Próximamente'
    };

    const ETIQUETAS_TIPO = {
        TV: 'Serie TV',
        PELICULA: 'Película',
        OVA: 'OVA',
        ONA: 'ONA',
        ESPECIAL: 'Especial'
    };

    const ETIQUETAS_TEMPORADA = {
        INVIERNO: 'Invierno',
        PRIMAVERA: 'Primavera',
        VERANO: 'Verano',
        OTONO: 'Otoño'
    };

    const ETIQUETAS_LISTA = {
        VIENDO: 'Viendo',
        COMPLETADO: 'Completado',
        PENDIENTE: 'Pendiente',
        EN_PAUSA: 'En pausa',
        ABANDONADO: 'Abandonado'
    };

    function escapar(valor) {
        return String(valor == null ? '' : valor)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    function recortar(texto, maximo) {
        const limpio = String(texto == null ? '' : texto).trim();
        if (limpio.length <= maximo) {
            return limpio;
        }
        return limpio.slice(0, maximo - 1).trimEnd() + '…';
    }

    function iniciales(nombre) {
        return String(nombre || '?')
            .trim()
            .split(/\s+/)
            .slice(0, 2)
            .map(parte => parte.charAt(0).toUpperCase())
            .join('') || '?';
    }

    function formatearFecha(iso) {
        if (!iso) {
            return '—';
        }
        try {
            return new Date(iso).toLocaleDateString('es-PE', {
                year: 'numeric',
                month: 'short',
                day: 'numeric'
            });
        } catch (error) {
            return '—';
        }
    }

    function etiquetaEstadoAnime(estadoAnime) {
        return ETIQUETAS_ESTADO_ANIME[estadoAnime] || estadoAnime || '—';
    }

    function etiquetaTipo(tipo) {
        return ETIQUETAS_TIPO[tipo] || tipo || '—';
    }

    function etiquetaTemporada(temporada) {
        return ETIQUETAS_TEMPORADA[temporada] || temporada || '—';
    }

    function etiquetaEstadoLista(estadoLista) {
        return ETIQUETAS_LISTA[estadoLista] || estadoLista || '—';
    }

    function claseEstadoAnime(estadoAnime) {
        if (estadoAnime === 'FINALIZADO') {
            return 'finalizado';
        }
        if (estadoAnime === 'PROXIMAMENTE') {
            return 'proximamente';
        }
        return '';
    }

    function parametro(nombre) {
        return new URLSearchParams(window.location.search).get(nombre);
    }

    async function asegurarCsrf(forzar) {
        if (estado.csrf && !forzar) {
            return estado.csrf;
        }
        const respuesta = await fetch('/api/auth/csrf', {
            credentials: 'same-origin',
            headers: { 'Accept': 'application/json' }
        });
        if (!respuesta.ok) {
            throw new Error('No se pudo preparar la seguridad de la sesión');
        }
        const datos = await respuesta.json();
        estado.csrf = datos;
        estado.csrfHeader = datos.headerName || 'X-XSRF-TOKEN';
        estado.csrfParameter = datos.parameterName || '_csrf';
        return estado.csrf;
    }

    async function api(ruta, opciones) {
        const config = Object.assign({}, opciones || {});
        const metodo = (config.method || 'GET').toUpperCase();
        const cabeceras = Object.assign({ 'Accept': 'application/json' }, config.headers || {});
        let cuerpo = config.body;

        if (cuerpo != null && typeof cuerpo === 'object' && !(cuerpo instanceof FormData)) {
            cabeceras['Content-Type'] = 'application/json';
            cuerpo = JSON.stringify(cuerpo);
        }

        if (metodo !== 'GET' && metodo !== 'HEAD' && metodo !== 'OPTIONS') {
            const csrf = await asegurarCsrf(false);
            cabeceras[estado.csrfHeader || csrf.headerName || 'X-XSRF-TOKEN'] = csrf.token;
        }

        const respuesta = await fetch(ruta, {
            method: metodo,
            headers: cabeceras,
            body: cuerpo,
            credentials: 'same-origin',
            signal: config.signal
        });

        const texto = await respuesta.text();
        let datos = null;
        if (texto) {
            try {
                datos = JSON.parse(texto);
            } catch (error) {
                datos = { mensaje: texto };
            }
        }

        if (!respuesta.ok) {
            const error = new Error((datos && datos.mensaje) || ('Error ' + respuesta.status));
            error.status = respuesta.status;
            error.errores = datos && datos.errores ? datos.errores : null;
            throw error;
        }
        return datos;
    }

    async function cargarSesion(forzar) {
        if (estado.sesionCargada && !forzar) {
            return estado.usuario;
        }
        try {
            const respuesta = await fetch('/api/auth/me', {
                credentials: 'same-origin',
                headers: { 'Accept': 'application/json' }
            });
            if (respuesta.ok) {
                const datos = await respuesta.json();
                estado.usuario = datos && datos.autenticado ? datos.usuario : null;
            } else {
                estado.usuario = null;
            }
        } catch (error) {
            estado.usuario = null;
        }
        estado.sesionCargada = true;
        return estado.usuario;
    }

    function actualizarCabecera() {
        const pagina = document.body.dataset.pagina || '';
        document.querySelectorAll('.nav-link').forEach(enlace => {
            const activa = enlace.dataset.nav === pagina;
            enlace.classList.toggle('activo', activa);
            if (activa) {
                enlace.setAttribute('aria-current', 'page');
            } else {
                enlace.removeAttribute('aria-current');
            }
        });

        const enlaceAdmin = document.getElementById('nav-admin');
        if (enlaceAdmin) {
            enlaceAdmin.hidden = !(estado.usuario && estado.usuario.rol === 'ADMIN');
        }

        const zona = document.getElementById('zona-usuario');
        if (!zona) {
            return;
        }
        const actual = encodeURIComponent(window.location.pathname + window.location.search);
        if (estado.usuario) {
            const usuario = estado.usuario;
            zona.innerHTML = `
                <a class="usuario-chip" href="/mi-lista.html" title="Ir a mi lista">
                    <span class="avatar-mini">${escapar(iniciales(usuario.nombre))}</span>
                    <span>${escapar(usuario.nombre)}</span>
                </a>
                <button type="button" class="boton ghost pequeno" id="btn-salir">Salir</button>`;
            const btnSalir = document.getElementById('btn-salir');
            if (btnSalir) {
                btnSalir.addEventListener('click', cerrarSesion);
            }
        } else {
            zona.innerHTML = `
                <a class="boton ghost pequeno" href="/login.html?redirigir=${actual}">Iniciar sesión</a>
                <a class="boton primario pequeno" href="/registro.html">Crear cuenta</a>`;
        }
    }

    async function cerrarSesion() {
        try {
            await api('/api/auth/logout', { method: 'POST' });
        } catch (error) {
            /* La sesión local se limpia aunque el servidor ya la haya expirado. */
        }
        estado.usuario = null;
        estado.sesionCargada = true;
        estado.csrf = null;
        toast('Sesión cerrada. ¡Hasta pronto!', 'info');
        window.setTimeout(() => {
            window.location.href = '/index.html';
        }, 350);
    }

    function inicializarMenu() {
        const boton = document.getElementById('btn-menu');
        const menu = document.getElementById('menu-principal');
        const cabecera = document.getElementById('cabecera');
        if (boton && menu) {
            boton.addEventListener('click', () => {
                const abierto = menu.classList.toggle('abierto');
                boton.setAttribute('aria-expanded', String(abierto));
                boton.setAttribute('aria-label', abierto ? 'Cerrar menú' : 'Abrir menú');
            });
            menu.addEventListener('click', evento => {
                if (evento.target.closest('a')) {
                    menu.classList.remove('abierto');
                    boton.setAttribute('aria-expanded', 'false');
                }
            });
            document.addEventListener('click', evento => {
                if (!menu.contains(evento.target) && !boton.contains(evento.target)) {
                    menu.classList.remove('abierto');
                    boton.setAttribute('aria-expanded', 'false');
                }
            });
        }
        if (cabecera) {
            const revisarScroll = () => cabecera.classList.toggle('con-sombra', window.scrollY > 8);
            revisarScroll();
            window.addEventListener('scroll', revisarScroll, { passive: true });
        }
    }

    function toast(mensaje, tipo, duracion) {
        const clase = tipo === 'exito' || tipo === 'error' || tipo === 'info' ? tipo : 'info';
        let contenedor = document.getElementById('toasts');
        if (!contenedor) {
            contenedor = document.createElement('div');
            contenedor.id = 'toasts';
            contenedor.className = 'toast-contenedor';
            contenedor.setAttribute('aria-live', 'polite');
            contenedor.setAttribute('aria-atomic', 'false');
            document.body.appendChild(contenedor);
        }
        const iconos = { exito: '✓', error: '✕', info: 'ℹ' };
        const elemento = document.createElement('div');
        elemento.className = 'toast ' + clase;
        elemento.setAttribute('role', 'status');
        elemento.innerHTML = `<span aria-hidden="true">${iconos[clase]}</span><span>${escapar(mensaje)}</span>`;
        contenedor.appendChild(elemento);
        window.setTimeout(() => {
            elemento.classList.add('saliendo');
            window.setTimeout(() => elemento.remove(), 220);
        }, duracion || 3600);
    }

    function esqueleto(cantidad, alto) {
        const piezas = [];
        for (let i = 0; i < (cantidad || 6); i++) {
            const estilo = alto ? ` style="min-height:${alto}px"` : '';
            piezas.push(`<div class="esqueleto"${estilo}></div>`);
        }
        return piezas.join('');
    }

    function estadoVacio(titulo, mensaje, accionHtml) {
        return `<div class="estado-vacio" style="grid-column:1/-1">
            <span class="icono-vacio" aria-hidden="true">🔎</span>
            <h3>${escapar(titulo)}</h3>
            <p>${escapar(mensaje)}</p>
            ${accionHtml || ''}
        </div>`;
    }

    function tarjetaAnime(anime, opciones) {
        const config = opciones || {};
        const favorito = Boolean(anime.favorito);
        const anio = anime.anio || '—';
        const episodios = anime.episodios != null ? anime.episodios : '—';
        const etiquetaEps = anime.tipo === 'PELICULA' ? 'película' : 'eps';
        const generos = (anime.generos || []).slice(0, 3)
            .map(g => `<span class="chip-genero-mini">${escapar(g)}</span>`).join('');
        const estudio = anime.estudio ? `<span>${escapar(anime.estudio)}</span>` : '';

        let progreso = '';
        if (config.mostrarProgreso !== false && anime.estadoLista) {
            const maximo = Number(anime.episodios || 0);
            const actual = Number(anime.progreso || 0);
            const porcentaje = maximo > 0 ? Math.min(100, Math.round((actual / maximo) * 100)) : 0;
            progreso = `<div class="progreso-lista">
                <div class="progreso-texto">
                    <span>${escapar(etiquetaEstadoLista(anime.estadoLista))}</span>
                    <span>${actual}/${maximo > 0 ? maximo : '—'}</span>
                </div>
                <div class="barra-progreso"><span style="width:${porcentaje}%"></span></div>
            </div>`;
        }

        const accionFavorito = config.sinFavorito ? '' : `
            <button class="btn-favorito" type="button" data-favorito-id="${anime.id}"
                    aria-pressed="${favorito}" aria-label="${favorito ? 'Quitar de favoritos' : 'Agregar a favoritos'}"
                    title="${favorito ? 'Quitar de favoritos' : 'Agregar a favoritos'}">♥</button>`;

        return `<article class="tarjeta-anime" data-anime-id="${anime.id}" data-revelar>
            <div class="portada-wrap">
                <img src="${escapar(anime.imagenUrl || '/img/portadas/default.svg')}"
                     alt="Portada de ${escapar(anime.titulo)}" loading="lazy" decoding="async">
                <span class="puntaje" title="Puntuación del catálogo">★ ${Number(anime.puntuacion || 0).toFixed(1)}</span>
                ${accionFavorito}
                <span class="badge-estado ${claseEstadoAnime(anime.estado)}">${escapar(etiquetaEstadoAnime(anime.estado))}</span>
                <span class="badge-tipo">${escapar(etiquetaTipo(anime.tipo))}</span>
                <a class="tarjeta-ver" href="/anime.html?id=${anime.id}">Ver detalles <span aria-hidden="true">→</span></a>
            </div>
            <div class="tarjeta-cuerpo">
                <h3 class="tarjeta-titulo"><a href="/anime.html?id=${anime.id}">${escapar(anime.titulo)}</a></h3>
                <p class="tarjeta-meta">
                    <span>${escapar(anio)}</span>
                    <span>${escapar(episodios)} ${etiquetaEps}</span>
                    ${estudio}
                </p>
                <div class="generos-chips">${generos}</div>
                ${progreso}
            </div>
        </article>`;
    }

    function renderizarTarjetas(contenedor, animes, mensajeVacio) {
        if (!contenedor) {
            return;
        }
        if (!animes || animes.length === 0) {
            contenedor.innerHTML = estadoVacio(
                (mensajeVacio && mensajeVacio.titulo) || 'Sin resultados',
                (mensajeVacio && mensajeVacio.mensaje) || 'Prueba con otros filtros o explora el catálogo completo.',
                (mensajeVacio && mensajeVacio.accion) || '<a class="boton primario" href="/explorar.html">Explorar catálogo</a>');
            return;
        }
        contenedor.innerHTML = animes.map(anime => tarjetaAnime(anime)).join('');
        revelarAlScroll(contenedor);
    }

    function sincronizarBotonesFavorito(animeId, favorito) {
        document.querySelectorAll(`[data-favorito-id="${animeId}"]`).forEach(boton => {
            boton.setAttribute('aria-pressed', String(favorito));
            const etiqueta = favorito ? 'Quitar de favoritos' : 'Agregar a favoritos';
            boton.setAttribute('aria-label', etiqueta);
            boton.setAttribute('title', etiqueta);
            const texto = boton.querySelector('.texto-favorito');
            if (texto) {
                texto.textContent = favorito ? 'En favoritos' : 'Agregar a favoritos';
            }
        });
    }

    function irALogin() {
        const actual = encodeURIComponent(window.location.pathname + window.location.search);
        window.location.href = '/login.html?redirigir=' + actual;
    }

    document.addEventListener('click', async evento => {
        const boton = evento.target.closest('[data-favorito-id]');
        if (!boton) {
            return;
        }
        evento.preventDefault();
        if (!estado.usuario) {
            toast('Inicia sesión para guardar tus favoritos', 'info');
            window.setTimeout(irALogin, 450);
            return;
        }
        const animeId = boton.dataset.favoritoId;
        if (boton.dataset.procesando === '1') {
            return;
        }
        boton.dataset.procesando = '1';
        boton.disabled = true;
        try {
            const resultado = await api('/api/favoritos/' + animeId, { method: 'POST' });
            sincronizarBotonesFavorito(animeId, resultado.favorito);
            toast(resultado.favorito ? 'Agregado a tus favoritos' : 'Quitado de tus favoritos', 'exito');
            document.dispatchEvent(new CustomEvent('animeworld:favorito', {
                detail: { animeId: Number(animeId), favorito: resultado.favorito, totalFavoritos: resultado.totalFavoritos }
            }));
        } catch (error) {
            if (error.status === 401) {
                toast('Tu sesión expiró. Inicia sesión nuevamente.', 'info');
                window.setTimeout(irALogin, 500);
            } else {
                toast(error.message || 'No se pudo actualizar el favorito', 'error');
            }
        } finally {
            boton.disabled = false;
            delete boton.dataset.procesando;
        }
    });

    function abrirModal(modal) {
        if (!modal) {
            return;
        }
        modal.classList.add('abierto');
        modal.removeAttribute('aria-hidden');
        document.body.style.overflow = 'hidden';
        const enfocable = modal.querySelector('input, select, textarea, button');
        if (enfocable) {
            window.setTimeout(() => enfocable.focus(), 40);
        }
    }

    function cerrarModal(modal) {
        if (!modal) {
            return;
        }
        modal.classList.remove('abierto');
        modal.setAttribute('aria-hidden', 'true');
        document.body.style.overflow = '';
    }

    function confirmar(mensaje, titulo) {
        return new Promise(resolver => {
            const overlay = document.createElement('div');
            overlay.className = 'modal abierto';
            overlay.innerHTML = `<div class="modal-contenido modal-pequeno" role="dialog" aria-modal="true" aria-labelledby="titulo-confirmar">
                <div class="modal-cabecera"><h2 id="titulo-confirmar">${escapar(titulo || 'Confirmar acción')}</h2></div>
                <p style="color:var(--texto-suave);margin:0">${escapar(mensaje)}</p>
                <div class="modal-acciones">
                    <button type="button" class="boton secundario" data-confirmar="no">Cancelar</button>
                    <button type="button" class="boton peligro" data-confirmar="si">Sí, continuar</button>
                </div>
            </div>`;
            document.body.appendChild(overlay);

            function terminar(valor) {
                overlay.remove();
                document.removeEventListener('keydown', alPulsarTecla);
                resolver(valor);
            }
            function alPulsarTecla(evento) {
                if (evento.key === 'Escape') {
                    terminar(false);
                }
            }
            overlay.addEventListener('click', evento => {
                if (evento.target === overlay) {
                    terminar(false);
                    return;
                }
                const opcion = evento.target.closest('[data-confirmar]');
                if (opcion) {
                    terminar(opcion.dataset.confirmar === 'si');
                }
            });
            document.addEventListener('keydown', alPulsarTecla);
            const botonSi = overlay.querySelector('[data-confirmar="si"]');
            if (botonSi) {
                botonSi.focus();
            }
        });
    }

    function preferenciaMovimientoReducido() {
        return window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    }

    function revelarAlScroll(raiz) {
        const ambito = raiz || document;
        const elementos = Array.from(ambito.querySelectorAll('[data-revelar]:not(.revelado)'));
        if (elementos.length === 0) {
            return;
        }
        if (preferenciaMovimientoReducido() || typeof IntersectionObserver === 'undefined') {
            elementos.forEach(el => el.classList.add('revelado'));
            return;
        }
        if (!estado.observadorRevelado) {
            estado.observadorRevelado = new IntersectionObserver(entradas => {
                entradas.forEach(entrada => {
                    if (entrada.isIntersecting) {
                        entrada.target.classList.add('revelado');
                        estado.observadorRevelado.unobserve(entrada.target);
                    }
                });
            }, { rootMargin: '0px 0px -8% 0px', threshold: 0.08 });
        }
        elementos.forEach(el => estado.observadorRevelado.observe(el));
    }

    function iniciarParticulas() {
        if (document.getElementById('aw-particulas') || preferenciaMovimientoReducido()) {
            return;
        }
        const lienzo = document.createElement('canvas');
        lienzo.id = 'aw-particulas';
        lienzo.setAttribute('aria-hidden', 'true');
        document.body.prepend(lienzo);
        const ctx = lienzo.getContext('2d');
        if (!ctx) {
            return;
        }
        let ancho = 0;
        let alto = 0;
        const particulas = [];
        const colores = ['139, 92, 246', '34, 211, 238', '244, 114, 182'];
        function redimensionar() {
            ancho = lienzo.width = window.innerWidth;
            alto = lienzo.height = window.innerHeight;
        }
        function crear() {
            const total = Math.min(42, Math.max(18, Math.round(ancho / 42)));
            particulas.length = 0;
            for (let i = 0; i < total; i++) {
                particulas.push({
                    x: Math.random() * ancho,
                    y: Math.random() * alto,
                    r: 0.6 + Math.random() * 1.7,
                    vx: (Math.random() - 0.5) * 0.18,
                    vy: -0.08 - Math.random() * 0.22,
                    color: colores[i % colores.length],
                    alfa: 0.18 + Math.random() * 0.35,
                    fase: Math.random() * Math.PI * 2
                });
            }
        }
        function pintar(tiempo) {
            ctx.clearRect(0, 0, ancho, alto);
            for (const p of particulas) {
                p.x += p.vx;
                p.y += p.vy;
                if (p.y < -10) { p.y = alto + 10; p.x = Math.random() * ancho; }
                if (p.x < -10) p.x = ancho + 10;
                if (p.x > ancho + 10) p.x = -10;
                const brillo = p.alfa * (0.7 + 0.3 * Math.sin(tiempo / 1400 + p.fase));
                ctx.beginPath();
                ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2);
                ctx.fillStyle = `rgba(${p.color}, ${brillo.toFixed(3)})`;
                ctx.fill();
            }
            if (!document.hidden) {
                window.requestAnimationFrame(pintar);
            }
        }
        redimensionar();
        crear();
        let temporizador = null;
        window.addEventListener('resize', () => {
            window.clearTimeout(temporizador);
            temporizador = window.setTimeout(() => { redimensionar(); crear(); }, 180);
        });
        document.addEventListener('visibilitychange', () => {
            if (!document.hidden) {
                window.requestAnimationFrame(pintar);
            }
        });
        window.requestAnimationFrame(pintar);
    }

    async function inicializarComun() {
        await cargarSesion(false);
        actualizarCabecera();
        inicializarMenu();
        iniciarParticulas();
        revelarAlScroll(document);
        return estado.usuario;
    }

    window.AnimeWorld = {
        estado,
        api,
        asegurarCsrf,
        cargarSesion,
        actualizarCabecera,
        inicializarComun,
        cerrarSesion,
        toast,
        escapar,
        recortar,
        iniciales,
        formatearFecha,
        etiquetaEstadoAnime,
        etiquetaTipo,
        etiquetaTemporada,
        etiquetaEstadoLista,
        claseEstadoAnime,
        parametro,
        esqueleto,
        estadoVacio,
        tarjetaAnime,
        renderizarTarjetas,
        sincronizarBotonesFavorito,
        abrirModal,
        cerrarModal,
        confirmar,
        irALogin,
        preferenciaMovimientoReducido,
        revelarAlScroll,
        iniciarParticulas
    };
})();
