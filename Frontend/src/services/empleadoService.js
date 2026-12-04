import api from './api'
import authService from './authService'

const URL = '/admin/empleados'

// LISTAR EMPLEADOS

async function listar() {

    const respuesta = await api.get(URL)

    return respuesta.data

}

// REGISTRAR EMPLEADO

async function registrar(datos) {

    await authService.obtenerCsrf()

    const respuesta = await api.post(URL, datos)

    return respuesta.data

}

// ACTUALIZAR EMPLEADO

async function actualizar(id, datos) {

    await authService.obtenerCsrf()

    const respuesta = await api.put(
        `${URL}/${id}`,
        datos
    )

    return respuesta.data

}

// CAMBIAR ESTADO DEL EMPLEADO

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