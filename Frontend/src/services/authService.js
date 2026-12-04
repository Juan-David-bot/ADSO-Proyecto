import api from './api'

// OBTENER TOKEN CSRF

async function obtenerCsrf() {
    await api.get('/auth/csrf')
}

// REGISTRAR CLIENTE

async function registrar(datos) {

    await obtenerCsrf()

    const respuesta = await api.post('/auth/registro', {
        nombre: datos.nombre,
        apellido: datos.apellido,
        correo: datos.correo,
        contrasena: datos.contrasena,
        telefono: datos.telefono || null,
        ciudad: datos.ciudad || null
    })

    return respuesta.data

}

// INICIAR SESION

async function iniciarSesion(correo, contrasena) {

    await obtenerCsrf()

    const datos = new URLSearchParams()

    datos.append('correo', correo)
    datos.append('contrasena', contrasena)

    await api.post('/auth/login', datos, {
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        }
    })

    await obtenerCsrf()

    return await obtenerUsuarioActual()

}

// OBTENER USUARIO AUTENTICADO

async function obtenerUsuarioActual() {

    const respuesta = await api.get('/auth/me')

    return respuesta.data

}

// OBTENER PERFIL

async function obtenerPerfil() {

    const respuesta = await api.get('/auth/perfil')

    return respuesta.data

}

// ACTUALIZAR PERFIL

async function actualizarPerfil(datos) {

    await obtenerCsrf()

    const respuesta = await api.put('/auth/perfil', {
        nombre: datos.nombre,
        apellido: datos.apellido,
        telefono: datos.telefono || null,
        ciudad: datos.ciudad || null
    })

    return respuesta.data

}

// CERRAR SESION

async function cerrarSesion() {

    await obtenerCsrf()

    const respuesta = await api.post('/auth/logout')

    return respuesta.data

}

export default {
    obtenerCsrf,
    registrar,
    iniciarSesion,
    obtenerUsuarioActual,
    obtenerPerfil,
    actualizarPerfil,
    cerrarSesion
}