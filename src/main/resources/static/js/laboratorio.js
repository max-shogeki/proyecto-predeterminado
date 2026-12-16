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
})();
