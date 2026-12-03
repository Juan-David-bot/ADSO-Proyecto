
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

// Clave de la sesión administrativa
const CLAVE_SESION = 'petzone_admin_sesion_demo'

// Permisos de cada rol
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

// Nombres de los roles
const NOMBRES_ROLES = {
    administrador: 'Administrador',
    vendedor: 'Vendedor',
    inventario: 'Encargado de inventario',
    veterinario: 'Veterinario',
    adopciones: 'Encargado de adopciones'
}

// Usuarios ficticios de demostración
const EMPLEADOS_DEMO = [

    {
        id: 1,
        nombre: 'Administrador',
        apellido: 'PetZone',
        correo: 'admin@petzone.example',
        contrasena: 'PetZone123',
        rol: 'administrador',
        estado: 'activo'
    },

    {
        id: 2,
        nombre: 'Daniel',
        apellido: 'García',
        correo: 'ventas@petzone.example',
        contrasena: 'PetZone123',
        rol: 'vendedor',
        estado: 'activo'
    },

    {
        id: 3,
        nombre: 'Laura',
        apellido: 'Martínez',
        correo: 'inventario@petzone.example',
        contrasena: 'PetZone123',
        rol: 'inventario',
        estado: 'activo'
    },

    {
        id: 4,
        nombre: 'Andrés',
        apellido: 'Ramírez',
        correo: 'veterinaria@petzone.example',
        contrasena: 'PetZone123',
        rol: 'veterinario',
        estado: 'activo'
    },

    {
        id: 5,
        nombre: 'Valentina',
        apellido: 'Torres',
        correo: 'adopciones@petzone.example',
        contrasena: 'PetZone123',
        rol: 'adopciones',
        estado: 'activo'
    }

]

// Obtener información pública del empleado
// No incluir la contraseña en la sesión
function obtenerDatosEmpleado(empleado) {

    return {
        id: empleado.id,
        nombre: empleado.nombre,
        apellido: empleado.apellido,
        correo: empleado.correo,
        rol: empleado.rol,
        estado: empleado.estado
    }

}

// Recuperar sesión de demostración
function cargarSesion() {

    try {

        const datos = sessionStorage.getItem(CLAVE_SESION)

        if (!datos) {
            return null
        }

        const sesion = JSON.parse(datos)

        const empleado = EMPLEADOS_DEMO.find(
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

        console.error(
            'Error al recuperar la sesión administrativa:',
            error
        )

        return null

    }

}

// Store administrativo
export const useAdminAuthStore = defineStore(
    'adminAuth',
    () => {

        // Estado
        const usuario = ref(cargarSesion())

        // Verificar autenticación
        const autenticado = computed(() => {
            return usuario.value !== null
        })

        // Nombre completo
        const nombreCompleto = computed(() => {

            if (!usuario.value) {
                return ''
            }

            return `${usuario.value.nombre} ${usuario.value.apellido}`.trim()

        })

        // Rol actual
        const rol = computed(() => {
            return usuario.value?.rol || null
        })

        // Nombre visible del rol
        const nombreRol = computed(() => {
            return NOMBRES_ROLES[rol.value] || ''
        })

        // Permisos del empleado
        const permisos = computed(() => {
            return PERMISOS_ROLES[rol.value] || []
        })

        // Verificar administrador
        const esAdministrador = computed(() => {
            return rol.value === 'administrador'
        })

        // Consultar un permiso
        function tienePermiso(permiso) {

            if (!autenticado.value) {
                return false
            }

            return permisos.value.includes(permiso)

        }

        // Consultar múltiples permisos
        function tienePermisos(lista) {

            if (!autenticado.value) {
                return false
            }

            return lista.every(
                permiso => tienePermiso(permiso)
            )

        }

        // Guardar sesión administrativa
        function guardarSesion() {

            try {

                if (usuario.value) {

                    sessionStorage.setItem(
                        CLAVE_SESION,
                        JSON.stringify(usuario.value)
                    )

                } else {

                    sessionStorage.removeItem(
                        CLAVE_SESION
                    )

                }

            } catch (error) {

                console.error(
                    'Error al guardar la sesión administrativa:',
                    error
                )

            }

        }

        // Inicio de sesión de demostración
        function iniciarSesionDemo(correo, contrasena) {

            // Validar campos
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

            const correoNormalizado = correo
                .trim()
                .toLowerCase()

            // Buscar empleado
            const empleado = EMPLEADOS_DEMO.find(
                item =>
                    item.correo === correoNormalizado &&
                    item.contrasena === contrasena
            )

            // Credenciales incorrectas
            if (!empleado) {

                return {
                    exito: false,
                    mensaje: 'El correo o la contraseña son incorrectos.'
                }

            }

            // Verificar estado
            if (empleado.estado !== 'activo') {

                return {
                    exito: false,
                    mensaje: 'No tienes acceso al panel administrativo.'
                }

            }

            // Crear sesión
            usuario.value = obtenerDatosEmpleado(empleado)

            guardarSesion()

            return {
                exito: true,
                mensaje: 'Sesión administrativa de demostración iniciada.'
            }

        }

        // Cerrar sesión administrativa
        function cerrarSesion() {

            usuario.value = null

            guardarSesion()

        }

        return {
            usuario,
            autenticado,
            nombreCompleto,
            rol,
            nombreRol,
            permisos,
            esAdministrador,
            tienePermiso,
            tienePermisos,
            iniciarSesionDemo,
            cerrarSesion
        }

    }
)
