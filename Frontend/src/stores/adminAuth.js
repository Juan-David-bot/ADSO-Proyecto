
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

import {
    empleadosAdmin,
    rolesEmpleados
} from '../data/admin/empleadosAdmin'

const CLAVE_SESION = 'petzone_admin_sesion_demo'

// Permisos por rol
const PERMISOS_ROLES = {
    administrador: [
        'dashboard',
        'clientes',
        'empleados',
        'categorias',
        'productos',
        'inventario',
        'pedidos',
        'pagos',
        'veterinaria',
        'mascotas',
        'adopciones',
        'reportes',
        'configuracion'
    ],

    vendedor: [
        'dashboard',
        'clientes',
        'productos',
        'pedidos',
        'pagos'
    ],

    inventario: [
        'dashboard',
        'categorias',
        'productos',
        'inventario'
    ],

    veterinario: [
        'dashboard',
        'veterinaria',
        'mascotas',
        'historial_clinico'
    ],

    adopciones: [
        'dashboard',
        'adopciones'
    ]
}

// Excluir contraseña de los datos públicos
function obtenerDatosEmpleado(empleado) {
    const datos = { ...empleado }
    delete datos.contrasena

    return datos
}

function fechaLocal() {
    const fecha = new Date()

    return [
        fecha.getFullYear(),
        String(fecha.getMonth() + 1).padStart(2, '0'),
        String(fecha.getDate()).padStart(2, '0')
    ].join('-')
}

function cargarSesion(empleados) {
    try {
        const datos = sessionStorage.getItem(CLAVE_SESION)

        if (!datos) {
            return null
        }

        const sesion = JSON.parse(datos)

        const empleado = empleados.find(
            item =>
                item.id === sesion?.id &&
                item.correo === sesion?.correo &&
                item.estado === 'activo'
        )

        if (!empleado) {
            sessionStorage.removeItem(CLAVE_SESION)
            return null
        }

        return obtenerDatosEmpleado(empleado)

    } catch (error) {
        console.error('Error al recuperar la sesión:', error)
        return null
    }
}

export const useAdminAuthStore = defineStore('adminAuth', () => {

    // Empleados de demostración en memoria
    const empleados = ref(
        empleadosAdmin.map(empleado => ({ ...empleado }))
    )

    const usuario = ref(
        cargarSesion(empleados.value)
    )

    const autenticado = computed(() => {
        return usuario.value !== null
    })

    const nombreCompleto = computed(() => {
        if (!usuario.value) {
            return ''
        }

        return `${usuario.value.nombre} ${usuario.value.apellido}`.trim()
    })

    const rol = computed(() => {
        return usuario.value?.rol || null
    })

    const nombreRol = computed(() => {
        return rolesEmpleados.find(
            item => item.id === rol.value
        )?.nombre || ''
    })

    const permisos = computed(() => {
        return PERMISOS_ROLES[rol.value] || []
    })

    const esAdministrador = computed(() => {
        return rol.value === 'administrador'
    })

    // Listado sin contraseñas
    const listadoEmpleados = computed(() => {
        if (!esAdministrador.value) {
            return []
        }

        return empleados.value.map(
            obtenerDatosEmpleado
        )
    })

    function tienePermiso(permiso) {
        return autenticado.value &&
            permisos.value.includes(permiso)
    }

    function tienePermisos(lista) {
        return autenticado.value &&
            lista.every(permiso => tienePermiso(permiso))
    }

    function guardarSesion() {
        try {
            if (usuario.value) {
                sessionStorage.setItem(
                    CLAVE_SESION,
                    JSON.stringify({
                        id: usuario.value.id,
                        correo: usuario.value.correo
                    })
                )
            } else {
                sessionStorage.removeItem(CLAVE_SESION)
            }

        } catch (error) {
            console.error('Error al guardar la sesión:', error)
        }
    }

    function iniciarSesionDemo(correo, contrasena) {
        if (
            typeof correo !== 'string' ||
            typeof contrasena !== 'string' ||
            !correo.trim() ||
            !contrasena
        ) {
            return {
                exito: false,
                mensaje: 'Completa todos los campos.'
            }
        }

        const empleado = empleados.value.find(
            item =>
                item.correo === correo.trim().toLowerCase() &&
                item.contrasena === contrasena
        )

        if (!empleado) {
            return {
                exito: false,
                mensaje: 'El correo o la contraseña son incorrectos.'
            }
        }

        if (empleado.estado !== 'activo') {
            return {
                exito: false,
                mensaje: 'No tienes acceso al panel administrativo.'
            }
        }

        usuario.value = obtenerDatosEmpleado(empleado)

        guardarSesion()

        return {
            exito: true,
            mensaje: 'Sesión administrativa iniciada.'
        }
    }

    function cerrarSesion() {
        usuario.value = null
        guardarSesion()
    }

    // Validar datos del empleado
    function validarEmpleado(datos, idExcluir = null) {
        const errores = {}

        const campos = [
            'tipoDocumento',
            'numeroDocumento',
            'nombre',
            'apellido',
            'fechaNacimiento',
            'telefono',
            'correo',
            'rol'
        ]

        campos.forEach(campo => {
            if (!String(datos[campo] ?? '').trim()) {
                errores[campo] = 'Este campo es obligatorio.'
            }
        })

        if (!['CC', 'CE', 'PAS'].includes(datos.tipoDocumento)) {
            errores.tipoDocumento = 'Selecciona un documento válido.'
        }

        const documento = String(datos.numeroDocumento ?? '').trim()

        if (
            documento &&
            !/^[a-zA-Z0-9]{5,20}$/.test(documento)
        ) {
            errores.numeroDocumento =
                'Ingresa entre 5 y 20 caracteres alfanuméricos.'
        }

        if (
            datos.telefono &&
            !/^\d{10}$/.test(datos.telefono)
        ) {
            errores.telefono =
                'Ingresa un teléfono de 10 dígitos.'
        }

        const correo = String(datos.correo ?? '')
            .trim()
            .toLowerCase()

        if (
            correo &&
            !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(correo)
        ) {
            errores.correo = 'Ingresa un correo válido.'
        }

        if (!rolesEmpleados.some(item => item.id === datos.rol)) {
            errores.rol = 'Selecciona un rol válido.'
        }

        if (datos.fechaNacimiento) {
            const nacimiento = new Date(
                `${datos.fechaNacimiento}T00:00:00`
            )

            const fechaLimite = new Date()
            fechaLimite.setFullYear(
                fechaLimite.getFullYear() - 18
            )

            if (
                Number.isNaN(nacimiento.getTime()) ||
                nacimiento > fechaLimite
            ) {
                errores.fechaNacimiento =
                    'El empleado debe tener al menos 18 años.'
            }
        }

        if (
            idExcluir === null &&
            !datos.contrasena
        ) {
            errores.contrasena =
                'Ingresa una contraseña inicial.'
        }

        if (
            datos.contrasena &&
            datos.contrasena.length < 8
        ) {
            errores.contrasena =
                'Utiliza al menos 8 caracteres.'
        }

        // Verificar duplicados
        const documentoExiste = empleados.value.some(
            empleado =>
                empleado.id !== idExcluir &&
                empleado.numeroDocumento.toUpperCase() ===
                    documento.toUpperCase()
        )

        if (documentoExiste) {
            errores.numeroDocumento =
                'Este documento ya está registrado.'
        }

        const correoExiste = empleados.value.some(
            empleado =>
                empleado.id !== idExcluir &&
                empleado.correo === correo
        )

        if (correoExiste) {
            errores.correo =
                'Este correo ya está registrado.'
        }

        // Campos exclusivos de veterinarios
        if (datos.rol === 'veterinario') {
            const tarjeta = String(
                datos.tarjetaProfesional ?? ''
            ).trim()

            if (!tarjeta) {
                errores.tarjetaProfesional =
                    'Ingresa la tarjeta profesional.'
            } else if (
                empleados.value.some(
                    empleado =>
                        empleado.id !== idExcluir &&
                        empleado.tarjetaProfesional.toUpperCase() ===
                            tarjeta.toUpperCase()
                )
            ) {
                errores.tarjetaProfesional =
                    'Esta tarjeta profesional ya está registrada.'
            }

            if (!String(datos.especialidad ?? '').trim()) {
                errores.especialidad =
                    'Ingresa la especialidad.'
            }
        }

        return errores
    }

    function prepararDatos(datos) {
        return {
            tipoDocumento: datos.tipoDocumento,
            numeroDocumento: datos.numeroDocumento.trim(),
            nombre: datos.nombre.trim(),
            apellido: datos.apellido.trim(),
            fechaNacimiento: datos.fechaNacimiento,
            telefono: datos.telefono.trim(),
            correo: datos.correo.trim().toLowerCase(),
            rol: datos.rol,
            tarjetaProfesional:
                datos.rol === 'veterinario'
                    ? datos.tarjetaProfesional.trim()
                    : '',
            especialidad:
                datos.rol === 'veterinario'
                    ? datos.especialidad.trim()
                    : ''
        }
    }

    // Registrar empleado
    function registrarEmpleado(datos) {
        if (!esAdministrador.value) {
            return {
                exito: false,
                mensaje: 'No tienes permisos para registrar empleados.'
            }
        }

        const errores = validarEmpleado(datos)

        if (Object.keys(errores).length) {
            return {
                exito: false,
                errores,
                mensaje: 'Revisa los campos del formulario.'
            }
        }

        const id = Math.max(
            0,
            ...empleados.value.map(item => item.id)
        ) + 1

        const empleado = {
            id,
            ...prepararDatos(datos),
            contrasena: datos.contrasena,
            estado: 'activo',
            fechaRegistro: fechaLocal()
        }

        empleados.value.push(empleado)

        return {
            exito: true,
            mensaje: 'Empleado registrado correctamente en la demostración.'
        }
    }

    // Actualizar empleado
    function actualizarEmpleado(id, datos) {
        if (!esAdministrador.value) {
            return {
                exito: false,
                mensaje: 'No tienes permisos para modificar empleados.'
            }
        }

        const empleado = empleados.value.find(
            item => item.id === id
        )

        if (!empleado) {
            return {
                exito: false,
                mensaje: 'El empleado no existe.'
            }
        }

        if (
            id === usuario.value.id &&
            datos.rol !== empleado.rol
        ) {
            return {
                exito: false,
                mensaje: 'No puedes modificar tu propio rol.'
            }
        }

        const errores = validarEmpleado(datos, id)

        if (Object.keys(errores).length) {
            return {
                exito: false,
                errores,
                mensaje: 'Revisa los campos del formulario.'
            }
        }

        Object.assign(
            empleado,
            prepararDatos(datos)
        )

        // Si la contraseña está vacía, se conserva la anterior
        if (datos.contrasena) {
            empleado.contrasena = datos.contrasena
        }

        // Actualizar datos de la sesión propia
        if (id === usuario.value.id) {
            usuario.value = obtenerDatosEmpleado(empleado)
            guardarSesion()
        }

        return {
            exito: true,
            mensaje: 'Empleado actualizado correctamente en la demostración.'
        }
    }

    // Activar o inactivar empleado
    function cambiarEstadoEmpleado(id) {
        if (!esAdministrador.value) {
            return {
                exito: false,
                mensaje: 'No tienes permisos para cambiar estados.'
            }
        }

        if (id === usuario.value.id) {
            return {
                exito: false,
                mensaje: 'No puedes inactivar tu propia cuenta.'
            }
        }

        const empleado = empleados.value.find(
            item => item.id === id
        )

        if (!empleado) {
            return {
                exito: false,
                mensaje: 'El empleado no existe.'
            }
        }

        empleado.estado = empleado.estado === 'activo'
            ? 'inactivo'
            : 'activo'

        return {
            exito: true,
            mensaje: `Empleado ${empleado.estado} correctamente en la demostración.`
        }
    }

    return {
        usuario,
        autenticado,
        nombreCompleto,
        rol,
        nombreRol,
        permisos,
        esAdministrador,
        listadoEmpleados,
        tienePermiso,
        tienePermisos,
        iniciarSesionDemo,
        cerrarSesion,
        registrarEmpleado,
        actualizarEmpleado,
        cambiarEstadoEmpleado
    }
})
