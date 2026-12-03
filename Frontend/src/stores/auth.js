
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

// Clave de la sesión de demostración
const CLAVE_SESION = 'petzone_sesion_demo'

// Recuperar la sesión de demostración
function cargarSesion() {

    try {

        const datos =
            sessionStorage.getItem(CLAVE_SESION)

        if (!datos) {
            return null
        }

        const usuario = JSON.parse(datos)

        if (!usuario || typeof usuario.correo !== 'string') {
            return null
        }

        return usuario

    } catch (error) {

        console.error(
            'Error al recuperar la sesión:',
            error
        )

        return null

    }

}

export const useAuthStore = defineStore('auth', () => {

    // Usuario actual
    const usuario = ref(cargarSesion())

    // Comprobar si existe una sesión de demostración
    const autenticado = computed(() => {

        return usuario.value !== null

    })

    // Obtener el nombre completo
    const nombreCompleto = computed(() => {

        if (!usuario.value) {
            return ''
        }

        return `${usuario.value.nombre} ${usuario.value.apellido}`.trim()

    })

    // Guardar la sesión
    function guardarSesion() {

        try {

            if (usuario.value) {

                sessionStorage.setItem(
                    CLAVE_SESION,
                    JSON.stringify(usuario.value)
                )

            } else {

                sessionStorage.removeItem(CLAVE_SESION)

            }

        } catch (error) {

            console.error(
                'Error al guardar la sesión:',
                error
            )

        }

    }

    // Iniciar una sesión de demostración
    function iniciarSesionDemo(correo) {

        if (typeof correo !== 'string' || !correo.trim()) {

            return {
                exito: false,
                mensaje: 'Ingresa un correo válido.'
            }

        }

        usuario.value = {

            id: 1,
            nombre: 'Cliente',
            apellido: 'PetZone',
            correo: correo.trim(),
            telefono: '',
            ciudad: '',
            rol: 'cliente'

        }

        guardarSesion()

        return {

            exito: true,
            mensaje: 'Sesión de demostración iniciada.'

        }

    }

    // Actualizar los datos personales
    function actualizarPerfil(datos) {

        if (!usuario.value) {

            return {
                exito: false,
                mensaje: 'No existe una sesión activa.'
            }

        }

        usuario.value = {

            ...usuario.value,

            nombre: datos.nombre ?? usuario.value.nombre,
            apellido: datos.apellido ?? usuario.value.apellido,
            telefono: datos.telefono ?? usuario.value.telefono,
            ciudad: datos.ciudad ?? usuario.value.ciudad

        }

        guardarSesion()

        return {

            exito: true,
            mensaje: 'Información actualizada correctamente.'

        }

    }

    // Cerrar sesión
    function cerrarSesion() {

        usuario.value = null

        guardarSesion()

    }

    return {

        usuario,
        autenticado,
        nombreCompleto,
        iniciarSesionDemo,
        actualizarPerfil,
        cerrarSesion

    }

})
