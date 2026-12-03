
<script setup>
import { ref, computed } from 'vue'

import {
    Stethoscope,
    CalendarDays,
    Clock,
    CheckCircle,
    Search,
    Eye,
    X,
    Info,
    Users
} from 'lucide-vue-next'

import { useVeterinariaStore } from '../../stores/veterinaria'
import '../../assets/css/ventas-admin.css'

const veterinaria = useVeterinariaStore()

const busqueda = ref('')
const filtro = ref('todos')
const idSeleccionado = ref(null)
const idVeterinario = ref('')
const mensaje = ref('')
const error = ref('')
const mostrarAtencion = ref(false)

function formularioInicial() {
    return {
        peso: '',
        valoracion: '',
        diagnostico: '',
        tratamiento: '',
        recomendaciones: '',
        proximoControl: ''
    }
}

const formulario = ref(formularioInicial())

const citas = computed(() => veterinaria.citasVisibles)

const estadisticas = computed(() => [
    {
        titulo: veterinaria.esAdmin ? 'Total citas' : 'Mis citas',
        valor: citas.value.length,
        icono: CalendarDays,
        clase: 'azul'
    },
    {
        titulo: 'Pendientes',
        valor: citas.value.filter(item => item.estado === 'Pendiente').length,
        icono: Clock,
        clase: 'naranja'
    },
    {
        titulo: 'Confirmadas',
        valor: citas.value.filter(item => item.estado === 'Confirmada').length,
        icono: Stethoscope,
        clase: 'morado'
    },
    {
        titulo: 'Realizadas',
        valor: citas.value.filter(item => item.estado === 'Realizada').length,
        icono: CheckCircle,
        clase: 'verde'
    }
])

const filtradas = computed(() => {

    const termino = busqueda.value.trim().toLowerCase()

    return citas.value.filter(item => {

        const mascota = veterinaria.obtenerMascota(item.idMascota)

        const texto = [
            item.id,
            mascota?.nombre,
            veterinaria.nombreCliente(mascota?.idCliente),
            veterinaria.obtenerServicio(item.idServicio)?.nombre
        ].join(' ').toLowerCase()

        return texto.includes(termino) &&
            (filtro.value === 'todos' || item.estado === filtro.value)

    }).sort((a, b) =>
        `${a.fecha} ${a.hora}`.localeCompare(`${b.fecha} ${b.hora}`)
    )
})

const cita = computed(() =>
    citas.value.find(item => item.id === idSeleccionado.value)
)

const mascota = computed(() =>
    cita.value
        ? veterinaria.obtenerMascota(cita.value.idMascota)
        : null
)

const servicio = computed(() =>
    cita.value
        ? veterinaria.obtenerServicio(cita.value.idServicio)
        : null
)

const puedeAdministrar = computed(() =>
    veterinaria.esAdmin &&
    ['Pendiente', 'Confirmada'].includes(cita.value?.estado)
)

const puedeAtender = computed(() => {

    if (
        !veterinaria.esVeterinario ||
        cita.value?.estado !== 'Confirmada'
    ) {
        return false
    }

    return new Date(
        `${cita.value.fecha}T${cita.value.hora}:00-05:00`
    ) <= new Date()
})

function claseEstado(estado) {
    return {
        Pendiente: 'naranja',
        Confirmada: 'azul',
        Realizada: 'verde',
        Cancelada: 'rojo'
    }[estado] || 'azul'
}

function abrirDetalles(item) {
    idSeleccionado.value = item.id
    idVeterinario.value = item.idEmpleado ?? ''
    mostrarAtencion.value = false
    formulario.value = formularioInicial()
    error.value = ''
    mensaje.value = ''
}

function cerrarModal() {
    idSeleccionado.value = null
    mostrarAtencion.value = false
    error.value = ''
}

function procesarResultado(resultado) {
    if (!resultado.exito) {
        error.value = resultado.mensaje
        return
    }

    mensaje.value = resultado.mensaje
    cerrarModal()
}

function asignar() {
    procesarResultado(
        veterinaria.asignarVeterinario(
            cita.value.id,
            idVeterinario.value
        )
    )
}

function cambiarEstado(estado) {
    if (estado === 'Cancelada') {
        if (!window.confirm('¿Deseas cancelar esta cita?')) return
    }

    procesarResultado(
        veterinaria.cambiarEstadoCita(cita.value.id, estado)
    )
}

function iniciarAtencion() {
    formulario.value = formularioInicial()
    formulario.value.peso = mascota.value?.peso ?? ''
    mostrarAtencion.value = true
    error.value = ''
}

function guardarAtencion() {

    if (!window.confirm('¿Finalizar la cita y guardar el historial clínico?')) {
        return
    }

    procesarResultado(
        veterinaria.registrarAtencion(
            cita.value.id,
            formulario.value
        )
    )
}
</script>

<template>
    <section
        v-if="veterinaria.esAdmin || veterinaria.esVeterinario"
        class="admin-pagina ventas-pagina"
        @keydown.esc="cerrarModal"
    >
        <div class="admin-encabezado-pagina">
            <div>
                <h1>
                    {{ veterinaria.esAdmin
                        ? 'Gestión veterinaria'
                        : 'Mis citas veterinarias' }}
                </h1>
                <p>Consulta y administra las citas correspondientes a tu cuenta.</p>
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
                Modo demostración. Las citas y registros clínicos son ficticios.
                Los cambios se reinician al recargar la página.
            </span>
        </div>

        <div v-if="mensaje" class="mensaje" role="status">
            <CheckCircle :size="20" />
            {{ mensaje }}
        </div>

        <section class="admin-tarjeta tabla-contenedor">

            <div class="tabla-encabezado">
                <div>
                    <h2>Agenda veterinaria</h2>
                    <p>{{ filtradas.length }} citas encontradas</p>
                </div>
                <Stethoscope :size="26" />
            </div>

            <div class="filtros">

                <div class="buscador">
                    <Search :size="20" />
                    <input
                        v-model="busqueda"
                        type="search"
                        placeholder="Buscar mascota, cliente o servicio..."
                        aria-label="Buscar citas"
                    />
                </div>

                <select v-model="filtro" aria-label="Filtrar citas">
                    <option value="todos">Todos los estados</option>
                    <option>Pendiente</option>
                    <option>Confirmada</option>
                    <option>Realizada</option>
                    <option>Cancelada</option>
                </select>

                <button
                    class="admin-btn admin-btn-secundario"
                    @click="busqueda = ''; filtro = 'todos'"
                >
                    Limpiar
                </button>

            </div>

            <div v-if="filtradas.length" class="tabla-scroll">

                <table>
                    <thead>
                        <tr>
                            <th>Cita</th>
                            <th>Mascota</th>
                            <th>Servicio</th>
                            <th>Fecha</th>
                            <th>Hora</th>
                            <th>Veterinario</th>
                            <th>Estado</th>
                            <th>Acción</th>
                        </tr>
                    </thead>

                    <tbody>
                        <tr v-for="item in filtradas" :key="item.id">

                            <td class="codigo">CIT-{{ item.id }}</td>

                            <td>
                                {{ veterinaria.obtenerMascota(item.idMascota)?.nombre
                                    || 'Paciente no disponible' }}
                            </td>

                            <td>
                                {{ veterinaria.obtenerServicio(item.idServicio)?.nombre }}
                            </td>

                            <td>{{ item.fecha }}</td>
                            <td>{{ item.hora }}</td>

                            <td>
                                {{ veterinaria.nombreVeterinario(item.idEmpleado) }}
                            </td>

                            <td>
                                <span class="etiqueta" :class="claseEstado(item.estado)">
                                    {{ item.estado }}
                                </span>
                            </td>

                            <td>
                                <button class="btn-ver" @click="abrirDetalles(item)">
                                    <Eye :size="17" />
                                    Gestionar
                                </button>
                            </td>

                        </tr>
                    </tbody>
                </table>

            </div>

            <div v-else class="vacio">
                <CalendarDays :size="45" />
                <h3>No se encontraron citas</h3>
                <p>Las citas asignadas aparecerán en esta sección.</p>
            </div>

        </section>

        <Transition name="modal">

            <div v-if="cita" class="modal-fondo" @click.self="cerrarModal">

                <div
                    class="modal-contenido"
                    role="dialog"
                    aria-modal="true"
                    aria-labelledby="titulo-cita"
                >

                    <div class="modal-encabezado">
                        <h2 id="titulo-cita">Cita CIT-{{ cita.id }}</h2>
                        <button aria-label="Cerrar" @click="cerrarModal">
                            <X :size="23" />
                        </button>
                    </div>

                    <div class="grid-detalles">

                        <div class="detalle">
                            <span>Mascota</span>
                            <strong>{{ mascota?.nombre || 'No disponible' }}</strong>
                        </div>

                        <div class="detalle">
                            <span>Propietario</span>
                            <strong>{{ veterinaria.nombreCliente(mascota?.idCliente) }}</strong>
                        </div>

                        <div class="detalle">
                            <span>Servicio</span>
                            <strong>{{ servicio?.nombre }}</strong>
                        </div>

                        <div class="detalle">
                            <span>Fecha y hora</span>
                            <strong>{{ cita.fecha }} · {{ cita.hora }}</strong>
                        </div>

                        <div class="detalle">
                            <span>Veterinario</span>
                            <strong>{{ veterinaria.nombreVeterinario(cita.idEmpleado) }}</strong>
                        </div>

                        <div class="detalle">
                            <span>Estado</span>
                            <strong>{{ cita.estado }}</strong>
                        </div>

                    </div>

                    <section class="seccion-modal">
                        <h3>Motivo de consulta</h3>
                        <p>{{ cita.motivo }}</p>
                    </section>

                    <!-- Gestión exclusiva del administrador -->

                    <section v-if="puedeAdministrar" class="seccion-modal">

                        <h3><Users :size="19" /> Asignación del veterinario</h3>

                        <div class="admin-campo">
                            <label for="veterinario-asignado">Veterinario responsable</label>

                            <select
                                id="veterinario-asignado"
                                v-model="idVeterinario"
                            >
                                <option value="">Seleccionar veterinario</option>

                                <option
                                    v-for="item in veterinaria.veterinarios"
                                    :key="item.id"
                                    :value="item.id"
                                >
                                    {{ item.nombre }} {{ item.apellido }}
                                </option>
                            </select>
                        </div>

                        <button
                            class="admin-btn admin-btn-primario"
                            :disabled="!idVeterinario"
                            @click="asignar"
                        >
                            Guardar asignación
                        </button>

                        <button
                            v-if="cita.estado === 'Pendiente'"
                            class="admin-btn admin-btn-secundario"
                            @click="cambiarEstado('Confirmada')"
                        >
                            Confirmar cita
                        </button>

                        <button
                            class="admin-btn admin-btn-peligro"
                            @click="cambiarEstado('Cancelada')"
                        >
                            Cancelar cita
                        </button>

                    </section>

                    <!-- Atención exclusiva del veterinario asignado -->

                    <section
                        v-if="veterinaria.esVeterinario && cita.estado === 'Confirmada'"
                        class="seccion-modal"
                    >

                        <h3>Atención veterinaria</h3>

                        <button
                            v-if="!mostrarAtencion"
                            class="admin-btn admin-btn-primario"
                            :disabled="!puedeAtender"
                            @click="iniciarAtencion"
                        >
                            <Stethoscope :size="19" />
                            Registrar atención
                        </button>

                        <p v-if="!puedeAtender">
                            La atención podrá registrarse a partir de la fecha y hora de la cita.
                        </p>

                        <form
                            v-if="mostrarAtencion"
                            class="formulario-clinico"
                            @submit.prevent="guardarAtencion"
                        >

                            <div class="admin-campo">
                                <label for="peso-clinico">Peso (kg) *</label>
                                <input
                                    id="peso-clinico"
                                    v-model.number="formulario.peso"
                                    type="number"
                                    min="0.01"
                                    max="500"
                                    step="0.01"
                                    required
                                />
                            </div>

                            <div
                                v-for="campo in [
                                    ['valoracion', 'Valoración clínica'],
                                    ['diagnostico', 'Diagnóstico'],
                                    ['tratamiento', 'Tratamiento y medicamentos'],
                                    ['recomendaciones', 'Recomendaciones']
                                ]"
                                :key="campo[0]"
                                class="admin-campo"
                            >
                                <label :for="campo[0]">{{ campo[1] }} *</label>
                                <textarea
                                    :id="campo[0]"
                                    v-model.trim="formulario[campo[0]]"
                                    rows="3"
                                    maxlength="2000"
                                    required
                                ></textarea>
                            </div>

                            <div class="admin-campo">
                                <label for="proximo-control">Próximo control</label>
                                <input
                                    id="proximo-control"
                                    v-model="formulario.proximoControl"
                                    type="date"
                                />
                            </div>

                            <button type="submit" class="admin-btn admin-btn-primario">
                                <CheckCircle :size="19" />
                                Finalizar atención
                            </button>

                        </form>

                    </section>

                    <div v-if="error" class="error" role="alert">
                        {{ error }}
                    </div>

                    <div class="modal-pie">
                        <button class="admin-btn admin-btn-secundario" @click="cerrarModal">
                            Cerrar
                        </button>
                    </div>

                </div>

            </div>

        </Transition>

    </section>
</template>

<style scoped>
.formulario-clinico {
    display: flex;
    flex-direction: column;
    gap: 18px;
}

.formulario-clinico textarea {
    resize: vertical;
}

.seccion-modal h3 {
    display: flex;
    align-items: center;
    gap: 10px;
}

.seccion-modal p {
    font-size: 13px;
    line-height: 1.8;
    color: var(--admin-texto-secundario);
}
</style>
