
<script setup>
import { ref, computed } from 'vue'

import {
    HeartHandshake,
    PawPrint,
    Clock,
    CalendarDays,
    CheckCircle,
    Search,
    Eye,
    X,
    Info
} from 'lucide-vue-next'

import { useAdopcionesStore } from '../../stores/adopciones'
import '../../assets/css/ventas-admin.css'

const adopciones = useAdopcionesStore()

const pestana = ref('solicitudes')
const busqueda = ref('')
const filtro = ref('todos')
const seleccionado = ref(null)
const idEmpleado = ref('')
const nuevoEstado = ref('')
const mensaje = ref('')
const error = ref('')

const estados = [
    'Pendiente',
    'En revisión',
    'Entrevista programada',
    'Aprobada',
    'Rechazada',
    'Cancelada',
    'Finalizada'
]

function formularioInicial() {
    return {
        entrevista: '',
        observaciones: '',
        entrevistaRealizada: false,
        entregaConfirmada: false
    }
}

const formulario = ref(formularioInicial())

const solicitudes = computed(() => adopciones.solicitudesVisibles)

const estadisticas = computed(() => [
    {
        titulo: adopciones.esAdmin ? 'Total solicitudes' : 'Mis solicitudes',
        valor: solicitudes.value.length,
        icono: HeartHandshake,
        clase: 'azul'
    },
    {
        titulo: 'En revisión',
        valor: solicitudes.value.filter(item =>
            ['Pendiente', 'En revisión'].includes(item.estado)
        ).length,
        icono: Clock,
        clase: 'naranja'
    },
    {
        titulo: 'Entrevistas programadas',
        valor: solicitudes.value.filter(
            item => item.estado === 'Entrevista programada'
        ).length,
        icono: CalendarDays,
        clase: 'morado'
    },
    {
        titulo: 'Adopciones finalizadas',
        valor: solicitudes.value.filter(
            item => item.estado === 'Finalizada'
        ).length,
        icono: CheckCircle,
        clase: 'verde'
    }
])

function normalizar(texto) {
    return String(texto ?? '')
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .trim()
        .toLowerCase()
}

const filtradas = computed(() => {
    const termino = normalizar(busqueda.value)

    return solicitudes.value.filter(item => {
        const texto = normalizar(
            `${item.id}
            ${adopciones.obtenerMascota(item.idMascota)?.nombre}
            ${adopciones.nombreCliente(item.idCliente)}`
        )

        return texto.includes(termino) &&
            (filtro.value === 'todos' || item.estado === filtro.value)
    })
})

const mascotasFiltradas = computed(() => {
    const termino = normalizar(busqueda.value)

    return adopciones.mascotasVisibles.filter(item =>
        normalizar(`${item.nombre} ${item.especie} ${item.raza}`).includes(termino) &&
        (filtro.value === 'todos' || item.estado === filtro.value)
    )
})

const solicitud = computed(() =>
    adopciones.obtenerSolicitud(seleccionado.value)
)

const mascota = computed(() =>
    solicitud.value
        ? adopciones.obtenerMascota(solicitud.value.idMascota)
        : null
)

const puedeAsignar = computed(() =>
    adopciones.esAdmin &&
    solicitud.value &&
    !['Finalizada', 'Cancelada', 'Rechazada'].includes(solicitud.value.estado)
)

function claseEstado(estado) {
    if (['Finalizada', 'Aprobada', 'Adoptada', 'Disponible'].includes(estado)) {
        return 'verde'
    }

    if (['Rechazada', 'Cancelada', 'No disponible'].includes(estado)) {
        return 'rojo'
    }

    if (['Entrevista programada', 'En proceso de adopción'].includes(estado)) {
        return 'morado'
    }

    return estado === 'Pendiente' ? 'naranja' : 'azul'
}

function cambiarPestana(valor) {
    pestana.value = valor
    filtro.value = 'todos'
    busqueda.value = ''
    mensaje.value = ''
    error.value = ''
}

function abrirSolicitud(item) {
    seleccionado.value = item.id
    idEmpleado.value = item.idEmpleado ?? ''
    nuevoEstado.value = ''
    formulario.value = formularioInicial()
    error.value = ''
    mensaje.value = ''
}

function cerrarModal() {
    seleccionado.value = null
    nuevoEstado.value = ''
    formulario.value = formularioInicial()
    error.value = ''
}

function procesar(resultado) {
    if (!resultado.exito) {
        error.value = resultado.mensaje
        return
    }

    mensaje.value = resultado.mensaje
    cerrarModal()
}

function asignar() {
    if (!solicitud.value) return

    procesar(
        adopciones.asignarEncargado(
            solicitud.value.id,
            idEmpleado.value
        )
    )
}

function guardarEstado() {
    if (!solicitud.value || !nuevoEstado.value) return

    if (!window.confirm(`¿Confirmar el estado ${nuevoEstado.value}?`)) {
        return
    }

    procesar(
        adopciones.cambiarEstado(
            solicitud.value.id,
            nuevoEstado.value,
            formulario.value
        )
    )
}

function cambiarDisponibilidad(item) {
    if (!window.confirm(`¿Cambiar la disponibilidad de ${item.nombre}?`)) {
        return
    }

    error.value = ''
    mensaje.value = ''

    procesar(adopciones.cambiarDisponibilidad(item.id))
}

function cambiarSeleccionEstado() {
    formulario.value = formularioInicial()
    error.value = ''
}

function fechaHistorial(valor) {
    return new Intl.DateTimeFormat('es-CO', {
        dateStyle: 'short',
        timeStyle: 'short',
        timeZone: 'America/Bogota'
    }).format(new Date(valor))
}
</script>

<template>
    <section
        v-if="adopciones.autorizado"
        class="admin-pagina ventas-pagina"
        @keydown.esc="cerrarModal"
    >
        <div class="admin-encabezado-pagina">
            <div>
                <h1>Gestión de adopciones</h1>
                <p>Administra las solicitudes y promueve la adopción responsable.</p>
            </div>
        </div>

        <div class="estadisticas">
            <article
                v-for="item in estadisticas"
                :key="item.titulo"
                class="admin-tarjeta estadistica"
            >
                <div class="icono" :class="item.clase">
                    <component :is="item.icono" :size="25" />
                </div>
                <div>
                    <span>{{ item.titulo }}</span>
                    <strong>{{ item.valor }}</strong>
                </div>
            </article>
        </div>

        <div class="aviso">
            <Info :size="20" />
            <span>
                Las adopciones son gratuitas. Los registros y las
                modificaciones corresponden a una demostración.
            </span>
        </div>

        <div v-if="mensaje" class="mensaje" role="status">
            <CheckCircle :size="20" />
            {{ mensaje }}
        </div>

        <div v-if="error && !solicitud" class="error" role="alert">
            {{ error }}
        </div>

        <div class="pestanas admin-tarjeta">
            <button
                type="button"
                class="admin-btn"
                :class="pestana === 'solicitudes'
                    ? 'admin-btn-primario'
                    : 'admin-btn-secundario'"
                @click="cambiarPestana('solicitudes')"
            >
                <HeartHandshake :size="19" />
                Solicitudes
            </button>

            <button
                type="button"
                class="admin-btn"
                :class="pestana === 'mascotas'
                    ? 'admin-btn-primario'
                    : 'admin-btn-secundario'"
                @click="cambiarPestana('mascotas')"
            >
                <PawPrint :size="19" />
                Mascotas en adopción
            </button>
        </div>

        <section class="admin-tarjeta tabla-contenedor">
            <div class="tabla-encabezado">
                <div>
                    <h2>
                        {{ pestana === 'solicitudes'
                            ? 'Solicitudes de adopción'
                            : 'Catálogo de adopciones' }}
                    </h2>
                    <p>
                        {{ pestana === 'solicitudes'
                            ? filtradas.length
                            : mascotasFiltradas.length }} registros encontrados
                    </p>
                </div>
                <HeartHandshake :size="26" />
            </div>

            <div class="filtros">
                <div class="buscador">
                    <Search :size="19" />
                    <input
                        v-model="busqueda"
                        type="search"
                        aria-label="Buscar registros"
                        placeholder="Buscar registros..."
                    />
                </div>

                <select v-model="filtro" aria-label="Filtrar estado">
                    <option value="todos">Todos los estados</option>

                    <template v-if="pestana === 'solicitudes'">
                        <option v-for="estado in estados" :key="estado">
                            {{ estado }}
                        </option>
                    </template>

                    <template v-else>
                        <option>Disponible</option>
                        <option>En proceso de adopción</option>
                        <option>Adoptada</option>
                        <option>No disponible</option>
                    </template>
                </select>

                <button
                    type="button"
                    class="admin-btn admin-btn-secundario"
                    @click="busqueda = ''; filtro = 'todos'"
                >
                    Limpiar
                </button>
            </div>

            <template v-if="pestana === 'solicitudes'">
                <div v-if="filtradas.length" class="tabla-scroll">
                    <table>
                        <thead>
                            <tr>
                                <th>Solicitud</th>
                                <th>Mascota</th>
                                <th>Solicitante</th>
                                <th>Responsable</th>
                                <th>Fecha</th>
                                <th>Estado</th>
                                <th>Acción</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr v-for="item in filtradas" :key="item.id">
                                <td class="codigo">ADO-{{ item.id }}</td>
                                <td>{{ adopciones.obtenerMascota(item.idMascota)?.nombre }}</td>
                                <td>{{ adopciones.nombreCliente(item.idCliente) }}</td>
                                <td>{{ adopciones.nombreEmpleado(item.idEmpleado) }}</td>
                                <td>{{ item.fecha }}</td>
                                <td>
                                    <span class="etiqueta" :class="claseEstado(item.estado)">
                                        {{ item.estado }}
                                    </span>
                                </td>
                                <td>
                                    <button class="btn-ver" @click="abrirSolicitud(item)">
                                        <Eye :size="17" />
                                        Gestionar
                                    </button>
                                </td>
                            </tr>
                        </tbody>
                    </table>
                </div>

                <div v-else class="vacio">
                    <HeartHandshake :size="45" />
                    <h3>No se encontraron solicitudes</h3>
                    <p>Las solicitudes asignadas aparecerán aquí.</p>
                </div>
            </template>

            <template v-else>
                <div v-if="mascotasFiltradas.length" class="grid-mascotas">
                    <article
                        v-for="item in mascotasFiltradas"
                        :key="item.id"
                        class="admin-tarjeta mascota"
                    >
                        <img :src="item.imagen" :alt="item.nombre" />

                        <div class="mascota-contenido">
                            <h2>{{ item.nombre }}</h2>

                            <p>
                                {{ item.especie }} · {{ item.raza }}
                                · {{ item.edadMeses }} meses
                            </p>

                            <span class="etiqueta" :class="claseEstado(item.estado)">
                                {{ item.estado }}
                            </span>

                            <p>Adopción gratuita</p>

                            <button
                                v-if="adopciones.esAdmin &&
                                    ['Disponible', 'No disponible'].includes(item.estado)"
                                class="admin-btn admin-btn-secundario"
                                @click="cambiarDisponibilidad(item)"
                            >
                                {{ item.estado === 'Disponible'
                                    ? 'Marcar no disponible'
                                    : 'Habilitar adopción' }}
                            </button>
                        </div>
                    </article>
                </div>

                <div v-else class="vacio">
                    <PawPrint :size="45" />
                    <h3>No se encontraron mascotas</h3>
                </div>
            </template>
        </section>

        <Transition name="modal">
            <div
                v-if="solicitud"
                class="modal-fondo"
                @click.self="cerrarModal"
            >
                <div
                    class="modal-contenido"
                    role="dialog"
                    aria-modal="true"
                    aria-labelledby="titulo-adopcion"
                >
                    <div class="modal-encabezado">
                        <h2 id="titulo-adopcion">Solicitud ADO-{{ solicitud.id }}</h2>
                        <button aria-label="Cerrar" @click="cerrarModal">
                            <X :size="23" />
                        </button>
                    </div>

                    <div v-if="mascota" class="perfil-mascota">
                        <img :src="mascota.imagen" :alt="mascota.nombre" />
                        <div>
                            <h2>{{ mascota.nombre }}</h2>
                            <p>{{ mascota.especie }} · {{ mascota.raza }}</p>
                            <span class="etiqueta verde">Adopción gratuita</span>
                        </div>
                    </div>

                    <div class="grid-detalles">
                        <div
                            v-for="dato in [
                                ['Solicitante', adopciones.nombreCliente(solicitud.idCliente)],
                                ['Vivienda', solicitud.vivienda],
                                ['Responsable', adopciones.nombreEmpleado(solicitud.idEmpleado)],
                                ['Estado', solicitud.estado],
                                ['Entrevista', solicitud.entrevista
                                    ? solicitud.entrevista.replace('T', ' ')
                                    : 'Sin programar'],
                                ['Experiencia', solicitud.experiencia]
                            ]"
                            :key="dato[0]"
                            class="detalle"
                        >
                            <span>{{ dato[0] }}</span>
                            <strong>{{ dato[1] }}</strong>
                        </div>
                    </div>

                    <section class="seccion-modal">
                        <h3>Motivo de adopción</h3>
                        <p>{{ solicitud.motivo }}</p>
                    </section>

                    <section v-if="puedeAsignar" class="seccion-modal">
                        <h3>Asignar responsable</h3>

                        <div class="admin-campo">
                            <label for="encargado">Encargado de adopciones</label>
                            <select id="encargado" v-model="idEmpleado">
                                <option value="">Seleccionar empleado</option>
                                <option
                                    v-for="item in adopciones.encargados"
                                    :key="item.id"
                                    :value="item.id"
                                >
                                    {{ item.nombre }} {{ item.apellido }}
                                </option>
                            </select>
                        </div>

                        <button
                            class="admin-btn admin-btn-primario"
                            :disabled="!idEmpleado"
                            @click="asignar"
                        >
                            Guardar asignación
                        </button>
                    </section>

                    <section
                        v-if="adopciones.accionesSolicitud(solicitud).length"
                        class="seccion-modal"
                    >
                        <h3>Actualizar solicitud</h3>

                        <div class="admin-campo">
                            <label for="estado-adopcion">Nuevo estado</label>
                            <select
                                id="estado-adopcion"
                                v-model="nuevoEstado"
                                @change="cambiarSeleccionEstado"
                            >
                                <option value="">Seleccionar estado</option>
                                <option
                                    v-for="estado in adopciones.accionesSolicitud(solicitud)"
                                    :key="estado"
                                >
                                    {{ estado }}
                                </option>
                            </select>
                        </div>

                        <form
                            v-if="nuevoEstado"
                            class="formulario"
                            @submit.prevent="guardarEstado"
                        >
                            <div
                                v-if="nuevoEstado === 'Entrevista programada'"
                                class="admin-campo"
                            >
                                <label for="entrevista">Fecha y hora de entrevista (Colombia)</label>
                                <input
                                    id="entrevista"
                                    v-model="formulario.entrevista"
                                    type="datetime-local"
                                    required
                                />
                            </div>

                            <div class="admin-campo">
                                <label for="observaciones-adopcion">Observaciones</label>
                                <textarea
                                    id="observaciones-adopcion"
                                    v-model.trim="formulario.observaciones"
                                    rows="4"
                                    maxlength="1000"
                                    :required="['Rechazada', 'Cancelada', 'Aprobada', 'Finalizada'].includes(nuevoEstado)"
                                    placeholder="Registra el resultado de la evaluación..."
                                ></textarea>
                            </div>

                            <label v-if="nuevoEstado === 'Aprobada'" class="check">
                                <input
                                    v-model="formulario.entrevistaRealizada"
                                    type="checkbox"
                                    required
                                />
                                Confirmo que la entrevista y evaluación fueron realizadas.
                            </label>

                            <label v-if="nuevoEstado === 'Finalizada'" class="check">
                                <input
                                    v-model="formulario.entregaConfirmada"
                                    type="checkbox"
                                    required
                                />
                                Confirmo la formalización y entrega de la mascota.
                            </label>

                            <button
                                type="submit"
                                class="admin-btn"
                                :class="['Rechazada', 'Cancelada'].includes(nuevoEstado)
                                    ? 'admin-btn-peligro'
                                    : 'admin-btn-primario'"
                            >
                                Confirmar cambio
                            </button>
                        </form>
                    </section>

                    <div v-if="error" class="error" role="alert">
                        {{ error }}
                    </div>

                    <section class="seccion-modal">
                        <h3>Historial de seguimiento</h3>
                        <ul class="historial">
                            <li
                                v-for="(item, index) in solicitud.historial"
                                :key="index"
                            >
                                <strong>{{ item.estado }}</strong>
                                <small>
                                    {{ fechaHistorial(item.fecha) }}
                                    · {{ item.responsable }}
                                </small>
                                <small v-if="item.observaciones">
                                    {{ item.observaciones }}
                                </small>
                            </li>
                        </ul>
                    </section>

                    <div class="modal-pie">
                        <button class="admin-btn admin-btn-secundario" @click="cerrarModal">
                            Cerrar
                        </button>
                    </div>
                </div>
            </div>
        </Transition>
    </section>

    <section v-else class="admin-pagina">
        <div class="admin-tarjeta">
            <h2>Acceso no autorizado</h2>
        </div>
    </section>
</template>

<style scoped>
.pestanas {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    padding: 10px;
}

.grid-mascotas {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 20px;
    padding: 23px;
}

.mascota {
    padding: 0;
    overflow: hidden;
}

.mascota > img {
    display: block;
    width: 100%;
    height: 210px;
    object-fit: cover;
}

.mascota-contenido {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    gap: 13px;
    padding: 20px;
}

.mascota-contenido h2 {
    font-size: 21px;
}

.mascota-contenido p,
.seccion-modal p {
    color: var(--admin-texto-secundario);
    font-size: 13px;
    line-height: 1.7;
}

.perfil-mascota {
    display: flex;
    align-items: center;
    gap: 20px;
    margin-bottom: 23px;
}

.perfil-mascota img {
    width: 100px;
    height: 100px;
    object-fit: cover;
    border-radius: 12px;
}

.perfil-mascota div,
.formulario {
    display: flex;
    flex-direction: column;
    gap: 15px;
}

.formulario textarea {
    resize: vertical;
}

.check {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    font-size: 13px;
    line-height: 1.6;
}

@media (max-width: 1200px) {
    .grid-mascotas {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }
}

@media (max-width: 650px) {
    .grid-mascotas {
        grid-template-columns: 1fr;
        padding: 15px;
    }

    .pestanas button {
        flex: 1;
    }
}
</style>
