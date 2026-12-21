/* AnimeWorld — autenticación (login, registro) y edición de perfil */
(function () {
    'use strict';
    const AW = window.AnimeWorld;
    const { api, toast, escapar, estado: estadoGlobal } = AW;

    function destinoSeguro() {
        const redirigir = AW.parametro('redirigir');
        if (redirigir && redirigir.startsWith('/') && !redirigir.startsWith('//') && !redirigir.includes('\\')) {
            return redirigir;
        }
        return '/index.html';
    }

    function mostrarMensaje(contenedor, mensaje, errores) {
        if (!contenedor) {
            return;
        }
        const lista = errores && Object.keys(errores).length > 0
            ? `<ul>${Object.values(errores).map(e => `<li>${escapar(e)}</li>`).join('')}</ul>`
            : '';
        contenedor.innerHTML = `<strong>${escapar(mensaje || 'No se pudo completar la operación')}</strong>${lista}`;
        contenedor.classList.remove('oculto');
    }

    function ocultarMensaje(contenedor) {
        if (contenedor) {
            contenedor.classList.add('oculto');
            contenedor.innerHTML = '';
        }
    }

    function inicializarLogin() {
        const form = document.getElementById('form-login');
        if (!form) {
            return;
        }
        const mensaje = document.getElementById('login-mensaje');
        const usuarioInput = document.getElementById('login-usuario');
        const passwordInput = document.getElementById('login-password');
        const boton = document.getElementById('btn-login');

        const rellenar = (usuario, password) => {
            usuarioInput.value = usuario;
            passwordInput.value = password;
            usuarioInput.focus();
        };
        const btnDemo = document.getElementById('btn-demo');
        const btnAdmin = document.getElementById('btn-demo-admin');
        if (btnDemo) btnDemo.addEventListener('click', () => rellenar('demo', 'Demo123!'));
        if (btnAdmin) btnAdmin.addEventListener('click', () => rellenar('admin', 'Admin123!'));

        form.addEventListener('submit', async evento => {
            evento.preventDefault();
            ocultarMensaje(mensaje);
            const usernameOrEmail = usuarioInput.value.trim();
            const password = passwordInput.value;
            if (!usernameOrEmail || !password) {
                mostrarMensaje(mensaje, 'Ingresa tu usuario o correo y tu contraseña.');
                return;
            }
            boton.disabled = true;
            boton.textContent = 'Ingresando…';
            try {
                const respuesta = await api('/api/auth/login', {
                    method: 'POST',
                    body: { usernameOrEmail, password }
                });
                estadoGlobal.usuario = respuesta.usuario;
                estadoGlobal.sesionCargada = true;
                estadoGlobal.csrf = null;
                toast(`Bienvenido de nuevo, ${respuesta.usuario.nombre}`, 'exito');
                window.setTimeout(() => {
                    window.location.href = destinoSeguro();
                }, 350);
            } catch (error) {
                mostrarMensaje(mensaje,
                    error.status === 401 ? 'Usuario o contraseña incorrectos. Verifica tus datos.' : (error.message || 'No se pudo iniciar sesión'),
                    error.errores);
                passwordInput.value = '';
                passwordInput.focus();
                boton.disabled = false;
                boton.textContent = 'Entrar a AnimeWorld';
            }
        });
    }

    function inicializarRegistro() {
        const form = document.getElementById('form-registro');
        if (!form) {
            return;
        }
        const mensaje = document.getElementById('registro-mensaje');
        const boton = document.getElementById('btn-registro');

        form.addEventListener('submit', async evento => {
            evento.preventDefault();
            ocultarMensaje(mensaje);
            const nombre = document.getElementById('reg-nombre').value.trim();
            const username = document.getElementById('reg-username').value.trim();
            const email = document.getElementById('reg-email').value.trim();
            const password = document.getElementById('reg-password').value;
            const password2 = document.getElementById('reg-password2').value;

            if (!nombre || !username || !email || !password) {
                mostrarMensaje(mensaje, 'Completa todos los campos para crear tu cuenta.');
                return;
            }
            if (password.length < 8) {
                mostrarMensaje(mensaje, 'La contraseña debe tener al menos 8 caracteres.');
                return;
            }
            if (password !== password2) {
                mostrarMensaje(mensaje, 'Las contraseñas no coinciden.');
                return;
            }
            if (!/^[a-zA-Z0-9_.-]{3,40}$/.test(username)) {
                mostrarMensaje(mensaje, 'El usuario debe tener entre 3 y 40 caracteres: letras, números, punto, guion o guion bajo.');
                return;
            }

            boton.disabled = true;
            boton.textContent = 'Creando cuenta…';
            try {
                const respuesta = await api('/api/auth/registro', {
                    method: 'POST',
                    body: { nombre, username, email, password }
                });
                estadoGlobal.usuario = respuesta.usuario;
                estadoGlobal.sesionCargada = true;
                estadoGlobal.csrf = null;
                toast(`¡Cuenta creada! Bienvenido, ${respuesta.usuario.nombre}`, 'exito');
                window.setTimeout(() => {
                    window.location.href = destinoSeguro();
                }, 400);
            } catch (error) {
                mostrarMensaje(mensaje, error.message || 'No se pudo crear la cuenta', error.errores);
                boton.disabled = false;
                boton.textContent = 'Crear mi cuenta';
            }
        });
    }

    function inicializarPerfil() {
        const modal = document.getElementById('modal-perfil');
        if (!modal) {
            return;
        }
        const abrir = document.getElementById('btn-abrir-perfil');
        const form = document.getElementById('form-perfil');
        const mensaje = document.getElementById('perfil-mensaje');
        const nombre = document.getElementById('perfil-nombre');
        const bio = document.getElementById('perfil-bio');
        const avatar = document.getElementById('perfil-avatar');

        function cargarDatos() {
            const usuario = estadoGlobal.usuario;
            if (!usuario) {
                return;
            }
            nombre.value = usuario.nombre || '';
            bio.value = usuario.bio || '';
            avatar.value = usuario.avatarUrl || '';
            ocultarMensaje(mensaje);
        }

        if (abrir) {
            abrir.addEventListener('click', async () => {
                await AW.cargarSesion(true);
                cargarDatos();
                AW.abrirModal(modal);
            });
        }
        modal.querySelectorAll('[data-cerrar-modal]').forEach(boton => {
            boton.addEventListener('click', () => AW.cerrarModal(modal));
        });
        modal.addEventListener('click', evento => {
            if (evento.target === modal) {
                AW.cerrarModal(modal);
            }
        });
        document.addEventListener('keydown', evento => {
            if (evento.key === 'Escape' && modal.classList.contains('abierto')) {
                AW.cerrarModal(modal);
            }
        });

        form.addEventListener('submit', async evento => {
            evento.preventDefault();
            ocultarMensaje(mensaje);
            const cuerpo = {
                nombre: nombre.value.trim(),
                bio: bio.value.trim(),
                avatarUrl: avatar.value.trim()
            };
            if (cuerpo.nombre.length < 2) {
                mostrarMensaje(mensaje, 'El nombre debe tener al menos 2 caracteres.');
                return;
            }
            const boton = form.querySelector('button[type="submit"]');
            boton.disabled = true;
            try {
                const actualizado = await api('/api/auth/perfil', { method: 'PUT', body: cuerpo });
                estadoGlobal.usuario = actualizado;
                await AW.cargarSesion(true);
                AW.actualizarCabecera();
                AW.cerrarModal(modal);
                toast('Perfil actualizado correctamente', 'exito');
                const nombreVisible = document.getElementById('perfil-nombre-visible');
                if (nombreVisible) {
                    nombreVisible.textContent = actualizado.nombre;
                }
            } catch (error) {
                if (error.status === 401) {
                    AW.irALogin();
                    return;
                }
                mostrarMensaje(mensaje, error.message || 'No se pudo actualizar el perfil', error.errores);
            } finally {
                boton.disabled = false;
            }
        });
    }

    function inicializarAuth() {
        inicializarLogin();
        inicializarRegistro();
        inicializarPerfil();
    }

    // Los formularios se enlazan de inmediato para que ningún clic se pierda mientras
    // se consulta la sesión; la cabecera se actualiza en paralelo.
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', inicializarAuth);
    } else {
        inicializarAuth();
    }
    AW.inicializarComun();
})();
