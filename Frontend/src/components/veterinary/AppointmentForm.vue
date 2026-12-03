
<script setup>
import { computed, watch } from 'vue'

import {
    PawPrint,
    Dog,
    Cat,
    Phone,
    Stethoscope,
    CalendarDays,
    Clock,
    MessageSquare,
    MapPin,
    PhoneCall,
    Info
} from 'lucide-vue-next'

import {
    serviciosVeterinarios
} from '../../data/serviciosVeterinarios.js'

// Datos compartidos con AppointmentView
const props = defineProps({
    modelValue: {
        type: Object,
        required: true
    }
})

// Eventos
const emit = defineEmits(['update:modelValue'])

// Especies disponibles
const especies = [
    {
        nombre: 'Perro',
        icono: Dog
    },
    {
        nombre: 'Gato',
        icono: Cat
    },
    {
        nombre: 'Otro',
        icono: PawPrint
    }
]

// Horarios de demostración
const horarios = [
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

// Servicios habilitados
const serviciosDisponibles = computed(() => {

    return serviciosVeterinarios.filter(
        servicio => servicio.disponible
    )

})

// Servicio seleccionado
const servicioSeleccionado = computed(() => {

    return serviciosDisponibles.value.find(
        servicio =>
            servicio.id === Number(props.modelValue.idServicio)
    )

})

// Fecha local actual
function obtenerFechaActual() {

    const fecha = new Date()

    const anio = fecha.getFullYear()

    const mes = String(
        fecha.getMonth() + 1
    ).padStart(2, '0')

    const dia = String(
        fecha.getDate()
    ).padStart(2, '0')

    return `${anio}-${mes}-${dia}`

}

const fechaMinima = obtenerFechaActual()

// Fecha seleccionada válida
const fechaValida = computed(() => {

    if (!props.modelValue.fecha) {
        return false
    }

    if (props.modelValue.fecha < obtenerFechaActual()) {
        return false
    }

    const fecha = new Date(
        `${props.modelValue.fecha}T12:00:00`
    )

    // Los domingos no se atiende
    return !Number.isNaN(fecha.getTime())
        && fecha.getDay() !== 0

})

// Horarios disponibles para la fecha seleccionada
const horariosDisponibles = computed(() => {

    if (!fechaValida.value) {
        return []
    }

    const ahora = new Date()

    return horarios.filter(hora => {

        const fechaHora = new Date(
            `${props.modelValue.fecha}T${hora}:00`
        )

        return fechaHora > ahora

    })

})

// Actualizar datos del formulario
function actualizarCampo(campo, valor) {

    emit('update:modelValue', {
        ...props.modelValue,
        [campo]: valor
    })

}

// Actualizar servicio
function seleccionarServicio(evento) {

    const idServicio = Number(evento.target.value)

    emit('update:modelValue', {
        ...props.modelValue,
        idServicio,
        hora: ''
    })

}

// Actualizar fecha
function seleccionarFecha(evento) {

    emit('update:modelValue', {
        ...props.modelValue,
        fecha: evento.target.value,
        hora: ''
    })

}

// Formatear precios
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

// Evitar conservar un horario inválido
watch(horariosDisponibles, nuevosHorarios => {

    if (
        props.modelValue.hora &&
        !nuevosHorarios.includes(props.modelValue.hora)
    ) {
        actualizarCampo('hora', '')
    }

})
</script>

<template>

    <div class="formulario-cita">

        <!-- Información de la mascota -->

        <section class="seccion-formulario">

            <div class="encabezado-seccion">

                <div class="icono-seccion">
                    <PawPrint :size="25" />
                </div>

                <div>

                    <h2>Información de tu mascota</h2>

                    <p>
                        Cuéntanos quién recibirá la atención.
                    </p>

                </div>

            </div>

            <div class="campo">

                <label for="nombre-mascota">
                    Nombre de la mascota *
                </label>

                <input
                    id="nombre-mascota"
                    type="text"
                    maxlength="60"
                    placeholder="Ej. Max"
                    :value="modelValue.nombreMascota"
                    @input="actualizarCampo(
                        'nombreMascota',
                        $event.target.value
                    )"
                    required
                >

            </div>

            <!-- Especie -->

            <div class="campo">

                <span class="label-campo">
                    Especie *
                </span>

                <div
                    class="grid-especies"
                    role="group"
                    aria-label="Especie de la mascota"
                >

                    <button
                        v-for="especie in especies"
                        :key="especie.nombre"
                        type="button"
                        class="btn-especie"
                        :class="{
                            seleccionado:
                                modelValue.especie === especie.nombre
                        }"
                        :aria-pressed="
                            modelValue.especie === especie.nombre
                        "
                        @click="actualizarCampo(
                            'especie',
                            especie.nombre
                        )"
                    >

                        <component
                            :is="especie.icono"
                            :size="30"
                            :stroke-width="1.7"
                        />

                        {{ especie.nombre }}

                    </button>

                </div>

            </div>

            <!-- Teléfono -->

            <div class="campo">

                <label for="telefono-contacto">
                    Teléfono de contacto *
                </label>

                <div class="input-icono">

                    <Phone :size="19" />

                    <input
                        id="telefono-contacto"
                        type="tel"
                        inputmode="numeric"
                        autocomplete="tel-national"
                        maxlength="10"
                        pattern="[0-9]{10}"
                        placeholder="Número de celular"
                        :value="modelValue.telefono"
                        @input="actualizarCampo(
                            'telefono',
                            $event.target.value
                        )"
                        required
                    >

                </div>

                <small>
                    Ingresa un número colombiano de 10 dígitos.
                </small>

            </div>

        </section>

        <!-- Selección del servicio -->

        <section class="seccion-formulario">

            <div class="encabezado-seccion">

                <div class="icono-seccion">
                    <Stethoscope :size="25" />
                </div>

                <div>

                    <h2>Servicio veterinario</h2>

                    <p>
                        Selecciona el cuidado que necesita tu mascota.
                    </p>

                </div>

            </div>

            <div class="campo">

                <label for="servicio">
                    Selecciona un servicio *
                </label>

                <select
                    id="servicio"
                    :value="modelValue.idServicio"
                    @change="seleccionarServicio"
                    required
                >

                    <option value="" disabled>
                        Selecciona un servicio
                    </option>

                    <option
                        v-for="servicio in serviciosDisponibles"
                        :key="servicio.id"
                        :value="servicio.id"
                    >

                        {{ servicio.nombre }} —
                        {{ formatearPrecio(servicio.precio) }}

                    </option>

                </select>

            </div>

            <!-- Información del servicio seleccionado -->

            <div
                v-if="servicioSeleccionado"
                class="informacion-servicio"
                :class="{
                    gratuito: servicioSeleccionado.precio === 0
                }"
            >

                <h3>{{ servicioSeleccionado.nombre }}</h3>

                <p>{{ servicioSeleccionado.descripcion }}</p>

                <div class="detalles-servicio">

                    <span>

                        <component
                            :is="servicioSeleccionado.modalidad ===
                                'Telefonica'
                                ? PhoneCall
                                : MapPin"
                            :size="17"
                        />

                        {{ servicioSeleccionado.modalidad ===
                            'Telefonica'
                            ? 'Telefónica'
                            : 'Presencial' }}

                    </span>

                    <span>

                        <Clock :size="17" />

                        {{ servicioSeleccionado.duracion }}
                        minutos

                    </span>

                    <strong>

                        {{ formatearPrecio(
                            servicioSeleccionado.precio
                        ) }}

                    </strong>

                </div>

            </div>

            <!-- Aviso de orientación telefónica -->

            <div
                v-if="servicioSeleccionado?.modalidad === 'Telefonica'"
                class="aviso-telefonico"
            >

                <PhoneCall :size="21" />

                <p>

                    La orientación telefónica es gratuita.
                    Una vez confirmada la cita, un profesional
                    se comunicará contigo en el número registrado.
                    No sustituye una consulta clínica presencial
                    ni la atención de emergencias.

                </p>

            </div>

        </section>

        <!-- Fecha y horario -->

        <section class="seccion-formulario">

            <div class="encabezado-seccion">

                <div class="icono-seccion">
                    <CalendarDays :size="25" />
                </div>

                <div>

                    <h2>Fecha y horario</h2>

                    <p>
                        Selecciona cuándo deseas recibir atención.
                    </p>

                </div>

            </div>

            <!-- Fecha -->

            <div class="campo">

                <label for="fecha-cita">
                    Fecha de la cita *
                </label>

                <input
                    id="fecha-cita"
                    type="date"
                    :min="fechaMinima"
                    :value="modelValue.fecha"
                    @change="seleccionarFecha"
                    required
                >

                <small>
                    Horario propuesto de lunes a sábado.
                </small>

                <span
                    v-if="modelValue.fecha && !fechaValida"
                    class="mensaje-error"
                >

                    Selecciona una fecha válida de lunes a sábado
                    que no sea anterior al día actual.

                </span>

            </div>

            <!-- Horarios -->

            <div class="campo">

                <span class="label-campo">
                    Horarios disponibles *
                </span>

                <p
                    v-if="!fechaValida"
                    class="mensaje-horarios"
                >

                    Selecciona primero una fecha válida.

                </p>

                <p
                    v-else-if="horariosDisponibles.length === 0"
                    class="mensaje-horarios"
                >

                    No quedan horarios de ejemplo para este día.
                    Selecciona otra fecha.

                </p>

                <div
                    v-else
                    class="grid-horarios"
                    role="group"
                    aria-label="Horarios de la cita"
                >

                    <button
                        v-for="hora in horariosDisponibles"
                        :key="hora"
                        type="button"
                        class="btn-horario"
                        :class="{
                            seleccionado:
                                modelValue.hora === hora
                        }"
                        :aria-pressed="modelValue.hora === hora"
                        @click="actualizarCampo('hora', hora)"
                    >

                        <Clock :size="16" />

                        {{ hora }}

                    </button>

                </div>

            </div>

            <div class="aviso-horarios">

                <Info :size="20" />

                <p>
                    Los horarios mostrados son de demostración.
                    La disponibilidad real se verificará
                    cuando conectemos el sistema con el servidor.
                </p>

            </div>

        </section>

        <!-- Información adicional -->

        <section class="seccion-formulario">

            <div class="encabezado-seccion">

                <div class="icono-seccion">
                    <MessageSquare :size="25" />
                </div>

                <div>

                    <h2>Información adicional</h2>

                    <p>
                        Cuéntanos el motivo de la cita.
                    </p>

                </div>

            </div>

            <div class="campo">

                <label for="motivo-cita">
                    Motivo de la cita *
                </label>

                <textarea
                    id="motivo-cita"
                    rows="5"
                    maxlength="500"
                    placeholder="Describe brevemente el motivo de la cita de tu mascota..."
                    :value="modelValue.motivo"
                    @input="actualizarCampo(
                        'motivo',
                        $event.target.value
                    )"
                    required
                ></textarea>

                <div class="contador-caracteres">

                    {{ (modelValue.motivo || '').length }}/500

                </div>

            </div>

        </section>

    </div>

</template>

<style scoped>

/* Formulario principal */

.formulario-cita {
    display: flex;
    flex-direction: column;
    gap: 22px;
}

/* Secciones */

.seccion-formulario {
    padding: 28px;
    background-color: var(--color-blanco);
    border: 1px solid var(--color-borde);
    border-radius: 17px;
    box-shadow: 0 4px 15px rgba(23, 59, 99, 0.035);
}

.encabezado-seccion {
    display: flex;
    align-items: center;
    gap: 15px;
    padding-bottom: 20px;
    margin-bottom: 25px;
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
    margin-bottom: 6px;
    color: var(--color-primario);
    font-size: 20px;
    font-weight: 700;
}

.encabezado-seccion p {
    color: var(--color-texto-secundario);
    font-size: 13px;
    line-height: 1.6;
}

/* Campos del formulario */

.campo {
    display: flex;
    flex-direction: column;
    gap: 9px;
    margin-bottom: 22px;
}

.campo:last-child {
    margin-bottom: 0;
}

.campo label,
.label-campo {
    color: var(--color-primario);
    font-size: 14px;
    font-weight: 600;
}

.campo input,
.campo select,
.campo textarea {
    box-sizing: border-box;
    width: 100%;
    min-width: 0;
    padding: 14px 15px;
    border: 1px solid var(--color-borde);
    border-radius: 9px;
    background-color: #F8FAFC;
    color: var(--color-texto);
    font-family: inherit;
    font-size: 14px;
    outline: none;
    transition: var(--transicion);
}

.campo input:focus,
.campo select:focus,
.campo textarea:focus {
    border-color: var(--color-primario);
    box-shadow: 0 0 0 3px rgba(23, 59, 99, 0.08);
}

.campo input::placeholder,
.campo textarea::placeholder {
    color: #94A3B8;
}

.campo textarea {
    min-height: 110px;
    resize: vertical;
    line-height: 1.7;
}

.campo small {
    color: var(--color-texto-secundario);
    font-size: 11px;
    line-height: 1.6;
}

/* Especies */

.grid-especies {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 12px;
}

.btn-especie {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 10px;
    min-height: 95px;
    padding: 15px 10px;
    background-color: white;
    color: var(--color-texto-secundario);
    border: 1px solid var(--color-borde);
    border-radius: 12px;
    font-family: inherit;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-especie:hover {
    background-color: #F4F7FB;
    border-color: var(--color-primario);
}

.btn-especie.seleccionado {
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-color: var(--color-primario);
    box-shadow: inset 0 0 0 1px var(--color-primario);
}

/* Campo con icono */

.input-icono {
    position: relative;
    display: flex;
    align-items: center;
}

.input-icono svg {
    position: absolute;
    left: 14px;
    color: var(--color-texto-secundario);
    pointer-events: none;
}

.input-icono input {
    padding-left: 44px;
}

/* Información del servicio */

.informacion-servicio {
    padding: 20px;
    background-color: #F0F5FB;
    border: 1px solid #D5E3F0;
    border-radius: 12px;
}

.informacion-servicio h3 {
    margin-bottom: 10px;
    color: var(--color-primario);
    font-size: 17px;
}

.informacion-servicio p {
    color: var(--color-texto-secundario);
    font-size: 13px;
    line-height: 1.8;
}

.detalles-servicio {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 14px;
    padding-top: 15px;
    margin-top: 15px;
    border-top: 1px solid #D5E3F0;
}

.detalles-servicio span {
    display: inline-flex;
    align-items: center;
    gap: 7px;
    color: var(--color-primario);
    font-size: 12px;
}

.detalles-servicio strong {
    margin-left: auto;
    color: var(--color-primario);
    font-size: 20px;
}

.informacion-servicio.gratuito {
    background-color: #F0FAF4;
    border-color: #C5E7D3;
}

.informacion-servicio.gratuito strong {
    color: #26966A;
}

/* Horarios */

.grid-horarios {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 10px;
}

.btn-horario {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 7px;
    padding: 13px 8px;
    border: 1px solid var(--color-borde);
    border-radius: 8px;
    background-color: white;
    color: var(--color-primario);
    font-family: inherit;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-horario:hover {
    background-color: #E8EFF7;
    border-color: var(--color-primario);
}

.btn-horario.seleccionado {
    background-color: var(--color-primario);
    border-color: var(--color-primario);
    color: white;
}

.btn-especie:focus-visible,
.btn-horario:focus-visible {
    outline: 2px solid var(--color-primario);
    outline-offset: 3px;
}

.mensaje-horarios {
    padding: 15px;
    background-color: #F8FAFC;
    border: 1px dashed var(--color-borde);
    border-radius: 8px;
    color: var(--color-texto-secundario);
    font-size: 12px;
    text-align: center;
}

/* Avisos informativos */

.aviso-horarios,
.aviso-telefonico {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    padding: 15px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 9px;
}

.aviso-telefonico {
    margin-top: 15px;
    background-color: #E8F7EF;
    color: #21734F;
}

.aviso-horarios svg,
.aviso-telefonico svg {
    flex-shrink: 0;
}

.aviso-horarios p,
.aviso-telefonico p {
    font-size: 12px;
    line-height: 1.8;
}

/* Validaciones */

.mensaje-error {
    color: #DC2626;
    font-size: 12px;
    line-height: 1.6;
}

.contador-caracteres {
    color: var(--color-texto-secundario);
    font-size: 11px;
    text-align: right;
}

/* Diseño responsive */

@media (max-width: 600px) {

    .seccion-formulario {
        padding: 20px;
    }

    .encabezado-seccion h2 {
        font-size: 17px;
    }

    .encabezado-seccion p {
        font-size: 12px;
    }

    .icono-seccion {
        width: 45px;
        height: 45px;
    }

    .grid-especies {
        gap: 8px;
    }

    .grid-horarios {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    .detalles-servicio strong {
        width: 100%;
        margin-left: 0;
    }

}

@media (prefers-reduced-motion: reduce) {

    .btn-especie,
    .btn-horario,
    .campo input,
    .campo textarea,
    .campo select {
        transition: none;
    }

}

</style>
