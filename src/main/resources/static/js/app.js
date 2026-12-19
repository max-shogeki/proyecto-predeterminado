/**
 * Biblio TAPF — interfaz web para las pruebas funcionales.
 * Consume la API REST /libros y /api/prestamos/evaluar.
 */
(function () {
    'use strict';

    let libros = [];
    let librosFiltrados = [];

    const tbody = document.getElementById('cuerpo-libros');
    const totalLibros = document.getElementById('total-libros');
    const buscarInput = document.getElementById('buscar-libro');
    const filtroCategoria = document.getElementById('filtro-categoria');
    const sinResultados = document.getElementById('sin-resultados');
    const estadoDisponibilidad = document.getElementById('estado-disponibilidad');
    const btnDisponibilidad = document.getElementById('btn-disponibilidad');
    const modal = document.getElementById('modal-libro');
    const resultadoPrestamo = document.getElementById('resultado-prestamo');

    function normalizar(texto) {
        return (texto || '')
            .toString()
            .toLowerCase()
            .normalize('NFD')
            .replace(/[\u0300-\u036f]/g, '');
    }

    async function cargarLibros() {
        try {
            const respuesta = await fetch('/libros');
            if (!respuesta.ok) {
                throw new Error('No se pudo cargar el catálogo');
            }
            libros = await respuesta.json();
            librosFiltrados = libros.slice();
            renderizarLibros(librosFiltrados);
            totalLibros.textContent = String(libros.length);
        } catch (error) {
            tbody.innerHTML = '';
            const fila = document.createElement('tr');
            const celda = document.createElement('td');
            celda.colSpan = 5;
            celda.textContent = 'Error al cargar el catálogo: ' + error.message;
            fila.appendChild(celda);
            tbody.appendChild(fila);
        }
    }

    function renderizarLibros(lista) {
        tbody.innerHTML = '';

        lista.forEach(function (libro) {
            const fila = document.createElement('tr');
            fila.className = 'fila-libro';

            const celdas = [
                { clase: 'titulo-libro', valor: libro.titulo },
                { clase: 'autor-libro', valor: libro.autor },
                { clase: 'categoria-libro', valor: libro.categoria },
                { clase: 'anio-libro', valor: libro.anio }
            ];

            celdas.forEach(function (dato) {
                const celda = document.createElement('td');
                celda.className = dato.clase;
                celda.textContent = dato.valor;
                fila.appendChild(celda);
            });

            const celdaAcciones = document.createElement('td');
            const boton = document.createElement('button');
            boton.type = 'button';
            boton.className = 'boton-detalles';
            boton.textContent = 'Detalles';
            boton.setAttribute('aria-label', 'Ver detalles de ' + libro.titulo);
            boton.addEventListener('click', function () {
                abrirDetalle(libro);
            });
            celdaAcciones.appendChild(boton);
            fila.appendChild(celdaAcciones);

            tbody.appendChild(fila);
        });

        sinResultados.hidden = lista.length !== 0;
    }

    function filtrarLibros() {
        const texto = normalizar(buscarInput.value.trim());
        const categoria = filtroCategoria.value;

        librosFiltrados = libros.filter(function (libro) {
            const coincideTexto = texto === ''
                || normalizar(libro.titulo).includes(texto)
                || normalizar(libro.autor).includes(texto)
                || normalizar(libro.categoria).includes(texto);
            const coincideCategoria = categoria === '' || libro.categoria === categoria;
            return coincideTexto && coincideCategoria;
        });

        renderizarLibros(librosFiltrados);
    }

    function abrirDetalle(libro) {
        document.getElementById('detalle-titulo').textContent = libro.titulo;
        document.getElementById('detalle-autor').textContent = libro.autor;
        document.getElementById('detalle-categoria').textContent = libro.categoria;
        document.getElementById('detalle-anio').textContent = libro.anio;
        modal.hidden = false;
    }

    function cerrarDetalle() {
        modal.hidden = true;
    }

    function consultarDisponibilidad() {
        btnDisponibilidad.disabled = true;
        estadoDisponibilidad.hidden = false;
        estadoDisponibilidad.className = 'estado';
        estadoDisponibilidad.textContent = 'Consultando disponibilidad...';

        window.setTimeout(function () {
            estadoDisponibilidad.className = 'estado disponible';
            estadoDisponibilidad.textContent = 'Disponibilidad: 3 títulos con ejemplares';
            btnDisponibilidad.disabled = false;
        }, 900);
    }

    async function evaluarPrestamo(evento) {
        evento.preventDefault();

        const idEstudiante = document.getElementById('estudiante').value;
        const stock = document.getElementById('stock').value;
        const prestamosActivos = document.getElementById('prestamos-activos').value;

        if (idEstudiante === '') {
            mostrarResultado('Seleccione un estudiante.', false);
            return;
        }

        const parametros = new URLSearchParams({
            idEstudiante: idEstudiante,
            stock: stock,
            prestamosActivos: prestamosActivos
        });

        mostrarResultado('Evaluando préstamo...', true);

        try {
            const respuesta = await fetch('/api/prestamos/evaluar?' + parametros.toString());
            const texto = await respuesta.text();
            mostrarResultado(texto || (respuesta.ok ? 'Préstamo autorizado' : 'Préstamo denegado'), respuesta.ok);
        } catch (error) {
            mostrarResultado('Error al evaluar el préstamo: ' + error.message, false);
        }
    }

    function mostrarResultado(texto, exito) {
        resultadoPrestamo.hidden = false;
        resultadoPrestamo.textContent = texto;
        resultadoPrestamo.className = 'resultado ' + (exito ? 'exito' : 'error');
    }

    function limpiarFiltros() {
        buscarInput.value = '';
        filtroCategoria.value = '';
        librosFiltrados = libros.slice();
        renderizarLibros(librosFiltrados);
        estadoDisponibilidad.hidden = true;
    }

    function marcarNavegacion(evento) {
        document.querySelectorAll('.nav-link').forEach(function (enlace) {
            enlace.classList.remove('activo');
            enlace.removeAttribute('aria-current');
        });
        evento.currentTarget.classList.add('activo');
        evento.currentTarget.setAttribute('aria-current', 'page');
    }

    document.getElementById('btn-buscar').addEventListener('click', filtrarLibros);
    document.getElementById('btn-limpiar').addEventListener('click', limpiarFiltros);
    document.getElementById('btn-disponibilidad').addEventListener('click', consultarDisponibilidad);
    document.getElementById('btn-ir-catalogo').addEventListener('click', function () {
        document.querySelectorAll('.nav-link').forEach(function (enlace) {
            enlace.classList.remove('activo');
            enlace.removeAttribute('aria-current');
        });
        document.getElementById('seccion-catalogo').scrollIntoView({ behavior: 'smooth' });
        var enlaceCatalogo = document.getElementById('nav-catalogo');
        enlaceCatalogo.classList.add('activo');
        enlaceCatalogo.setAttribute('aria-current', 'page');
    });

    document.getElementById('cerrar-modal').addEventListener('click', cerrarDetalle);
    document.getElementById('btn-cerrar-detalle').addEventListener('click', cerrarDetalle);
    modal.addEventListener('click', function (evento) {
        if (evento.target === modal) {
            cerrarDetalle();
        }
    });

    buscarInput.addEventListener('input', filtrarLibros);
    filtroCategoria.addEventListener('change', filtrarLibros);
    document.getElementById('form-prestamo').addEventListener('submit', evaluarPrestamo);
    document.getElementById('form-prestamo').addEventListener('reset', function () {
        resultadoPrestamo.hidden = true;
        resultadoPrestamo.textContent = '';
        resultadoPrestamo.className = 'resultado';
    });

    document.querySelectorAll('.nav-link').forEach(function (enlace) {
        enlace.addEventListener('click', marcarNavegacion);
    });

    cargarLibros();
})();
