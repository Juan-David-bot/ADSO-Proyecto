import { defineStore } from 'pinia'
import { computed } from 'vue'
import { useAuthStore } from './auth'

const MODULOS = {

    dashboard: 'dashboard.ver',

    clientes: 'clientes.ver',

    empleados: 'empleados.ver'

}

const MODULOS_PENDIENTES = [

    'categorias',
    'productos',
    'inventario',
    'pedidos',
    'pagos',
    'veterinaria',
    'mascotas',
    'historial_clinico',
    'adopciones',
    'reportes',
    'configuracion'

]

const ROLES = [

    'superadministrador',
    'administrador',
    'recursos_humanos',
    'vendedor',
    'inventario',
    'veterinario',
    'recepcionista',
    'adopciones'

]

export const useAdminAuthStore = defineStore(
    'adminAuth',
    () => {

        const auth = useAuthStore()

        // USUARIO ADMINISTRATIVO

        const usuario = computed(() => {

            const datos = auth.sesion

            if (
                !datos?.permisos?.includes(
                    'dashboard.ver'
                )
            ) {

                return null

            }

            return {

                ...datos,

                id: datos.idEmpleado,

                rol: ROLES.find(
                    rol => datos.roles?.includes(rol)
                ) || ''

            }

        })

        // ESTADO DE SESION

        const autenticado = computed(
            () => !!usuario.value
        )

        const nombreCompleto = computed(() =>

            usuario.value

                ? `${usuario.value.nombre} ${usuario.value.apellido}`.trim()

                : ''

        )

        const rol = computed(
            () => usuario.value?.rol || null
        )

        const nombreRol = computed(() => {

            if (!rol.value) {
                return ''
            }

            if (rol.value === 'recursos_humanos') {
                return 'Recursos humanos'
            }

            return rol.value
                .replaceAll('_', ' ')
                .replace(/^./, c => c.toUpperCase())

        })

        const permisos = computed(
            () => usuario.value?.permisos || []
        )

        const esAdministrador = computed(() =>

            [
                'superadministrador',
                'administrador'
            ].some(
                rol => usuario.value?.roles?.includes(rol)
            )

        )

        // PERMISOS

        function tienePermiso(permiso) {

            if (!autenticado.value) {
                return false
            }

            if (MODULOS_PENDIENTES.includes(permiso)) {

                return false

            }

            const permisoReal =
                MODULOS[permiso] || permiso

            return permisos.value.includes(
                permisoReal
            )

        }

        function tienePermisos(lista) {

            return lista.every(tienePermiso)

        }

        // INICIAR SESION

        function iniciarSesion(
            correo,
            contrasena
        ) {

            return auth.autenticar(
                correo,
                contrasena,
                true
            )

        }

        // CERRAR SESION

        function cerrarSesion() {

            return auth.cerrarSesion()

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

            iniciarSesion,

            cerrarSesion

        }

    }
)