
<script setup>
import { ref, computed } from 'vue'
import { RouterLink } from 'vue-router'

import {
    Dog,
    Cat,
    PawPrint,
    ClipboardList,
    CalendarDays,
    Stethoscope,
    UserRound,
    CircleCheck,
    ChevronDown,
    ChevronUp,
    HeartPulse,
    FileDown,
    Pill,
    Info,
    Search,
    CalendarPlus
} from 'lucide-vue-next'

// Mascotas de demostración
const mascotas = ref([
    {
        id: 1,
        nombre: 'Max',
        especie: 'Perro'
    },
    {
        id: 2,
        nombre: 'Luna',
        especie: 'Gato'
    }
])

// Registros clínicos ficticios
const registrosClinicos = ref([
    {
        id: 1,
        idMascota: 1,
        idCita: 1003,
        servicio: 'Desparasitación',
        fecha: '2026-11-20',
        hora: '09:00',
        veterinario: 'Veterinario de demostración',
        modalidad: 'Presencial',
        motivo: 'Control periódico de desparasitación.',
        valoracion: 'Control preventivo de ejemplo.',
        diagnostico: 'Sin diagnóstico real: registro ficticio.',
        tratamiento: 'Sin tratamiento real registrado.',
        medicamentos: [],
        recomendaciones: 'Seguimiento según indicaciones del profesional.',
        proximoControl: null
    }
])

// Estados del componente
const mascotaSeleccionada = ref(1)
const busqueda = ref('')
const registrosAbiertos = ref([])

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

// Mascota seleccionada
const mascotaActual = computed(() => {
    return mascotas.value.find(
        mascota => mascota.id === mascotaSeleccionada.value
    )
})

// Registros de la mascota seleccionada
const historialMascota = computed(() => {
    return registrosClinicos.value
        .filter(
            registro =>
                registro.idMascota === mascotaSeleccionada.value
        )
        .sort((a, b) => {
            const fechaA = `${a.fecha}T${a.hora}`
            const fechaB = `${b.fecha}T${b.hora}`

            return fechaB.localeCompare(fechaA)
        })
})

// Filtrar registros
const registrosFiltrados = computed(() => {
    const texto = busqueda.value
        .trim()
        .toLocaleLowerCase('es-CO')

    return historialMascota.value.filter(registro => {
        const contenido = [
            registro.servicio,
            registro.veterinario,
            registro.diagnostico,
            registro.motivo,
            registro.valoracion,
            registro.tratamiento
        ].join(' ').toLocaleLowerCase('es-CO')

        return contenido.includes(texto)
    })
})

// Última atención veterinaria
const ultimaAtencion = computed(() => {
    return historialMascota.value[0]?.fecha || null
})

// Cantidad de registros por mascota
function contarRegistros(idMascota) {
    return registrosClinicos.value.filter(
        registro => registro.idMascota === idMascota
    ).length
}

// Seleccionar mascota
function seleccionarMascota(id) {
    mascotaSeleccionada.value = id
    busqueda.value = ''
    registrosAbiertos.value = []
}

// Expandir o cerrar registro
function alternarRegistro(id) {
    if (registrosAbiertos.value.includes(id)) {
        registrosAbiertos.value =
            registrosAbiertos.value.filter(
                registro => registro !== id
            )

        return
    }

    registrosAbiertos.value.push(id)
}

// Comprobar si un registro está abierto
function registroAbierto(id) {
    return registrosAbiertos.value.includes(id)
}

// Formatear fecha
function formatearFecha(fecha) {
    if (!fecha) {
        return 'Sin registrar'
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
    }).format(
        new Date(2000, 0, 1, horas, minutos)
    )
}
</script>

<template>
    <div class="historial-veterinario">

        <!-- Aviso de demostración -->

        <div class="aviso-demo">
            <Info :size="21" />

            <p>
                Consulta los registros de atención de tus mascotas.
                Actualmente se muestran datos ficticios hasta
                completar la integración con el servidor.
            </p>
        </div>

        <!-- Selección de mascota -->

        <section class="seccion-mascotas">

            <h3>Selecciona una mascota</h3>

            <p class="descripcion">
                Elige la mascota cuyo historial deseas consultar.
            </p>

            <div
                v-if="mascotas.length"
                class="lista-mascotas"
            >

                <button
                    v-for="mascota in mascotas"
                    :key="mascota.id"
                    type="button"
                    class="tarjeta-mascota"
                    :class="{
                        seleccionada:
                            mascotaSeleccionada === mascota.id
                    }"
                    :aria-pressed="
                        mascotaSeleccionada === mascota.id
                    "
                    @click="seleccionarMascota(mascota.id)"
                >

                    <div
                        class="avatar-mascota"
                        :class="{
                            gato: mascota.especie === 'Gato'
                        }"
                    >
                        <component
                            :is="obtenerIcono(mascota.especie)"
                            :size="30"
                        />
                    </div>

                    <div class="datos-mascota">
                        <strong>{{ mascota.nombre }}</strong>

                        <span>{{ mascota.especie }}</span>

                        <small>
                            {{ contarRegistros(mascota.id) }}
                            registros veterinarios
                        </small>
                    </div>

                    <CircleCheck
                        v-if="mascotaSeleccionada === mascota.id"
                        :size="22"
                        class="icono-seleccion"
                    />

                </button>

            </div>

            <div v-else class="estado-vacio">
                <PawPrint :size="45" />

                <h3>No tienes mascotas registradas</h3>

                <p>
                    Registra una mascota desde la sección
                    Mis mascotas para consultar su historial.
                </p>
            </div>

        </section>

        <template v-if="mascotaActual">

            <!-- Estadísticas -->

            <div class="estadisticas">

                <div class="tarjeta-estadistica">

                    <div class="icono-estadistica azul">
                        <ClipboardList :size="25" />
                    </div>

                    <strong>
                        {{ historialMascota.length }}
                    </strong>

                    <span>Atenciones registradas</span>

                </div>

                <div class="tarjeta-estadistica">

                    <div class="icono-estadistica verde">
                        <CalendarDays :size="25" />
                    </div>

                    <strong class="fecha-estadistica">
                        {{ formatearFecha(ultimaAtencion) }}
                    </strong>

                    <span>Última atención veterinaria</span>

                </div>

            </div>

            <!-- Encabezado del historial -->

            <div class="encabezado-historial">

                <div>
                    <h3>
                        Historial de {{ mascotaActual.nombre }}
                    </h3>

                    <p>
                        {{ registrosFiltrados.length }}
                        registros encontrados
                    </p>
                </div>

                <button
                    type="button"
                    class="btn-secundario"
                    title="Disponible al conectar el servidor"
                    disabled
                >
                    <FileDown :size="18" />

                    Descargar historial
                </button>

            </div>

            <!-- Buscador -->

            <div
                v-if="historialMascota.length"
                class="buscador"
            >
                <Search :size="20" />

                <input
                    v-model="busqueda"
                    type="search"
                    aria-label="Buscar registros veterinarios"
                    placeholder="Buscar servicio, diagnóstico..."
                >
            </div>

            <!-- Listado de registros -->

            <div
                v-if="registrosFiltrados.length"
                class="lista-registros"
            >

                <article
                    v-for="registro in registrosFiltrados"
                    :key="registro.id"
                    class="tarjeta-registro"
                >

                    <!-- Encabezado del registro -->

                    <div class="registro-encabezado">

                        <div class="icono-registro">
                            <Stethoscope :size="28" />
                        </div>

                        <div class="registro-identificacion">

                            <h3>{{ registro.servicio }}</h3>

                            <p>
                                {{ formatearFecha(registro.fecha) }}
                                · Cita #VT-{{ registro.idCita }}
                            </p>

                        </div>

                        <span class="estado-realizada">
                            <CircleCheck :size="15" />

                            Realizada
                        </span>

                    </div>

                    <!-- Información general -->

                    <div class="informacion-registro">

                        <div class="dato-registro">

                            <UserRound :size="20" />

                            <div>
                                <span>Profesional responsable</span>

                                <strong>
                                    {{ registro.veterinario }}
                                </strong>
                            </div>

                        </div>

                        <div class="dato-registro">

                            <CalendarDays :size="20" />

                            <div>
                                <span>Horario de atención</span>

                                <strong>
                                    {{ formatearHora(registro.hora) }}
                                </strong>
                            </div>

                        </div>

                        <div class="dato-registro">

                            <Stethoscope :size="20" />

                            <div>
                                <span>Modalidad</span>

                                <strong>
                                    {{ registro.modalidad === 'Telefonica'
                                        ? 'Telefónica'
                                        : registro.modalidad }}
                                </strong>
                            </div>

                        </div>

                    </div>

                    <!-- Detalles clínicos -->

                    <Transition name="expandir">

                        <div
                            v-if="registroAbierto(registro.id)"
                            :id="`registro-clinico-${registro.id}`"
                            class="detalles-clinicos"
                        >

                            <h3 class="titulo-clinico">
                                <HeartPulse :size="23" />

                                Información clínica
                            </h3>

                            <div class="campo-clinico">
                                <h4>Motivo de la consulta</h4>

                                <p>{{ registro.motivo }}</p>
                            </div>

                            <div class="campo-clinico">
                                <h4>Valoración clínica</h4>

                                <p>{{ registro.valoracion }}</p>
                            </div>

                            <div class="campo-clinico">
                                <h4>Diagnóstico</h4>

                                <p>{{ registro.diagnostico }}</p>
                            </div>

                            <div class="campo-clinico">
                                <h4>Tratamiento realizado</h4>

                                <p>{{ registro.tratamiento }}</p>
                            </div>

                            <!-- Medicamentos -->

                            <div class="campo-clinico">

                                <h4>
                                    <Pill :size="18" />

                                    Medicamentos prescritos
                                </h4>

                                <div
                                    v-if="registro.medicamentos.length"
                                    class="lista-medicamentos"
                                >

                                    <div
                                        v-for="(medicamento, indice)
                                            in registro.medicamentos"
                                        :key="indice"
                                        class="medicamento"
                                    >

                                        <strong>
                                            {{ medicamento.nombre }}
                                        </strong>

                                        <p>
                                            Dosis:
                                            {{ medicamento.dosis }}
                                        </p>

                                        <p>
                                            Frecuencia:
                                            {{ medicamento.frecuencia }}
                                        </p>

                                        <p>
                                            Duración:
                                            {{ medicamento.duracion }}
                                        </p>

                                    </div>

                                </div>

                                <p v-else>
                                    No hay medicamentos registrados.
                                </p>

                            </div>

                            <div class="campo-clinico">
                                <h4>Recomendaciones</h4>

                                <p>{{ registro.recomendaciones }}</p>
                            </div>

                            <!-- Próximo control -->

                            <div class="proximo-control">

                                <CalendarDays :size="25" />

                                <div>

                                    <strong>Próximo control</strong>

                                    <p>
                                        {{ registro.proximoControl
                                            ? formatearFecha(
                                                registro.proximoControl
                                            )
                                            : 'Sin fecha de control programada.' }}
                                    </p>

                                </div>

                            </div>

                        </div>

                    </Transition>

                    <!-- Acciones -->

                    <div class="registro-acciones">

                        <button
                            type="button"
                            class="btn-secundario"
                            title="Disponible al conectar el servidor"
                            disabled
                        >
                            <FileDown :size="18" />

                            Descargar registro
                        </button>

                        <button
                            type="button"
                            class="btn-principal"
                            :aria-expanded="
                                registroAbierto(registro.id)
                            "
                            :aria-controls="
                                `registro-clinico-${registro.id}`
                            "
                            @click="alternarRegistro(registro.id)"
                        >

                            {{ registroAbierto(registro.id)
                                ? 'Ocultar información'
                                : 'Consultar registro clínico' }}

                            <ChevronUp
                                v-if="registroAbierto(registro.id)"
                                :size="18"
                            />

                            <ChevronDown
                                v-else
                                :size="18"
                            />

                        </button>

                    </div>

                </article>

            </div>

            <!-- Estado vacío -->

            <div v-else class="estado-vacio">

                <div class="icono-vacio">
                    <ClipboardList
                        :size="55"
                        :stroke-width="1.5"
                    />
                </div>

                <h3>
                    {{ historialMascota.length
                        ? 'No se encontraron registros'
                        : 'Sin registros veterinarios' }}
                </h3>

                <p>
                    {{ historialMascota.length
                        ? 'Intenta realizar una búsqueda diferente.'
                        : `${mascotaActual.nombre} todavía no tiene
                            atenciones veterinarias registradas.` }}
                </p>

                <button
                    v-if="historialMascota.length"
                    type="button"
                    class="btn-principal"
                    @click="busqueda = ''"
                >
                    Limpiar búsqueda
                </button>

                <RouterLink
                    v-else
                    :to="{ name: 'agendar-cita' }"
                    class="btn-principal"
                >
                    <CalendarPlus :size="19" />

                    Agendar cita veterinaria
                </RouterLink>

            </div>

        </template>

        <!-- Aviso de seguridad -->

        <div class="aviso-seguridad">

            <Info :size="20" />

            <div>
                <strong>
                    Información de consulta
                </strong>

                <p>
                    Los registros clínicos reales serán gestionados
                    por profesionales veterinarios autorizados.
                    Desde tu perfil podrás consultarlos, pero no
                    modificar sus diagnósticos ni tratamientos.
                </p>
            </div>

        </div>

    </div>
</template>

<style scoped>

/* Contenedor principal */

.historial-veterinario {
    display: flex;
    flex-direction: column;
    gap: 25px;
}

/* Avisos */

.aviso-demo,
.aviso-seguridad {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    padding: 17px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 10px;
}

.aviso-demo svg,
.aviso-seguridad svg {
    flex-shrink: 0;
}

.aviso-demo p,
.aviso-seguridad p {
    font-size: 12px;
    line-height: 1.8;
}

.aviso-seguridad strong {
    display: block;
    margin-bottom: 7px;
    font-size: 14px;
}

/* Selección de mascotas */

.seccion-mascotas h3 {
    color: var(--color-primario);
    font-size: 19px;
    margin-bottom: 8px;
}

.descripcion {
    margin-bottom: 20px;
    color: var(--color-texto-secundario);
    font-size: 13px;
    line-height: 1.7;
}

.lista-mascotas {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 15px;
}

.tarjeta-mascota {
    display: flex;
    align-items: center;
    gap: 13px;
    padding: 18px;
    background-color: white;
    border: 1px solid var(--color-borde);
    border-radius: 13px;
    font-family: inherit;
    text-align: left;
    cursor: pointer;
    transition: var(--transicion);
}

.tarjeta-mascota:hover {
    border-color: var(--color-primario);
}

.tarjeta-mascota.seleccionada {
    background-color: #F0F5FB;
    border-color: var(--color-primario);
    box-shadow: inset 0 0 0 1px var(--color-primario);
}

.avatar-mascota {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 58px;
    height: 58px;
    flex-shrink: 0;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 13px;
}

.avatar-mascota.gato {
    background-color: #FFF3E8;
    color: #B85B20;
}

.datos-mascota {
    display: flex;
    flex-direction: column;
    flex: 1;
    min-width: 0;
    gap: 6px;
}

.datos-mascota strong {
    color: var(--color-primario);
    font-size: 17px;
}

.datos-mascota span {
    color: var(--color-texto-secundario);
    font-size: 13px;
}

.datos-mascota small {
    color: var(--color-texto-secundario);
    font-size: 11px;
}

.icono-seleccion {
    color: #26966A;
    flex-shrink: 0;
}

/* Estadísticas */

.estadisticas {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 15px;
}

.tarjeta-estadistica {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    gap: 13px;
    padding: 22px;
    background-color: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 12px;
}

.icono-estadistica {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 47px;
    height: 47px;
    border-radius: 10px;
}

.icono-estadistica.azul {
    background-color: #E8EFF7;
    color: var(--color-primario);
}

.icono-estadistica.verde {
    background-color: #E8F7EF;
    color: #21865C;
}

.tarjeta-estadistica strong {
    color: var(--color-primario);
    font-size: 30px;
    font-weight: 800;
}

.tarjeta-estadistica .fecha-estadistica {
    font-size: 18px;
    line-height: 1.5;
}

.tarjeta-estadistica span {
    color: var(--color-texto-secundario);
    font-size: 12px;
}

/* Encabezado */

.encabezado-historial {
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
    gap: 15px;
}

.encabezado-historial h3 {
    margin-bottom: 8px;
    color: var(--color-primario);
    font-size: 20px;
}

.encabezado-historial p {
    color: var(--color-texto-secundario);
    font-size: 13px;
}

/* Buscador */

.buscador {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 0 15px;
    background-color: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 10px;
    color: var(--color-primario);
}

.buscador:focus-within {
    border-color: var(--color-primario);
}

.buscador input {
    width: 100%;
    min-width: 0;
    padding: 15px 0;
    background-color: transparent;
    border: none;
    outline: none;
    font-family: inherit;
    font-size: 13px;
    color: var(--color-texto);
}

/* Listado de registros */

.lista-registros {
    display: flex;
    flex-direction: column;
    gap: 20px;
}

.tarjeta-registro {
    background-color: white;
    border: 1px solid var(--color-borde);
    border-radius: 14px;
    overflow: hidden;
}

.registro-encabezado {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 15px;
    padding: 20px;
    background-color: #F8FAFC;
    border-bottom: 1px solid var(--color-borde);
}

.icono-registro {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 52px;
    height: 52px;
    flex-shrink: 0;
    background-color: #E8F7EF;
    color: #21865C;
    border-radius: 12px;
}

.registro-identificacion {
    flex: 1;
    min-width: 0;
}

.registro-identificacion h3 {
    color: var(--color-primario);
    font-size: 17px;
    margin-bottom: 7px;
}

.registro-identificacion p {
    color: var(--color-texto-secundario);
    font-size: 12px;
    line-height: 1.7;
}

.estado-realizada {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 8px 12px;
    background-color: #E8F7EF;
    color: #21865C;
    border-radius: 25px;
    font-size: 11px;
    font-weight: 700;
}

/* Información general */

.informacion-registro {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 20px;
    padding: 22px;
}

.dato-registro {
    display: flex;
    align-items: flex-start;
    gap: 11px;
    color: var(--color-primario);
}

.dato-registro svg {
    flex-shrink: 0;
}

.dato-registro div {
    display: flex;
    flex-direction: column;
    gap: 7px;
    min-width: 0;
}

.dato-registro span {
    color: var(--color-texto-secundario);
    font-size: 12px;
}

.dato-registro strong {
    color: var(--color-primario);
    font-size: 13px;
    font-weight: 600;
    overflow-wrap: anywhere;
}

/* Información clínica */

.detalles-clinicos {
    display: flex;
    flex-direction: column;
    gap: 15px;
    padding: 22px;
    border-top: 1px solid var(--color-borde);
}

.titulo-clinico {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 5px;
    color: var(--color-primario);
    font-size: 18px;
}

.campo-clinico {
    padding: 18px;
    background-color: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 10px;
}

.campo-clinico h4 {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 12px;
    color: var(--color-primario);
    font-size: 14px;
}

.campo-clinico p {
    color: var(--color-texto-secundario);
    font-size: 13px;
    line-height: 1.8;
    overflow-wrap: anywhere;
}

/* Medicamentos */

.lista-medicamentos {
    display: flex;
    flex-direction: column;
    gap: 12px;
}

.medicamento {
    padding: 15px;
    background-color: white;
    border: 1px solid var(--color-borde);
    border-radius: 9px;
}

.medicamento strong {
    display: block;
    margin-bottom: 8px;
    color: var(--color-primario);
    font-size: 14px;
}

/* Próximo control */

.proximo-control {
    display: flex;
    align-items: flex-start;
    gap: 14px;
    padding: 18px;
    background-color: #F0FAF4;
    border: 1px solid #BFE4CE;
    border-radius: 10px;
    color: #21865C;
}

.proximo-control svg {
    flex-shrink: 0;
}

.proximo-control strong {
    font-size: 14px;
}

.proximo-control p {
    margin-top: 8px;
    font-size: 12px;
    line-height: 1.7;
}

/* Botones */

.registro-acciones {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    flex-wrap: wrap;
    gap: 12px;
    padding: 18px 20px;
    border-top: 1px solid var(--color-borde);
}

.btn-principal,
.btn-secundario {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    padding: 12px 16px;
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

.btn-principal:focus-visible,
.btn-secundario:focus-visible,
.tarjeta-mascota:focus-visible {
    outline: 2px solid var(--color-primario);
    outline-offset: 3px;
}

/* Estado vacío */

.estado-vacio {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 18px;
    min-height: 300px;
    padding: 30px;
    background-color: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 14px;
    color: var(--color-primario);
    text-align: center;
}

.icono-vacio {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 100px;
    height: 100px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 50%;
}

.estado-vacio h3 {
    color: var(--color-primario);
    font-size: 20px;
}

.estado-vacio p {
    max-width: 350px;
    color: var(--color-texto-secundario);
    font-size: 13px;
    line-height: 1.8;
}

/* Animaciones */

.expandir-enter-active,
.expandir-leave-active {
    transition: opacity 0.2s ease;
}

.expandir-enter-from,
.expandir-leave-to {
    opacity: 0;
}

/* Responsive */

@media (max-width: 650px) {

    .lista-mascotas {
        grid-template-columns: 1fr;
    }

    .estadisticas {
        gap: 10px;
    }

    .tarjeta-estadistica {
        padding: 15px;
    }

    .tarjeta-estadistica strong {
        font-size: 25px;
    }

    .tarjeta-estadistica .fecha-estadistica {
        font-size: 15px;
    }

    .tarjeta-estadistica span {
        font-size: 11px;
    }

    .informacion-registro {
        grid-template-columns: 1fr;
        padding: 18px;
    }

    .detalles-clinicos {
        padding: 15px;
    }

    .campo-clinico {
        padding: 14px;
    }

    .registro-acciones {
        flex-direction: column;
        align-items: stretch;
    }

    .encabezado-historial {
        align-items: stretch;
        flex-direction: column;
    }
}

@media (max-width: 400px) {

    .estadisticas {
        grid-template-columns: 1fr;
    }

    .registro-identificacion h3 {
        font-size: 15px;
    }

    .registro-encabezado {
        padding: 15px;
    }

    .estado-vacio {
        padding: 20px;
    }
}

@media (prefers-reduced-motion: reduce) {

    .expandir-enter-active,
    .expandir-leave-active,
    .tarjeta-mascota,
    .btn-principal,
    .btn-secundario {
        transition: none;
    }
}

</style>
