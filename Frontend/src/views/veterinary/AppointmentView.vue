
<script setup>
import { ref, computed, nextTick } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'

import {
    CalendarDays,
    ChevronRight,
    ArrowLeft,
    UserRoundCheck,
    AlertCircle,
    Info
} from 'lucide-vue-next'

// Componentes del agendamiento
import AppointmentForm from '../../components/veterinary/AppointmentForm.vue'
import AppointmentPayment from '../../components/veterinary/AppointmentPayment.vue'
import AppointmentSummary from '../../components/veterinary/AppointmentSummary.vue'
import AppointmentNotifications from '../../components/veterinary/AppointmentNotifications.vue'
import AppointmentConfirmation from '../../components/veterinary/AppointmentConfirmation.vue'

// Datos y sesión del usuario
import { serviciosVeterinarios } from '../../data/serviciosVeterinarios.js'
import { useAuthStore } from '../../stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

// Recuperar servicio seleccionado desde Veterinaria
const servicioInicial = serviciosVeterinarios.find(
    servicio =>
        servicio.id === Number(route.query.servicio) &&
        servicio.disponible
)

// Recuperar teléfono del perfil
const telefonoUsuario = String(
    auth.usuario?.telefono || ''
)

// Datos de la cita
const cita = ref({
    nombreMascota: '',
    especie: '',
    telefono: telefonoUsuario,
    idServicio: servicioInicial?.id || '',
    fecha: '',
    hora: '',
    motivo: '',
    metodoPago: ''
})

// Preferencias de notificación
const notificaciones = ref({
    enviarCorreo: true,
    correo: auth.usuario?.correo || '',
    enviarWhatsapp: false,
    whatsapp: telefonoUsuario
})

// Estados de la vista
const errores = ref([])
const procesando = ref(false)
const citaVerificada = ref(null)
const panelErrores = ref(null)

// Servicio seleccionado
const servicioSeleccionado = computed(() => {

    return serviciosVeterinarios.find(
        servicio =>
            servicio.id === Number(cita.value.idServicio) &&
            servicio.disponible
    ) || null

})

// Horarios permitidos de demostración
const horariosPermitidos = [
    '08:00',
    '09:00',
    '10:00',
    '11:00',
    '12:00',
    '14:00',
    '15:00',
    '16:00',
    '17:00'
]

// Validar correo electrónico
function correoValido(correo) {

    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(correo.trim())

}

// Validar teléfono colombiano
function telefonoValido(telefono) {

    return /^\d{10}$/.test(telefono.trim())

}

// Validar fecha
function fechaValida(fecha) {

    if (!/^\d{4}-\d{2}-\d{2}$/.test(fecha)) {
        return false
    }

    const valor = new Date(`${fecha}T12:00:00`)

    if (Number.isNaN(valor.getTime())) {
        return false
    }

    const anio = valor.getFullYear()
    const mes = String(valor.getMonth() + 1).padStart(2, '0')
    const dia = String(valor.getDate()).padStart(2, '0')

    // Evitar fechas inexistentes
    if (`${anio}-${mes}-${dia}` !== fecha) {
        return false
    }

    const hoy = new Date()
    hoy.setHours(0, 0, 0, 0)

    // No permitir fechas anteriores ni domingos
    return valor >= hoy && valor.getDay() !== 0

}

// Validar horario
function horarioValido(fecha, hora) {

    if (
        !fechaValida(fecha) ||
        !horariosPermitidos.includes(hora)
    ) {
        return false
    }

    const fechaHora = new Date(
        `${fecha}T${hora}:00`
    )

    return fechaHora > new Date()

}

// Validaciones generales
function validarCita() {

    const mensajes = []

    const datos = cita.value
    const servicio = servicioSeleccionado.value

    if (!auth.autenticado) {

        mensajes.push(
            'Debes iniciar sesión para solicitar una cita.'
        )

    }

    if (
        !datos.nombreMascota.trim() ||
        datos.nombreMascota.trim().length > 60
    ) {

        mensajes.push(
            'Ingresa un nombre válido para tu mascota.'
        )

    }

    if (!['Perro', 'Gato', 'Otro'].includes(datos.especie)) {

        mensajes.push(
            'Selecciona la especie de tu mascota.'
        )

    }

    if (!telefonoValido(datos.telefono)) {

        mensajes.push(
            'Ingresa un teléfono de contacto de 10 dígitos.'
        )

    }

    if (!servicio) {

        mensajes.push(
            'Selecciona un servicio veterinario disponible.'
        )

    }

    if (!fechaValida(datos.fecha)) {

        mensajes.push(
            'Selecciona una fecha válida de lunes a sábado.'
        )

    }

    if (!horarioValido(datos.fecha, datos.hora)) {

        mensajes.push(
            'Selecciona un horario válido que no haya pasado.'
        )

    }

    if (
        !datos.motivo.trim() ||
        datos.motivo.trim().length > 500
    ) {

        mensajes.push(
            'Ingresa el motivo de la cita, máximo 500 caracteres.'
        )

    }

    // Validación del método de pago
    if (
        servicio &&
        servicio.precio > 0 &&
        !servicio.metodosPago.includes(datos.metodoPago)
    ) {

        mensajes.push(
            'Selecciona un método de pago permitido.'
        )

    }

    // Validar correo únicamente si se seleccionó
    if (
        notificaciones.value.enviarCorreo &&
        !correoValido(notificaciones.value.correo)
    ) {

        mensajes.push(
            'Ingresa un correo electrónico válido para el comprobante.'
        )

    }

    // Validar WhatsApp únicamente si se seleccionó
    if (
        notificaciones.value.enviarWhatsapp &&
        !telefonoValido(notificaciones.value.whatsapp)
    ) {

        mensajes.push(
            'Ingresa un número de WhatsApp de 10 dígitos.'
        )

    }

    errores.value = mensajes

    return mensajes.length === 0

}

// Procesar solicitud de demostración
async function confirmarCita() {

    if (procesando.value) {
        return
    }

    if (!validarCita()) {

        await nextTick()

        panelErrores.value?.focus()

        panelErrores.value?.scrollIntoView({
            behavior: 'smooth',
            block: 'center'
        })

        return

    }

    procesando.value = true

    try {

        const servicio = servicioSeleccionado.value

        // Preparar los datos de la solicitud
        citaVerificada.value = {

            cliente: auth.nombreCompleto,
            correoCliente: auth.usuario.correo,

            nombreMascota: cita.value.nombreMascota.trim(),
            especie: cita.value.especie,
            telefono: cita.value.telefono.trim(),

            idServicio: servicio.id,
            servicio: servicio.nombre,
            modalidad: servicio.modalidad,
            duracion: servicio.duracion,

            fecha: cita.value.fecha,
            hora: cita.value.hora,
            motivo: cita.value.motivo.trim(),

            precio: servicio.precio,

            metodoPago: servicio.precio === 0
                ? 'No aplica'
                : cita.value.metodoPago,

            estado: 'Demostración',

            estadoPago: servicio.precio === 0
                ? 'No aplica'
                : 'Sin procesar',

            medioAgendamiento: 'Web',

            notificaciones: {
                enviarCorreo: notificaciones.value.enviarCorreo,

                correo: notificaciones.value.enviarCorreo
                    ? notificaciones.value.correo.trim()
                    : '',

                enviarWhatsapp:
                    notificaciones.value.enviarWhatsapp,

                whatsapp: notificaciones.value.enviarWhatsapp
                    ? notificaciones.value.whatsapp.trim()
                    : ''
            }

        }

        errores.value = []

        await nextTick()

        window.scrollTo({
            top: 0,
            behavior: 'smooth'
        })

    } finally {

        procesando.value = false

    }

}

// Volver a editar la solicitud
async function editarSolicitud() {

    citaVerificada.value = null

    await nextTick()

    window.scrollTo({
        top: 0,
        behavior: 'smooth'
    })

}

// Volver a la página de veterinaria
function volverVeterinaria() {

    router.push('/veterinaria')

}
</script>

<template>

    <div class="appointment-view">

        <div class="contenedor">

            <!-- Ruta de navegación -->

            <nav
                class="breadcrumb"
                aria-label="Ruta de navegación"
            >

                <RouterLink to="/">
                    Inicio
                </RouterLink>

                <ChevronRight :size="15" />

                <RouterLink to="/veterinaria">
                    Veterinaria
                </RouterLink>

                <ChevronRight :size="15" />

                <span>Agendar cita</span>

            </nav>

            <!-- Confirmación de demostración -->

            <AppointmentConfirmation
                v-if="citaVerificada"
                :cita="citaVerificada"
                @editar="editarSolicitud"
            />

            <!-- Formulario de agendamiento -->

            <template v-else>

                <button
                    type="button"
                    class="btn-volver"
                    @click="volverVeterinaria"
                >

                    <ArrowLeft :size="18" />

                    Volver a Veterinaria

                </button>

                <!-- Encabezado principal -->

                <div class="encabezado-principal">

                    <div class="icono-principal">

                        <CalendarDays
                            :size="38"
                            :stroke-width="1.7"
                        />

                    </div>

                    <div>

                        <span class="etiqueta">

                            CUIDAMOS A TU MASCOTA

                        </span>

                        <h1>Agenda tu cita veterinaria</h1>

                        <p>
                            Completa la información y selecciona
                            el servicio que necesita tu mascota.
                        </p>

                    </div>

                </div>

                <!-- Información del usuario -->

                <div class="usuario-conectado">

                    <div class="icono-usuario">

                        <UserRoundCheck :size="26" />

                    </div>

                    <div class="datos-usuario">

                        <strong>

                            Hola, {{ auth.nombreCompleto }}

                        </strong>

                        <span>

                            {{ auth.usuario?.correo }}

                        </span>

                    </div>

                    <span class="estado-sesion">

                        Sesión activa

                    </span>

                </div>

                <!-- Aviso de demostración -->

                <div class="aviso-demo">

                    <Info :size="20" />

                    <p>

                        Estás utilizando el formulario de
                        demostración de PetZone. Todavía
                        no se realizan reservas, pagos
                        ni notificaciones reales.

                    </p>

                </div>

                <!-- Mensajes de validación -->

                <div
                    v-if="errores.length"
                    ref="panelErrores"
                    class="panel-errores"
                    role="alert"
                    tabindex="-1"
                >

                    <div class="titulo-errores">

                        <AlertCircle :size="24" />

                        <h2>Revisa los siguientes datos</h2>

                    </div>

                    <ul>

                        <li
                            v-for="error in errores"
                            :key="error"
                        >

                            {{ error }}

                        </li>

                    </ul>

                </div>

                <!-- Componentes del formulario -->

                <form
                    class="grid-agendamiento"
                    novalidate
                    @submit.prevent="confirmarCita"
                >

                    <!-- Columna izquierda -->

                    <div class="columna-formulario">

                        <AppointmentForm
                            v-model="cita"
                        />

                        <AppointmentPayment
                            v-model="cita.metodoPago"
                            :servicio="servicioSeleccionado"
                        />

                        <AppointmentNotifications
                            v-model="notificaciones"
                        />

                    </div>

                    <!-- Columna derecha -->

                    <div class="columna-resumen">

                        <AppointmentSummary
                            :cita="cita"
                            :servicio="servicioSeleccionado"
                            :procesando="procesando"
                            @confirmar="confirmarCita"
                        />

                    </div>

                </form>

            </template>

        </div>

    </div>

</template>

<style scoped>

/* Página principal */

.appointment-view {
    min-height: 80vh;
    padding: 0 0 75px;
    background: var(--color-fondo);
}

/* Ruta de navegación */

.breadcrumb {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 8px;
    padding: 25px 0;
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

/* Botón volver */

.btn-volver {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    padding: 0;
    margin-bottom: 25px;
    background: transparent;
    color: var(--color-primario);
    border: none;
    font-family: inherit;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
}

.btn-volver:hover {
    color: var(--color-secundario);
}

/* Encabezado */

.encabezado-principal {
    display: flex;
    align-items: center;
    gap: 22px;
    margin-bottom: 30px;
}

.icono-principal {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 85px;
    height: 85px;
    flex-shrink: 0;
    background: #E8EFF7;
    color: var(--color-primario);
    border-radius: 18px;
}

.etiqueta {
    display: block;
    margin-bottom: 10px;
    color: #B85B20;
    font-size: 11px;
    font-weight: 700;
    letter-spacing: 1px;
}

.encabezado-principal h1 {
    margin-bottom: 12px;
    color: var(--color-primario);
    font-family: var(--fuente-titulos);
    font-size: clamp(28px, 4vw, 42px);
    font-weight: 800;
    line-height: 1.3;
}

.encabezado-principal p {
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.8;
}

/* Usuario conectado */

.usuario-conectado {
    display: flex;
    align-items: center;
    gap: 15px;
    padding: 20px;
    margin-bottom: 20px;
    background: white;
    border: 1px solid var(--color-borde);
    border-radius: 13px;
}

.icono-usuario {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 52px;
    height: 52px;
    flex-shrink: 0;
    background: #E8F7EF;
    color: #26966A;
    border-radius: 11px;
}

.datos-usuario {
    display: flex;
    flex-direction: column;
    gap: 7px;
    flex: 1;
    min-width: 0;
}

.datos-usuario strong {
    color: var(--color-primario);
    font-size: 15px;
}

.datos-usuario span {
    color: var(--color-texto-secundario);
    font-size: 12px;
    overflow-wrap: anywhere;
}

.estado-sesion {
    padding: 8px 13px;
    background: #E8F7EF;
    color: #21734F;
    border-radius: 30px;
    font-size: 11px;
    font-weight: 600;
    white-space: nowrap;
}

/* Aviso de demostración */

.aviso-demo {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    padding: 17px 20px;
    margin-bottom: 25px;
    background: #E8EFF7;
    color: var(--color-primario);
    border-radius: 10px;
}

.aviso-demo svg {
    flex-shrink: 0;
}

.aviso-demo p {
    font-size: 12px;
    line-height: 1.8;
}

/* Distribución del formulario */

.grid-agendamiento {
    display: grid;
    grid-template-columns: minmax(0, 1fr) minmax(300px, 370px);
    align-items: start;
    gap: 28px;
}

.columna-formulario {
    display: flex;
    flex-direction: column;
    gap: 22px;
    min-width: 0;
}

.columna-resumen {
    position: sticky;
    top: 120px;
    min-width: 0;
}

/* Errores */

.panel-errores {
    padding: 22px;
    margin-bottom: 25px;
    background: #FFF1F2;
    border: 1px solid #FECACA;
    color: #B91C1C;
    border-radius: 12px;
    scroll-margin-top: 130px;
}

.titulo-errores {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 15px;
}

.titulo-errores h2 {
    font-size: 17px;
}

.panel-errores ul {
    padding-left: 25px;
    list-style: disc;
}

.panel-errores li {
    font-size: 13px;
    line-height: 1.9;
    margin-bottom: 5px;
}

/* Diseño responsive */

@media (max-width: 1050px) {

    .grid-agendamiento {
        grid-template-columns: minmax(0, 1fr) 320px;
        gap: 18px;
    }

}

@media (max-width: 900px), (max-height: 800px) {

    .columna-resumen {
        position: static;
    }

}

@media (max-width: 900px) {

    .grid-agendamiento {
        grid-template-columns: 1fr;
    }

}

@media (max-width: 600px) {

    .appointment-view {
        padding-bottom: 45px;
    }

    .encabezado-principal {
        align-items: flex-start;
        gap: 15px;
    }

    .icono-principal {
        width: 60px;
        height: 60px;
    }

    .icono-principal svg {
        width: 29px;
    }

    .encabezado-principal h1 {
        font-size: 26px;
    }

    .usuario-conectado {
        flex-wrap: wrap;
        padding: 15px;
    }

    .estado-sesion {
        margin-left: 67px;
    }

}

</style>
