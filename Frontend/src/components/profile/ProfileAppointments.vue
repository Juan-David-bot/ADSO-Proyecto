
<script setup>
import { ref, computed } from 'vue'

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
    ChevronRight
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
        motivo: 'Chequeo general de la mascota.'
    },
    {
        id: 1002,
        mascota: 'Luna',
        especie: 'Gato',
        servicio: 'Vacunación',
        fecha: '2026-12-15',
        hora: '14:00',
        veterinario: 'Por asignar',
        estado: 'Pendiente',
        motivo: 'Revisión del esquema de vacunación.'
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
        motivo: 'Control periódico de desparasitación.'
    }
])

// Filtro de citas
const filtroEstado = ref('Todas')

// Cita seleccionada
const citaSeleccionada = ref(null)

// Cita que se desea cancelar
const citaCancelar = ref(null)

// Mensajes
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

// Consultar si una cita se puede cancelar
function puedeCancelar(cita) {

    return ['Pendiente', 'Confirmada']
        .includes(cita.estado)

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

// Filtrar y ordenar las citas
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

// Obtener icono de la mascota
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

// Consultar detalles
function verDetalles(cita) {

    citaSeleccionada.value = cita

}

// Cerrar detalles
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

// Cerrar confirmación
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

            <button
                type="button"
                class="btn-principal"
                title="Disponible en el módulo de veterinaria"
                disabled
            >

                <Plus :size="18" />

                Agendar cita

            </button>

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

                    <div class="dato-cita dato-completo">

                        <UserRound :size="20" />

                        <div>

                            <span>Profesional asignado</span>

                            <strong>{{ cita.veterinario }}</strong>

                        </div>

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

        </div>

        <!-- Aviso provisional -->

        <div class="aviso-demo">

            <Info :size="19" />

            <p>

                Las citas mostradas son ejemplos de
                demostración. El agendamiento y la
                disponibilidad real estarán disponibles
                en el módulo de veterinaria y con la
                conexión al servidor.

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

                            <Stethoscope :size="35" />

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

                        <div class="modal-acciones">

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

/* Contenedor principal */

.mis-citas {
    display: flex;
    flex-direction: column;
    gap: 25px;
}

/* Estadísticas */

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

/* Encabezado */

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

/* Filtro */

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

/* Listado */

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
    margin-bottom: 6px;
}

.cita-identificacion p {
    color: var(--color-texto-secundario);
    font-size: 12px;
}

/* Estados */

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

/* Información de la cita */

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

/* Acciones */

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
    font-size: 12px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-detalles {
    border: 1px solid var(--color-borde);
    color: var(--color-primario);
}

.btn-detalles:hover {
    background-color: #E8EFF7;
}

.btn-cancelar-cita {
    border: 1px solid #F5B9B9;
    color: #DC2626;
}

.btn-cancelar-cita:hover {
    background-color: #FFF1F1;
}

/* Estado vacío */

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

/* Mensajes */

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

/* Ventanas modales */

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
    width: 100%;
    max-width: 600px;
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
    border: none;
    background-color: transparent;
    color: #64748B;
    cursor: pointer;
}

/* Servicio seleccionado */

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
}

.servicio-detalle p {
    font-size: 13px;
}

/* Datos del modal */

.grid-detalles {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 20px;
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

/* Confirmación de cancelación */

.modal-confirmacion {
    width: 100%;
    max-width: 440px;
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

/* Acciones de los modales */

.modal-acciones {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    padding-top: 22px;
    margin-top: 25px;
    border-top: 1px solid var(--color-borde);
}

.btn-regresar,
.btn-confirmar {
    padding: 13px 16px;
    border-radius: 9px;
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

/* Animaciones */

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

/* Diseño responsive */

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

}

</style>
