
<script setup>
import { ref, computed } from 'vue'
import { RouterLink } from 'vue-router'

import {
    HeartHandshake,
    ClipboardList,
    CalendarDays,
    CalendarClock,
    CircleCheck,
    CircleX,
    Clock,
    PawPrint,
    Plus,
    ChevronRight,
    FileDown,
    Mail,
    MessageCircle,
    Info,
    X,
    AlertTriangle,
    UserRoundCheck,
    House
} from 'lucide-vue-next'

import { mascotasAdopcion } from '../../data/mascotasAdopcion.js'

// Solicitudes ficticias de demostración
const solicitudes = ref([
    {
        id: 1001,
        idMascota: 1,
        fecha: '2026-12-03',
        estado: 'En revisión',
        motivo: 'Brindarle un hogar seguro y mucho cariño.',
        observaciones: 'Solicitud pendiente de evaluación.',
        entrevista: null,
        historial: [
            {
                fecha: '2026-12-03',
                evento: 'Solicitud registrada'
            },
            {
                fecha: '2026-12-03',
                evento: 'Solicitud en revisión'
            }
        ]
    },
    {
        id: 1002,
        idMascota: 2,
        fecha: '2026-12-01',
        estado: 'Entrevista programada',
        motivo: 'Ofrecerle compañía y un hogar responsable.',
        observaciones: 'Entrevista de demostración programada.',
        entrevista: {
            fecha: '2026-12-10',
            hora: '10:00',
            modalidad: 'Presencial',
            lugar: 'Por confirmar',
            responsable: 'Personal de adopciones'
        },
        historial: [
            {
                fecha: '2026-12-01',
                evento: 'Solicitud registrada'
            },
            {
                fecha: '2026-12-02',
                evento: 'Solicitud en revisión'
            },
            {
                fecha: '2026-12-03',
                evento: 'Entrevista programada'
            }
        ]
    },
    {
        id: 1003,
        idMascota: 6,
        fecha: '2026-11-20',
        estado: 'Finalizada',
        motivo: 'Integrar una mascota a nuestro hogar.',
        observaciones: 'Proceso de adopción ficticio finalizado.',
        entrevista: null,
        historial: [
            {
                fecha: '2026-11-20',
                evento: 'Solicitud registrada'
            },
            {
                fecha: '2026-11-21',
                evento: 'Solicitud en revisión'
            },
            {
                fecha: '2026-11-23',
                evento: 'Entrevista realizada'
            },
            {
                fecha: '2026-11-25',
                evento: 'Solicitud aprobada'
            },
            {
                fecha: '2026-11-27',
                evento: 'Adopción finalizada'
            }
        ]
    }
])

// Estados disponibles
const estados = [
    'Todas',
    'Pendiente',
    'En revisión',
    'Entrevista programada',
    'Aprobada',
    'Rechazada',
    'Cancelada',
    'Finalizada'
]

const estadosActivos = [
    'Pendiente',
    'En revisión',
    'Entrevista programada',
    'Aprobada'
]

// Configuración visual
const configuracionEstados = {
    Pendiente: {
        clase: 'pendiente',
        icono: Clock
    },
    'En revisión': {
        clase: 'revision',
        icono: ClipboardList
    },
    'Entrevista programada': {
        clase: 'entrevista',
        icono: CalendarClock
    },
    Aprobada: {
        clase: 'aprobada',
        icono: CircleCheck
    },
    Rechazada: {
        clase: 'rechazada',
        icono: CircleX
    },
    Cancelada: {
        clase: 'cancelada',
        icono: CircleX
    },
    Finalizada: {
        clase: 'finalizada',
        icono: HeartHandshake
    }
}

// Etapas del proceso
const etapas = [
    {
        nombre: 'Solicitud',
        icono: ClipboardList
    },
    {
        nombre: 'Revisión',
        icono: Clock
    },
    {
        nombre: 'Entrevista',
        icono: CalendarClock
    },
    {
        nombre: 'Aprobación',
        icono: UserRoundCheck
    },
    {
        nombre: 'Entrega',
        icono: House
    }
]

// Estados del componente
const filtroEstado = ref('Todas')
const solicitudSeleccionada = ref(null)
const solicitudCancelar = ref(null)
const mensaje = ref('')

// Recuperar datos de la mascota
function obtenerMascota(idMascota) {
    return mascotasAdopcion.find(
        mascota => mascota.id === idMascota
    ) || null
}

// Asociar solicitudes con sus mascotas
const solicitudesConMascota = computed(() => {
    return solicitudes.value.map(solicitud => ({
        ...solicitud,
        mascota: obtenerMascota(solicitud.idMascota)
    }))
})

// Estadísticas
const solicitudesActivas = computed(() => {
    return solicitudes.value.filter(
        solicitud => estadosActivos.includes(solicitud.estado)
    ).length
})

const solicitudesFinalizadas = computed(() => {
    return solicitudes.value.filter(
        solicitud => solicitud.estado === 'Finalizada'
    ).length
})

const solicitudesCanceladas = computed(() => {
    return solicitudes.value.filter(
        solicitud => solicitud.estado === 'Cancelada'
    ).length
})

// Filtrar solicitudes
const solicitudesFiltradas = computed(() => {
    return solicitudesConMascota.value
        .filter(solicitud =>
            filtroEstado.value === 'Todas' ||
            solicitud.estado === filtroEstado.value
        )
        .sort((a, b) => b.fecha.localeCompare(a.fecha))
})

// Obtener etapa actual
function obtenerEtapa(estado) {
    const posiciones = {
        Pendiente: 0,
        'En revisión': 1,
        'Entrevista programada': 2,
        Aprobada: 3,
        Finalizada: 4
    }

    return posiciones[estado] ?? -1
}

// Obtener clase de cada etapa
function claseEtapa(estado, indice) {
    if (['Cancelada', 'Rechazada'].includes(estado)) {
        return 'interrumpida'
    }

    const actual = obtenerEtapa(estado)

    if (estado === 'Finalizada' || indice < actual) {
        return 'completada'
    }

    if (indice === actual) {
        return 'actual'
    }

    return 'pendiente'
}

// Formatear fecha
function formatearFecha(fecha) {
    if (!fecha) {
        return 'Sin programar'
    }

    return new Intl.DateTimeFormat('es-CO', {
        day: 'numeric',
        month: 'long',
        year: 'numeric',
        timeZone: 'UTC'
    }).format(new Date(fecha))
}

// Formatear hora
function formatearHora(hora) {
    const [horas, minutos] = hora.split(':').map(Number)

    return new Intl.DateTimeFormat('es-CO', {
        hour: 'numeric',
        minute: '2-digit',
        hour12: true
    }).format(new Date(2000, 0, 1, horas, minutos))
}

// Obtener fecha local
function fechaLocal() {
    const fecha = new Date()

    const anio = fecha.getFullYear()
    const mes = String(fecha.getMonth() + 1).padStart(2, '0')
    const dia = String(fecha.getDate()).padStart(2, '0')

    return `${anio}-${mes}-${dia}`
}

// Consultar detalles
function verDetalles(solicitud) {
    solicitudSeleccionada.value = solicitud
}

function cerrarDetalles() {
    solicitudSeleccionada.value = null
}

// Comprobar si puede cancelar
function puedeCancelar(solicitud) {
    return estadosActivos.includes(solicitud.estado)
}

// Solicitar cancelación
function solicitarCancelacion(solicitud) {
    if (!puedeCancelar(solicitud)) {
        return
    }

    mensaje.value = ''
    solicitudSeleccionada.value = null
    solicitudCancelar.value = solicitud
}

// Cerrar confirmación
function cerrarCancelacion() {
    solicitudCancelar.value = null
}

// Confirmar cancelación
function confirmarCancelacion() {
    if (!solicitudCancelar.value) {
        return
    }

    const solicitud = solicitudes.value.find(
        item => item.id === solicitudCancelar.value.id
    )

    if (solicitud && puedeCancelar(solicitud)) {
        solicitud.estado = 'Cancelada'
        solicitud.entrevista = null

        solicitud.observaciones =
            'Solicitud cancelada por el cliente.'

        solicitud.historial.push({
            fecha: fechaLocal(),
            evento: 'Solicitud cancelada por el cliente'
        })

        mensaje.value =
            'Solicitud cancelada correctamente en la demostración.'
    }

    cerrarCancelacion()
}
</script>

<template>
    <div class="mis-adopciones">

        <!-- Estadísticas -->

        <div class="estadisticas">

            <article class="tarjeta-estadistica">
                <div class="icono-estadistica activas">
                    <CalendarClock :size="25" />
                </div>

                <strong>{{ solicitudesActivas }}</strong>
                <span>En proceso</span>
            </article>

            <article class="tarjeta-estadistica">
                <div class="icono-estadistica finalizadas">
                    <HeartHandshake :size="25" />
                </div>

                <strong>{{ solicitudesFinalizadas }}</strong>
                <span>Finalizadas</span>
            </article>

            <article class="tarjeta-estadistica">
                <div class="icono-estadistica canceladas">
                    <CircleX :size="25" />
                </div>

                <strong>{{ solicitudesCanceladas }}</strong>
                <span>Canceladas</span>
            </article>

        </div>

        <!-- Encabezado -->

        <div class="encabezado-solicitudes">

            <div>
                <h3>Historial de solicitudes</h3>

                <p>
                    {{ solicitudesFiltradas.length }}
                    {{ solicitudesFiltradas.length === 1
                        ? 'solicitud encontrada'
                        : 'solicitudes encontradas' }}
                </p>
            </div>

            <RouterLink
                to="/adopciones"
                class="btn-principal"
            >
                <Plus :size="18" />
                Nueva solicitud
            </RouterLink>

        </div>

        <!-- Filtro -->

        <div class="filtro">

            <label for="estado-adopcion">
                Filtrar por estado
            </label>

            <select
                id="estado-adopcion"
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

        <!-- Mensaje -->

        <div
            v-if="mensaje"
            class="mensaje-exito"
            role="status"
        >
            <CircleCheck :size="21" />
            {{ mensaje }}
        </div>

        <!-- Listado de solicitudes -->

        <div
            v-if="solicitudesFiltradas.length"
            class="lista-solicitudes"
        >

            <article
                v-for="solicitud in solicitudesFiltradas"
                :key="solicitud.id"
                class="tarjeta-solicitud"
            >

                <!-- Encabezado de la tarjeta -->

                <div class="solicitud-encabezado">

                    <div class="identificacion">

                        <img
                            v-if="solicitud.mascota"
                            :src="solicitud.mascota.imagen"
                            :alt="solicitud.mascota.nombre"
                            class="imagen-mascota"
                            loading="lazy"
                        >

                        <div
                            v-else
                            class="imagen-mascota sin-imagen"
                        >
                            <PawPrint :size="30" />
                        </div>

                        <div>
                            <h3>
                                {{ solicitud.mascota?.nombre
                                    || 'Mascota no disponible' }}
                            </h3>

                            <p>
                                {{ solicitud.mascota?.especie }}
                                · #AD-{{ solicitud.id }}
                            </p>
                        </div>

                    </div>

                    <span
                        class="estado-solicitud"
                        :class="
                            configuracionEstados[solicitud.estado]?.clase
                        "
                    >
                        <component
                            :is="
                                configuracionEstados[solicitud.estado]?.icono
                            "
                            :size="15"
                        />

                        {{ solicitud.estado }}
                    </span>

                </div>

                <!-- Información -->

                <div class="solicitud-informacion">

                    <div class="dato">

                        <CalendarDays :size="20" />

                        <div>
                            <span>Fecha de solicitud</span>

                            <strong>
                                {{ formatearFecha(solicitud.fecha) }}
                            </strong>
                        </div>

                    </div>

                    <div class="dato">

                        <HeartHandshake :size="20" />

                        <div>
                            <span>Costo de adopción</span>

                            <strong class="gratuito">
                                Gratis
                            </strong>
                        </div>

                    </div>

                    <div
                        v-if="solicitud.mascota"
                        class="dato"
                    >
                        <PawPrint :size="20" />

                        <div>
                            <span>Características</span>

                            <strong>
                                {{ solicitud.mascota.sexo }}
                                · {{ solicitud.mascota.tamano }}
                            </strong>
                        </div>
                    </div>

                </div>

                <!-- Seguimiento visual -->

                <div class="seguimiento">

                    <h4>Proceso de adopción</h4>

                    <div class="lista-etapas">

                        <div
                            v-for="(etapa, indice) in etapas"
                            :key="etapa.nombre"
                            class="etapa"
                            :class="claseEtapa(
                                solicitud.estado,
                                indice
                            )"
                        >

                            <div class="icono-etapa">

                                <CircleCheck
                                    v-if="claseEtapa(
                                        solicitud.estado,
                                        indice
                                    ) === 'completada'"
                                    :size="20"
                                />

                                <component
                                    v-else
                                    :is="etapa.icono"
                                    :size="19"
                                />

                            </div>

                            <span>{{ etapa.nombre }}</span>

                        </div>

                    </div>

                    <p
                        v-if="['Cancelada', 'Rechazada']
                            .includes(solicitud.estado)"
                        class="texto-interrumpido"
                    >
                        El proceso de esta solicitud ha terminado.
                        Consulta sus detalles para conocer el seguimiento.
                    </p>

                </div>

                <!-- Entrevista -->

                <div
                    v-if="solicitud.entrevista"
                    class="aviso-entrevista"
                >

                    <CalendarClock :size="25" />

                    <div>
                        <strong>Entrevista programada</strong>

                        <p>
                            {{ formatearFecha(
                                solicitud.entrevista.fecha
                            ) }}
                            ·
                            {{ formatearHora(
                                solicitud.entrevista.hora
                            ) }}
                        </p>
                    </div>

                </div>

                <!-- Acciones -->

                <div class="solicitud-acciones">

                    <button
                        type="button"
                        class="btn-secundario"
                        @click="verDetalles(solicitud)"
                    >
                        Ver detalles
                        <ChevronRight :size="17" />
                    </button>

                    <button
                        type="button"
                        class="btn-secundario"
                        title="Disponible al conectar el servidor"
                        disabled
                    >
                        <FileDown :size="17" />
                        PDF
                    </button>

                    <button
                        v-if="puedeCancelar(solicitud)"
                        type="button"
                        class="btn-cancelar"
                        @click="solicitarCancelacion(solicitud)"
                    >
                        <CircleX :size="17" />
                        Cancelar solicitud
                    </button>

                </div>

            </article>

        </div>

        <!-- Estado vacío -->

        <div v-else class="estado-vacio">

            <div class="icono-vacio">
                <HeartHandshake
                    :size="60"
                    :stroke-width="1.5"
                />
            </div>

            <h3>
                {{ solicitudes.length
                    ? 'No encontramos solicitudes'
                    : 'Todavía no tienes solicitudes de adopción' }}
            </h3>

            <p>
                {{ solicitudes.length
                    ? 'Intenta seleccionar otro estado.'
                    : 'Conoce a las mascotas que están esperando un hogar.' }}
            </p>

            <button
                v-if="solicitudes.length"
                type="button"
                class="btn-principal"
                @click="filtroEstado = 'Todas'"
            >
                Ver todas las solicitudes
            </button>

            <RouterLink
                v-else
                to="/adopciones"
                class="btn-principal"
            >
                <PawPrint :size="19" />
                Explorar mascotas
            </RouterLink>

        </div>

        <!-- Aviso de demostración -->

        <div class="aviso-demo">

            <Info :size="20" />

            <p>
                Las solicitudes mostradas son ficticias.
                El seguimiento real, las entrevistas,
                los comprobantes y la vinculación de
                mascotas adoptadas se habilitarán
                cuando conectemos el servidor.
            </p>

        </div>

        <!-- Modal de detalles -->

        <Teleport to="body">

            <Transition name="modal">

                <div
                    v-if="solicitudSeleccionada"
                    class="modal-fondo"
                    @click.self="cerrarDetalles"
                    @keydown.esc="cerrarDetalles"
                >

                    <div
                        class="modal-detalles"
                        role="dialog"
                        aria-modal="true"
                        aria-labelledby="titulo-detalle-adopcion"
                    >

                        <div class="modal-encabezado">

                            <div>
                                <h2 id="titulo-detalle-adopcion">
                                    Detalles de adopción
                                </h2>

                                <p>
                                    Solicitud #AD-{{ solicitudSeleccionada.id }}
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

                        <!-- Mascota -->

                        <div class="mascota-detalle">

                            <img
                                v-if="solicitudSeleccionada.mascota"
                                :src="solicitudSeleccionada.mascota.imagen"
                                :alt="solicitudSeleccionada.mascota.nombre"
                            >

                            <div>

                                <h3>
                                    {{ solicitudSeleccionada.mascota?.nombre
                                        || 'Mascota no disponible' }}
                                </h3>

                                <p>
                                    {{ solicitudSeleccionada.mascota?.especie }}
                                    ·
                                    {{ solicitudSeleccionada.mascota?.raza }}
                                </p>

                                <span class="gratuito">
                                    Adopción gratuita
                                </span>

                            </div>

                        </div>

                        <!-- Datos de la solicitud -->

                        <div class="grid-detalles">

                            <div class="campo-detalle">
                                <span>Fecha de solicitud</span>

                                <strong>
                                    {{ formatearFecha(
                                        solicitudSeleccionada.fecha
                                    ) }}
                                </strong>
                            </div>

                            <div class="campo-detalle">
                                <span>Estado actual</span>

                                <strong>
                                    {{ solicitudSeleccionada.estado }}
                                </strong>
                            </div>

                            <div class="campo-detalle completo">
                                <span>Motivo de adopción</span>

                                <strong>
                                    {{ solicitudSeleccionada.motivo }}
                                </strong>
                            </div>

                            <div class="campo-detalle completo">
                                <span>
                                    {{ solicitudSeleccionada.estado === 'Rechazada'
                                        ? 'Motivo de rechazo'
                                        : 'Observaciones' }}
                                </span>

                                <strong>
                                    {{ solicitudSeleccionada.observaciones }}
                                </strong>
                            </div>

                        </div>

                        <!-- Información de entrevista -->

                        <section
                            v-if="solicitudSeleccionada.entrevista"
                            class="seccion-detalle"
                        >

                            <h3>
                                <CalendarClock :size="22" />
                                Información de la entrevista
                            </h3>

                            <div class="grid-detalles">

                                <div class="campo-detalle">
                                    <span>Fecha</span>

                                    <strong>
                                        {{ formatearFecha(
                                            solicitudSeleccionada.entrevista.fecha
                                        ) }}
                                    </strong>
                                </div>

                                <div class="campo-detalle">
                                    <span>Hora</span>

                                    <strong>
                                        {{ formatearHora(
                                            solicitudSeleccionada.entrevista.hora
                                        ) }}
                                    </strong>
                                </div>

                                <div class="campo-detalle">
                                    <span>Modalidad</span>

                                    <strong>
                                        {{ solicitudSeleccionada.entrevista.modalidad }}
                                    </strong>
                                </div>

                                <div class="campo-detalle">
                                    <span>Lugar</span>

                                    <strong>
                                        {{ solicitudSeleccionada.entrevista.lugar }}
                                    </strong>
                                </div>

                                <div class="campo-detalle completo">
                                    <span>Responsable</span>

                                    <strong>
                                        {{ solicitudSeleccionada.entrevista.responsable }}
                                    </strong>
                                </div>

                            </div>

                        </section>

                        <!-- Historial -->

                        <section class="seccion-detalle">

                            <h3>
                                <ClipboardList :size="22" />
                                Seguimiento de la solicitud
                            </h3>

                            <ul class="linea-tiempo">

                                <li
                                    v-for="(registro, indice)
                                        in solicitudSeleccionada.historial"
                                    :key="indice"
                                >

                                    <CircleCheck :size="21" />

                                    <div>
                                        <strong>
                                            {{ registro.evento }}
                                        </strong>

                                        <span>
                                            {{ formatearFecha(registro.fecha) }}
                                        </span>
                                    </div>

                                </li>

                            </ul>

                        </section>

                        <!-- Adopción finalizada -->

                        <div
                            v-if="solicitudSeleccionada.estado === 'Finalizada'"
                            class="aviso-finalizada"
                        >

                            <HeartHandshake :size="30" />

                            <div>

                                <h3>¡Adopción finalizada!</h3>

                                <p>
                                    En el sistema definitivo, la mascota
                                    se incorporará al apartado Mis mascotas
                                    y conservará su historial veterinario.
                                    Esta adopción es de demostración.
                                </p>

                            </div>

                        </div>

                        <!-- Comprobantes -->

                        <section class="seccion-detalle">

                            <h3>
                                <FileDown :size="22" />
                                Comprobante de adopción
                            </h3>

                            <div class="acciones-comprobante">

                                <button
                                    type="button"
                                    class="btn-secundario"
                                    disabled
                                >
                                    <FileDown :size="18" />
                                    Descargar PDF
                                </button>

                                <button
                                    type="button"
                                    class="btn-secundario"
                                    disabled
                                >
                                    <Mail :size="18" />
                                    Correo electrónico
                                </button>

                                <button
                                    type="button"
                                    class="btn-secundario whatsapp"
                                    disabled
                                >
                                    <MessageCircle :size="18" />
                                    WhatsApp
                                </button>

                            </div>

                            <p class="nota-comprobante">
                                Estas opciones estarán disponibles
                                cuando conectemos el servidor.
                            </p>

                        </section>

                        <!-- Acciones -->

                        <div class="modal-acciones">

                            <button
                                v-if="puedeCancelar(solicitudSeleccionada)"
                                type="button"
                                class="btn-cancelar"
                                @click="solicitarCancelacion(
                                    solicitudSeleccionada
                                )"
                            >
                                Cancelar solicitud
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

        <!-- Modal de cancelación -->

        <Teleport to="body">

            <Transition name="modal">

                <div
                    v-if="solicitudCancelar"
                    class="modal-fondo"
                    @click.self="cerrarCancelacion"
                    @keydown.esc="cerrarCancelacion"
                >

                    <div
                        class="modal-confirmacion"
                        role="dialog"
                        aria-modal="true"
                        aria-labelledby="titulo-cancelacion-adopcion"
                    >

                        <div class="icono-alerta">
                            <AlertTriangle :size="38" />
                        </div>

                        <h2 id="titulo-cancelacion-adopcion">
                            ¿Cancelar solicitud?
                        </h2>

                        <p>
                            Estás a punto de cancelar la solicitud
                            de adopción de
                            <strong>
                                {{ solicitudCancelar.mascota?.nombre
                                    || 'esta mascota' }}.
                            </strong>
                        </p>

                        <div class="aviso-demo">
                            <Info :size="18" />

                            <p>
                                La solicitud permanecerá en tu
                                historial con el estado Cancelada.
                                Esta acción es de demostración.
                            </p>
                        </div>

                        <div class="modal-acciones">

                            <button
                                type="button"
                                class="btn-secundario"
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

.mis-adopciones {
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
    width: 46px;
    height: 46px;
    border-radius: 10px;
}

.icono-estadistica.activas {
    background-color: #E8EFF7;
    color: var(--color-primario);
}

.icono-estadistica.finalizadas {
    background-color: #E8F7EF;
    color: #21865C;
}

.icono-estadistica.canceladas {
    background-color: #FDECEC;
    color: #DC2626;
}

.tarjeta-estadistica strong {
    color: var(--color-primario);
    font-size: 30px;
    font-weight: 800;
}

.tarjeta-estadistica span {
    color: var(--color-texto-secundario);
    font-size: 12px;
}

/* Encabezado */

.encabezado-solicitudes {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 15px;
}

.encabezado-solicitudes h3 {
    margin-bottom: 8px;
    color: var(--color-primario);
    font-size: 19px;
}

.encabezado-solicitudes p {
    color: var(--color-texto-secundario);
    font-size: 13px;
}

/* Botones */

.btn-principal,
.btn-secundario,
.btn-cancelar,
.btn-confirmar {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    padding: 12px 15px;
    border-radius: 9px;
    font-family: inherit;
    font-size: 12px;
    font-weight: 600;
    text-decoration: none;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-principal {
    background-color: var(--color-primario);
    color: white;
    border: 1px solid var(--color-primario);
}

.btn-principal:hover {
    background-color: #102D4D;
}

.btn-secundario {
    background-color: white;
    color: var(--color-primario);
    border: 1px solid var(--color-borde);
}

.btn-secundario:hover:not(:disabled) {
    background-color: #E8EFF7;
}

.btn-secundario:disabled {
    opacity: 0.5;
    cursor: not-allowed;
}

.btn-cancelar {
    background-color: transparent;
    color: #DC2626;
    border: 1px solid #F5B9B9;
}

.btn-cancelar:hover {
    background-color: #FFF1F1;
}

.btn-confirmar {
    background-color: #DC2626;
    color: white;
    border: 1px solid #DC2626;
}

.btn-confirmar:hover {
    background-color: #B91C1C;
}

/* Filtro */

.filtro {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    flex-wrap: wrap;
    gap: 12px;
}

.filtro label {
    color: var(--color-texto-secundario);
    font-size: 12px;
    font-weight: 600;
}

.filtro select {
    min-width: 170px;
    padding: 12px;
    background-color: #F8FAFC;
    color: var(--color-primario);
    border: 1px solid var(--color-borde);
    border-radius: 9px;
    font-family: inherit;
    font-size: 12px;
    cursor: pointer;
}

/* Listado */

.lista-solicitudes {
    display: flex;
    flex-direction: column;
    gap: 20px;
}

.tarjeta-solicitud {
    background-color: white;
    border: 1px solid var(--color-borde);
    border-radius: 15px;
    overflow: hidden;
}

.solicitud-encabezado {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 15px;
    padding: 20px;
    background-color: #F8FAFC;
    border-bottom: 1px solid var(--color-borde);
}

.identificacion {
    display: flex;
    align-items: center;
    gap: 14px;
}

.imagen-mascota {
    width: 72px;
    height: 80px;
    object-fit: cover;
    border-radius: 11px;
    flex-shrink: 0;
}

.sin-imagen {
    display: flex;
    align-items: center;
    justify-content: center;
    background-color: #E8EFF7;
    color: var(--color-primario);
}

.identificacion h3 {
    margin-bottom: 7px;
    color: var(--color-primario);
    font-size: 20px;
}

.identificacion p {
    color: var(--color-texto-secundario);
    font-size: 12px;
}

/* Estados */

.estado-solicitud {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 8px 11px;
    border-radius: 20px;
    font-size: 11px;
    font-weight: 700;
}

.estado-solicitud.pendiente {
    background-color: #FFF3E8;
    color: #B85B20;
}

.estado-solicitud.revision {
    background-color: #E8EFF7;
    color: var(--color-primario);
}

.estado-solicitud.entrevista {
    background-color: #F0EAFE;
    color: #7546B8;
}

.estado-solicitud.aprobada,
.estado-solicitud.finalizada {
    background-color: #E8F7EF;
    color: #21865C;
}

.estado-solicitud.cancelada,
.estado-solicitud.rechazada {
    background-color: #FDECEC;
    color: #DC2626;
}

/* Información */

.solicitud-informacion {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 20px;
    padding: 22px;
}

.dato {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    color: var(--color-primario);
}

.dato svg {
    flex-shrink: 0;
}

.dato > div {
    display: flex;
    flex-direction: column;
    gap: 7px;
}

.dato span {
    color: var(--color-texto-secundario);
    font-size: 12px;
}

.dato strong {
    color: var(--color-primario);
    font-size: 13px;
}

.dato .gratuito,
.gratuito {
    color: #21865C;
    font-weight: 700;
}

/* Seguimiento */

.seguimiento {
    padding: 20px;
    margin: 0 20px 20px;
    background-color: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 11px;
}

.seguimiento h4 {
    margin-bottom: 22px;
    color: var(--color-primario);
    font-size: 14px;
}

.lista-etapas {
    display: grid;
    grid-template-columns: repeat(5, minmax(0, 1fr));
}

.etapa {
    position: relative;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 9px;
    text-align: center;
}

.etapa:not(:last-child)::after {
    content: '';
    position: absolute;
    top: 18px;
    left: calc(50% + 19px);
    width: calc(100% - 38px);
    height: 2px;
    background-color: #DCE6F0;
}

.etapa.completada::after {
    background-color: #26966A;
}

.icono-etapa {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 37px;
    height: 37px;
    background-color: #E8EFF7;
    color: #94A3B8;
    border-radius: 50%;
}

.etapa.completada .icono-etapa {
    background-color: #26966A;
    color: white;
}

.etapa.actual .icono-etapa {
    background-color: var(--color-primario);
    color: white;
    box-shadow: 0 0 0 4px #DCE6F0;
}

.etapa span {
    color: var(--color-texto-secundario);
    font-size: 10px;
    line-height: 1.6;
}

.etapa.actual span {
    color: var(--color-primario);
    font-weight: 700;
}

.texto-interrumpido {
    margin-top: 17px;
    color: #B91C1C;
    font-size: 12px;
    line-height: 1.7;
}

/* Entrevista */

.aviso-entrevista {
    display: flex;
    align-items: center;
    gap: 13px;
    padding: 16px;
    margin: 0 20px 20px;
    background-color: #F0EAFE;
    color: #7546B8;
    border-radius: 10px;
}

.aviso-entrevista svg {
    flex-shrink: 0;
}

.aviso-entrevista strong {
    font-size: 13px;
}

.aviso-entrevista p {
    margin-top: 7px;
    font-size: 12px;
}

/* Acciones */

.solicitud-acciones {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    flex-wrap: wrap;
    gap: 10px;
    padding: 17px 20px;
    border-top: 1px solid var(--color-borde);
}

/* Avisos */

.aviso-demo,
.mensaje-exito {
    display: flex;
    align-items: flex-start;
    gap: 11px;
    padding: 16px;
    border-radius: 10px;
    font-size: 12px;
    line-height: 1.8;
}

.aviso-demo {
    background-color: #E8EFF7;
    color: var(--color-primario);
}

.mensaje-exito {
    background-color: #E8F7EF;
    color: #21865C;
}

.aviso-demo svg,
.mensaje-exito svg {
    flex-shrink: 0;
}

/* Estado vacío */

.estado-vacio {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 18px;
    min-height: 330px;
    padding: 30px 15px;
    text-align: center;
}

.icono-vacio {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 115px;
    height: 115px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 50%;
}

.estado-vacio h3 {
    color: var(--color-primario);
    font-size: 20px;
}

.estado-vacio p {
    color: var(--color-texto-secundario);
    font-size: 13px;
    line-height: 1.8;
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

.modal-detalles,
.modal-confirmacion {
    box-sizing: border-box;
    width: 100%;
    max-height: 90vh;
    overflow-y: auto;
    padding: 28px;
    background-color: white;
    border-radius: 20px;
    box-shadow: 0 15px 50px rgba(0, 0, 0, 0.15);
}

.modal-detalles {
    max-width: 680px;
}

.modal-confirmacion {
    max-width: 440px;
    text-align: center;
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
    margin-bottom: 8px;
    color: var(--color-primario);
    font-size: 23px;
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
    background: transparent;
    color: #64748B;
    cursor: pointer;
}

/* Mascota del detalle */

.mascota-detalle {
    display: flex;
    align-items: center;
    gap: 20px;
    padding: 18px;
    margin: 22px 0;
    background-color: #F4F7FB;
    border-radius: 12px;
}

.mascota-detalle img {
    width: 95px;
    height: 105px;
    object-fit: cover;
    border-radius: 10px;
}

.mascota-detalle h3 {
    margin-bottom: 8px;
    color: var(--color-primario);
    font-size: 25px;
}

.mascota-detalle p {
    margin-bottom: 10px;
    color: var(--color-texto-secundario);
    font-size: 13px;
}

.mascota-detalle .gratuito {
    font-size: 12px;
}

/* Datos detallados */

.grid-detalles {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 13px;
}

.campo-detalle {
    display: flex;
    flex-direction: column;
    gap: 9px;
    padding: 14px;
    background-color: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 9px;
}

.campo-detalle span {
    color: var(--color-texto-secundario);
    font-size: 11px;
}

.campo-detalle strong {
    color: var(--color-primario);
    font-size: 13px;
    font-weight: 600;
    line-height: 1.7;
    overflow-wrap: anywhere;
}

.campo-detalle.completo {
    grid-column: 1 / -1;
}

/* Secciones del detalle */

.seccion-detalle {
    padding-top: 22px;
    margin-top: 25px;
    border-top: 1px solid var(--color-borde);
}

.seccion-detalle h3 {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 20px;
    color: var(--color-primario);
    font-size: 17px;
}

/* Línea de tiempo */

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
    padding-bottom: 23px;
}

.linea-tiempo li:last-child {
    padding-bottom: 0;
}

.linea-tiempo li:not(:last-child)::before {
    content: '';
    position: absolute;
    top: 23px;
    bottom: 0;
    left: 10px;
    width: 2px;
    background-color: #DCE6F0;
}

.linea-tiempo svg {
    flex-shrink: 0;
    color: #21865C;
}

.linea-tiempo li > div {
    display: flex;
    flex-direction: column;
    gap: 7px;
}

.linea-tiempo strong {
    color: var(--color-primario);
    font-size: 13px;
}

.linea-tiempo span {
    color: var(--color-texto-secundario);
    font-size: 11px;
}

/* Adopción finalizada */

.aviso-finalizada {
    display: flex;
    align-items: flex-start;
    gap: 15px;
    padding: 20px;
    margin-top: 25px;
    background-color: #E8F7EF;
    color: #21865C;
    border-radius: 12px;
}

.aviso-finalizada svg {
    flex-shrink: 0;
}

.aviso-finalizada h3 {
    margin-bottom: 9px;
    font-size: 16px;
}

.aviso-finalizada p {
    font-size: 12px;
    line-height: 1.8;
}

/* Comprobantes */

.acciones-comprobante {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
}

.acciones-comprobante button {
    flex: 1;
    min-width: 140px;
}

.whatsapp {
    color: #21865C;
}

.nota-comprobante {
    margin-top: 13px;
    color: var(--color-texto-secundario);
    font-size: 11px;
    line-height: 1.8;
}

/* Confirmación de cancelación */

.icono-alerta {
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

.modal-confirmacion h2 {
    margin-bottom: 13px;
    color: var(--color-primario);
    font-size: 23px;
}

.modal-confirmacion > p {
    margin-bottom: 20px;
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.8;
}

.modal-confirmacion .aviso-demo {
    text-align: left;
}

.modal-acciones {
    display: flex;
    justify-content: flex-end;
    flex-wrap: wrap;
    gap: 12px;
    padding-top: 22px;
    margin-top: 25px;
    border-top: 1px solid var(--color-borde);
}

/* Accesibilidad */

button:focus-visible,
a:focus-visible,
select:focus-visible {
    outline: 2px solid var(--color-primario);
    outline-offset: 3px;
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

@media (max-width: 650px) {

    .estadisticas {
        gap: 9px;
    }

    .tarjeta-estadistica {
        padding: 13px;
    }

    .tarjeta-estadistica strong {
        font-size: 25px;
    }

    .tarjeta-estadistica span {
        font-size: 10px;
    }

    .encabezado-solicitudes {
        flex-direction: column;
        align-items: stretch;
    }

    .filtro select {
        flex: 1;
    }

    .solicitud-informacion {
        grid-template-columns: 1fr;
        padding: 18px;
    }

    .seguimiento {
        margin: 0 15px 15px;
        padding: 15px 8px;
    }

    .etapa span {
        font-size: 9px;
    }

    .icono-etapa {
        width: 30px;
        height: 30px;
    }

    .etapa:not(:last-child)::after {
        top: 15px;
        left: calc(50% + 16px);
        width: calc(100% - 32px);
    }

    .modal-detalles,
    .modal-confirmacion {
        padding: 20px;
    }

    .grid-detalles {
        grid-template-columns: 1fr;
    }

    .modal-acciones {
        flex-direction: column;
    }

    .acciones-comprobante {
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

    .solicitud-acciones {
        flex-direction: column;
        align-items: stretch;
    }

    .etapa span {
        font-size: 8px;
    }

}

@media (prefers-reduced-motion: reduce) {

    .modal-enter-active,
    .modal-leave-active,
    button,
    a {
        transition: none;
    }

}

</style>
