/* AnimeWorld — catálogo con búsqueda en tiempo real, filtros combinables, orden y paginación */
(function () {
    'use strict';
    const AW = window.AnimeWorld;
    const { api, escapar, toast, esqueleto, renderizarTarjetas, parametro, estadoVacio } = AW;

    const TAMANO = 12;
    const filtros = {
        q: '',
        genero: '',
        anio: '',
        temporada: '',
        estado: '',
        tipo: '',
        estudio: '',
        puntuacionMin: '',
        popularidadMin: '',
        orden: 'popularidad',
        pagina: 0
    };
    let controlador = null;
    let temporizadorBusqueda = null;

    const elementos = {};

    const CAMPOS = [
        ['q', 'f-q'], ['genero', 'f-genero'], ['anio', 'f-anio'], ['temporada', 'f-temporada'],
        ['estado', 'f-estado'], ['tipo', 'f-tipo'], ['estudio', 'f-estudio'],
        ['puntuacionMin', 'f-puntuacion'], ['popularidadMin', 'f-popularidad'], ['orden', 'f-orden']
    ];

    function leerUrl() {
        CAMPOS.forEach(([clave, id]) => {
            filtros[clave] = parametro(clave) || '';
        });
        filtros.q = filtros.q.trim();
        filtros.orden = filtros.orden || 'popularidad';
        const pagina = Number(parametro('pagina') || 0);
        filtros.pagina = Number.isInteger(pagina) && pagina >= 0 ? pagina : 0;
    }

    function escribirUrl() {
        const parametros = new URLSearchParams();
        CAMPOS.forEach(([clave]) => {
            const valor = filtros[clave];
            if (!valor) {
                return;
            }
            if (clave === 'orden' && valor === 'popularidad') {
                return;
            }
            parametros.set(clave, valor);
        });
        if (filtros.pagina > 0) {
            parametros.set('pagina', String(filtros.pagina));
        }
        const consulta = parametros.toString();
        window.history.replaceState(null, '', '/explorar.html' + (consulta ? '?' + consulta : ''));
    }

    function volcarFiltrosEnFormulario() {
        CAMPOS.forEach(([clave, id]) => {
            if (elementos[clave]) {
                elementos[clave].value = filtros[clave];
            }
        });
    }

    function leerFormulario() {
        CAMPOS.forEach(([clave]) => {
            if (elementos[clave]) {
                filtros[clave] = String(elementos[clave].value || '').trim();
            }
        });
        filtros.orden = filtros.orden || 'popularidad';
        filtros.pagina = 0;
    }

    function construirConsulta() {
        const parametros = new URLSearchParams();
        CAMPOS.forEach(([clave]) => {
            const valor = filtros[clave];
            if (!valor) {
                return;
            }
            if (clave === 'orden' && valor === 'popularidad') {
                return;
            }
            parametros.set(clave, valor);
        });
        parametros.set('orden', filtros.orden || 'popularidad');
        parametros.set('pagina', String(filtros.pagina));
        parametros.set('tamano', String(TAMANO));
        return '/api/animes?' + parametros.toString();
    }

    function renderizarActivos() {
        const contenedor = document.getElementById('filtros-activos');
        if (!contenedor) {
            return;
        }
        const chips = [];
        CAMPOS.forEach(([clave, id]) => {
            if (clave === 'orden' || !filtros[clave]) {
                return;
            }
            const elemento = elementos[clave];
            let etiqueta = filtros[clave];
            if (elemento && elemento.tagName === 'SELECT' && elemento.selectedOptions[0]) {
                etiqueta = elemento.selectedOptions[0].textContent;
            }
            chips.push(`<button type="button" class="chip-filtro" data-quitar-filtro="${clave}" title="Quitar filtro">
                ${escapar(etiqueta)} <span aria-hidden="true">✕</span><span class="sr-only">Quitar filtro</span>
            </button>`);
        });
        contenedor.innerHTML = chips.length
            ? `<span class="filtros-activos-etiqueta">Filtros activos:</span>${chips.join('')}`
            : '';
    }

    function renderizarPaginacion(pagina) {
        const contenedor = elementos.paginacion;
        if (!pagina || pagina.totalPaginas <= 1) {
            contenedor.innerHTML = '';
            return;
        }
        const actual = pagina.pagina;
        const total = pagina.totalPaginas;
        const botones = [];
        botones.push(`<button type="button" data-pagina="${actual - 1}" ${pagina.primera ? 'disabled' : ''} aria-label="Página anterior">← Anterior</button>`);

        const inicio = Math.max(0, actual - 2);
        const fin = Math.min(total - 1, actual + 2);
        if (inicio > 0) {
            botones.push(`<button type="button" data-pagina="0">1</button>`);
            if (inicio > 1) botones.push('<span style="color:var(--texto-tenue)">…</span>');
        }
        for (let i = inicio; i <= fin; i++) {
            botones.push(`<button type="button" data-pagina="${i}" class="${i === actual ? 'actual' : ''}" ${i === actual ? 'aria-current="page"' : ''}>${i + 1}</button>`);
        }
        if (fin < total - 1) {
            if (fin < total - 2) botones.push('<span style="color:var(--texto-tenue)">…</span>');
            botones.push(`<button type="button" data-pagina="${total - 1}">${total}</button>`);
        }
        botones.push(`<button type="button" data-pagina="${actual + 1}" ${pagina.ultima ? 'disabled' : ''} aria-label="Página siguiente">Siguiente →</button>`);
        contenedor.innerHTML = botones.join('');
    }

    function resumen(pagina) {
        const total = pagina.totalElementos || 0;
        if (total === 0) {
            return 'Sin coincidencias';
        }
        const desde = pagina.pagina * pagina.tamano + 1;
        const hasta = Math.min(total, desde + pagina.contenido.length - 1);
        const sufijo = total === 1 ? 'anime encontrado' : 'animes encontrados';
        return `Mostrando <strong>${desde}–${hasta}</strong> de <strong>${total}</strong> ${sufijo}`;
    }

    async function cargar() {
        escribirUrl();
        renderizarActivos();
        if (controlador) {
            controlador.abort();
        }
        controlador = new AbortController();
        const grid = elementos.grid;
        if (grid.children.length === 0) {
            grid.innerHTML = esqueleto(8, 330);
        } else {
            grid.classList.add('resultados-actualizando');
        }
        elementos.resumen.textContent = 'Buscando en el catálogo…';
        try {
            const pagina = await api(construirConsulta(), { signal: controlador.signal });
            grid.classList.remove('resultados-actualizando');
            elementos.resumen.innerHTML = resumen(pagina);
            renderizarTarjetas(grid, pagina.contenido, {
                titulo: 'No encontramos animes con esos filtros',
                mensaje: 'Prueba con otras palabras clave o restablece los filtros para ver todo el catálogo.',
                accion: '<button type="button" class="boton primario" id="btn-vacio-limpiar">Limpiar filtros</button>'
            });
            const vacio = document.getElementById('btn-vacio-limpiar');
            if (vacio) {
                vacio.addEventListener('click', limpiar);
            }
            renderizarPaginacion(pagina);
        } catch (error) {
            if (error.name === 'AbortError') {
                return;
            }
            grid.classList.remove('resultados-actualizando');
            elementos.resumen.textContent = 'No se pudo cargar el catálogo';
            grid.innerHTML = estadoVacio('Error de conexión', error.message || 'Inténtalo de nuevo en unos segundos.',
                '<button type="button" class="boton primario" id="btn-reintentar">Reintentar</button>');
            const reintentar = document.getElementById('btn-reintentar');
            if (reintentar) {
                reintentar.addEventListener('click', cargar);
            }
            toast(error.message || 'No se pudo cargar el catálogo', 'error');
        }
    }

    function limpiar() {
        CAMPOS.forEach(([clave]) => {
            filtros[clave] = clave === 'orden' ? 'popularidad' : '';
        });
        filtros.pagina = 0;
        volcarFiltrosEnFormulario();
        cargar();
    }

    function quitarFiltro(clave) {
        if (!(clave in filtros)) {
            return;
        }
        filtros[clave] = clave === 'orden' ? 'popularidad' : '';
        filtros.pagina = 0;
        volcarFiltrosEnFormulario();
        cargar();
    }

    async function cargarOpciones() {
        try {
            const [generos, filtrosDisponibles] = await Promise.all([
                api('/api/generos'),
                api('/api/animes/filtros')
            ]);
            elementos.genero.innerHTML = '<option value="">Todos los géneros</option>' +
                generos.map(g => `<option value="${g.id}">${escapar(g.nombre)} (${g.totalAnimes})</option>`).join('');
            elementos.anio.innerHTML = '<option value="">Cualquier año</option>' +
                (filtrosDisponibles.anios || []).map(a => `<option value="${a}">${a}</option>`).join('');
            elementos.estudio.innerHTML = '<option value="">Cualquier estudio</option>' +
                (filtrosDisponibles.estudios || []).map(e => `<option value="${e.id}">${escapar(e.nombre)}</option>`).join('');
            if (filtrosDisponibles.temporadas && filtrosDisponibles.temporadas.length) {
                elementos.temporada.innerHTML = '<option value="">Cualquier temporada</option>' +
                    filtrosDisponibles.temporadas.map(t => `<option value="${t}">${escapar(AW.etiquetaTemporada(t))}</option>`).join('');
            }
        } catch (error) {
            toast('No se pudieron cargar todas las opciones de filtro', 'info');
        }
        volcarFiltrosEnFormulario();
    }

    function programarBusqueda() {
        window.clearTimeout(temporizadorBusqueda);
        temporizadorBusqueda = window.setTimeout(() => {
            leerFormulario();
            cargar();
        }, 320);
    }

    async function iniciar() {
        CAMPOS.forEach(([clave, id]) => {
            elementos[clave] = document.getElementById(id);
        });
        elementos.grid = document.getElementById('grid-resultados');
        elementos.resumen = document.getElementById('resumen-resultados');
        elementos.paginacion = document.getElementById('paginacion');
        elementos.formulario = document.getElementById('form-filtros');

        leerUrl();
        await AW.inicializarComun();

        elementos.formulario.addEventListener('submit', evento => {
            evento.preventDefault();
            window.clearTimeout(temporizadorBusqueda);
            leerFormulario();
            cargar();
        });

        elementos.q.addEventListener('input', programarBusqueda);
        CAMPOS.forEach(([clave]) => {
            if (clave === 'q' || !elementos[clave]) {
                return;
            }
            elementos[clave].addEventListener('change', () => {
                window.clearTimeout(temporizadorBusqueda);
                leerFormulario();
                cargar();
            });
        });

        document.getElementById('btn-limpiar').addEventListener('click', limpiar);

        const activos = document.getElementById('filtros-activos');
        if (activos) {
            activos.addEventListener('click', evento => {
                const chip = evento.target.closest('[data-quitar-filtro]');
                if (chip) {
                    quitarFiltro(chip.dataset.quitarFiltro);
                }
            });
        }

        elementos.paginacion.addEventListener('click', evento => {
            const boton = evento.target.closest('button[data-pagina]');
            if (!boton || boton.disabled) {
                return;
            }
            filtros.pagina = Number(boton.dataset.pagina);
            cargar();
            window.scrollTo({ top: 0, behavior: AW.preferenciaMovimientoReducido() ? 'auto' : 'smooth' });
        });

        await cargarOpciones();
        await cargar();
    }

    document.addEventListener('DOMContentLoaded', iniciar);
})();
