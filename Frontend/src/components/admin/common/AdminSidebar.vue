
<script setup>
import { computed } from 'vue'
import { RouterLink, useRoute } from 'vue-router'

import {
    PawPrint,
    LayoutDashboard,
    Package,
    Layers,
    Warehouse,
    ShoppingCart,
    CreditCard,
    Users,
    Contact,
    Stethoscope,
    HeartHandshake,
    ChartNoAxesCombined,
    Settings,
    Store,
    LogOut,
    ChevronRight,
    X
} from 'lucide-vue-next'

// Store administrativo
import { useAdminAuthStore } from '../../../stores/adminAuth'

const route = useRoute()
const adminAuth = useAdminAuthStore()

const props = defineProps({
    colapsado: {
        type: Boolean,
        default: false
    },
    abiertoMovil: {
        type: Boolean,
        default: false
    }
})

const emit = defineEmits([
    'cerrar-menu',
    'cerrar-sesion'
])

// Opciones administrativas
const grupos = [
    {
        titulo: 'GENERAL',
        opciones: [
            {
                nombre: 'Dashboard',
                icono: LayoutDashboard,
                ruta: '/admin/dashboard',
                permiso: 'dashboard',
                habilitado: true
            }
        ]
    },
    {
        titulo: 'GESTIÓN COMERCIAL',
        opciones: [
            {
                nombre: 'Productos',
                icono: Package,
                ruta: '/admin/productos',
                permiso: 'productos',
                habilitado: false
            },
            {
                nombre: 'Categorías',
                icono: Layers,
                ruta: '/admin/categorias',
                permiso: 'categorias',
                habilitado: false
            },
            {
                nombre: 'Inventario',
                icono: Warehouse,
                ruta: '/admin/inventario',
                permiso: 'inventario',
                habilitado: false
            },
            {
                nombre: 'Pedidos',
                icono: ShoppingCart,
                ruta: '/admin/pedidos',
                permiso: 'pedidos',
                habilitado: false
            },
            {
                nombre: 'Pagos',
                icono: CreditCard,
                ruta: '/admin/pagos',
                permiso: 'pagos',
                habilitado: false
            }
        ]
    },
    {
        titulo: 'GESTIÓN DE PERSONAS',
        opciones: [
            {
                nombre: 'Clientes',
                icono: Users,
                ruta: '/admin/clientes',
                permiso: 'clientes',
                habilitado: false
            },
            {
                nombre: 'Empleados',
                icono: Contact,
                ruta: '/admin/empleados',
                permiso: 'empleados',
                habilitado: false
            }
        ]
    },
    {
        titulo: 'SERVICIOS Y BIENESTAR',
        opciones: [
            {
                nombre: 'Veterinaria',
                icono: Stethoscope,
                ruta: '/admin/veterinaria',
                permiso: 'veterinaria',
                habilitado: false
            },
            {
                nombre: 'Mascotas',
                icono: PawPrint,
                ruta: '/admin/mascotas',
                permiso: 'mascotas',
                habilitado: false
            },
            {
                nombre: 'Adopciones',
                icono: HeartHandshake,
                ruta: '/admin/adopciones',
                permiso: 'adopciones',
                habilitado: false
            }
        ]
    },
    {
        titulo: 'ADMINISTRACIÓN',
        opciones: [
            {
                nombre: 'Reportes',
                icono: ChartNoAxesCombined,
                ruta: '/admin/reportes',
                permiso: 'reportes',
                habilitado: false
            },
            {
                nombre: 'Configuración',
                icono: Settings,
                ruta: '/admin/configuracion',
                permiso: 'configuracion',
                habilitado: false
            }
        ]
    }
]

// Filtrar opciones según los permisos
const gruposVisibles = computed(() => {

    return grupos
        .map(grupo => ({

            ...grupo,

            opciones: grupo.opciones.filter(
                opcion => adminAuth.tienePermiso(
                    opcion.permiso
                )
            )

        }))
        .filter(grupo => grupo.opciones.length > 0)

})

// Determinar si el menú está contraído
const menuContraido = computed(() => {
    return props.colapsado && !props.abiertoMovil
})

// Determinar opción seleccionada
function esRutaActiva(ruta) {

    return route.path === ruta ||
        route.path.startsWith(`${ruta}/`)

}

// Cerrar menú móvil
function cerrarMenu() {
    emit('cerrar-menu')
}

// Solicitar cierre de sesión
function cerrarSesion() {
    emit('cerrar-sesion')
}
</script>

<template>

    <aside
        class="admin-sidebar"
        :class="{
            colapsado: menuContraido,
            'abierto-movil': abiertoMovil
        }"
    >

        <!-- Identidad de PetZone -->

        <div class="sidebar-encabezado">

            <RouterLink
                to="/admin/dashboard"
                class="marca"
                aria-label="Dashboard administrativo de PetZone"
                @click="cerrarMenu"
            >

                <div class="marca-icono">

                    <PawPrint
                        :size="29"
                        :stroke-width="2"
                    />

                </div>

                <div
                    v-if="!menuContraido"
                    class="marca-texto"
                >

                    <strong>PetZone</strong>

                    <span>Panel administrativo</span>

                </div>

            </RouterLink>

            <button
                type="button"
                class="btn-cerrar-movil"
                aria-label="Cerrar menú administrativo"
                @click="cerrarMenu"
            >

                <X :size="23" />

            </button>

        </div>

        <!-- Menú administrativo -->

        <nav
            class="sidebar-navegacion"
            aria-label="Navegación administrativa"
        >

            <div
                v-for="grupo in gruposVisibles"
                :key="grupo.titulo"
                class="grupo-menu"
            >

                <span
                    v-if="!menuContraido"
                    class="titulo-grupo"
                >

                    {{ grupo.titulo }}

                </span>

                <div class="lista-opciones">

                    <template
                        v-for="opcion in grupo.opciones"
                        :key="opcion.ruta"
                    >

                        <!-- Opciones habilitadas -->

                        <RouterLink
                            v-if="opcion.habilitado"
                            :to="opcion.ruta"
                            class="opcion-menu"
                            :class="{
                                activa: esRutaActiva(opcion.ruta)
                            }"
                            :title="opcion.nombre"
                            :aria-label="opcion.nombre"
                            @click="cerrarMenu"
                        >

                            <component
                                :is="opcion.icono"
                                :size="20"
                                class="icono-opcion"
                            />

                            <template v-if="!menuContraido">

                                <span class="nombre-opcion">

                                    {{ opcion.nombre }}

                                </span>

                                <ChevronRight
                                    v-if="esRutaActiva(opcion.ruta)"
                                    :size="16"
                                    class="flecha-opcion"
                                />

                            </template>

                        </RouterLink>

                        <!-- Módulos pendientes -->

                        <button
                            v-else
                            type="button"
                            class="opcion-menu pendiente"
                            :title="`${opcion.nombre} - Próximamente`"
                            :aria-label="`${opcion.nombre}, próximamente`"
                            disabled
                        >

                            <component
                                :is="opcion.icono"
                                :size="20"
                                class="icono-opcion"
                            />

                            <span
                                v-if="!menuContraido"
                                class="nombre-opcion"
                            >

                                {{ opcion.nombre }}

                            </span>

                        </button>

                    </template>

                </div>

            </div>

        </nav>

        <!-- Acciones inferiores -->

        <div class="sidebar-pie">

            <RouterLink
                to="/"
                class="opcion-menu"
                title="Ver tienda"
                aria-label="Ver tienda"
                @click="cerrarMenu"
            >

                <Store :size="20" />

                <span v-if="!menuContraido">
                    Ver tienda
                </span>

            </RouterLink>

            <button
                type="button"
                class="opcion-menu cerrar-sesion"
                title="Cerrar sesión"
                aria-label="Cerrar sesión administrativa"
                @click="cerrarSesion"
            >

                <LogOut :size="20" />

                <span v-if="!menuContraido">
                    Cerrar sesión
                </span>

            </button>

            <div
                v-if="!menuContraido"
                class="version-sistema"
            >

                PetZone · Administración

                <span>
                    Versión de desarrollo
                </span>

            </div>

        </div>

    </aside>

</template>

<style scoped>

/* Contenedor principal */

.admin-sidebar {
    position: fixed;
    top: 0;
    bottom: 0;
    left: 0;
    z-index: 1100;

    display: flex;
    flex-direction: column;

    width: var(--admin-sidebar-ancho);
    height: 100vh;
    height: 100dvh;

    background: linear-gradient(
        180deg,
        var(--admin-primario),
        var(--admin-primario-oscuro)
    );

    color: var(--admin-blanco);

    transition:
        width var(--admin-transicion),
        transform var(--admin-transicion);
}

.admin-sidebar.colapsado {
    width: var(--admin-sidebar-colapsado);
}

/* Encabezado */

.sidebar-encabezado {
    display: flex;
    align-items: center;
    justify-content: space-between;
    min-height: var(--admin-header-alto);
    padding: 16px 20px;
    border-bottom: 1px solid rgba(255, 255, 255, 0.1);
    flex-shrink: 0;
}

.marca {
    display: flex;
    align-items: center;
    gap: 12px;
    min-width: 0;
    color: white;
}

.marca-icono {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 43px;
    height: 43px;
    flex-shrink: 0;
    background-color: rgba(255, 145, 77, 0.15);
    color: var(--admin-secundario);
    border-radius: 11px;
}

.marca-texto {
    display: flex;
    flex-direction: column;
    gap: 5px;
    min-width: 0;
}

.marca-texto strong {
    color: white;
    font-size: 24px;
    font-weight: 800;
    letter-spacing: -0.5px;
}

.marca-texto span {
    color: #B6C9DF;
    font-size: 10px;
    white-space: nowrap;
}

.btn-cerrar-movil {
    display: none;
    align-items: center;
    justify-content: center;
    padding: 5px;
    border: none;
    background: transparent;
    color: white;
}

/* Navegación */

.sidebar-navegacion {
    flex: 1;
    min-height: 0;
    padding: 22px 13px;
    overflow-y: auto;
    overflow-x: hidden;
    scrollbar-width: thin;
    scrollbar-color: #426487 transparent;
}

.sidebar-navegacion::-webkit-scrollbar {
    width: 5px;
}

.sidebar-navegacion::-webkit-scrollbar-thumb {
    background-color: #426487;
    border-radius: 10px;
}

/* Grupos del menú */

.grupo-menu {
    margin-bottom: 24px;
}

.grupo-menu:last-child {
    margin-bottom: 0;
}

.titulo-grupo {
    display: block;
    padding: 0 12px;
    margin-bottom: 11px;
    color: #A3BBD3;
    font-size: 10px;
    font-weight: 700;
    letter-spacing: 0.7px;
    white-space: nowrap;
}

.lista-opciones {
    display: flex;
    flex-direction: column;
    gap: 4px;
}

/* Opciones */

.opcion-menu {
    position: relative;
    display: flex;
    align-items: center;
    gap: 12px;

    width: 100%;
    min-height: 43px;
    padding: 11px 13px;

    background-color: transparent;
    color: #D6E3F2;

    border: none;
    border-radius: 8px;

    font-family: inherit;
    font-size: 13px;
    font-weight: 500;
    text-align: left;
    text-decoration: none;

    cursor: pointer;
    transition: var(--admin-transicion);
}

.opcion-menu svg {
    flex-shrink: 0;
}

.nombre-opcion {
    flex: 1;
    white-space: nowrap;
}

.opcion-menu:hover:not(:disabled) {
    background-color: rgba(255, 255, 255, 0.08);
    color: white;
}

/* Opción seleccionada */

.opcion-menu.activa {
    background-color: rgba(255, 255, 255, 0.12);
    color: white;
    font-weight: 700;
}

.opcion-menu.activa::before {
    content: '';
    position: absolute;
    top: 9px;
    bottom: 9px;
    left: 0;
    width: 3px;
    background-color: var(--admin-secundario);
    border-radius: 0 5px 5px 0;
}

.opcion-menu.activa .icono-opcion,
.flecha-opcion {
    color: var(--admin-secundario);
}

/* Módulos pendientes */

.opcion-menu.pendiente {
    opacity: 0.65;
    cursor: not-allowed;
}

/* Parte inferior */

.sidebar-pie {
    display: flex;
    flex-direction: column;
    gap: 5px;
    padding: 15px 13px;
    border-top: 1px solid rgba(255, 255, 255, 0.1);
    flex-shrink: 0;
}

.cerrar-sesion {
    color: #FCA5A5;
}

.cerrar-sesion:hover:not(:disabled) {
    background-color: rgba(220, 38, 38, 0.15);
    color: #FECACA;
}

.version-sistema {
    display: flex;
    flex-direction: column;
    gap: 6px;
    padding: 14px 12px 4px;
    color: #A3BBD3;
    font-size: 10px;
    text-align: center;
}

.version-sistema span {
    color: #CBD5E1;
    font-size: 9px;
}

/* Menú contraído */

.colapsado .sidebar-encabezado {
    justify-content: center;
    padding: 16px 8px;
}

.colapsado .sidebar-navegacion {
    padding: 18px 12px;
}

.colapsado .opcion-menu {
    justify-content: center;
    padding: 12px 0;
}

.colapsado .grupo-menu {
    padding-bottom: 15px;
    margin-bottom: 15px;
    border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.colapsado .grupo-menu:last-child {
    padding-bottom: 0;
    margin-bottom: 0;
    border-bottom: none;
}

.colapsado .sidebar-pie {
    padding: 13px 12px;
}

/* Dispositivos móviles */

@media (max-width: 900px) {

    .admin-sidebar,
    .admin-sidebar.colapsado {
        width: min(var(--admin-sidebar-ancho), 85vw);
        transform: translateX(-100%);
        visibility: hidden;
    }

    .admin-sidebar.abierto-movil {
        transform: translateX(0);
        visibility: visible;
    }

    .btn-cerrar-movil {
        display: flex;
    }

}

@media (prefers-reduced-motion: reduce) {

    .admin-sidebar,
    .opcion-menu {
        transition: none;
    }

}

</style>
