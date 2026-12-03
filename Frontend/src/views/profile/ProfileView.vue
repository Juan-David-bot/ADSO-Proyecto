
<script setup>
import { ref, computed } from 'vue'

import {
    RouterLink,
    useRouter,
    useRoute
} from 'vue-router'

import {
    ChevronRight,
    UserRound,
    MapPin,
    Package,
    PawPrint,
    CalendarDays,
    ClipboardList,
    HeartHandshake,
    ShieldCheck,
    LogOut,
    X
} from 'lucide-vue-next'

// Componentes del perfil
import ProfileSidebar from '../../components/profile/ProfileSidebar.vue'
import PersonalData from '../../components/profile/PersonalData.vue'
import ProfileAddresses from '../../components/profile/ProfileAddresses.vue'
import ProfileOrders from '../../components/profile/ProfileOrders.vue'
import ProfilePets from '../../components/profile/ProfilePets.vue'
import ProfileAppointments from '../../components/profile/ProfileAppointments.vue'
import ProfileMedicalHistory from '../../components/profile/ProfileMedicalHistory.vue'
import ProfileAdoptions from '../../components/profile/ProfileAdoptions.vue'
import ProfileSecurity from '../../components/profile/ProfileSecurity.vue'

// Autenticación
import { useAuthStore } from '../../stores/auth'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()

// Estado de confirmación de cierre de sesión
const mostrarConfirmacion = ref(false)

// Información de las secciones
const secciones = {
    datos: {
        titulo: 'Mis datos personales',
        descripcion: 'Consulta y administra tu información personal.',
        icono: UserRound
    },
    direcciones: {
        titulo: 'Mis direcciones',
        descripcion: 'Administra tus direcciones de entrega.',
        icono: MapPin
    },
    pedidos: {
        titulo: 'Mis pedidos',
        descripcion: 'Consulta el historial de tus compras.',
        icono: Package
    },
    mascotas: {
        titulo: 'Mis mascotas',
        descripcion: 'Administra la información de tus mascotas.',
        icono: PawPrint
    },
    citas: {
        titulo: 'Mis citas veterinarias',
        descripcion: 'Consulta tus citas y servicios veterinarios.',
        icono: CalendarDays
    },
    historial: {
        titulo: 'Historial veterinario',
        descripcion: 'Consulta los registros clínicos y el seguimiento veterinario de tus mascotas.',
        icono: ClipboardList
    },
    adopciones: {
        titulo: 'Mis solicitudes de adopción',
        descripcion: 'Consulta el estado y seguimiento de tus solicitudes de adopción.',
        icono: HeartHandshake
    },
    seguridad: {
        titulo: 'Seguridad',
        descripcion: 'Administra la seguridad de tu cuenta.',
        icono: ShieldCheck
    }
}

// Recuperar sección desde la URL
const seccionActiva = computed(() => {

    const seccion = route.query.seccion

    if (
        typeof seccion === 'string' &&
        Object.hasOwn(secciones, seccion)
    ) {
        return seccion
    }

    return 'datos'

})

// Información de la sección seleccionada
const seccionActual = computed(() => {
    return secciones[seccionActiva.value]
})

// Cambiar sección del perfil
async function cambiarSeccion(id) {

    if (!Object.hasOwn(secciones, id)) {
        return
    }

    const query = {
        ...route.query
    }

    if (id === 'datos') {
        delete query.seccion
    } else {
        query.seccion = id
    }

    await router.replace({
        name: 'perfil',
        query
    })

}

// Mostrar confirmación
function solicitarCerrarSesion() {
    mostrarConfirmacion.value = true
}

// Cancelar cierre de sesión
function cancelarCerrarSesion() {
    mostrarConfirmacion.value = false
}

// Cerrar sesión
async function confirmarCerrarSesion() {

    mostrarConfirmacion.value = false

    auth.cerrarSesion()

    await router.replace('/login')

}
</script>

<template>

    <section
        v-if="auth.autenticado"
        class="perfil contenedor"
    >

        <!-- Ruta de navegación -->

        <nav
            class="breadcrumb"
            aria-label="Ruta de navegación"
        >

            <RouterLink to="/">
                Inicio
            </RouterLink>

            <ChevronRight :size="15" />

            <span>Mi cuenta</span>

        </nav>

        <!-- Banner -->

        <div class="perfil-banner">

            <div class="contenido-banner">

                <span class="subtitulo-banner">
                    MI ESPACIO PETZONE
                </span>

                <h1>Mi cuenta</h1>

                <p>
                    Administra tu información personal,
                    pedidos, mascotas y servicios
                    desde un solo lugar.
                </p>

            </div>

            <div class="icono-banner">

                <UserRound
                    :size="65"
                    :stroke-width="1.4"
                />

            </div>

        </div>

        <!-- Contenido del perfil -->

        <div class="perfil-contenido">

            <!-- Menú lateral -->

            <ProfileSidebar
                :seccion-activa="seccionActiva"
                @cambiar-seccion="cambiarSeccion"
                @cerrar-sesion="solicitarCerrarSesion"
            />

            <!-- Panel principal -->

            <main class="panel-perfil">

                <div class="encabezado-panel">

                    <div class="icono-panel">

                        <component
                            :is="seccionActual.icono"
                            :size="27"
                        />

                    </div>

                    <div class="informacion-panel">

                        <h2>
                            {{ seccionActual.titulo }}
                        </h2>

                        <p>
                            {{ seccionActual.descripcion }}
                        </p>

                    </div>

                </div>

                <!-- Datos personales -->

                <PersonalData
                    v-if="seccionActiva === 'datos'"
                />

                <!-- Direcciones -->

                <ProfileAddresses
                    v-else-if="seccionActiva === 'direcciones'"
                />

                <!-- Pedidos -->

                <ProfileOrders
                    v-else-if="seccionActiva === 'pedidos'"
                />

                <!-- Mascotas -->

                <ProfilePets
                    v-else-if="seccionActiva === 'mascotas'"
                />

                <!-- Citas veterinarias -->

                <ProfileAppointments
                    v-else-if="seccionActiva === 'citas'"
                />

                <!-- Historial veterinario -->

                <ProfileMedicalHistory
                    v-else-if="seccionActiva === 'historial'"
                />

                <!-- Solicitudes de adopción -->

                <ProfileAdoptions
                    v-else-if="seccionActiva === 'adopciones'"
                />

                <!-- Seguridad -->

                <ProfileSecurity
                    v-else-if="seccionActiva === 'seguridad'"
                />

            </main>

        </div>

        <!-- Confirmación de cierre de sesión -->

        <Teleport to="body">

            <Transition name="modal">

                <div
                    v-if="mostrarConfirmacion"
                    class="modal-fondo"
                    @click.self="cancelarCerrarSesion"
                    @keydown.esc="cancelarCerrarSesion"
                >

                    <div
                        class="modal-contenido"
                        role="dialog"
                        aria-modal="true"
                        aria-labelledby="titulo-cerrar-sesion"
                    >

                        <button
                            type="button"
                            class="btn-cerrar"
                            aria-label="Cerrar ventana"
                            @click="cancelarCerrarSesion"
                        >

                            <X :size="24" />

                        </button>

                        <div class="icono-confirmacion">

                            <LogOut :size="36" />

                        </div>

                        <h2 id="titulo-cerrar-sesion">

                            ¿Cerrar sesión?

                        </h2>

                        <p>
                            ¿Estás seguro de que deseas
                            cerrar tu sesión en PetZone?
                        </p>

                        <div class="modal-acciones">

                            <button
                                type="button"
                                class="btn-cancelar"
                                @click="cancelarCerrarSesion"
                            >
                                Cancelar
                            </button>

                            <button
                                type="button"
                                class="btn-confirmar"
                                @click="confirmarCerrarSesion"
                            >
                                Cerrar sesión
                            </button>

                        </div>

                    </div>

                </div>

            </Transition>

        </Teleport>

    </section>

</template>

<style scoped>

/* Contenedor principal */

.perfil {
    min-height: 70vh;
    padding-top: 20px;
    padding-bottom: 65px;
}

/* Ruta de navegación */

.breadcrumb {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 5px 0 25px;
    color: var(--color-texto-secundario);
    font-size: 13px;
}

.breadcrumb a {
    color: var(--color-texto-secundario);
    text-decoration: none;
}

.breadcrumb a:hover {
    color: var(--color-primario);
}

.breadcrumb span {
    color: var(--color-primario);
    font-weight: 600;
}

/* Banner */

.perfil-banner {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 25px;
    padding: 35px 40px;
    margin-bottom: 30px;
    background: linear-gradient(
        135deg,
        #173B63,
        #285785
    );
    border-radius: 18px;
}

.subtitulo-banner {
    display: inline-block;
    margin-bottom: 12px;
    color: #FFB477;
    font-size: 11px;
    font-weight: 700;
    letter-spacing: 1px;
}

.contenido-banner h1 {
    margin-bottom: 12px;
    color: white;
    font-family: var(--fuente-titulos);
    font-size: clamp(28px, 4vw, 40px);
}

.contenido-banner p {
    max-width: 650px;
    color: #D7E5F3;
    font-size: 14px;
    line-height: 1.8;
}

.icono-banner {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 110px;
    height: 110px;
    flex-shrink: 0;
    background-color: rgba(255, 255, 255, 0.1);
    color: white;
    border-radius: 20px;
}

/* Distribución del perfil */

.perfil-contenido {
    display: grid;
    grid-template-columns: 280px minmax(0, 1fr);
    align-items: start;
    gap: 25px;
}

/* Panel principal */

.panel-perfil {
    min-width: 0;
    min-height: 450px;
    padding: 30px;
    background-color: white;
    border: 1px solid var(--color-borde);
    border-radius: 18px;
}

.encabezado-panel {
    display: flex;
    align-items: center;
    gap: 15px;
    padding-bottom: 23px;
    margin-bottom: 25px;
    border-bottom: 1px solid var(--color-borde);
}

.icono-panel {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 55px;
    height: 55px;
    flex-shrink: 0;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 12px;
}

.informacion-panel {
    min-width: 0;
}

.informacion-panel h2 {
    margin-bottom: 8px;
    color: var(--color-primario);
    font-size: 22px;
    line-height: 1.4;
}

.informacion-panel p {
    color: var(--color-texto-secundario);
    font-size: 13px;
    line-height: 1.7;
}

/* Modal */

.modal-fondo {
    position: fixed;
    inset: 0;
    z-index: 9999;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 20px;
    background-color: rgba(15, 23, 42, 0.55);
    backdrop-filter: blur(3px);
}

.modal-contenido {
    position: relative;
    width: 100%;
    max-width: 430px;
    padding: 30px;
    background-color: white;
    border-radius: 18px;
    text-align: center;
}

.btn-cerrar {
    position: absolute;
    top: 15px;
    right: 15px;
    padding: 0;
    background-color: transparent;
    color: #64748B;
    border: none;
    cursor: pointer;
}

.icono-confirmacion {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 75px;
    height: 75px;
    margin: 0 auto 20px;
    background-color: #FDECEC;
    color: #DC2626;
    border-radius: 50%;
}

.modal-contenido h2 {
    margin-bottom: 15px;
    color: var(--color-primario);
    font-size: 24px;
}

.modal-contenido p {
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.8;
}

.modal-acciones {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 12px;
    margin-top: 25px;
}

.btn-cancelar,
.btn-confirmar {
    padding: 13px;
    border-radius: 9px;
    font-family: inherit;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-cancelar {
    background-color: white;
    color: var(--color-primario);
    border: 1px solid var(--color-borde);
}

.btn-cancelar:hover {
    background-color: #F4F7FB;
}

.btn-confirmar {
    background-color: #DC2626;
    color: white;
    border: 1px solid #DC2626;
}

.btn-confirmar:hover {
    background-color: #B91C1C;
}

/* Animaciones */

.modal-enter-active,
.modal-leave-active {
    transition: opacity 0.25s ease;
}

.modal-enter-from,
.modal-leave-to {
    opacity: 0;
}

/* Responsive */

@media (max-width: 1000px) {

    .perfil-contenido {
        grid-template-columns: 245px minmax(0, 1fr);
        gap: 18px;
    }

    .panel-perfil {
        padding: 23px;
    }

}

@media (max-width: 800px) {

    .perfil-contenido {
        grid-template-columns: 1fr;
    }

}

@media (max-width: 550px) {

    .perfil-banner {
        padding: 25px;
    }

    .icono-banner {
        display: none;
    }

    .panel-perfil {
        padding: 20px;
    }

    .informacion-panel h2 {
        font-size: 18px;
    }

    .icono-panel {
        width: 45px;
        height: 45px;
    }

    .modal-contenido {
        padding: 23px;
    }

    .modal-acciones {
        grid-template-columns: 1fr;
    }

}

@media (prefers-reduced-motion: reduce) {

    .modal-enter-active,
    .modal-leave-active,
    .btn-cancelar,
    .btn-confirmar {
        transition: none;
    }

}

</style>
