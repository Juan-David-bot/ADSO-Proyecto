
<script setup>
import { computed } from 'vue'

import {
    UserRound,
    MapPin,
    Package,
    PawPrint,
    CalendarDays,
    ClipboardList,
    ShieldCheck,
    LogOut,
    ChevronRight
} from 'lucide-vue-next'

import { useAuthStore } from '../../stores/auth'

// Conectar con Pinia
const auth = useAuthStore()

// Recibir la sección seleccionada
defineProps({
    seccionActiva: {
        type: String,
        required: true
    }
})

// Eventos enviados al componente padre
const emit = defineEmits([
    'cambiar-seccion',
    'cerrar-sesion'
])

// Opciones del menú
const opciones = [
    {
        id: 'datos',
        nombre: 'Mis datos personales',
        icono: UserRound
    },
    {
        id: 'direcciones',
        nombre: 'Mis direcciones',
        icono: MapPin
    },
    {
        id: 'pedidos',
        nombre: 'Mis pedidos',
        icono: Package
    },
    {
        id: 'mascotas',
        nombre: 'Mis mascotas',
        icono: PawPrint
    },
    {
        id: 'citas',
        nombre: 'Mis citas veterinarias',
        icono: CalendarDays
    },
    {
        id: 'historial',
        nombre: 'Historial veterinario',
        icono: ClipboardList
    },
    {
        id: 'seguridad',
        nombre: 'Seguridad',
        icono: ShieldCheck
    }
]

// Obtener las iniciales del usuario
const iniciales = computed(() => {

    if (!auth.usuario) {
        return 'PZ'
    }

    const nombre =
        auth.usuario.nombre?.charAt(0) || ''

    const apellido =
        auth.usuario.apellido?.charAt(0) || ''

    return (nombre + apellido).toUpperCase() || 'PZ'

})

// Cambiar de sección
function cambiarSeccion(id) {
    emit('cambiar-seccion', id)
}

// Solicitar el cierre de sesión
function cerrarSesion() {
    emit('cerrar-sesion')
}
</script>

<template>

    <aside class="perfil-sidebar">

        <!-- Información del cliente -->

        <div class="usuario-informacion">

            <div class="avatar">
                {{ iniciales }}
            </div>

            <h2>
                {{ auth.nombreCompleto || 'Cliente PetZone' }}
            </h2>

            <p class="correo">
                {{ auth.usuario?.correo }}
            </p>

            <span class="tipo-usuario">

                <PawPrint :size="14" />

                Cliente PetZone

            </span>

        </div>

        <!-- Menú lateral -->

        <nav
            class="menu-perfil"
            aria-label="Menú de mi cuenta"
        >

            <button
                v-for="opcion in opciones"
                :key="opcion.id"
                type="button"
                class="opcion-menu"
                :class="{
                    activa: seccionActiva === opcion.id
                }"
                :aria-current="seccionActiva === opcion.id
                    ? 'page'
                    : undefined"
                @click="cambiarSeccion(opcion.id)"
            >

                <component
                    :is="opcion.icono"
                    :size="20"
                />

                <span>{{ opcion.nombre }}</span>

                <ChevronRight
                    :size="16"
                    class="flecha"
                />

            </button>

        </nav>

        <!-- Cerrar sesión -->

        <div class="acciones-perfil">

            <button
                type="button"
                class="btn-cerrar-sesion"
                @click="cerrarSesion"
            >

                <LogOut :size="20" />

                Cerrar sesión

            </button>

        </div>

    </aside>

</template>

<style scoped>

/* Contenedor principal */

.perfil-sidebar {
    background-color: var(--color-blanco);
    border: 1px solid var(--color-borde);
    border-radius: 18px;
    overflow: hidden;
}

/* Información del usuario */

.usuario-informacion {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 30px 20px;
    text-align: center;
    border-bottom: 1px solid var(--color-borde);
}

.avatar {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 85px;
    height: 85px;
    margin-bottom: 15px;
    background: linear-gradient(
        135deg,
        #173B63,
        #366A9F
    );
    color: white;
    border-radius: 50%;
    font-size: 30px;
    font-weight: 700;
    letter-spacing: 1px;
}

.usuario-informacion h2 {
    color: var(--color-primario);
    font-size: 19px;
    margin-bottom: 7px;
    overflow-wrap: anywhere;
}

.correo {
    color: var(--color-texto-secundario);
    font-size: 12px;
    max-width: 100%;
    overflow-wrap: anywhere;
}

.tipo-usuario {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    margin-top: 15px;
    padding: 7px 12px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 20px;
    font-size: 11px;
    font-weight: 600;
}

/* Menú lateral */

.menu-perfil {
    display: flex;
    flex-direction: column;
    gap: 6px;
    padding: 16px;
}

.opcion-menu {
    display: flex;
    align-items: center;
    gap: 11px;
    width: 100%;
    padding: 14px 12px;
    background-color: transparent;
    color: var(--color-texto-secundario);
    border: none;
    border-radius: 9px;
    text-align: left;
    font-size: 13px;
    font-weight: 500;
    cursor: pointer;
    transition: var(--transicion);
}

.opcion-menu svg {
    flex-shrink: 0;
}

.opcion-menu span {
    flex: 1;
}

.opcion-menu .flecha {
    opacity: 0.5;
}

.opcion-menu:hover {
    background-color: #F4F7FB;
    color: var(--color-primario);
}

.opcion-menu.activa {
    background-color: #E8EFF7;
    color: var(--color-primario);
    font-weight: 700;
}

.opcion-menu.activa .flecha {
    opacity: 1;
}

/* Cerrar sesión */

.acciones-perfil {
    padding: 16px;
    border-top: 1px solid var(--color-borde);
}

.btn-cerrar-sesion {
    display: flex;
    align-items: center;
    justify-content: flex-start;
    gap: 11px;
    width: 100%;
    padding: 14px 12px;
    background-color: transparent;
    color: #DC2626;
    border: none;
    border-radius: 9px;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-cerrar-sesion:hover {
    background-color: #FDECEC;
}

/* Accesibilidad */

.opcion-menu:focus-visible,
.btn-cerrar-sesion:focus-visible {
    outline: 2px solid var(--color-primario);
    outline-offset: 2px;
}

/* Diseño responsive */

@media (max-width: 800px) {

    .menu-perfil {
        display: grid;
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    .usuario-informacion {
        padding: 24px 15px;
    }

}

@media (max-width: 480px) {

    .menu-perfil {
        grid-template-columns: 1fr;
    }

}

</style>
