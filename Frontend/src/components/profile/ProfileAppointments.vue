
<script setup>
import { ref, computed } from 'vue'
import { RouterLink } from 'vue-router'

import {
    CalendarDays,
    CalendarClock,
    CalendarX,
    CircleCheck,
    Clock,
    Dog,
    Cat,
    PawPrint,
    Stethoscope,
    Plus,
    X,
    AlertTriangle,
    Info,
    UserRound,
    ChevronRight,
    Wallet,
    MapPin,
    PhoneCall,
    FileDown,
    Mail,
    MessageCircle,
    ClipboardList
} from 'lucide-vue-next'

// Citas ficticias para probar la interfaz
const citas = ref([
    {
        id: 1001,
        mascota: 'Max',
        especie: 'Perro',
        servicio: 'Consulta general',
        fecha: '2026-12-10',
        hora: '10:00',
        veterinario: 'Veterinario de demostración',
        estado: 'Confirmada',
        motivo: 'Chequeo general de la mascota.',
        modalidad: 'Presencial',
        precio: 45000,
        metodoPago: 'Presencial',
        estadoPago: 'Pendiente',
        medioAgendamiento: 'Web',
        historial: [
            {
                fecha: '2026-12-03',
                evento: 'Solicitud registrada'
            },
            {
                fecha: '2026-12-03',
                evento: 'Cita confirmada'
            }
        ]
    },
    {
        id: 1002,
        mascota: 'Luna',
        especie: 'Gato',
        servicio: 'Orientación veterinaria telefónica',
        fecha: '2026-12-15',
        hora: '14:00',
        veterinario: 'Por asignar',
        estado: 'Pendiente',
        motivo: 'Orientación sobre alimentación y cuidados.',
        modalidad: 'Telefonica',
        precio: 0,
        metodoPago: 'No aplica',
        estadoPago: 'No aplica',
        medioAgendamiento: 'Web',
        historial: [
            {
                fecha: '2026-12-03',
                evento: 'Solicitud registrada'
            }
        ]
    },
    {
        id: 1003,
        mascota: 'Max',
        especie: 'Perro',
        servicio: 'Desparasitación',
        fecha: '2026-11-20',
        hora: '09:00',
        veterinario: 'Veterinario de demostración',
        estado: 'Realizada',
        motivo: 'Control periódico de desparasitación.',
        modalidad: 'Presencial',
        precio: 30000,
        metodoPago: 'PSE',
        estadoPago: 'Aprobado',
        medioAgendamiento: 'Web',
        historial: [
            {
                fecha: '2026-11-18',
                evento: 'Solicitud registrada'
            },
            {
                fecha: '2026-11-18',
                evento: 'Pago aprobado'
            },
            {
                fecha: '2026-11-19',
                evento: 'Cita confirmada'
            },
            {
                fecha: '2026-11-20',
                evento: 'Atención finalizada'
            }
        ],
        registroClinico: {
            valoracion: 'Control preventivo de ejemplo.',
            diagnostico: 'Sin diagnóstico real: registro ficticio.',
            recomendaciones: 'Seguimiento según indicaciones del profesional.'
        }
    }
])

// Estados del componente
const filtroEstado = ref('Todas')
const citaSeleccionada = ref(null)
const citaCancelar = ref(null)
const mensaje = ref('')

// Estados disponibles
const estados = [
    'Todas',
    'Pendiente',
    'Confirmada',
    'Realizada',
    'Cancelada'
]

// Configuración de estados
const configuracionEstados = {
    Pendiente: {
        clase: 'pendiente',
        icono: Clock
    },
    Confirmada: {
        clase: 'confirmada',
        icono: CalendarDays
    },
    Realizada: {
        clase: 'realizada',
        icono: CircleCheck
    },
    Cancelada: {
        clase: 'cancelada',
        icono: CalendarX
    }
}

// Comprobar si una cita puede cancelarse
function puedeCancelar(cita) {

    return ['Pendiente', 'Confirmada'].includes(cita.estado)
        && new Date(`${cita.fecha}T${cita.hora}:00`) > new Date()

}

// Próximas citas
const citasProximas = computed(() => {

    return citas.value.filter(cita =>
        puedeCancelar(cita)
    ).length

})

// Citas realizadas
const citasRealizadas = computed(() => {

    return citas.value.filter(
        cita => cita.estado === 'Realizada'
    ).length

})

// Citas canceladas
const citasCanceladas = computed(() => {

    return citas.value.filter(
        cita => cita.estado === 'Cancelada'
    ).length

})

// Filtrar y ordenar citas
const citasFiltradas = computed(() => {

    return citas.value
        .filter(cita =>
            filtroEstado.value === 'Todas' ||
            cita.estado === filtroEstado.value
        )
        .sort((a, b) => {

            const prioridadA = puedeCancelar(a) ? 0 : 1
            const prioridadB = puedeCancelar(b) ? 0 : 1

            if (prioridadA !== prioridadB) {

                return prioridadA - prioridadB

            }

            const fechaA = `${a.fecha}T${a.hora}`
            const fechaB = `${b.fecha}T${b.hora}`

            return prioridadA === 0
                ? fechaA.localeCompare(fechaB)
                : fechaB.localeCompare(fechaA)

        })

})

// Obtener icono según la especie
function obtenerIcono(especie) {

    if (especie === 'Perro') {
        return Dog
    }

    if (especie === 'Gato') {
        return Cat
    }

    return PawPrint

}

// Formatear fecha
function formatearFecha(fecha) {

    return new Intl.DateTimeFormat('es-CO', {
        day: 'numeric',
        month: 'long',
        year: 'numeric',
        timeZone: 'UTC'
    }).format(new Date(fecha))

}

// Formatear hora
function formatearHora(hora) {

    const [horas, minutos] =
        hora.split(':').map(Number)

    const fecha = new Date(
        2000,
        0,
        1,
        horas,
        minutos
    )

    return new Intl.DateTimeFormat('es-CO', {
        hour: 'numeric',
        minute: '2-digit',
        hour12: true
    }).format(fecha)

}

// Formatear precio
function formatearPrecio(precio) {

    if (precio === 0) {
        return 'Gratis'
    }

    return new Intl.NumberFormat('es-CO', {
        style: 'currency',
        currency: 'COP',
        maximumFractionDigits: 0
    }).format(precio)

}

// Obtener modalidad de atención
function modalidadTexto(cita) {

    return cita.modalidad === 'Telefonica'
        ? 'Telefónica'
        : 'Presencial'

}

// Obtener fecha actual
function fechaLocal() {

    const ahora = new Date()

    const anio = ahora.getFullYear()

    const mes = String(
        ahora.getMonth() + 1
    ).padStart(2, '0')

    const dia = String(
        ahora.getDate()
    ).padStart(2, '0')

    return `${anio}-${mes}-${dia}`

}

// Consultar detalles de una cita
function verDetalles(cita) {

    citaSeleccionada.value = cita

}

// Cerrar modal de detalles
function cerrarDetalles() {

    citaSeleccionada.value = null

}

// Solicitar cancelación
function solicitarCancelacion(cita) {

    if (!puedeCancelar(cita)) {
        return
    }

    mensaje.value = ''

    citaSeleccionada.value = null

    citaCancelar.value = cita

}

// Cerrar confirmación de cancelación
function cerrarCancelacion() {

    citaCancelar.value = null

}

// Confirmar cancelación
function confirmarCancelacion() {

    if (!citaCancelar.value) {
        return
    }

    const cita = citas.value.find(
        item => item.id === citaCancelar.value.id
    )

    if (cita && puedeCancelar(cita)) {

        cita.estado = 'Cancelada'

        // Actualizar estado de pago pendiente
        if (cita.estadoPago === 'Pendiente') {

            cita.estadoPago = 'Sin cobro'

        }

        // Registrar evento en el historial
        cita.historial.push({
            fecha: fechaLocal(),
            evento: 'Cita cancelada por el cliente'
        })

        mensaje.value =
            'Cita cancelada correctamente en la demostración.'

    }

    cerrarCancelacion()

}
</script>

<template>

    <div class="mis-citas">

        <!-- Estadísticas -->

        <div class="estadisticas">

            <div class="tarjeta-estadistica">

                <div class="icono-estadistica proximas">

                    <CalendarClock :size="24" />

                </div>

                <strong>{{ citasProximas }}</strong>

                <span>Próximas citas</span>

            </div>

            <div class="tarjeta-estadistica">

                <div class="icono-estadistica realizadas">

                    <CircleCheck :size="24" />

                </div>

                <strong>{{ citasRealizadas }}</strong>

                <span>Realizadas</span>

            </div>

            <div class="tarjeta-estadistica">

                <div class="icono-estadistica canceladas">

                    <CalendarX :size="24" />

                </div>

                <strong>{{ citasCanceladas }}</strong>

                <span>Canceladas</span>

            </div>

        </div>

        <!-- Encabezado -->

        <div class="encabezado-citas">

            <div>

                <h3>Historial de citas</h3>

                <p>

                    {{ citasFiltradas.length }}

                    {{ citasFiltradas.length === 1
                        ? 'cita encontrada'
                        : 'citas encontradas' }}

                </p>

            </div>

            <RouterLink
                :to="{ name: 'agendar-cita' }"
                class="btn-principal"
            >

                <Plus :size="18" />

                Agendar cita

            </RouterLink>

        </div>

        <!-- Filtro -->

        <div class="filtro-citas">

            <label for="estado-cita">

                Filtrar por estado

            </label>

            <select
                id="estado-cita"
                v-model="filtroEstado"
            >

                <option
                    v-for="estado in estados"
                    :key="estado"
                    :value="estado"
                >

                    {{ estado }}

                </option>

            </select>

        </div>

        <!-- Mensaje de confirmación -->

        <Transition name="mensaje">

            <div
                v-if="mensaje"
                class="mensaje-exito"
                role="status"
            >

                <CircleCheck :size="20" />

                {{ mensaje }}

            </div>

        </Transition>

        <!-- Listado de citas -->

        <div
            v-if="citasFiltradas.length"
            class="lista-citas"
        >

            <article
                v-for="cita in citasFiltradas"
                :key="cita.id"
                class="tarjeta-cita"
            >

                <!-- Encabezado de la cita -->

                <div class="cita-encabezado">

                    <div class="cita-identificacion">

                        <div
                            class="avatar-mascota"
                            :class="{
                                gato: cita.especie === 'Gato'
                            }"
                        >

                            <component
                                :is="obtenerIcono(cita.especie)"
                                :size="30"
                            />

                        </div>

                        <div>

                            <h3>{{ cita.servicio }}</h3>

                            <p>

                                {{ cita.mascota }}

                                · {{ cita.especie }}

                                · Cita #VT-{{ cita.id }}

                            </p>

                        </div>

                    </div>

                    <span
                        class="estado-cita"
                        :class="
                            configuracionEstados[cita.estado]?.clase
                        "
                    >

                        <component
                            :is="
                                configuracionEstados[cita.estado]?.icono
                            "
                            :size="14"
                        />

                        {{ cita.estado }}

                    </span>

                </div>

                <!-- Información de la cita -->

                <div class="cita-informacion">

                    <div class="dato-cita">

                        <CalendarDays :size="20" />

                        <div>

                            <span>Fecha</span>

                            <strong>

                                {{ formatearFecha(cita.fecha) }}

                            </strong>

                        </div>

                    </div>

                    <div class="dato-cita">

                        <Clock :size="20" />

                        <div>

                            <span>Hora</span>

                            <strong>

                                {{ formatearHora(cita.hora) }}

                            </strong>

                        </div>

                    </div>

                    <!-- Modalidad -->

                    <div class="dato-cita">

                        <component
                            :is="cita.modalidad === 'Telefonica'
                                ? PhoneCall
                                : MapPin"
                            :size="20"
                        />

                        <div>

                            <span>Modalidad</span>

                            <strong>

                                {{ modalidadTexto(cita) }}

                            </strong>

                        </div>

                    </div>

                    <!-- Método de pago -->

                    <div class="dato-cita">

                        <Wallet :size="20" />

                        <div>

                            <span>Método de pago</span>

                            <strong>{{ cita.metodoPago }}</strong>

                        </div>

                    </div>

                    <!-- Veterinario -->

                    <div class="dato-cita dato-completo">

                        <UserRound :size="20" />

                        <div>

                            <span>Profesional asignado</span>

                            <strong>{{ cita.veterinario }}</strong>

                        </div>

                    </div>

                </div>

                <!-- Resumen del pago -->

                <div class="resumen-pago">

                    <div>

                        <span>Estado del pago</span>

                        <strong
                            :class="{
                                'pago-aprobado':
                                    cita.estadoPago === 'Aprobado',

                                'pago-pendiente':
                                    cita.estadoPago === 'Pendiente'
                            }"
                        >

                            {{ cita.estadoPago }}

                        </strong>

                    </div>

                    <div class="valor-pago">

                        <span>Valor del servicio</span>

                        <strong
                            class="precio-cita"
                            :class="{
                                gratuito: cita.precio === 0
                            }"
                        >

                            {{ formatearPrecio(cita.precio) }}

                        </strong>

                    </div>

                </div>

                <!-- Acciones -->

                <div class="cita-acciones">

                    <button
                        type="button"
                        class="btn-detalles"
                        @click="verDetalles(cita)"
                    >

                        Ver detalles

                        <ChevronRight :size="17" />

                    </button>

                    <button
                        type="button"
                        class="btn-detalles"
                        title="Disponible al conectar el servidor"
                        disabled
                    >

                        <FileDown :size="17" />

                        PDF

                    </button>

                    <button
                        v-if="cita.estado === 'Realizada'
                            && cita.registroClinico"
                        type="button"
                        class="btn-detalles"
                        @click="verDetalles(cita)"
                    >

                        <ClipboardList :size="17" />

                        Registro clínico

                    </button>

                    <button
                        v-if="puedeCancelar(cita)"
                        type="button"
                        class="btn-cancelar-cita"
                        @click="solicitarCancelacion(cita)"
                    >

                        <CalendarX :size="17" />

                        Cancelar cita

                    </button>

                </div>

            </article>

        </div>

        <!-- Estado vacío -->

        <div v-else class="citas-vacias">

            <div class="icono-vacio">

                <CalendarDays
                    :size="65"
                    :stroke-width="1.5"
                />

            </div>

            <h3>

                {{ citas.length === 0
                    ? 'Todavía no tienes citas veterinarias'
                    : 'No se encontraron citas' }}

            </h3>

            <p>

                {{ citas.length === 0
                    ? 'Aquí podrás consultar las citas de tus mascotas.'
                    : 'Prueba seleccionando otro estado.' }}

            </p>

            <button
                v-if="citas.length > 0"
                type="button"
                class="btn-principal"
                @click="filtroEstado = 'Todas'"
            >

                Ver todas las citas

            </button>

            <RouterLink
                v-else
                :to="{ name: 'agendar-cita' }"
                class="btn-principal"
            >

                <Plus :size="18" />

                Agendar mi primera cita

            </RouterLink>

        </div>

        <!-- Aviso provisional -->

        <div class="aviso-demo">

            <Info :size="19" />

            <p>

                Las citas mostradas son ejemplos de
                demostración. El almacenamiento de citas,
                los pagos, los registros clínicos y el envío
                de comprobantes se habilitarán cuando
                conectemos PetZone con el servidor.

            </p>

        </div>

        <!-- Modal de detalles -->

        <Teleport to="body">

            <Transition name="modal">

                <div
                    v-if="citaSeleccionada"
                    class="modal-fondo"
                    @click.self="cerrarDetalles"
                    @keydown.esc="cerrarDetalles"
                >

                    <div
                        class="modal-detalles"
                        role="dialog"
                        aria-modal="true"
                        aria-labelledby="titulo-detalles-cita"
                    >

                        <!-- Encabezado del modal -->

                        <div class="modal-encabezado">

                            <div>

                                <h2 id="titulo-detalles-cita">

                                    Detalles de la cita

                                </h2>

                                <p>

                                    #VT-{{ citaSeleccionada.id }}

                                </p>

                            </div>

                            <button
                                type="button"
                                class="btn-cerrar"
                                aria-label="Cerrar detalles"
                                @click="cerrarDetalles"
                            >

                                <X :size="24" />

                            </button>

                        </div>

                        <!-- Servicio seleccionado -->

                        <div class="servicio-detalle">

                            <component
                                :is="citaSeleccionada.modalidad ===
                                    'Telefonica'
                                    ? PhoneCall
                                    : Stethoscope"
                                :size="35"
                            />

                            <div>

                                <h3>

                                    {{ citaSeleccionada.servicio }}

                                </h3>

                                <p>

                                    {{ citaSeleccionada.estado }}

                                </p>

                            </div>

                        </div>

                        <!-- Información detallada -->

                        <div class="grid-detalles">

                            <div class="campo-detalle">

                                <span>Mascota</span>

                                <strong>

                                    {{ citaSeleccionada.mascota }}

                                </strong>

                            </div>

                            <div class="campo-detalle">

                                <span>Especie</span>

                                <strong>

                                    {{ citaSeleccionada.especie }}

                                </strong>

                            </div>

                            <div class="campo-detalle">

                                <span>Fecha</span>

                                <strong>

                                    {{ formatearFecha(
                                        citaSeleccionada.fecha
                                    ) }}

                                </strong>

                            </div>

                            <div class="campo-detalle">

                                <span>Hora</span>

                                <strong>

                                    {{ formatearHora(
                                        citaSeleccionada.hora
                                    ) }}

                                </strong>

                            </div>

                            <div class="campo-detalle">

                                <span>Modalidad</span>

                                <strong>

                                    {{ modalidadTexto(
                                        citaSeleccionada
                                    ) }}

                                </strong>

                            </div>

                            <div class="campo-detalle">

                                <span>Medio de agendamiento</span>

                                <strong>

                                    {{ citaSeleccionada.medioAgendamiento
                                        === 'Web'
                                        ? 'Página web'
                                        : 'Llamada telefónica' }}

                                </strong>

                            </div>

                            <div class="campo-detalle">

                                <span>Método de pago</span>

                                <strong>

                                    {{ citaSeleccionada.metodoPago }}

                                </strong>

                            </div>

                            <div class="campo-detalle">

                                <span>Estado del pago</span>

                                <strong
                                    :class="{
                                        'pago-aprobado':
                                            citaSeleccionada.estadoPago
                                            === 'Aprobado',

                                        'pago-pendiente':
                                            citaSeleccionada.estadoPago
                                            === 'Pendiente'
                                    }"
                                >

                                    {{ citaSeleccionada.estadoPago }}

                                </strong>

                            </div>

                            <div class="campo-detalle campo-completo">

                                <span>Profesional asignado</span>

                                <strong>

                                    {{ citaSeleccionada.veterinario }}

                                </strong>

                            </div>

                            <div class="campo-detalle campo-completo">

                                <span>Motivo de la cita</span>

                                <strong>

                                    {{ citaSeleccionada.motivo }}

                                </strong>

                            </div>

                        </div>

                        <!-- Total del servicio -->

                        <div class="total-detalle">

                            <span>Valor del servicio</span>

                            <strong
                                :class="{
                                    gratuito:
                                        citaSeleccionada.precio === 0
                                }"
                            >

                                {{ formatearPrecio(
                                    citaSeleccionada.precio
                                ) }}

                            </strong>

                        </div>

                        <!-- Seguimiento de la cita -->

                        <section class="detalle-adicional">

                            <h3>

                                <CalendarClock :size="20" />

                                Seguimiento de la cita

                            </h3>

                            <ul class="linea-tiempo">

                                <li
                                    v-for="(registro, indice)
                                        in citaSeleccionada.historial"
                                    :key="indice"
                                >

                                    <CircleCheck :size="20" />

                                    <div>

                                        <strong>

                                            {{ registro.evento }}

                                        </strong>

                                        <span>

                                            {{ formatearFecha(
                                                registro.fecha
                                            ) }}

                                        </span>

                                    </div>

                                </li>

                            </ul>

                        </section>

                        <!-- Registro clínico -->

                        <section
                            v-if="citaSeleccionada.estado === 'Realizada'
                                && citaSeleccionada.registroClinico"
                            class="detalle-adicional"
                        >

                            <h3>

                                <ClipboardList :size="20" />

                                Registro de atención veterinaria

                            </h3>

                            <div class="registro-clinico">

                                <div class="campo-clinico">

                                    <span>Valoración clínica</span>

                                    <p>

                                        {{ citaSeleccionada
                                            .registroClinico.valoracion }}

                                    </p>

                                </div>

                                <div class="campo-clinico">

                                    <span>Diagnóstico</span>

                                    <p>

                                        {{ citaSeleccionada
                                            .registroClinico.diagnostico }}

                                    </p>

                                </div>

                                <div class="campo-clinico">

                                    <span>

                                        Tratamiento y recomendaciones

                                    </span>

                                    <p>

                                        {{ citaSeleccionada
                                            .registroClinico.recomendaciones }}

                                    </p>

                                </div>

                            </div>

                            <p class="nota-comprobante">

                                Registro clínico ficticio para
                                demostrar el funcionamiento
                                de la interfaz.

                            </p>

                        </section>

                        <!-- Comprobante -->

                        <section class="detalle-adicional">

                            <h3>

                                <FileDown :size="20" />

                                Comprobante de la cita

                            </h3>

                            <div class="acciones-comprobante">

                                <button
                                    type="button"
                                    class="btn-detalles"
                                    disabled
                                >

                                    <FileDown :size="18" />

                                    Descargar PDF

                                </button>

                                <button
                                    type="button"
                                    class="btn-detalles"
                                    disabled
                                >

                                    <Mail :size="18" />

                                    Enviar por correo

                                </button>

                                <button
                                    type="button"
                                    class="btn-detalles btn-whatsapp"
                                    disabled
                                >

                                    <MessageCircle :size="18" />

                                    Enviar por WhatsApp

                                </button>

                            </div>

                            <p class="nota-comprobante">

                                Estas opciones estarán disponibles
                                cuando habilitemos la generación
                                y el envío de comprobantes
                                desde el servidor.

                            </p>

                        </section>

                        <!-- Acciones finales -->

                        <div class="modal-acciones">

                            <button
                                v-if="puedeCancelar(citaSeleccionada)"
                                type="button"
                                class="btn-cancelar-cita"
                                @click="solicitarCancelacion(
                                    citaSeleccionada
                                )"
                            >

                                <CalendarX :size="18" />

                                Cancelar cita

                            </button>

                            <button
                                type="button"
                                class="btn-principal"
                                @click="cerrarDetalles"
                            >

                                Cerrar detalles

                            </button>

                        </div>

                    </div>

                </div>

            </Transition>

        </Teleport>

        <!-- Confirmación de cancelación -->

        <Teleport to="body">

            <Transition name="modal">

                <div
                    v-if="citaCancelar"
                    class="modal-fondo"
                    @click.self="cerrarCancelacion"
                    @keydown.esc="cerrarCancelacion"
                >

                    <div
                        class="modal-confirmacion"
                        role="dialog"
                        aria-modal="true"
                        aria-labelledby="titulo-cancelar-cita"
                    >

                        <div class="icono-alerta">

                            <AlertTriangle :size="38" />

                        </div>

                        <h2 id="titulo-cancelar-cita">

                            ¿Cancelar cita?

                        </h2>

                        <p>

                            Estás a punto de cancelar la cita de

                            <strong>

                                {{ citaCancelar.servicio }}

                            </strong>

                            para

                            <strong>

                                {{ citaCancelar.mascota }}.

                            </strong>

                        </p>

                        <div class="aviso-cancelacion">

                            <Info :size="18" />

                            <p>

                                La cita permanecerá en el historial
                                con el estado Cancelada.

                                Esta acción es de demostración y
                                no genera reembolsos reales.

                            </p>

                        </div>

                        <div class="modal-acciones">

                            <button
                                type="button"
                                class="btn-regresar"
                                @click="cerrarCancelacion"
                            >

                                Regresar

                            </button>

                            <button
                                type="button"
                                class="btn-confirmar"
                                @click="confirmarCancelacion"
                            >

                                Confirmar cancelación

                            </button>

                        </div>

                    </div>

                </div>

            </Transition>

        </Teleport>

    </div>

</template>

<style scoped>

/* ========================================
   CONTENEDOR PRINCIPAL
======================================== */

.mis-citas {
    display: flex;
    flex-direction: column;
    gap: 25px;
}

/* ========================================
   ESTADÍSTICAS
======================================== */

.estadisticas {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 15px;
}

.tarjeta-estadistica {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
    padding: 20px;
    background-color: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 12px;
}

.icono-estadistica {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 45px;
    height: 45px;
    border-radius: 10px;
}

.icono-estadistica.proximas {
    background-color: #E8EFF7;
    color: var(--color-primario);
}

.icono-estadistica.realizadas {
    background-color: #E8F7EF;
    color: #21865C;
}

.icono-estadistica.canceladas {
    background-color: #FDECEC;
    color: #DC2626;
}

.tarjeta-estadistica strong {
    font-size: 30px;
    font-weight: 800;
    color: var(--color-primario);
}

.tarjeta-estadistica span {
    font-size: 12px;
    color: var(--color-texto-secundario);
}

/* ========================================
   ENCABEZADO
======================================== */

.encabezado-citas {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 15px;
}

.encabezado-citas h3 {
    color: var(--color-primario);
    font-size: 19px;
    margin-bottom: 7px;
}

.encabezado-citas p {
    color: var(--color-texto-secundario);
    font-size: 13px;
}

/* Botón principal */

.btn-principal {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    padding: 13px 18px;
    background-color: var(--color-primario);
    color: white;
    border: none;
    border-radius: 9px;
    font-size: 13px;
    font-weight: 600;
    font-family: inherit;
    text-decoration: none;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-principal:hover:not(:disabled) {
    background-color: #102D4D;
}

.btn-principal:disabled {
    opacity: 0.55;
    cursor: not-allowed;
}

/* ========================================
   FILTRO
======================================== */

.filtro-citas {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    gap: 12px;
}

.filtro-citas label {
    color: var(--color-texto-secundario);
    font-size: 12px;
    font-weight: 600;
}

.filtro-citas select {
    min-width: 150px;
    padding: 11px 13px;
    background-color: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 8px;
    color: var(--color-primario);
    font-size: 13px;
    outline: none;
    cursor: pointer;
}

.filtro-citas select:focus {
    border-color: var(--color-primario);
}

/* ========================================
   LISTADO DE CITAS
======================================== */

.lista-citas {
    display: flex;
    flex-direction: column;
    gap: 20px;
}

.tarjeta-cita {
    background-color: white;
    border: 1px solid var(--color-borde);
    border-radius: 14px;
    overflow: hidden;
}

/* Encabezado de la tarjeta */

.cita-encabezado {
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
    gap: 15px;
    padding: 20px;
    border-bottom: 1px solid var(--color-borde);
    background-color: #F8FAFC;
}

.cita-identificacion {
    display: flex;
    align-items: center;
    gap: 13px;
    min-width: 0;
}

.avatar-mascota {
    display: flex;
    justify-content: center;
    align-items: center;
    width: 55px;
    height: 55px;
    flex-shrink: 0;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 12px;
}

.avatar-mascota.gato {
    background-color: #FFF3E8;
    color: #B85B20;
}

.cita-identificacion h3 {
    color: var(--color-primario);
    font-size: 16px;
    line-height: 1.5;
    margin-bottom: 6px;
    overflow-wrap: anywhere;
}

.cita-identificacion p {
    color: var(--color-texto-secundario);
    font-size: 12px;
    line-height: 1.6;
}

/* ========================================
   ESTADOS DE LAS CITAS
======================================== */

.estado-cita {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 7px 11px;
    border-radius: 20px;
    font-size: 11px;
    font-weight: 700;
}

.estado-cita.pendiente {
    background-color: #FFF3E8;
    color: #B85B20;
}

.estado-cita.confirmada {
    background-color: #DBEAFE;
    color: #2563EB;
}

.estado-cita.realizada {
    background-color: #E8F7EF;
    color: #21865C;
}

.estado-cita.cancelada {
    background-color: #FDECEC;
    color: #DC2626;
}

/* ========================================
   INFORMACIÓN DE LA CITA
======================================== */

.cita-informacion {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 23px;
    padding: 22px;
}

.dato-cita {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    color: var(--color-primario);
}

.dato-cita svg {
    flex-shrink: 0;
}

.dato-cita div {
    display: flex;
    flex-direction: column;
    gap: 7px;
    min-width: 0;
}

.dato-cita span {
    color: var(--color-texto-secundario);
    font-size: 12px;
}

.dato-cita strong {
    color: var(--color-primario);
    font-size: 13px;
    font-weight: 600;
    overflow-wrap: anywhere;
}

.dato-completo {
    grid-column: 1 / -1;
}

/* ========================================
   INFORMACIÓN DE PAGOS
======================================== */

.resumen-pago {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 15px;
    padding: 18px;
    margin: 0 20px 20px;
    background-color: #F4F7FB;
    border: 1px solid #DCE6F0;
    border-radius: 10px;
}

.resumen-pago > div {
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.resumen-pago span {
    color: var(--color-texto-secundario);
    font-size: 12px;
}

.resumen-pago strong {
    color: var(--color-primario);
    font-size: 14px;
    font-weight: 700;
}

.valor-pago {
    text-align: right;
}

.resumen-pago .precio-cita {
    font-size: 23px;
    font-weight: 800;
}

.resumen-pago .pago-aprobado,
.campo-detalle .pago-aprobado {
    color: #21865C;
}

.resumen-pago .pago-pendiente,
.campo-detalle .pago-pendiente {
    color: #B85B20;
}

.resumen-pago .gratuito,
.total-detalle .gratuito {
    color: #21865C;
}

/* ========================================
   ACCIONES
======================================== */

.cita-acciones {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    flex-wrap: wrap;
    gap: 12px;
    padding: 17px 20px;
    border-top: 1px solid var(--color-borde);
}

.btn-detalles,
.btn-cancelar-cita {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 7px;
    padding: 11px 14px;
    border-radius: 8px;
    background-color: transparent;
    font-family: inherit;
    font-size: 12px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-detalles {
    border: 1px solid var(--color-borde);
    color: var(--color-primario);
}

.btn-detalles:hover:not(:disabled) {
    background-color: #E8EFF7;
}

.btn-detalles:disabled {
    opacity: 0.5;
    cursor: not-allowed;
}

.btn-cancelar-cita {
    border: 1px solid #F5B9B9;
    color: #DC2626;
}

.btn-cancelar-cita:hover {
    background-color: #FFF1F1;
}

.btn-principal:focus-visible,
.btn-detalles:focus-visible,
.btn-cancelar-cita:focus-visible,
.btn-cerrar:focus-visible,
.btn-regresar:focus-visible,
.btn-confirmar:focus-visible {
    outline: 2px solid var(--color-primario);
    outline-offset: 3px;
}

/* ========================================
   ESTADO VACÍO
======================================== */

.citas-vacias {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    min-height: 330px;
    padding: 30px 15px;
    gap: 18px;
    text-align: center;
}

.icono-vacio {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 125px;
    height: 125px;
    border-radius: 50%;
    background-color: #E8EFF7;
    color: var(--color-primario);
}

.citas-vacias h3 {
    color: var(--color-primario);
    font-size: 21px;
}

.citas-vacias p {
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.7;
}

/* ========================================
   MENSAJES
======================================== */

.mensaje-exito,
.aviso-demo {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    padding: 15px;
    border-radius: 10px;
    font-size: 13px;
    line-height: 1.7;
}

.mensaje-exito {
    background-color: #E8F7EF;
    color: #21865C;
}

.aviso-demo {
    background-color: #E8EFF7;
    color: var(--color-primario);
}

.aviso-demo p {
    font-size: 12px;
}

.mensaje-exito svg,
.aviso-demo svg {
    flex-shrink: 0;
}

/* ========================================
   VENTANAS MODALES
======================================== */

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

.modal-detalles {
    box-sizing: border-box;
    width: 100%;
    max-width: 680px;
    max-height: 90vh;
    overflow-y: auto;
    padding: 30px;
    background-color: white;
    border-radius: 20px;
    box-shadow: 0 15px 50px rgba(0, 0, 0, 0.15);
}

.modal-encabezado {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    gap: 15px;
    padding-bottom: 20px;
    border-bottom: 1px solid var(--color-borde);
}

.modal-encabezado h2 {
    color: var(--color-primario);
    font-size: 24px;
    margin-bottom: 7px;
}

.modal-encabezado p {
    color: var(--color-texto-secundario);
    font-size: 13px;
}

.btn-cerrar {
    display: flex;
    align-items: center;
    justify-content: center;
    border: none;
    background-color: transparent;
    color: #64748B;
    cursor: pointer;
}

.btn-cerrar:hover {
    color: var(--color-primario);
}

/* ========================================
   SERVICIO SELECCIONADO
======================================== */

.servicio-detalle {
    display: flex;
    align-items: center;
    gap: 15px;
    margin: 22px 0;
    padding: 20px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 12px;
}

.servicio-detalle svg {
    flex-shrink: 0;
}

.servicio-detalle h3 {
    font-size: 19px;
    margin-bottom: 7px;
    line-height: 1.5;
}

.servicio-detalle p {
    font-size: 13px;
}

/* ========================================
   DATOS DEL MODAL
======================================== */

.grid-detalles {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 15px;
}

.campo-detalle {
    display: flex;
    flex-direction: column;
    gap: 8px;
    padding: 13px;
    border: 1px solid var(--color-borde);
    border-radius: 9px;
    background-color: #F8FAFC;
}

.campo-detalle span {
    color: var(--color-texto-secundario);
    font-size: 12px;
}

.campo-detalle strong {
    color: var(--color-primario);
    font-size: 13px;
    font-weight: 600;
    line-height: 1.6;
    overflow-wrap: anywhere;
}

.campo-completo {
    grid-column: 1 / -1;
}

/* Total de la cita */

.total-detalle {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 15px;
    padding: 18px;
    margin-top: 20px;
    background-color: #F4F7FB;
    border: 1px solid #DCE6F0;
    border-radius: 10px;
    color: var(--color-primario);
}

.total-detalle span {
    font-size: 14px;
    font-weight: 600;
}

.total-detalle strong {
    font-size: 25px;
    font-weight: 800;
}

/* ========================================
   SECCIONES ADICIONALES
======================================== */

.detalle-adicional {
    padding-top: 22px;
    margin-top: 25px;
    border-top: 1px solid var(--color-borde);
}

.detalle-adicional h3 {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 20px;
    color: var(--color-primario);
    font-size: 17px;
}

.detalle-adicional h3 svg {
    flex-shrink: 0;
}

/* ========================================
   SEGUIMIENTO DE LA CITA
======================================== */

.linea-tiempo {
    list-style: none;
    padding: 0;
    margin: 0;
}

.linea-tiempo li {
    position: relative;
    display: flex;
    align-items: flex-start;
    gap: 13px;
    padding-bottom: 24px;
}

.linea-tiempo li:last-child {
    padding-bottom: 0;
}

.linea-tiempo li:not(:last-child)::before {
    content: '';
    position: absolute;
    top: 22px;
    bottom: 0;
    left: 9px;
    width: 2px;
    background-color: #D5E3F0;
}

.linea-tiempo svg {
    position: relative;
    flex-shrink: 0;
    color: #21865C;
    background-color: white;
}

.linea-tiempo li div {
    display: flex;
    flex-direction: column;
    gap: 6px;
}

.linea-tiempo strong {
    color: var(--color-primario);
    font-size: 13px;
    font-weight: 600;
}

.linea-tiempo span {
    color: var(--color-texto-secundario);
    font-size: 12px;
}

/* ========================================
   REGISTRO CLÍNICO
======================================== */

.registro-clinico {
    display: flex;
    flex-direction: column;
    gap: 18px;
    padding: 20px;
    background-color: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 12px;
}

.campo-clinico {
    display: flex;
    flex-direction: column;
    gap: 9px;
}

.campo-clinico + .campo-clinico {
    padding-top: 18px;
    border-top: 1px solid var(--color-borde);
}

.campo-clinico span {
    color: var(--color-primario);
    font-size: 14px;
    font-weight: 700;
}

.campo-clinico p {
    color: var(--color-texto-secundario);
    font-size: 13px;
    line-height: 1.8;
    overflow-wrap: anywhere;
}

/* ========================================
   COMPROBANTES Y ENVÍOS
======================================== */

.acciones-comprobante {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
}

.acciones-comprobante button {
    flex: 1;
    min-width: 140px;
}

.btn-whatsapp {
    color: #21865C;
}

.nota-comprobante {
    margin-top: 13px;
    color: var(--color-texto-secundario);
    font-size: 11px;
    line-height: 1.8;
}

/* ========================================
   CONFIRMACIÓN DE CANCELACIÓN
======================================== */

.modal-confirmacion {
    box-sizing: border-box;
    width: 100%;
    max-width: 440px;
    max-height: 90vh;
    overflow-y: auto;
    padding: 30px;
    border-radius: 20px;
    background-color: white;
    text-align: center;
}

.icono-alerta {
    display: flex;
    justify-content: center;
    align-items: center;
    width: 75px;
    height: 75px;
    margin: 0 auto 20px;
    background-color: #FDECEC;
    color: #DC2626;
    border-radius: 50%;
}

.modal-confirmacion h2 {
    color: var(--color-primario);
    font-size: 23px;
    margin-bottom: 12px;
}

.modal-confirmacion p {
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.7;
}

.aviso-cancelacion {
    display: flex;
    align-items: flex-start;
    gap: 9px;
    padding: 13px;
    margin-top: 20px;
    background-color: #F4F7FB;
    color: var(--color-primario);
    border-radius: 9px;
    text-align: left;
}

.aviso-cancelacion svg {
    flex-shrink: 0;
}

.aviso-cancelacion p {
    font-size: 11px;
    line-height: 1.8;
}

/* ========================================
   ACCIONES DE LOS MODALES
======================================== */

.modal-acciones {
    display: flex;
    justify-content: flex-end;
    flex-wrap: wrap;
    gap: 12px;
    padding-top: 22px;
    margin-top: 25px;
    border-top: 1px solid var(--color-borde);
}

.btn-regresar,
.btn-confirmar {
    padding: 13px 16px;
    border-radius: 9px;
    font-family: inherit;
    font-size: 12px;
    font-weight: 600;
    cursor: pointer;
}

.btn-regresar {
    background-color: white;
    color: var(--color-primario);
    border: 1px solid var(--color-borde);
}

.btn-regresar:hover {
    background-color: #F4F7FB;
}

.btn-confirmar {
    border: none;
    background-color: #DC2626;
    color: white;
}

.btn-confirmar:hover {
    background-color: #B91C1C;
}

/* ========================================
   ANIMACIONES
======================================== */

.modal-enter-active,
.modal-leave-active,
.mensaje-enter-active,
.mensaje-leave-active {
    transition: opacity 0.25s ease;
}

.modal-enter-from,
.modal-leave-to,
.mensaje-enter-from,
.mensaje-leave-to {
    opacity: 0;
}

/* ========================================
   DISEÑO RESPONSIVE
======================================== */

@media (max-width: 650px) {

    .estadisticas {
        gap: 8px;
    }

    .tarjeta-estadistica {
        padding: 12px;
    }

    .tarjeta-estadistica strong {
        font-size: 25px;
    }

    .tarjeta-estadistica span {
        font-size: 10px;
    }

    .encabezado-citas {
        flex-direction: column;
        align-items: stretch;
    }

    .filtro-citas select {
        flex: 1;
    }

    .cita-informacion {
        grid-template-columns: 1fr;
        padding: 18px;
    }

    .modal-detalles,
    .modal-confirmacion {
        padding: 20px;
    }

    .grid-detalles {
        grid-template-columns: 1fr;
        gap: 12px;
    }

    .modal-acciones {
        flex-direction: column;
    }

    .resumen-pago {
        margin: 0 15px 15px;
        padding: 15px;
    }

    .resumen-pago .precio-cita {
        font-size: 20px;
    }

    .registro-clinico {
        padding: 15px;
    }

    .acciones-comprobante {
        flex-direction: column;
    }

    .acciones-comprobante button {
        width: 100%;
    }

}

@media (max-width: 400px) {

    .estadisticas {
        grid-template-columns: 1fr;
    }

    .tarjeta-estadistica {
        flex-direction: row;
        align-items: center;
    }

    .tarjeta-estadistica span {
        font-size: 12px;
    }

    .cita-acciones {
        flex-direction: column;
        align-items: stretch;
    }

    .resumen-pago {
        flex-direction: column;
        align-items: flex-start;
    }

    .valor-pago {
        text-align: left;
    }

}

@media (prefers-reduced-motion: reduce) {

    .modal-enter-active,
    .modal-leave-active,
    .mensaje-enter-active,
    .mensaje-leave-active,
    .btn-principal,
    .btn-detalles,
    .btn-cancelar-cita {
        transition: none;
    }

}

</style>
