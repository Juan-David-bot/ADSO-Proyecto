import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import authService from '../services/authService'

export const useAuthStore = defineStore('auth', () => {

    const sesion = ref(null)
    const sesionVerificada = ref(false)
    const cargando = ref(false)

    const usuario = computed(() =>
        sesion.value?.idCliente &&
        sesion.value.roles?.includes('cliente')
            ? {
                ...sesion.value,
                id: sesion.value.idUsuario,
                rol: 'cliente'
            }
            : null
    )

    const autenticado = computed(() => !!usuario.value)

    const nombreCompleto = computed(() =>
        usuario.value
            ? `${usuario.value.nombre} ${usuario.value.apellido}`.trim()
            : ''
    )

    // RECUPERAR SESION

    async function recuperarSesion() {

        cargando.value = true

        try {

            sesion.value =
                await authService.obtenerUsuarioActual()

        } catch {

            sesion.value = null

        } finally {

            sesionVerificada.value = true
            cargando.value = false

        }

        return autenticado.value

    }

    // AUTENTICACION GENERAL

    async function autenticar(
        correo,
        contrasena,
        administrativo = false
    ) {

        if (cargando.value) {

            return {
                exito: false,
                mensaje: 'Hay una operación en curso.'
            }

        }

        cargando.value = true

        try {

            sesion.value = await authService.iniciarSesion(
                correo.trim(),
                contrasena
            )

            const permitido = administrativo
                ? sesion.value?.permisos?.includes('dashboard.ver')
                : autenticado.value

            if (!permitido) {

                await authService.cerrarSesion()

                sesion.value = null

                return {
                    exito: false,
                    mensaje: 'Esta cuenta no tiene acceso a este portal.'
                }

            }

            return {
                exito: true,
                mensaje: 'Sesión iniciada correctamente.'
            }

        } catch (error) {

            try {

                sesion.value =
                    await authService.obtenerUsuarioActual()

            } catch {

                sesion.value = null

            }

            return {

                exito: false,

                mensaje: error.response?.status === 401
                    ? 'Correo o contraseña incorrectos.'
                    : 'No fue posible completar el inicio de sesión.'

            }

        } finally {

            sesionVerificada.value = true
            cargando.value = false

        }

    }

    // INICIAR SESION DEL CLIENTE

    function iniciarSesion(correo, contrasena) {

        return autenticar(correo, contrasena)

    }

    // REGISTRAR CLIENTE

    async function registrar(datos) {

        await authService.registrar(datos)

        const resultado = await iniciarSesion(
            datos.correo,
            datos.contrasena
        )

        return {

            registrado: true,

            autenticado: resultado.exito,

            mensaje: resultado.exito
                ? 'Cuenta creada correctamente.'
                : 'Tu cuenta fue creada. Inicia sesión manualmente.'

        }

    }

    // CARGAR PERFIL

    async function cargarPerfil() {

        try {

            sesion.value =
                await authService.obtenerPerfil()

            return {

                exito: autenticado.value,

                mensaje: autenticado.value
                    ? 'Perfil cargado.'
                    : 'Perfil no disponible.'

            }

        } catch (error) {

            if (error.response?.status === 401) {

                sesion.value = null

            }

            return {

                exito: false,

                mensaje: 'No fue posible consultar el perfil.'

            }

        }

    }

    // ACTUALIZAR PERFIL

    async function actualizarPerfil(datos) {

        if (!autenticado.value) {

            return {

                exito: false,

                mensaje: 'No existe una sesión activa.'

            }

        }

        try {

            sesion.value =
                await authService.actualizarPerfil(datos)

            return {

                exito: autenticado.value,

                mensaje: autenticado.value
                    ? 'Información actualizada correctamente.'
                    : 'Perfil no disponible.'

            }

        } catch (error) {

            if (error.response?.status === 401) {

                sesion.value = null

            }

            return {

                exito: false,

                mensaje: error.response?.data?.mensaje ||
                    'No fue posible actualizar la información.'

            }

        }

    }

    // CERRAR SESION

    async function cerrarSesion() {

        try {

            await authService.cerrarSesion()

        } catch (error) {

            if (error.response?.status !== 401) {

                return {

                    exito: false,

                    mensaje: 'No fue posible cerrar la sesión.'

                }

            }

        }

        sesion.value = null

        return {
            exito: true
        }

    }

    return {

        sesion,
        usuario,
        autenticado,
        nombreCompleto,
        sesionVerificada,
        cargando,
        recuperarSesion,
        autenticar,
        iniciarSesion,
        registrar,
        cargarPerfil,
        actualizarPerfil,
        cerrarSesion

    }

})