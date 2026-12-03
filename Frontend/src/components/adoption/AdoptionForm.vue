
<script setup>
import { computed } from 'vue'

import {
    UserRound,
    House,
    PawPrint,
    HeartHandshake,
    ClipboardCheck,
    Info
} from 'lucide-vue-next'

const props = defineProps({
    modelValue: {
        type: Object,
        required: true
    }
})

const emit = defineEmits(['update:modelValue'])

// Opciones del formulario
const tiposVivienda = [
    'Casa',
    'Apartamento',
    'Finca',
    'Otro'
]

const condicionesVivienda = [
    'Propia',
    'Arrendada',
    'Familiar',
    'Otra'
]

const tiemposDisponibles = [
    'Menos de 2 horas',
    'Entre 2 y 4 horas',
    'Entre 4 y 8 horas',
    'Más de 8 horas'
]

// Obtener fecha máxima para mayores de edad
const fechaMaximaNacimiento = computed(() => {
    const fecha = new Date()

    fecha.setFullYear(fecha.getFullYear() - 18)

    const anio = fecha.getFullYear()
    const mes = String(fecha.getMonth() + 1).padStart(2, '0')
    const dia = String(fecha.getDate()).padStart(2, '0')

    return `${anio}-${mes}-${dia}`
})

// Compromisos de adopción
const compromisos = [
    {
        campo: 'aceptaCuidado',
        texto: 'Me comprometo a proporcionar alimentación, protección y atención veterinaria a la mascota.'
    },
    {
        campo: 'aceptaNoAbandono',
        texto: 'Me comprometo a no abandonar, maltratar ni comercializar la mascota.'
    },
    {
        campo: 'aceptaSeguimiento',
        texto: 'Acepto participar en el proceso de evaluación y seguimiento de la adopción.'
    },
    {
        campo: 'aceptaVeracidad',
        texto: 'Declaro que la información proporcionada es verdadera.'
    },
    {
        campo: 'aceptaCondiciones',
        texto: 'Entiendo que enviar esta solicitud no garantiza la aprobación de la adopción.'
    }
]

// Actualizar información
function actualizarCampo(campo, valor) {
    emit('update:modelValue', {
        ...props.modelValue,
        [campo]: valor
    })
}
</script>

<template>
    <div class="formulario-adopcion">

        <!-- Información personal -->

        <section class="seccion-formulario">

            <div class="encabezado-seccion">
                <div class="icono-seccion">
                    <UserRound :size="26" />
                </div>

                <div>
                    <h2>Información del solicitante</h2>
                    <p>Completa tus datos personales y de contacto.</p>
                </div>
            </div>

            <div class="grid-campos">

                <div class="campo">
                    <label for="nombre">Nombre *</label>

                    <input
                        id="nombre"
                        type="text"
                        autocomplete="given-name"
                        maxlength="60"
                        :value="modelValue.nombre"
                        placeholder="Ingresa tu nombre"
                        @input="actualizarCampo('nombre', $event.target.value)"
                        required
                    >
                </div>

                <div class="campo">
                    <label for="apellido">Apellido *</label>

                    <input
                        id="apellido"
                        type="text"
                        autocomplete="family-name"
                        maxlength="60"
                        :value="modelValue.apellido"
                        placeholder="Ingresa tu apellido"
                        @input="actualizarCampo('apellido', $event.target.value)"
                        required
                    >
                </div>

                <div class="campo campo-completo">
                    <label for="correo">Correo electrónico *</label>

                    <input
                        id="correo"
                        type="email"
                        autocomplete="email"
                        maxlength="150"
                        :value="modelValue.correo"
                        placeholder="correo@ejemplo.com"
                        @input="actualizarCampo('correo', $event.target.value)"
                        required
                    >
                </div>

                <div class="campo">
                    <label for="telefono">Teléfono *</label>

                    <input
                        id="telefono"
                        type="tel"
                        autocomplete="tel-national"
                        inputmode="numeric"
                        maxlength="10"
                        pattern="[0-9]{10}"
                        :value="modelValue.telefono"
                        placeholder="3000000000"
                        @input="actualizarCampo('telefono', $event.target.value)"
                        required
                    >
                </div>

                <div class="campo">
                    <label for="fecha-nacimiento">
                        Fecha de nacimiento *
                    </label>

                    <input
                        id="fecha-nacimiento"
                        type="date"
                        min="1900-01-01"
                        :max="fechaMaximaNacimiento"
                        :value="modelValue.fechaNacimiento"
                        @input="actualizarCampo(
                            'fechaNacimiento',
                            $event.target.value
                        )"
                        required
                    >
                </div>

            </div>

            <div class="aviso">
                <Info :size="19" />

                <p>
                    Debes tener al menos 18 años para
                    solicitar una adopción.
                </p>
            </div>

        </section>

        <!-- Información de vivienda -->

        <section class="seccion-formulario">

            <div class="encabezado-seccion">
                <div class="icono-seccion">
                    <House :size="26" />
                </div>

                <div>
                    <h2>Información de vivienda</h2>
                    <p>Cuéntanos cómo será el nuevo hogar de la mascota.</p>
                </div>
            </div>

            <div class="grid-campos">

                <div class="campo">
                    <label for="ciudad">Ciudad o municipio *</label>

                    <input
                        id="ciudad"
                        type="text"
                        maxlength="80"
                        :value="modelValue.ciudad"
                        placeholder="Ejemplo: Cali"
                        @input="actualizarCampo('ciudad', $event.target.value)"
                        required
                    >
                </div>

                <div class="campo">
                    <label for="barrio">Barrio *</label>

                    <input
                        id="barrio"
                        type="text"
                        maxlength="80"
                        :value="modelValue.barrio"
                        placeholder="Nombre del barrio"
                        @input="actualizarCampo('barrio', $event.target.value)"
                        required
                    >
                </div>

                <div class="campo campo-completo">
                    <label for="direccion">Dirección *</label>

                    <input
                        id="direccion"
                        type="text"
                        autocomplete="street-address"
                        maxlength="150"
                        :value="modelValue.direccion"
                        placeholder="Ingresa tu dirección"
                        @input="actualizarCampo('direccion', $event.target.value)"
                        required
                    >
                </div>

                <div class="campo">
                    <label for="tipo-vivienda">Tipo de vivienda *</label>

                    <select
                        id="tipo-vivienda"
                        :value="modelValue.tipoVivienda"
                        @change="actualizarCampo(
                            'tipoVivienda',
                            $event.target.value
                        )"
                        required
                    >
                        <option value="" disabled>
                            Selecciona una opción
                        </option>

                        <option
                            v-for="tipo in tiposVivienda"
                            :key="tipo"
                            :value="tipo"
                        >
                            {{ tipo }}
                        </option>
                    </select>
                </div>

                <div class="campo">
                    <label for="condicion-vivienda">
                        Condición de vivienda *
                    </label>

                    <select
                        id="condicion-vivienda"
                        :value="modelValue.condicionVivienda"
                        @change="actualizarCampo(
                            'condicionVivienda',
                            $event.target.value
                        )"
                        required
                    >
                        <option value="" disabled>
                            Selecciona una opción
                        </option>

                        <option
                            v-for="condicion in condicionesVivienda"
                            :key="condicion"
                            :value="condicion"
                        >
                            {{ condicion }}
                        </option>
                    </select>
                </div>

                <div class="campo campo-completo">
                    <label for="permite-mascotas">
                        ¿Está permitido tener mascotas en tu vivienda? *
                    </label>

                    <select
                        id="permite-mascotas"
                        :value="modelValue.permiteMascotas"
                        @change="actualizarCampo(
                            'permiteMascotas',
                            $event.target.value
                        )"
                        required
                    >
                        <option value="" disabled>
                            Selecciona una opción
                        </option>
                        <option value="Si">Sí</option>
                        <option value="No">No</option>
                    </select>
                </div>

                <div class="campo campo-completo">
                    <label for="acuerdo-familia">
                        ¿Las personas de tu hogar están de acuerdo con la adopción? *
                    </label>

                    <select
                        id="acuerdo-familia"
                        :value="modelValue.acuerdoFamilia"
                        @change="actualizarCampo(
                            'acuerdoFamilia',
                            $event.target.value
                        )"
                        required
                    >
                        <option value="" disabled>
                            Selecciona una opción
                        </option>
                        <option value="Si">Sí</option>
                        <option value="No">No</option>
                        <option value="Vivo solo">Vivo solo</option>
                    </select>
                </div>

            </div>

        </section>

        <!-- Experiencia con mascotas -->

        <section class="seccion-formulario">

            <div class="encabezado-seccion">
                <div class="icono-seccion">
                    <PawPrint :size="26" />
                </div>

                <div>
                    <h2>Experiencia con mascotas</h2>
                    <p>Conozcamos un poco más sobre tus cuidados.</p>
                </div>
            </div>

            <div class="grid-campos">

                <div class="campo campo-completo">
                    <label for="experiencia">
                        ¿Has tenido mascotas anteriormente? *
                    </label>

                    <select
                        id="experiencia"
                        :value="modelValue.experiencia"
                        @change="actualizarCampo(
                            'experiencia',
                            $event.target.value
                        )"
                        required
                    >
                        <option value="" disabled>
                            Selecciona una opción
                        </option>
                        <option value="Si">Sí</option>
                        <option value="No">No</option>
                    </select>
                </div>

                <div class="campo campo-completo">
                    <label for="otras-mascotas">
                        ¿Actualmente tienes otras mascotas? *
                    </label>

                    <select
                        id="otras-mascotas"
                        :value="modelValue.otrasMascotas"
                        @change="actualizarCampo(
                            'otrasMascotas',
                            $event.target.value
                        )"
                        required
                    >
                        <option value="" disabled>
                            Selecciona una opción
                        </option>
                        <option value="Si">Sí</option>
                        <option value="No">No</option>
                    </select>
                </div>

                <div
                    v-if="modelValue.otrasMascotas === 'Si'"
                    class="campo campo-completo"
                >
                    <label for="detalle-mascotas">
                        Cuéntanos sobre tus mascotas actuales *
                    </label>

                    <textarea
                        id="detalle-mascotas"
                        rows="4"
                        maxlength="500"
                        :value="modelValue.detalleMascotas"
                        placeholder="Especie, cantidad, edad y comportamiento..."
                        @input="actualizarCampo(
                            'detalleMascotas',
                            $event.target.value
                        )"
                        required
                    ></textarea>
                </div>

                <div class="campo campo-completo">
                    <label for="tiempo-disponible">
                        ¿Cuánto tiempo al día puedes dedicar a la mascota? *
                    </label>

                    <select
                        id="tiempo-disponible"
                        :value="modelValue.tiempoDisponible"
                        @change="actualizarCampo(
                            'tiempoDisponible',
                            $event.target.value
                        )"
                        required
                    >
                        <option value="" disabled>
                            Selecciona una opción
                        </option>

                        <option
                            v-for="tiempo in tiemposDisponibles"
                            :key="tiempo"
                            :value="tiempo"
                        >
                            {{ tiempo }}
                        </option>
                    </select>
                </div>

                <div class="campo campo-completo">
                    <label for="recursos">
                        ¿Puedes asumir sus gastos de alimentación y salud? *
                    </label>

                    <select
                        id="recursos"
                        :value="modelValue.recursos"
                        @change="actualizarCampo(
                            'recursos',
                            $event.target.value
                        )"
                        required
                    >
                        <option value="" disabled>
                            Selecciona una opción
                        </option>
                        <option value="Si">Sí</option>
                        <option value="No">No</option>
                    </select>
                </div>

            </div>

            <div class="aviso">
                <Info :size="19" />

                <p>
                    No haber tenido mascotas anteriormente no
                    impide solicitar una adopción. Cada caso
                    será evaluado individualmente.
                </p>
            </div>

        </section>

        <!-- Motivo de adopción -->

        <section class="seccion-formulario">

            <div class="encabezado-seccion">
                <div class="icono-seccion naranja">
                    <HeartHandshake :size="26" />
                </div>

                <div>
                    <h2>Motivo de adopción</h2>
                    <p>Cuéntanos por qué deseas darle un nuevo hogar.</p>
                </div>
            </div>

            <div class="campo">
                <label for="motivo-adopcion">
                    ¿Por qué deseas adoptar esta mascota? *
                </label>

                <textarea
                    id="motivo-adopcion"
                    rows="5"
                    minlength="20"
                    maxlength="1000"
                    :value="modelValue.motivo"
                    placeholder="Cuéntanos qué te motivó a adoptar..."
                    @input="actualizarCampo(
                        'motivo',
                        $event.target.value
                    )"
                    required
                ></textarea>

                <span class="contador">
                    {{ modelValue.motivo.length }}/1000 caracteres
                </span>
            </div>

            <div class="campo campo-adicional">
                <label for="plan-cuidado">
                    ¿Cómo planeas cuidar a tu nueva mascota? *
                </label>

                <textarea
                    id="plan-cuidado"
                    rows="5"
                    minlength="20"
                    maxlength="1000"
                    :value="modelValue.planCuidado"
                    placeholder="Describe sus cuidados, alimentación, ejercicio y atención veterinaria..."
                    @input="actualizarCampo(
                        'planCuidado',
                        $event.target.value
                    )"
                    required
                ></textarea>

                <span class="contador">
                    {{ modelValue.planCuidado.length }}/1000 caracteres
                </span>
            </div>

        </section>

        <!-- Compromisos -->

        <section class="seccion-formulario">

            <div class="encabezado-seccion">
                <div class="icono-seccion verde">
                    <ClipboardCheck :size="26" />
                </div>

                <div>
                    <h2>Compromisos de adopción</h2>
                    <p>Lee y acepta las siguientes condiciones.</p>
                </div>
            </div>

            <div class="lista-compromisos">

                <label
                    v-for="compromiso in compromisos"
                    :key="compromiso.campo"
                    class="compromiso"
                >
                    <input
                        type="checkbox"
                        :checked="modelValue[compromiso.campo]"
                        @change="actualizarCampo(
                            compromiso.campo,
                            $event.target.checked
                        )"
                        required
                    >

                    <span>{{ compromiso.texto }}</span>

                </label>

            </div>

            <div class="aviso">
                <Info :size="20" />

                <p>
                    La adopción es completamente gratuita.
                    Sin embargo, debes asumir la responsabilidad
                    del bienestar de la mascota durante su vida.
                </p>
            </div>

        </section>

    </div>
</template>

<style scoped>

.formulario-adopcion {
    display: flex;
    flex-direction: column;
    gap: 23px;
}

/* Tarjetas del formulario */

.seccion-formulario {
    min-width: 0;
    padding: 28px;
    background-color: white;
    border: 1px solid var(--color-borde);
    border-radius: 16px;
}

.encabezado-seccion {
    display: flex;
    align-items: center;
    gap: 14px;
    padding-bottom: 22px;
    margin-bottom: 25px;
    border-bottom: 1px solid var(--color-borde);
}

.icono-seccion {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 53px;
    height: 53px;
    flex-shrink: 0;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 12px;
}

.icono-seccion.naranja {
    background-color: #FFF3E8;
    color: #B85B20;
}

.icono-seccion.verde {
    background-color: #E8F7EF;
    color: #21865C;
}

.encabezado-seccion h2 {
    margin-bottom: 7px;
    color: var(--color-primario);
    font-size: 20px;
    line-height: 1.4;
}

.encabezado-seccion p {
    color: var(--color-texto-secundario);
    font-size: 12px;
    line-height: 1.7;
}

/* Distribución de campos */

.grid-campos {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 20px;
}

.campo {
    display: flex;
    flex-direction: column;
    gap: 9px;
    min-width: 0;
}

.campo-completo {
    grid-column: 1 / -1;
}

.campo-adicional {
    margin-top: 22px;
}

.campo label {
    color: var(--color-primario);
    font-size: 13px;
    font-weight: 600;
    line-height: 1.6;
}

.campo input,
.campo select,
.campo textarea {
    box-sizing: border-box;
    width: 100%;
    min-width: 0;
    padding: 14px;
    background-color: #F8FAFC;
    color: var(--color-texto);
    border: 1px solid var(--color-borde);
    border-radius: 9px;
    font-family: inherit;
    font-size: 13px;
    outline: none;
    transition: var(--transicion);
}

.campo input,
.campo select {
    min-height: 48px;
}

.campo select {
    cursor: pointer;
}

.campo textarea {
    resize: vertical;
    min-height: 110px;
    line-height: 1.8;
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

.contador {
    color: var(--color-texto-secundario);
    font-size: 11px;
    text-align: right;
}

/* Avisos */

.aviso {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    padding: 16px;
    margin-top: 23px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 10px;
}

.aviso svg {
    flex-shrink: 0;
}

.aviso p {
    font-size: 12px;
    line-height: 1.8;
}

/* Compromisos */

.lista-compromisos {
    display: flex;
    flex-direction: column;
    gap: 12px;
}

.compromiso {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    padding: 17px;
    background-color: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 10px;
    cursor: pointer;
}

.compromiso:hover {
    border-color: var(--color-primario);
}

.compromiso input {
    width: 18px;
    height: 18px;
    margin-top: 3px;
    flex-shrink: 0;
    accent-color: var(--color-primario);
    cursor: pointer;
}

.compromiso span {
    color: var(--color-texto);
    font-size: 13px;
    line-height: 1.8;
}

/* Responsive */

@media (max-width: 600px) {

    .seccion-formulario {
        padding: 20px;
    }

    .grid-campos {
        grid-template-columns: 1fr;
        gap: 16px;
    }

    .encabezado-seccion h2 {
        font-size: 17px;
    }

    .icono-seccion {
        width: 44px;
        height: 44px;
    }

    .compromiso {
        padding: 13px;
    }

    .compromiso span {
        font-size: 12px;
    }

}

</style>
