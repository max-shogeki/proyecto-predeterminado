/* AnimeWorld — catálogo con búsqueda, filtros, orden y paginación */
(function () {
    'use strict';
    const AW = window.AnimeWorld;
    const { api, escapar, toast, esqueleto, renderizarTarjetas, parametro, estadoVacio } = AW;

    const TAMANO = 12;
    const filtros = {
        q: '',
        genero: '',
        estado: '',
        tipo: '',
        anio: '',
        orden: 'popularidad',
        pagina: 0
    };
    let controlador = null;

    const elementos = {};

    function leerUrl() {
        filtros.q = (parametro('q') || '').trim();
        filtros.genero = parametro('genero') || '';
        filtros.estado = parametro('estado') || '';
        filtros.tipo = parametro('tipo') || '';
        filtros.anio = parametro('anio') || '';
        filtros.orden = parametro('orden') || 'popularidad';
        const pagina = Number(parametro('pagina') || 0);
        filtros.pagina = Number.isInteger(pagina) && pagina >= 0 ? pagina : 0;
    }

    function escribirUrl() {
        const parametros = new URLSearchParams();
        if (filtros.q) parametros.set('q', filtros.q);
        if (filtros.genero) parametros.set('genero', filtros.genero);
        if (filtros.estado) parametros.set('estado', filtros.estado);
        if (filtros.tipo) parametros.set('tipo', filtros.tipo);
        if (filtros.anio) parametros.set('anio', filtros.anio);
        if (filtros.orden && filtros.orden !== 'popularidad') parametros.set('orden', filtros.orden);
        if (filtros.pagina > 0) parametros.set('pagina', String(filtros.pagina));
        const consulta = parametros.toString();
        const nueva = '/explorar.html' + (consulta ? '?' + consulta : '');
        window.history.replaceState(null, '', nueva);
    }

    function volcarFiltrosEnFormulario() {
        elementos.q.value = filtros.q;
        elementos.genero.value = filtros.genero;
        elementos.estado.value = filtros.estado;
        elementos.tipo.value = filtros.tipo;
        elementos.anio.value = filtros.anio;
        elementos.orden.value = filtros.orden;
    }

    function leerFormulario() {
        filtros.q = elementos.q.value.trim();
        filtros.genero = elementos.genero.value;
        filtros.estado = elementos.estado.value;
        filtros.tipo = elementos.tipo.value;
        filtros.anio = elementos.anio.value;
        filtros.orden = elementos.orden.value || 'popularidad';
        filtros.pagina = 0;
    }

    function construirConsulta() {
        const parametros = new URLSearchParams();
        if (filtros.q) parametros.set('q', filtros.q);
        if (filtros.genero) parametros.set('genero', filtros.genero);
        if (filtros.estado) parametros.set('estado', filtros.estado);
        if (filtros.tipo) parametros.set('tipo', filtros.tipo);
        if (filtros.anio) parametros.set('anio', filtros.anio);
        parametros.set('orden', filtros.orden);
        parametros.set('pagina', String(filtros.pagina));
        parametros.set('tamano', String(TAMANO));
        return '/api/animes?' + parametros.toString();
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
        if (controlador) {
            controlador.abort();
        }
        controlador = new AbortController();
        const grid = elementos.grid;
        if (grid.children.length === 0) {
            grid.innerHTML = esqueleto(8, 330);
        }
        elementos.resumen.textContent = 'Buscando en el catálogo…';
        try {
            const pagina = await api(construirConsulta(), { signal: controlador.signal });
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
        filtros.q = '';
        filtros.genero = '';
        filtros.estado = '';
        filtros.tipo = '';
        filtros.anio = '';
        filtros.orden = 'popularidad';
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
                filtrosDisponibles.anios.map(a => `<option value="${a}">${a}</option>`).join('');
        } catch (error) {
            toast('No se pudieron cargar todas las opciones de filtro', 'info');
        }
        volcarFiltrosEnFormulario();
    }

    async function iniciar() {
        elementos.q = document.getElementById('f-q');
        elementos.genero = document.getElementById('f-genero');
        elementos.estado = document.getElementById('f-estado');
        elementos.tipo = document.getElementById('f-tipo');
        elementos.anio = document.getElementById('f-anio');
        elementos.orden = document.getElementById('f-orden');
        elementos.grid = document.getElementById('grid-resultados');
        elementos.resumen = document.getElementById('resumen-resultados');
        elementos.paginacion = document.getElementById('paginacion');
        elementos.formulario = document.getElementById('form-filtros');

        leerUrl();
        AwaitSesion();

        elementos.formulario.addEventListener('submit', evento => {
            evento.preventDefault();
            leerFormulario();
            cargar();
        });

        document.getElementById('btn-limpiar').addEventListener('click', limpiar);

        elementos.paginacion.addEventListener('click', evento => {
            const boton = evento.target.closest('button[data-pagina]');
            if (!boton || boton.disabled) {
                return;
            }
            filtros.pagina = Number(boton.dataset.pagina);
            cargar();
            window.scrollTo({ top: 0, behavior: 'smooth' });
        });

        await cargarOpciones();
        await cargar();
    }

    async function AwaitSesion() {
        await AW.inicializarComun();
    }

    document.addEventListener('DOMContentLoaded', iniciar);
})();
