/**
 * Biblio TAPF — interfaz web para las pruebas funcionales.
 * Consume la API REST /libros, /api/catalogo/resumen, /api/estudiantes
 * y /api/prestamos/evaluar (+ /evaluar-detalle).
 *
 * Conserva los selectores, textos y flujos usados por la suite Selenium
 * y agrega búsqueda combinada, orden, año, favoritos, tema, ficha ampliada,
 * desglose de reglas de préstamo, atajos de teclado y estados accesibles.
 */
(function () {
    'use strict';

    var CLAVES = {
        favoritos: 'biblio-favoritos',
        tema: 'biblio-tema'
    };
    var MAX_PRESTAMOS = 3;

    var libros = [];
    var librosFiltrados = [];
    var estudiantes = [];
    var resumen = null;
    var libroDestacado = null;
    var libroModal = null;
    var ultimoEnfocado = null;
    var evaluacionActual = 0;

    var filtroSoloDisponibles = false;
    var filtroSoloFavoritos = false;
    var favoritos = leerFavoritos();
    var temporizadorToast = null;

    function porId(id) {
        return document.getElementById(id);
    }

    var tbody = porId('cuerpo-libros');
    var totalLibros = porId('total-libros');
    var buscarInput = porId('buscar-libro');
    var filtroCategoria = porId('filtro-categoria');
    var filtrarAnio = porId('filtro-anio');
    var ordenarLibros = porId('ordenar-libros');
    var sinResultados = porId('sin-resultados');
    var accionesVacio = porId('acciones-vacio');
    var estadoDisponibilidad = porId('estado-disponibilidad');
    var btnDisponibilidad = porId('btn-disponibilidad');
    var btnSoloDisponibles = porId('btn-solo-disponibles');
    var btnSoloFavoritos = porId('btn-solo-favoritos');
    var resumenResultados = porId('resumen-resultados');
    var modal = porId('modal-libro');
    var resultadoPrestamo = porId('resultado-prestamo');
    var detalleEvaluacion = porId('detalle-evaluacion');
    var motivoEvaluacion = porId('motivo-evaluacion');
    var reglasEvaluacion = porId('reglas-evaluacion');
    var estudianteSelect = porId('estudiante');
    var stockInput = porId('stock');
    var prestamosInput = porId('prestamos-activos');
    var infoEstudiante = porId('info-estudiante');
    var btnEvaluar = porId('btn-evaluar');
    var btnTema = porId('btn-tema');
    var iconoTema = porId('icono-tema');
    var textoTema = porId('texto-tema');
    var toast = porId('toast');

    // ------------------------------------------------------------------
    // Utilidades generales
    // ------------------------------------------------------------------
    function normalizar(texto) {
        return (texto || '')
            .toString()
            .toLowerCase()
            .normalize('NFD')
            .replace(/[\u0300-\u036f]/g, '');
    }

    function idLibro(libro) {
        return libro && libro.id !== undefined && libro.id !== null ? Number(libro.id) : 0;
    }

    function textoElemento(id, valor) {
        var elemento = porId(id);
        if (elemento) {
            elemento.textContent = valor === undefined || valor === null || valor === '' ? '—' : String(valor);
        }
    }

    function fetchJson(url) {
        return fetch(url).then(function (respuesta) {
            if (!respuesta.ok) {
                throw new Error('HTTP ' + respuesta.status);
            }
            return respuesta.json();
        });
    }

    function leerFavoritos() {
        try {
            var crudo = window.localStorage.getItem(CLAVES.favoritos);
            var lista = crudo ? JSON.parse(crudo) : [];
            if (!Array.isArray(lista)) {
                return new Set();
            }
            return new Set(lista.map(Number).filter(function (n) {
                return Number.isFinite(n);
            }));
        } catch (error) {
            return new Set();
        }
    }

    function guardarFavoritos() {
        try {
            window.localStorage.setItem(CLAVES.favoritos, JSON.stringify(Array.from(favoritos)));
        } catch (error) {
            /* Almacenamiento no disponible: los favoritos duran la sesión. */
        }
    }

    function esFavorito(libro) {
        return favoritos.has(idLibro(libro));
    }

    function mostrarToast(mensaje) {
        if (!toast) {
            return;
        }
        toast.textContent = mensaje;
        toast.hidden = false;
        toast.classList.add('visible');
        if (temporizadorToast) {
            window.clearTimeout(temporizadorToast);
        }
        temporizadorToast = window.setTimeout(function () {
            toast.classList.remove('visible');
            toast.hidden = true;
        }, 2400);
    }

    function marcarEstadoApi(clase, texto) {
        var insignia = porId('estado-api');
        if (!insignia) {
            return;
        }
        insignia.className = 'insignia-api ' + clase;
        insignia.textContent = texto;
    }

    // ------------------------------------------------------------------
    // Catálogo: carga, filtros, orden y render de la tabla
    // ------------------------------------------------------------------
    function cargarLibros() {
        fetchJson('/libros').then(function (datos) {
            libros = Array.isArray(datos) ? datos : [];
            totalLibros.textContent = String(libros.length);
            prepararOpcionesAnio();
            prepararDestacado();
            filtrarYOrdenar();
            marcarEstadoApi('en-linea', 'API en línea');
        }).catch(function (error) {
            tbody.innerHTML = '';
            var fila = document.createElement('tr');
            var celda = document.createElement('td');
            celda.colSpan = 5;
            celda.textContent = 'Error al cargar el catálogo: ' + error.message;
            fila.appendChild(celda);
            tbody.appendChild(fila);
            sinResultados.hidden = true;
            accionesVacio.hidden = true;
            if (resumenResultados) {
                resumenResultados.textContent = 'No se pudo cargar el catálogo.';
            }
            marcarEstadoApi('error', 'API sin conexión');
        });
    }

    function prepararOpcionesAnio() {
        if (!filtrarAnio) {
            return;
        }
        var seleccionado = filtrarAnio.value;
        var anios = [];
        libros.forEach(function (libro) {
            var anio = String(libro.anio);
            if (anio && anios.indexOf(anio) === -1) {
                anios.push(anio);
            }
        });
        anios.sort(function (a, b) {
            return Number(b) - Number(a);
        });
        filtrarAnio.innerHTML = '';
        var todos = document.createElement('option');
        todos.value = '';
        todos.textContent = 'Todos';
        filtrarAnio.appendChild(todos);
        anios.forEach(function (anio) {
            var opcion = document.createElement('option');
            opcion.value = anio;
            opcion.textContent = anio;
            filtrarAnio.appendChild(opcion);
        });
        filtrarAnio.value = anios.indexOf(seleccionado) !== -1 ? seleccionado : '';
    }

    function prepararDestacado() {
        libroDestacado = libros.find(function (libro) {
            return libro.destacado === true;
        }) || libros[0] || null;

        if (!libroDestacado) {
            textoElemento('titulo-destacado', 'Sin libros registrados');
            textoElemento('destacado-meta', 'El catálogo está vacío.');
            textoElemento('destacado-resumen', '');
            return;
        }

        textoElemento('titulo-destacado', libroDestacado.titulo);
        textoElemento('destacado-meta',
            libroDestacado.autor + ' · ' + libroDestacado.categoria + ' · ' + libroDestacado.anio
            + ' · ' + (libroDestacado.stock !== undefined ? libroDestacado.stock + ' ejemplar(es)' : ''));
        textoElemento('destacado-resumen', libroDestacado.resumen || 'Consulta la ficha para ver más detalles.');
        pintarEtiquetas(porId('destacado-etiquetas'), libroDestacado.etiquetas || []);
        var boton = porId('btn-ver-destacado');
        if (boton) {
            boton.setAttribute('aria-label', 'Ver ficha de ' + libroDestacado.titulo);
        }
    }

    function pintarEtiquetas(contenedor, etiquetas) {
        if (!contenedor) {
            return;
        }
        contenedor.innerHTML = '';
        var lista = Array.isArray(etiquetas) ? etiquetas : [];
        contenedor.hidden = lista.length === 0;
        lista.forEach(function (etiqueta) {
            var chip = document.createElement('span');
            chip.className = 'etiqueta-libro';
            chip.textContent = etiqueta;
            contenedor.appendChild(chip);
        });
    }

    function aplicarFiltros() {
        var texto = normalizar(buscarInput.value.trim());
        var categoria = filtroCategoria.value;
        var anio = filtrarAnio ? filtrarAnio.value : '';
        var orden = ordenarLibros ? ordenarLibros.value : '';

        var lista = libros.filter(function (libro) {
            var etiquetas = Array.isArray(libro.etiquetas) ? libro.etiquetas.join(' ') : '';
            var coincideTexto = texto === ''
                || normalizar(libro.titulo).includes(texto)
                || normalizar(libro.autor).includes(texto)
                || normalizar(libro.categoria).includes(texto)
                || normalizar(etiquetas).includes(texto);
            var coincideCategoria = categoria === '' || libro.categoria === categoria;
            var coincideAnio = anio === '' || String(libro.anio) === anio;
            var coincideDisponible = !filtroSoloDisponibles || Number(libro.stock) > 0;
            var coincideFavorito = !filtroSoloFavoritos || esFavorito(libro);
            return coincideTexto && coincideCategoria && coincideAnio
                && coincideDisponible && coincideFavorito;
        });

        if (orden === 'titulo-asc') {
            lista.sort(function (a, b) {
                return a.titulo.localeCompare(b.titulo, 'es', { sensitivity: 'base' });
            });
        } else if (orden === 'titulo-desc') {
            lista.sort(function (a, b) {
                return b.titulo.localeCompare(a.titulo, 'es', { sensitivity: 'base' });
            });
        } else if (orden === 'anio-desc') {
            lista.sort(function (a, b) {
                return Number(b.anio) - Number(a.anio);
            });
        } else if (orden === 'anio-asc') {
            lista.sort(function (a, b) {
                return Number(a.anio) - Number(b.anio);
            });
        } else if (orden === 'stock-desc') {
            lista.sort(function (a, b) {
                return Number(b.stock) - Number(a.stock);
            });
        }

        librosFiltrados = lista;
        return lista;
    }

    function filtrarYOrdenar() {
        var lista = aplicarFiltros();
        renderizarLibros(lista);
        actualizarResumenResultados(lista.length);
        return lista;
    }

    function actualizarResumenResultados(cantidad) {
        if (!resumenResultados) {
            return;
        }
        var total = libros.length;
        if (cantidad === 0) {
            resumenResultados.textContent = total === 0
                ? 'No hay libros registrados en el catálogo.'
                : 'Ningún libro coincide con los filtros aplicados (0 de ' + total + ').';
        } else if (cantidad === total) {
            resumenResultados.textContent = 'Mostrando ' + cantidad + ' de ' + total + ' libros.';
        } else {
            resumenResultados.textContent = 'Mostrando ' + cantidad + ' de ' + total + ' libros con los filtros aplicados.';
        }
    }

    function crearBotonFavorito(libro) {
        var boton = document.createElement('button');
        var activo = esFavorito(libro);
        boton.type = 'button';
        boton.className = 'boton-favorito' + (activo ? ' activo' : '');
        boton.dataset.id = String(idLibro(libro));
        boton.setAttribute('aria-pressed', activo ? 'true' : 'false');
        boton.setAttribute('aria-label',
            (activo ? 'Quitar de favoritos: ' : 'Guardar en favoritos: ') + libro.titulo);
        boton.title = activo ? 'Quitar de favoritos' : 'Guardar en favoritos';
        boton.textContent = activo ? '★' : '☆';
        boton.addEventListener('click', function (evento) {
            evento.stopPropagation();
            alternarFavorito(libro);
        });
        return boton;
    }

    function renderizarLibros(lista) {
        tbody.innerHTML = '';

        lista.forEach(function (libro) {
            var fila = document.createElement('tr');
            fila.className = 'fila-libro';

            var celdas = [
                { clase: 'titulo-libro', valor: libro.titulo },
                { clase: 'autor-libro', valor: libro.autor },
                { clase: 'categoria-libro', valor: libro.categoria },
                { clase: 'anio-libro', valor: libro.anio }
            ];

            celdas.forEach(function (dato) {
                var celda = document.createElement('td');
                celda.className = dato.clase;
                celda.textContent = dato.valor;
                fila.appendChild(celda);
            });

            // La celda de acciones no debe tener atributo class (prueba estructural S09-17).
            var celdaAcciones = document.createElement('td');
            var contenedorAcciones = document.createElement('div');
            contenedorAcciones.className = 'acciones-fila';

            contenedorAcciones.appendChild(crearBotonFavorito(libro));

            var boton = document.createElement('button');
            boton.type = 'button';
            boton.className = 'boton-detalles';
            boton.textContent = 'Detalles';
            boton.setAttribute('aria-label', 'Ver detalles de ' + libro.titulo);
            boton.addEventListener('click', function () {
                abrirDetalle(libro);
            });
            contenedorAcciones.appendChild(boton);

            celdaAcciones.appendChild(contenedorAcciones);
            fila.appendChild(celdaAcciones);

            tbody.appendChild(fila);
        });

        sinResultados.hidden = lista.length !== 0;
        if (accionesVacio) {
            accionesVacio.hidden = lista.length !== 0;
        }
    }

    function limpiarFiltros() {
        buscarInput.value = '';
        filtroCategoria.value = '';
        if (filtrarAnio) {
            filtrarAnio.value = '';
        }
        if (ordenarLibros) {
            ordenarLibros.value = '';
        }
        filtroSoloDisponibles = false;
        filtroSoloFavoritos = false;
        sincronizarBotonesFiltro();
        sincronizarChipsCategoria();
        estadoDisponibilidad.hidden = true;
        estadoDisponibilidad.className = 'estado';
        estadoDisponibilidad.textContent = 'Consultando disponibilidad...';
        filtrarYOrdenar();
    }

    function sincronizarBotonesFiltro() {
        if (btnSoloDisponibles) {
            btnSoloDisponibles.setAttribute('aria-pressed', filtroSoloDisponibles ? 'true' : 'false');
            btnSoloDisponibles.classList.toggle('activo', filtroSoloDisponibles);
        }
        if (btnSoloFavoritos) {
            btnSoloFavoritos.setAttribute('aria-pressed', filtroSoloFavoritos ? 'true' : 'false');
            btnSoloFavoritos.classList.toggle('activo', filtroSoloFavoritos);
        }
    }

    function sincronizarChipsCategoria() {
        document.querySelectorAll('.chip-categoria').forEach(function (chip) {
            var activo = (chip.dataset.categoria || '') === filtroCategoria.value;
            chip.classList.toggle('activo', activo);
            chip.setAttribute('aria-pressed', activo ? 'true' : 'false');
        });
    }

    function alternarFavorito(libro) {
        var id = idLibro(libro);
        var agregado;
        if (favoritos.has(id)) {
            favoritos.delete(id);
            agregado = false;
        } else {
            favoritos.add(id);
            agregado = true;
        }
        guardarFavoritos();
        actualizarBotonesFavorito(libro, agregado);
        mostrarToast(agregado
            ? '«' + libro.titulo + '» se guardó en favoritos.'
            : '«' + libro.titulo + '» se quitó de favoritos.');
        if (filtroSoloFavoritos) {
            filtrarYOrdenar();
        }
    }

    function actualizarBotonesFavorito(libro, agregado) {
        var id = idLibro(libro);
        document.querySelectorAll('.boton-favorito').forEach(function (boton) {
            if (boton.dataset.id !== String(id)) {
                return;
            }
            boton.classList.toggle('activo', agregado);
            boton.setAttribute('aria-pressed', agregado ? 'true' : 'false');
            boton.setAttribute('aria-label',
                (agregado ? 'Quitar de favoritos: ' : 'Guardar en favoritos: ') + libro.titulo);
            boton.title = agregado ? 'Quitar de favoritos' : 'Guardar en favoritos';
            boton.textContent = agregado ? '★' : '☆';
        });
        if (libroModal && idLibro(libroModal) === id) {
            actualizarBotonFavoritoModal(libro);
        }
    }

    // ------------------------------------------------------------------
    // Resumen del catálogo, indicadores y paneles
    // ------------------------------------------------------------------
    function cargarResumen() {
        return fetchJson('/api/catalogo/resumen').then(function (datos) {
            resumen = datos;
            actualizarIndicadores(datos);
            renderizarCategorias(datos.categorias || []);
            renderizarColeccion(datos);
            return datos;
        }).catch(function () {
            var contenedor = porId('lista-categorias');
            if (contenedor) {
                contenedor.innerHTML = '';
                var aviso = document.createElement('p');
                aviso.className = 'texto-tenue';
                aviso.textContent = 'No se pudieron cargar los indicadores del catálogo.';
                contenedor.appendChild(aviso);
            }
        });
    }

    function actualizarIndicadores(datos) {
        if (!datos) {
            return;
        }
        if (datos.totalLibros !== undefined) {
            totalLibros.textContent = String(datos.totalLibros);
        }
        textoElemento('total-estudiantes', datos.totalEstudiantes);
        textoElemento('total-ejemplares', datos.totalEjemplares);
        textoElemento('total-disponibles', datos.ejemplaresDisponibles);
        textoElemento('max-prestamos', MAX_PRESTAMOS);
    }

    function renderizarCategorias(categorias) {
        var contenedor = porId('lista-categorias');
        if (!contenedor) {
            return;
        }
        contenedor.innerHTML = '';
        if (!categorias.length) {
            var vacio = document.createElement('p');
            vacio.className = 'texto-tenue';
            vacio.textContent = 'Sin categorías registradas.';
            contenedor.appendChild(vacio);
            return;
        }
        var maximo = Math.max.apply(null, categorias.map(function (categoria) {
            return Number(categoria.ejemplares) || 0;
        }).concat([1]));

        categorias.forEach(function (categoria) {
            var item = document.createElement('div');
            item.className = 'categoria-item';

            var fila = document.createElement('div');
            fila.className = 'categoria-fila';
            var nombre = document.createElement('span');
            nombre.className = 'categoria-nombre';
            nombre.textContent = categoria.nombre;
            var detalle = document.createElement('span');
            detalle.className = 'categoria-detalle';
            detalle.textContent = categoria.titulos + ' título(s) · '
                + categoria.disponibles + '/' + categoria.ejemplares + ' disponibles';
            fila.appendChild(nombre);
            fila.appendChild(detalle);

            var barra = document.createElement('div');
            barra.className = 'barra-progreso';
            barra.setAttribute('role', 'progressbar');
            barra.setAttribute('aria-label', 'Ejemplares de ' + categoria.nombre);
            barra.setAttribute('aria-valuemin', '0');
            barra.setAttribute('aria-valuemax', String(maximo));
            barra.setAttribute('aria-valuenow', String(categoria.ejemplares || 0));
            var relleno = document.createElement('div');
            relleno.className = 'barra-relleno';
            relleno.style.width = Math.round(((Number(categoria.ejemplares) || 0) / maximo) * 100) + '%';
            barra.appendChild(relleno);

            item.appendChild(fila);
            item.appendChild(barra);
            contenedor.appendChild(item);
        });
    }

    function renderizarColeccion(datos) {
        if (!datos) {
            return;
        }
        textoElemento('resumen-ejemplares', datos.totalEjemplares);
        textoElemento('resumen-disponibles', datos.ejemplaresDisponibles);
        textoElemento('resumen-titulos-disponibles',
            (datos.titulosDisponibles !== undefined ? datos.titulosDisponibles : '—')
            + ' de ' + (datos.totalLibros !== undefined ? datos.totalLibros : '—'));
        textoElemento('resumen-anios',
            (datos.anioMin || datos.anioMax) ? datos.anioMin + ' – ' + datos.anioMax : '—');
        textoElemento('resumen-reciente', datos.libroMasReciente || '—');
    }

    function consultarDisponibilidad() {
        if (btnDisponibilidad.disabled) {
            return;
        }
        btnDisponibilidad.disabled = true;
        btnDisponibilidad.setAttribute('aria-busy', 'true');
        estadoDisponibilidad.hidden = false;
        estadoDisponibilidad.className = 'estado';
        estadoDisponibilidad.textContent = 'Consultando disponibilidad...';

        var inicio = Date.now();
        var promesa = fetchJson('/api/catalogo/resumen').then(function (datos) {
            resumen = datos;
            actualizarIndicadores(datos);
            renderizarCategorias(datos.categorias || []);
            renderizarColeccion(datos);
            return datos;
        }).catch(function () {
            return resumen;
        });

        promesa.then(function (datos) {
            var disponibles = datos && datos.titulosDisponibles !== undefined
                ? datos.titulosDisponibles
                : libros.filter(function (libro) {
                    return Number(libro.stock) > 0;
                }).length;
            var restante = Math.max(0, 500 - (Date.now() - inicio));
            window.setTimeout(function () {
                estadoDisponibilidad.className = 'estado disponible';
                estadoDisponibilidad.textContent = 'Disponibilidad: ' + disponibles + ' títulos con ejemplares';
                estadoDisponibilidad.title = datos
                    ? datos.ejemplaresDisponibles + ' de ' + datos.totalEjemplares + ' ejemplares disponibles'
                    : '';
                btnDisponibilidad.disabled = false;
                btnDisponibilidad.removeAttribute('aria-busy');
            }, restante);
        });
    }

    // ------------------------------------------------------------------
    // Modal de detalles
    // ------------------------------------------------------------------
    function abrirDetalle(libro) {
        libroModal = libro;
        ultimoEnfocado = document.activeElement;

        textoElemento('detalle-titulo', libro.titulo);
        textoElemento('detalle-autor', libro.autor);
        textoElemento('detalle-categoria', libro.categoria);
        textoElemento('detalle-anio', libro.anio);
        textoElemento('detalle-disponibilidad',
            Number(libro.stock) > 0 ? 'Disponible para préstamo' : 'Sin ejemplares disponibles');
        textoElemento('detalle-stock',
            libro.stock !== undefined ? libro.stock + ' ejemplar(es)' : '—');
        textoElemento('detalle-ubicacion', libro.ubicacion);
        textoElemento('detalle-edicion', libro.edicion);
        textoElemento('detalle-paginas', libro.paginas ? libro.paginas + ' páginas' : '—');
        textoElemento('detalle-idioma', libro.idioma);
        textoElemento('detalle-isbn', libro.isbn);
        textoElemento('detalle-resumen', libro.resumen || 'Sin resumen disponible.');
        pintarEtiquetas(porId('detalle-etiquetas'), libro.etiquetas || []);
        actualizarBotonFavoritoModal(libro);

        modal.hidden = false;
        document.body.classList.add('modal-abierto');
        var botonCerrar = porId('cerrar-modal');
        if (botonCerrar) {
            botonCerrar.focus();
        }
    }

    function actualizarBotonFavoritoModal(libro) {
        var boton = porId('btn-favorito-detalle');
        if (!boton || !libro) {
            return;
        }
        var activo = esFavorito(libro);
        boton.setAttribute('aria-pressed', activo ? 'true' : 'false');
        boton.classList.toggle('activo', activo);
        boton.textContent = activo ? '★ Quitar de favoritos' : '☆ Guardar en favoritos';
    }

    function cerrarDetalle() {
        if (!modal || modal.hidden) {
            return;
        }
        modal.hidden = true;
        document.body.classList.remove('modal-abierto');
        libroModal = null;
        if (ultimoEnfocado && typeof ultimoEnfocado.focus === 'function' && document.contains(ultimoEnfocado)) {
            ultimoEnfocado.focus();
        }
        ultimoEnfocado = null;
    }

    function cerrarDetalleConFocoEnDetalles() {
        var enfocado = ultimoEnfocado;
        cerrarDetalle();
        if (enfocado && document.contains(enfocado)) {
            enfocado.focus();
        }
    }

    function atraparFoco(evento) {
        if (!modal || modal.hidden) {
            return;
        }
        var focusables = Array.prototype.slice.call(modal.querySelectorAll(
            'button:not([disabled]), a[href], input:not([disabled]), select:not([disabled]), textarea:not([disabled]), [tabindex]:not([tabindex="-1"])'
        )).filter(function (elemento) {
            return elemento.offsetParent !== null;
        });
        if (!focusables.length) {
            return;
        }
        var primero = focusables[0];
        var ultimo = focusables[focusables.length - 1];
        if (evento.shiftKey && document.activeElement === primero) {
            evento.preventDefault();
            ultimo.focus();
        } else if (!evento.shiftKey && document.activeElement === ultimo) {
            evento.preventDefault();
            primero.focus();
        }
    }

    // ------------------------------------------------------------------
    // Evaluación de préstamos
    // ------------------------------------------------------------------
    function cargarEstudiantes() {
        fetchJson('/api/estudiantes').then(function (lista) {
            estudiantes = Array.isArray(lista) ? lista : [];
            actualizarInfoEstudiante();
        }).catch(function () {
            estudiantes = Array.prototype.slice.call(estudianteSelect.options)
                .filter(function (opcion) {
                    return opcion.value !== '';
                })
                .map(function (opcion) {
                    return {
                        id: Number(opcion.value),
                        nombre: opcion.textContent.replace(/\s*\(.*\)\s*$/, ''),
                        activo: /\(activo\)/i.test(opcion.textContent)
                    };
                });
            actualizarInfoEstudiante();
        });
    }

    function actualizarInfoEstudiante() {
        if (!infoEstudiante) {
            return;
        }
        var idSeleccionado = estudianteSelect.value;
        if (idSeleccionado === '') {
            infoEstudiante.textContent = 'Selecciona un estudiante para ver su estado.';
            infoEstudiante.className = 'info-estudiante';
            return;
        }
        var estudiante = estudiantes.find(function (item) {
            return String(item.id) === idSeleccionado;
        });
        if (!estudiante) {
            var opcion = estudianteSelect.options[estudianteSelect.selectedIndex];
            infoEstudiante.textContent = opcion ? opcion.textContent : '';
            infoEstudiante.className = 'info-estudiante';
            return;
        }
        var activo = estudiante.activo === true;
        infoEstudiante.textContent = estudiante.nombre + ' · '
            + (activo ? 'Estudiante activo' : 'Estudiante inactivo')
            + ' · Límite: ' + MAX_PRESTAMOS + ' préstamos activos';
        infoEstudiante.className = 'info-estudiante ' + (activo ? 'activo' : 'inactivo');
    }

    function ocultarDetalleEvaluacion() {
        if (detalleEvaluacion) {
            detalleEvaluacion.hidden = true;
        }
        if (motivoEvaluacion) {
            motivoEvaluacion.textContent = '';
        }
        if (reglasEvaluacion) {
            reglasEvaluacion.innerHTML = '';
        }
    }

    function renderizarDetalleEvaluacion(detalle) {
        if (!detalleEvaluacion || !reglasEvaluacion || !detalle) {
            return;
        }
        var reglas = [
            {
                etiqueta: 'Estudiante registrado',
                cumple: detalle.estudianteExiste === true,
                detalle: detalle.estudianteExiste ? detalle.estudiante : 'No registrado'
            },
            {
                etiqueta: 'Estudiante activo',
                cumple: detalle.estudianteActivo === true,
                detalle: detalle.estudianteActivo ? 'Activo' : 'Inactivo'
            },
            {
                etiqueta: 'Stock disponible',
                cumple: Number(detalle.stock) > 0,
                detalle: 'Stock: ' + detalle.stock
            },
            {
                etiqueta: 'Límite de préstamos activos',
                cumple: Number(detalle.prestamosActivos) < Number(detalle.maxPrestamos),
                detalle: detalle.prestamosActivos + ' de ' + detalle.maxPrestamos + ' préstamos activos'
            }
        ];

        motivoEvaluacion.textContent = detalle.motivo || '';
        reglasEvaluacion.innerHTML = '';
        reglas.forEach(function (regla) {
            var item = document.createElement('li');
            item.className = 'regla ' + (regla.cumple ? 'cumple' : 'incumple');
            var icono = document.createElement('span');
            icono.className = 'regla-icono';
            icono.setAttribute('aria-hidden', 'true');
            icono.textContent = regla.cumple ? '✓' : '✗';
            var nombre = document.createElement('strong');
            nombre.textContent = regla.etiqueta;
            var texto = document.createElement('span');
            texto.className = 'regla-detalle';
            texto.textContent = regla.detalle;
            item.appendChild(icono);
            item.appendChild(nombre);
            item.appendChild(texto);
            reglasEvaluacion.appendChild(item);
        });
        detalleEvaluacion.hidden = false;
    }

    function evaluarPrestamo(evento) {
        evento.preventDefault();

        var idEstudiante = estudianteSelect.value;
        var stock = Number(stockInput.value);
        var prestamosActivos = Number(prestamosInput.value);

        if (idEstudiante === '') {
            mostrarResultado('Seleccione un estudiante.', false);
            ocultarDetalleEvaluacion();
            return;
        }
        if (!Number.isFinite(stock) || stock < 0) {
            mostrarResultado('El stock debe ser un número mayor o igual a 0.', false);
            ocultarDetalleEvaluacion();
            return;
        }
        if (!Number.isFinite(prestamosActivos) || prestamosActivos < 0) {
            mostrarResultado('Los préstamos activos deben ser un número mayor o igual a 0.', false);
            ocultarDetalleEvaluacion();
            return;
        }

        var parametros = new URLSearchParams({
            idEstudiante: idEstudiante,
            stock: String(stock),
            prestamosActivos: String(prestamosActivos)
        });

        mostrarResultado('Evaluando préstamo...', true);
        ocultarDetalleEvaluacion();
        btnEvaluar.disabled = true;
        btnEvaluar.setAttribute('aria-busy', 'true');
        evaluacionActual += 1;
        var turno = evaluacionActual;

        var promesaDetalle = fetch('/api/prestamos/evaluar-detalle?' + parametros.toString())
            .then(function (respuesta) {
                return respuesta.ok ? respuesta.json() : null;
            })
            .catch(function () {
                return null;
            });

        fetch('/api/prestamos/evaluar?' + parametros.toString())
            .then(function (respuesta) {
                return respuesta.text().then(function (texto) {
                    return {
                        ok: respuesta.ok,
                        texto: texto || (respuesta.ok ? 'Préstamo autorizado' : 'Préstamo denegado')
                    };
                });
            })
            .then(function (resultado) {
                if (turno !== evaluacionActual) {
                    return null;
                }
                mostrarResultado(resultado.texto, resultado.ok);
                btnEvaluar.disabled = false;
                btnEvaluar.removeAttribute('aria-busy');
                return promesaDetalle;
            })
            .then(function (detalle) {
                if (detalle && turno === evaluacionActual) {
                    renderizarDetalleEvaluacion(detalle);
                }
            })
            .catch(function (error) {
                if (turno === evaluacionActual) {
                    mostrarResultado('Error al evaluar el préstamo: ' + error.message, false);
                }
            })
            .then(function () {
                if (turno === evaluacionActual) {
                    btnEvaluar.disabled = false;
                    btnEvaluar.removeAttribute('aria-busy');
                }
            });
    }

    function mostrarResultado(texto, exito) {
        if (!resultadoPrestamo) {
            return;
        }
        resultadoPrestamo.hidden = false;
        resultadoPrestamo.textContent = texto;
        resultadoPrestamo.className = 'resultado ' + (exito ? 'exito' : 'error');
    }

    function rellenarCasoRapido(boton) {
        estudianteSelect.value = boton.dataset.estudiante || '';
        stockInput.value = boton.dataset.stock || '0';
        prestamosInput.value = boton.dataset.activos || '0';
        actualizarInfoEstudiante();
        resultadoPrestamo.hidden = true;
        resultadoPrestamo.textContent = '';
        resultadoPrestamo.className = 'resultado';
        ocultarDetalleEvaluacion();
        mostrarToast('Caso cargado. Pulsa «Evaluar préstamo» para ver el resultado.');
    }

    // ------------------------------------------------------------------
    // Navegación, tema y atajos
    // ------------------------------------------------------------------
    function marcarNavegacion(evento) {
        document.querySelectorAll('.nav-link').forEach(function (enlace) {
            enlace.classList.remove('activo');
            enlace.removeAttribute('aria-current');
        });
        evento.currentTarget.classList.add('activo');
        evento.currentTarget.setAttribute('aria-current', 'page');
    }

    function navegarASeccion(idSeccion, idNav) {
        var seccion = porId(idSeccion);
        if (seccion) {
            seccion.scrollIntoView({ behavior: 'smooth', block: 'start' });
        }
        document.querySelectorAll('.nav-link').forEach(function (enlace) {
            enlace.classList.remove('activo');
            enlace.removeAttribute('aria-current');
        });
        var enlace = porId(idNav);
        if (enlace) {
            enlace.classList.add('activo');
            enlace.setAttribute('aria-current', 'page');
        }
    }

    function temaInicial() {
        try {
            var guardado = window.localStorage.getItem(CLAVES.tema);
            if (guardado === 'oscuro' || guardado === 'claro') {
                return guardado;
            }
        } catch (error) {
            /* Sin almacenamiento disponible. */
        }
        if (window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches) {
            return 'oscuro';
        }
        return 'claro';
    }

    function aplicarTema(tema, persistir) {
        var oscuro = tema === 'oscuro';
        document.documentElement.dataset.tema = oscuro ? 'oscuro' : 'claro';
        if (btnTema) {
            btnTema.setAttribute('aria-pressed', oscuro ? 'true' : 'false');
            btnTema.setAttribute('aria-label', oscuro ? 'Activar modo claro' : 'Activar modo oscuro');
        }
        if (iconoTema) {
            iconoTema.textContent = oscuro ? '☀️' : '🌙';
        }
        if (textoTema) {
            textoTema.textContent = oscuro ? 'Modo claro' : 'Modo oscuro';
        }
        if (persistir) {
            try {
                window.localStorage.setItem(CLAVES.tema, oscuro ? 'oscuro' : 'claro');
            } catch (error) {
                /* Sin almacenamiento disponible. */
            }
        }
    }

    function esCampoEditable(elemento) {
        if (!elemento) {
            return false;
        }
        var etiqueta = (elemento.tagName || '').toLowerCase();
        return etiqueta === 'input' || etiqueta === 'textarea' || etiqueta === 'select'
            || elemento.isContentEditable === true;
    }

    function configurarAtajos() {
        document.addEventListener('keydown', function (evento) {
            if (modal && !modal.hidden) {
                if (evento.key === 'Escape') {
                    evento.preventDefault();
                    cerrarDetalle();
                } else if (evento.key === 'Tab') {
                    atraparFoco(evento);
                }
                return;
            }
            if (evento.key === '/' && !evento.ctrlKey && !evento.metaKey && !evento.altKey
                && !esCampoEditable(evento.target)) {
                evento.preventDefault();
                buscarInput.focus();
                buscarInput.select();
                return;
            }
            if (evento.altKey && !evento.ctrlKey && !evento.metaKey) {
                var destinos = {
                    '1': ['seccion-inicio', 'nav-inicio'],
                    '2': ['seccion-catalogo', 'nav-catalogo'],
                    '3': ['seccion-prestamo', 'nav-prestamo'],
                    '4': ['seccion-ayuda', 'nav-ayuda']
                };
                var destino = destinos[evento.key];
                if (destino) {
                    evento.preventDefault();
                    navegarASeccion(destino[0], destino[1]);
                }
            }
        });
    }

    // ------------------------------------------------------------------
    // Registro de eventos
    // ------------------------------------------------------------------
    porId('btn-buscar').addEventListener('click', function () {
        filtrarYOrdenar();
    });
    porId('btn-limpiar').addEventListener('click', function () {
        limpiarFiltros();
        mostrarToast('Filtros del catálogo restablecidos.');
    });
    if (porId('btn-restablecer-vacio')) {
        porId('btn-restablecer-vacio').addEventListener('click', function () {
            limpiarFiltros();
            buscarInput.focus();
        });
    }
    btnDisponibilidad.addEventListener('click', consultarDisponibilidad);

    buscarInput.addEventListener('input', function () {
        filtrarYOrdenar();
    });
    filtroCategoria.addEventListener('change', function () {
        sincronizarChipsCategoria();
        filtrarYOrdenar();
    });
    if (filtrarAnio) {
        filtrarAnio.addEventListener('change', function () {
            filtrarYOrdenar();
        });
    }
    if (ordenarLibros) {
        ordenarLibros.addEventListener('change', function () {
            filtrarYOrdenar();
        });
    }
    document.querySelectorAll('.chip-categoria').forEach(function (chip) {
        chip.addEventListener('click', function () {
            filtroCategoria.value = chip.dataset.categoria || '';
            sincronizarChipsCategoria();
            filtrarYOrdenar();
        });
    });
    if (btnSoloDisponibles) {
        btnSoloDisponibles.addEventListener('click', function () {
            filtroSoloDisponibles = !filtroSoloDisponibles;
            sincronizarBotonesFiltro();
            filtrarYOrdenar();
        });
    }
    if (btnSoloFavoritos) {
        btnSoloFavoritos.addEventListener('click', function () {
            filtroSoloFavoritos = !filtroSoloFavoritos;
            sincronizarBotonesFiltro();
            filtrarYOrdenar();
        });
    }

    porId('btn-ir-catalogo').addEventListener('click', function () {
        navegarASeccion('seccion-catalogo', 'nav-catalogo');
    });
    if (porId('btn-ir-evaluar')) {
        porId('btn-ir-evaluar').addEventListener('click', function () {
            navegarASeccion('seccion-prestamo', 'nav-prestamo');
        });
    }
    if (porId('btn-imprimir')) {
        porId('btn-imprimir').addEventListener('click', function () {
            window.print();
        });
    }
    if (porId('btn-ver-destacado')) {
        porId('btn-ver-destacado').addEventListener('click', function () {
            if (libroDestacado) {
                abrirDetalle(libroDestacado);
            } else {
                mostrarToast('El catálogo aún se está cargando.');
            }
        });
    }

    document.querySelectorAll('.nav-link').forEach(function (enlace) {
        enlace.addEventListener('click', marcarNavegacion);
    });

    porId('cerrar-modal').addEventListener('click', cerrarDetalle);
    porId('btn-cerrar-detalle').addEventListener('click', cerrarDetalleConFocoEnDetalles);
    modal.addEventListener('click', function (evento) {
        if (evento.target === modal) {
            cerrarDetalle();
        }
    });
    if (porId('btn-favorito-detalle')) {
        porId('btn-favorito-detalle').addEventListener('click', function () {
            if (libroModal) {
                alternarFavorito(libroModal);
            }
        });
    }
    if (porId('btn-usar-prestamo')) {
        porId('btn-usar-prestamo').addEventListener('click', function () {
            var libro = libroModal;
            cerrarDetalle();
            navegarASeccion('seccion-prestamo', 'nav-prestamo');
            if (libro) {
                stockInput.value = String(Number(libro.stock) > 0 ? libro.stock : 0);
                actualizarInfoEstudiante();
                mostrarToast('Stock de «' + libro.titulo + '» cargado en el formulario de préstamo.');
            }
        });
    }

    stockInput.addEventListener('input', actualizarInfoEstudiante);
    prestamosInput.addEventListener('input', actualizarInfoEstudiante);
    estudianteSelect.addEventListener('change', actualizarInfoEstudiante);

    porId('form-prestamo').addEventListener('submit', evaluarPrestamo);
    porId('form-prestamo').addEventListener('reset', function () {
        resultadoPrestamo.hidden = true;
        resultadoPrestamo.textContent = '';
        resultadoPrestamo.className = 'resultado';
        ocultarDetalleEvaluacion();
        btnEvaluar.disabled = false;
        btnEvaluar.removeAttribute('aria-busy');
        window.setTimeout(actualizarInfoEstudiante, 0);
    });
    document.querySelectorAll('.chip-caso').forEach(function (boton) {
        boton.addEventListener('click', function () {
            rellenarCasoRapido(boton);
        });
    });

    if (btnTema) {
        btnTema.addEventListener('click', function () {
            var actual = document.documentElement.dataset.tema === 'oscuro' ? 'oscuro' : 'claro';
            var nuevo = actual === 'oscuro' ? 'claro' : 'oscuro';
            aplicarTema(nuevo, true);
            mostrarToast(nuevo === 'oscuro' ? 'Modo oscuro activado.' : 'Modo claro activado.');
        });
    }
    if (window.matchMedia) {
        var consultaTema = window.matchMedia('(prefers-color-scheme: dark)');
        var cambiarTemaSistema = function (evento) {
            var guardado = null;
            try {
                guardado = window.localStorage.getItem(CLAVES.tema);
            } catch (error) {
                /* Sin almacenamiento disponible. */
            }
            if (guardado !== 'oscuro' && guardado !== 'claro') {
                aplicarTema(evento.matches ? 'oscuro' : 'claro', false);
            }
        };
        if (typeof consultaTema.addEventListener === 'function') {
            consultaTema.addEventListener('change', cambiarTemaSistema);
        }
    }

    configurarAtajos();

    // ------------------------------------------------------------------
    // Inicio
    // ------------------------------------------------------------------
    aplicarTema(temaInicial(), false);
    cargarEstudiantes();
    cargarResumen();
    cargarLibros();
})();
