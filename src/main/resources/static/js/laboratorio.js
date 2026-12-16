/**
 * Semana 10 — Laboratorio de interacciones del DOM.
 * Cada bloque expone un comportamiento observable y verificable por Selenium.
 */
(function () {
    'use strict';

    const dobleClic = document.getElementById('btn-doble-clic');
    const contador = document.getElementById('contador-doble-clic');
    let clicsDobles = 0;

    dobleClic.addEventListener('dblclick', function () {
        clicsDobles += 1;
        contador.textContent = String(clicsDobles);
    });

    const areaContexto = document.getElementById('area-contexto');
    const mensajeContexto = document.getElementById('mensaje-contexto');
    let clicsDerechos = 0;

    areaContexto.addEventListener('contextmenu', function (evento) {
        evento.preventDefault();
        clicsDerechos += 1;
        mensajeContexto.textContent = 'Clic derecho detectado (' + clicsDerechos + ')';
    });

    const caja = document.getElementById('caja-arrastrable');
    const zona = document.getElementById('zona-soltar');
    const mensajeArrastre = document.getElementById('mensaje-arrastre');
    let arrastrando = false;

    caja.addEventListener('mousedown', function () {
        arrastrando = true;
        caja.classList.add('arrastrando');
    });

    zona.addEventListener('mouseup', function () {
        if (!arrastrando) {
            return;
        }
        zona.appendChild(caja);
        zona.classList.add('completada');
        mensajeArrastre.textContent = 'Libro arrastrado correctamente';
        caja.classList.remove('arrastrando');
        arrastrando = false;
    });

    document.addEventListener('mouseup', function () {
        arrastrando = false;
        caja.classList.remove('arrastrando');
    });

    const campoEnter = document.getElementById('campo-enter');
    const resultadoEnter = document.getElementById('resultado-enter');

    campoEnter.addEventListener('keydown', function (evento) {
        if (evento.key === 'Enter') {
            evento.preventDefault();
            const valor = campoEnter.value.trim();
            resultadoEnter.textContent = valor === '' ? 'Enviado: (vacío)' : 'Enviado: ' + valor;
        }
    });

    document.getElementById('btn-alerta').addEventListener('click', function () {
        window.alert('Bienvenido al laboratorio Biblio');
    });

    document.getElementById('btn-ventana').addEventListener('click', function () {
        window.open('/ayuda-ventana.html', 'ayudaBiblio', 'width=640,height=480');
    });

    const generos = document.getElementById('generos');
    const resumenGeneros = document.getElementById('generos-seleccionados');
    const confirmacionGeneros = document.getElementById('confirmacion-generos');

    function etiquetasSeleccionadas() {
        return Array.from(generos.selectedOptions).map(function (opcion) {
            return opcion.text;
        });
    }

    generos.addEventListener('change', function () {
        const etiquetas = etiquetasSeleccionadas();
        resumenGeneros.textContent = etiquetas.length === 0
                ? 'Sin selección'
                : 'Seleccionados: ' + etiquetas.join(', ');
    });

    document.getElementById('btn-generos').addEventListener('click', function () {
        const etiquetas = etiquetasSeleccionadas();
        confirmacionGeneros.hidden = false;
        confirmacionGeneros.textContent = etiquetas.length === 0
                ? 'No se seleccionó ningún género'
                : 'Géneros confirmados: ' + etiquetas.join(', ');
    });

    /* Semana 12 — esperas y sincronización */
    const btnDiferido = document.getElementById('btn-diferido');
    const contenedorDiferido = document.getElementById('contenedor-diferido');

    btnDiferido.addEventListener('click', function () {
        btnDiferido.disabled = true;
        contenedorDiferido.innerHTML = '';

        window.setTimeout(function () {
            const panel = document.createElement('div');
            panel.id = 'panel-diferido';
            panel.className = 'estado disponible';
            panel.textContent = 'Panel cargado a los 2 segundos';
            contenedorDiferido.appendChild(panel);
            btnDiferido.disabled = false;
        }, 2000);
    });

    const btnProgreso = document.getElementById('btn-progreso');
    const estadoProgreso = document.getElementById('estado-progreso');

    btnProgreso.addEventListener('click', function () {
        btnProgreso.disabled = true;
        estadoProgreso.className = 'estado';
        estadoProgreso.textContent = 'Procesando...';

        window.setTimeout(function () {
            estadoProgreso.className = 'estado disponible';
            estadoProgreso.textContent = 'Completado';
            btnProgreso.disabled = false;
        }, 2500);
    });

    const btnHabilitar = document.getElementById('btn-habilitar');
    const btnTardio = document.getElementById('btn-tardio');

    btnHabilitar.addEventListener('click', function () {
        btnHabilitar.disabled = true;
        window.setTimeout(function () {
            btnTardio.disabled = false;
            btnHabilitar.disabled = false;
        }, 1500);
    });

    btnTardio.addEventListener('click', function () {
        document.getElementById('resultado-tardio').textContent = 'Acción tardía ejecutada';
    });

    const btnTemporal = document.getElementById('btn-temporal');
    const mensajeTemporal = document.getElementById('mensaje-temporal');

    btnTemporal.addEventListener('click', function () {
        mensajeTemporal.hidden = false;
        window.setTimeout(function () {
            mensajeTemporal.hidden = true;
        }, 1500);
    });

    const btnContador = document.getElementById('btn-contador');
    const contadorEspera = document.getElementById('contador-espera');

    btnContador.addEventListener('click', function () {
        let valor = 0;
        contadorEspera.textContent = '0';
        btnContador.disabled = true;

        const intervalo = window.setInterval(function () {
            valor += 1;
            contadorEspera.textContent = String(valor);
            if (valor >= 3) {
                window.clearInterval(intervalo);
                btnContador.disabled = false;
            }
        }, 600);
    });

    /* Semana 13 — excepciones */
    const btnOculto = document.getElementById('btn-oculto');

    document.getElementById('btn-mostrar-oculto').addEventListener('click', function () {
        btnOculto.hidden = false;
    });

    btnOculto.addEventListener('click', function () {
        document.getElementById('resultado-oculto').textContent = 'Botón oculto ejecutado';
    });
})();
