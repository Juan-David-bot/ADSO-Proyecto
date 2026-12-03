
<script setup>
import { ref, computed } from 'vue'
import { RouterLink, useRouter } from 'vue-router'

// Componentes del perfil
import ProfileSidebar from '../../components/profile/ProfileSidebar.vue'
import PersonalData from '../../components/profile/PersonalData.vue'
import ProfileAddresses from '../../components/profile/ProfileAddresses.vue'
import ProfileOrders from '../../components/profile/ProfileOrders.vue'
import ProfilePets from '../../components/profile/ProfilePets.vue'
import ProfileAppointments from '../../components/profile/ProfileAppointments.vue'
import ProfileMedicalHistory from '../../components/profile/ProfileMedicalHistory.vue'
import ProfileSecurity from '../../components/profile/ProfileSecurity.vue'

// Iconos
import {
    ChevronRight,
    UserRound,
    MapPin,
    Package,
    PawPrint,
    CalendarDays,
    ClipboardList,
    ShieldCheck,
    LogOut,
    X
} from 'lucide-vue-next'

// Store de autenticación
import { useAuthStore } from '../../stores/auth'

// Configuración
const router = useRouter()
const auth = useAuthStore()

// Sección seleccionada
const seccionActiva = ref('datos')

// Confirmación de cierre de sesión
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

    seguridad: {
        titulo: 'Seguridad',
        descripcion: 'Administra la seguridad de tu cuenta.',
        icono: ShieldCheck
    }

}

// Obtener la información de la sección actual
const seccionActual = computed(() => {

    return secciones[seccionActiva.value]

})

// Cambiar de sección
function cambiarSeccion(id) {

    if (Object.hasOwn(secciones, id)) {

        seccionActiva.value = id

    }

}

// Cerrar la sesión del usuario
async function confirmarCierreSesion() {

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

        <div class="breadcrumb">

            <RouterLink to="/">Inicio</RouterLink>

            <ChevronRight :size="15" />

            <span>Mi cuenta</span>

        </div>

        <!-- Banner del perfil -->

        <div class="perfil-banner">

            <div>

                <span class="etiqueta">

                    TU ESPACIO PERSONAL

                </span>

                <h1>Mi cuenta</h1>

                <p>

                    Administra tu información y actividades
                    en PetZone desde un solo lugar.

                </p>

            </div>

            <div class="banner-icono">

                <UserRound
                    :size="65"
                    :stroke-width="1.5"
                />

            </div>

        </div>

        <!-- Contenido del perfil -->

        <div class="perfil-contenido">

            <!-- Menú lateral -->

            <ProfileSidebar
                :seccion-activa="seccionActiva"
                @cambiar-seccion="cambiarSeccion"
                @cerrar-sesion="mostrarConfirmacion = true"
            />

            <!-- Sección seleccionada -->

            <main class="panel-perfil">

                <!-- Encabezado dinámico -->

                <div class="encabezado-seccion">

                    <div class="icono-seccion">

                        <component
                            :is="seccionActual.icono"
                            :size="25"
                        />

                    </div>

                    <div>

                        <h2>{{ seccionActual.titulo }}</h2>

                        <p>{{ seccionActual.descripcion }}</p>

                    </div>

                </div>

                <!-- Datos personales -->

                <PersonalData
                    v-if="seccionActiva === 'datos'"
                />

                <!-- Mis direcciones -->

                <ProfileAddresses
                    v-else-if="seccionActiva === 'direcciones'"
                />

                <!-- Mis pedidos -->

                <ProfileOrders
                    v-else-if="seccionActiva === 'pedidos'"
                />

                <!-- Mis mascotas -->

                <ProfilePets
                    v-else-if="seccionActiva === 'mascotas'"
                />

                <!-- Mis citas veterinarias -->

                <ProfileAppointments
                    v-else-if="seccionActiva === 'citas'"
                />

                <!-- Historial veterinario -->

                <ProfileMedicalHistory
                    v-else-if="seccionActiva === 'historial'"
                />

                <!-- Seguridad -->

                <ProfileSecurity
                    v-else-if="seccionActiva === 'seguridad'"
                />

                <!-- Secciones pendientes -->

                <div
                    v-else
                    class="seccion-pendiente"
                >

                    <div class="icono-pendiente">

                        <component
                            :is="seccionActual.icono"
                            :size="65"
                            :stroke-width="1.5"
                        />

                    </div>

                    <h3>{{ seccionActual.titulo }}</h3>

                    <p>{{ seccionActual.descripcion }}</p>

                    <span class="estado-pendiente">

                        Próximamente

                    </span>

                </div>

            </main>

        </div>

        <!-- Confirmación de cierre de sesión -->

        <Teleport to="body">

            <Transition name="modal">

                <div
                    v-if="mostrarConfirmacion"
                    class="modal-fondo"
                    @click.self="mostrarConfirmacion = false"
                    @keydown.esc="mostrarConfirmacion = false"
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
                            @click="mostrarConfirmacion = false"
                        >

                            <X :size="22" />

                        </button>

                        <div class="icono-modal">

                            <LogOut :size="35" />

                        </div>

                        <h2 id="titulo-cerrar-sesion">

                            ¿Cerrar sesión?

                        </h2>

                        <p>

                            Puedes volver a iniciar sesión
                            cuando quieras para acceder
                            a tu cuenta.

                        </p>

                        <div class="modal-acciones">

                            <button
                                type="button"
                                class="btn-cancelar"
                                @click="mostrarConfirmacion = false"
                            >

                                Cancelar

                            </button>

                            <button
                                type="button"
                                class="btn-confirmar"
                                @click="confirmarCierreSesion"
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

/* Sección principal */

.perfil {
    padding-top: 25px;
    padding-bottom: 70px;
}

/* Ruta de navegación */

.breadcrumb {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 22px;
    color: var(--color-texto-secundario);
    font-size: 13px;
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
    padding: 40px;
    margin-bottom: 35px;
    background: linear-gradient(
        120deg,
        #E8EFF7,
        #D7E5F3
    );
    border-radius: 22px;
}

.etiqueta {
    display: block;
    margin-bottom: 8px;
    color: #B85B20;
    font-size: 12px;
    font-weight: 700;
    letter-spacing: 1px;
}

.perfil-banner h1 {
    color: var(--color-primario);
    font-size: clamp(30px, 4vw, 45px);
    margin-bottom: 10px;
}

.perfil-banner p {
    color: var(--color-texto-secundario);
    font-size: 15px;
    line-height: 1.7;
}

.banner-icono {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 115px;
    height: 115px;
    flex-shrink: 0;
    background-color: rgba(255, 255, 255, 0.65);
    color: var(--color-primario);
    border-radius: 50%;
}

/* Distribución principal */

.perfil-contenido {
    display: grid;
    grid-template-columns: 280px minmax(0, 1fr);
    gap: 25px;
    align-items: start;
}

/* Panel de información */

.panel-perfil {
    min-height: 540px;
    padding: 30px;
    background-color: var(--color-blanco);
    border: 1px solid var(--color-borde);
    border-radius: 18px;
}

.encabezado-seccion {
    display: flex;
    align-items: center;
    gap: 14px;
    padding-bottom: 25px;
    margin-bottom: 30px;
    border-bottom: 1px solid var(--color-borde);
}

.icono-seccion {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 52px;
    height: 52px;
    flex-shrink: 0;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 12px;
}

.encabezado-seccion h2 {
    color: var(--color-primario);
    font-size: 23px;
    margin-bottom: 6px;
}

.encabezado-seccion p {
    color: var(--color-texto-secundario);
    font-size: 13px;
    line-height: 1.6;
}

/* Datos personales */

.grid-datos {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 23px;
}

.campo {
    display: flex;
    flex-direction: column;
    gap: 9px;
    min-width: 0;
}

.campo label {
    color: var(--color-primario);
    font-size: 13px;
    font-weight: 600;
}

.valor {
    min-height: 48px;
    padding: 14px;
    background-color: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 9px;
    color: var(--color-texto);
    font-size: 14px;
    overflow-wrap: anywhere;
}

/* Aviso informativo */

.aviso {
    display: flex;
    align-items: flex-start;
    gap: 11px;
    padding: 16px;
    margin-top: 30px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 10px;
}

.aviso svg {
    flex-shrink: 0;
}

.aviso p {
    font-size: 12px;
    line-height: 1.7;
}

/* Secciones pendientes */

.seccion-pendiente {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    min-height: 350px;
    padding: 30px 15px;
    text-align: center;
}

.icono-pendiente {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 125px;
    height: 125px;
    margin-bottom: 25px;
    background-color: #F4F7FB;
    color: var(--color-primario);
    border-radius: 50%;
}

.seccion-pendiente h3 {
    color: var(--color-primario);
    font-size: 22px;
    margin-bottom: 12px;
}

.seccion-pendiente p {
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.7;
}

.estado-pendiente {
    display: inline-flex;
    margin-top: 20px;
    padding: 8px 15px;
    background-color: #FFF3E8;
    color: #B85B20;
    border-radius: 20px;
    font-size: 12px;
    font-weight: 600;
}

/* Ventana de confirmación */

.modal-fondo {
    position: fixed;
    inset: 0;
    z-index: 9999;
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 20px;
    background-color: rgba(15, 23, 42, 0.55);
    backdrop-filter: blur(3px);
}

.modal-contenido {
    position: relative;
    width: 100%;
    max-width: 430px;
    padding: 35px;
    background-color: white;
    border-radius: 20px;
    text-align: center;
    box-shadow: 0 15px 50px rgba(0, 0, 0, 0.15);
}

.btn-cerrar {
    position: absolute;
    top: 15px;
    right: 15px;
    display: flex;
    align-items: center;
    justify-content: center;
    border: none;
    background-color: transparent;
    color: #64748B;
    cursor: pointer;
}

.icono-modal {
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
    color: var(--color-primario);
    font-size: 24px;
    margin-bottom: 12px;
}

.modal-contenido p {
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.7;
    margin-bottom: 25px;
}

.modal-acciones {
    display: flex;
    gap: 12px;
}

.btn-cancelar,
.btn-confirmar {
    flex: 1;
    padding: 13px 10px;
    border-radius: 9px;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
}

.btn-cancelar {
    border: 1px solid var(--color-borde);
    background-color: white;
    color: var(--color-primario);
}

.btn-cancelar:hover {
    background-color: #F4F7FB;
}

.btn-confirmar {
    background-color: #DC2626;
    color: white;
    border: none;
}

.btn-confirmar:hover {
    background-color: #B91C1C;
}

/* Animación */

.modal-enter-active,
.modal-leave-active {
    transition: opacity 0.25s ease;
}

.modal-enter-from,
.modal-leave-to {
    opacity: 0;
}

/* Diseño responsive */

@media (max-width: 1000px) {

    .perfil-contenido {
        grid-template-columns: 245px minmax(0, 1fr);
        gap: 18px;
    }

    .panel-perfil {
        padding: 24px;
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

    .banner-icono {
        display: none;
    }

    .grid-datos {
        grid-template-columns: 1fr;
    }

    .panel-perfil {
        padding: 20px;
    }

    .encabezado-seccion h2 {
        font-size: 19px;
    }

    .modal-contenido {
        padding: 25px;
    }

    .modal-acciones {
        flex-direction: column;
    }

}

</style>
