
<script setup>
import { computed } from 'vue'

import {
    UserRound,
    MapPin,
    Package,
    PawPrint,
    CalendarDays,
    ClipboardList,
    HeartHandshake,
    ShieldCheck,
    LogOut,
    ChevronRight
} from 'lucide-vue-next'

import { useAuthStore } from '../../stores/auth'

const auth = useAuthStore()

defineProps({
    seccionActiva: {
        type: String,
        required: true
    }
})

const emit = defineEmits([
    'cambiar-seccion',
    'cerrar-sesion'
])

// Opciones del perfil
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
        id: 'adopciones',
        nombre: 'Mis solicitudes de adopción',
        icono: HeartHandshake
    },
    {
        id: 'seguridad',
        nombre: 'Seguridad',
        icono: ShieldCheck
    }
]

// Iniciales del usuario
const iniciales = computed(() => {

    if (!auth.usuario) {
        return 'PZ'
    }

    const nombre = auth.usuario.nombre?.charAt(0) || ''
    const apellido = auth.usuario.apellido?.charAt(0) || ''

    return (nombre + apellido).toUpperCase() || 'PZ'

})

// Cambiar sección
function cambiarSeccion(id) {
    emit('cambiar-seccion', id)
}

// Cerrar sesión
function cerrarSesion() {
    emit('cerrar-sesion')
}
</script>

<template>

    <aside class="perfil-sidebar">

        <!-- Información del usuario -->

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

        <!-- Menú del perfil -->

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
                :aria-current="
                    seccionActiva === opcion.id
                        ? 'page'
                        : undefined
                "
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

.perfil-sidebar {
    background-color: var(--color-blanco);
    border: 1px solid var(--color-borde);
    border-radius: 18px;
    overflow: hidden;
}

/* Información del usuario */

.usuario-informacion {
    padding: 30px 20px;
    border-bottom: 1px solid var(--color-borde);
    text-align: center;
}

.avatar {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 85px;
    height: 85px;
    margin: 0 auto 18px;
    background: linear-gradient(
        135deg,
        #173B63,
        #366A9F
    );
    color: white;
    border-radius: 50%;
    font-size: 30px;
    font-weight: 700;
}

.usuario-informacion h2 {
    margin-bottom: 8px;
    color: var(--color-primario);
    font-size: 19px;
    overflow-wrap: anywhere;
}

.correo {
    margin-bottom: 15px;
    color: var(--color-texto-secundario);
    font-size: 12px;
    overflow-wrap: anywhere;
}

.tipo-usuario {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 7px 12px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 20px;
    font-size: 11px;
    font-weight: 600;
}

/* Menú del perfil */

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
    font-family: inherit;
    font-size: 13px;
    text-align: left;
    cursor: pointer;
    transition: var(--transicion);
}

.opcion-menu > svg {
    flex-shrink: 0;
}

.opcion-menu span {
    flex: 1;
    line-height: 1.5;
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

.flecha {
    margin-left: auto;
}

/* Cerrar sesión */

.acciones-perfil {
    padding: 16px;
    border-top: 1px solid var(--color-borde);
}

.btn-cerrar-sesion {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    width: 100%;
    padding: 14px;
    background-color: #FFF1F1;
    color: #DC2626;
    border: 1px solid #FECACA;
    border-radius: 9px;
    font-family: inherit;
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
    outline-offset: 3px;
}

/* Responsive */

@media (max-width: 800px) {

    .menu-perfil {
        display: grid;
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

}

@media (max-width: 480px) {

    .menu-perfil {
        grid-template-columns: 1fr;
    }

    .usuario-informacion {
        padding: 25px 15px;
    }

}

@media (prefers-reduced-motion: reduce) {

    .opcion-menu,
    .btn-cerrar-sesion {
        transition: none;
    }

}

</style>
