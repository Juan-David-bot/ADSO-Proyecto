import api from './api'
import authService from './authService'

const URL = '/admin/empleados'

// PREPARAR DATOS PARA SPRING BOOT

function prepararDatos(datos) {

    const { rol, ...informacion } = datos

    return {
        ...informacion,

        roles: Array.isArray(datos.roles)
            ? datos.roles
            : rol
                ? [rol]
                : []
    }

}

// LISTAR EMPLEADOS

async function listar() {

    const respuesta = await api.get(URL)

    return respuesta.data

}

// CONSULTAR EMPLEADO

async function consultar(id) {

    const respuesta = await api.get(
        `${URL}/${id}`
    )

    return respuesta.data

}

// REGISTRAR EMPLEADO

async function registrar(datos) {

    await authService.obtenerCsrf()

    const respuesta = await api.post(
        URL,
        prepararDatos(datos)
    )

    return respuesta.data

}

// ACTUALIZAR EMPLEADO

async function actualizar(id, datos) {

    await authService.obtenerCsrf()

    const respuesta = await api.put(
        `${URL}/${id}`,
        prepararDatos(datos)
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
    consultar,
    registrar,
    actualizar,
    cambiarEstado

}