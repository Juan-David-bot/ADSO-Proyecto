import api from './api'
import authService from './authService'

const URL = '/admin/clientes'

// LISTAR CLIENTES

async function listar() {

    const respuesta = await api.get(URL)

    return respuesta.data

}

// REGISTRAR CLIENTE

async function registrar(datos) {

    await authService.obtenerCsrf()

    const respuesta = await api.post(URL, datos)

    return respuesta.data

}

// ACTUALIZAR CLIENTE

async function actualizar(id, datos) {

    await authService.obtenerCsrf()

    const respuesta = await api.put(
        `${URL}/${id}`,
        datos
    )

    return respuesta.data

}

// CAMBIAR ESTADO DEL CLIENTE

async function cambiarEstado(id, estado) {

    await authService.obtenerCsrf()

    const respuesta = await api.patch(
        `${URL}/${id}/estado`,
        { estado }
    )

    return respuesta.data

}

export default {

    listar,
    registrar,
    actualizar,
    cambiarEstado

}