
<script setup>
import { ref, reactive } from 'vue'

import {
    PawPrint,
    Dog,
    Cat,
    Plus,
    Pencil,
    Trash2,
    CalendarDays,
    Weight,
    Save,
    X,
    CircleCheck,
    AlertTriangle,
    Info
} from 'lucide-vue-next'

// Mascotas temporales
const mascotas = ref([])

// Identificador provisional
let siguienteId = 1

// Control de ventanas
const mostrarFormulario = ref(false)
const mostrarConfirmacion = ref(false)

// Identificadores
const idEdicion = ref(null)
const mascotaEliminar = ref(null)

// Mensajes
const errores = ref({})
const mensaje = ref('')

// Obtener fecha actual local
const fechaActual = new Date()

const hoy = [
    fechaActual.getFullYear(),
    String(fechaActual.getMonth() + 1).padStart(2, '0'),
    String(fechaActual.getDate()).padStart(2, '0')
].join('-')

// Datos del formulario
const formulario = reactive({
    nombre: '',
    especie: '',
    raza: '',
    sexo: '',
    fechaNacimiento: '',
    peso: '',
    esterilizado: false,
    observaciones: ''
})

// Especies disponibles
const especies = [
    'Perro',
    'Gato',
    'Otro'
]

// Limpiar formulario
function limpiarFormulario() {

    Object.assign(formulario, {
        nombre: '',
        especie: '',
        raza: '',
        sexo: '',
        fechaNacimiento: '',
        peso: '',
        esterilizado: false,
        observaciones: ''
    })

    errores.value = {}
    idEdicion.value = null

}

// Abrir formulario de registro
function nuevaMascota() {

    limpiarFormulario()

    mensaje.value = ''

    mostrarFormulario.value = true

}

// Abrir formulario de edición
function editarMascota(mascota) {

    limpiarFormulario()

    mensaje.value = ''

    idEdicion.value = mascota.id

    Object.assign(formulario, {
        nombre: mascota.nombre,
        especie: mascota.especie,
        raza: mascota.raza,
        sexo: mascota.sexo,
        fechaNacimiento: mascota.fechaNacimiento,
        peso: mascota.peso,
        esterilizado: mascota.esterilizado,
        observaciones: mascota.observaciones
    })

    mostrarFormulario.value = true

}

// Cerrar formulario
function cerrarFormulario() {

    mostrarFormulario.value = false

    limpiarFormulario()

}

// Validar información
function validarFormulario() {

    errores.value = {}

    if (formulario.nombre.trim().length < 2) {

        errores.value.nombre =
            'Ingresa un nombre de mínimo 2 caracteres.'

    }

    if (!especies.includes(formulario.especie)) {

        errores.value.especie =
            'Selecciona la especie.'

    }

    if (!formulario.raza.trim()) {

        errores.value.raza =
            'Ingresa la raza o escribe Mestizo.'

    }

    if (!['Macho', 'Hembra'].includes(formulario.sexo)) {

        errores.value.sexo =
            'Selecciona el sexo.'

    }

    if (!formulario.fechaNacimiento) {

        errores.value.fechaNacimiento =
            'Ingresa la fecha de nacimiento.'

    } else if (
        formulario.fechaNacimiento > hoy ||
        formulario.fechaNacimiento < '1900-01-01'
    ) {

        errores.value.fechaNacimiento =
            'Ingresa una fecha de nacimiento válida.'

    }

    const peso = Number(formulario.peso)

    if (
        !Number.isFinite(peso) ||
        peso <= 0 ||
        peso > 300
    ) {

        errores.value.peso =
            'Ingresa un peso válido entre 0 y 300 kg.'

    }

    return Object.keys(errores.value).length === 0

}

// Registrar o actualizar mascota
function guardarMascota() {

    if (!validarFormulario()) {
        return
    }

    const esEdicion = idEdicion.value !== null

    const datos = {

        id: esEdicion
            ? idEdicion.value
            : siguienteId++,

        nombre: formulario.nombre.trim(),
        especie: formulario.especie,
        raza: formulario.raza.trim(),
        sexo: formulario.sexo,
        fechaNacimiento: formulario.fechaNacimiento,
        peso: Number(formulario.peso),
        esterilizado: formulario.esterilizado,
        observaciones: formulario.observaciones.trim()

    }

    if (esEdicion) {

        const indice = mascotas.value.findIndex(
            mascota => mascota.id === datos.id
        )

        if (indice === -1) {
            return
        }

        mascotas.value[indice] = datos

        mensaje.value =
            'Información de la mascota actualizada.'

    } else {

        mascotas.value.push(datos)

        mensaje.value =
            'Mascota registrada correctamente.'

    }

    cerrarFormulario()

}

// Calcular edad de la mascota
function calcularEdad(fechaNacimiento) {

    if (!fechaNacimiento) {
        return 'Sin registrar'
    }

    const [anio, mes, dia] =
        fechaNacimiento.split('-').map(Number)

    const nacimiento = new Date(
        anio,
        mes - 1,
        dia
    )

    const actual = new Date()

    let meses =
        (actual.getFullYear() -
            nacimiento.getFullYear()) * 12 +
        actual.getMonth() -
        nacimiento.getMonth()

    if (actual.getDate() < nacimiento.getDate()) {

        meses--

    }

    meses = Math.max(0, meses)

    const anios = Math.floor(meses / 12)
    const mesesRestantes = meses % 12

    if (meses === 0) {

        return 'Menos de 1 mes'

    }

    if (anios === 0) {

        return `${meses} ${meses === 1
            ? 'mes'
            : 'meses'}`

    }

    const textoAnios = `${anios} ${anios === 1
        ? 'año'
        : 'años'}`

    if (mesesRestantes === 0) {

        return textoAnios

    }

    return `${textoAnios} y ${mesesRestantes} ${
        mesesRestantes === 1
            ? 'mes'
            : 'meses'
    }`

}

// Obtener icono de la especie
function obtenerIcono(especie) {

    if (especie === 'Perro') {
        return Dog
    }

    if (especie === 'Gato') {
        return Cat
    }

    return PawPrint

}

// Formatear fecha de nacimiento
function formatearFecha(fecha) {

    return new Intl.DateTimeFormat('es-CO', {
        day: 'numeric',
        month: 'long',
        year: 'numeric',
        timeZone: 'UTC'
    }).format(new Date(fecha))

}

// Solicitar eliminación
function solicitarEliminar(mascota) {

    mascotaEliminar.value = mascota

    mostrarConfirmacion.value = true

    mensaje.value = ''

}

// Cancelar eliminación
function cancelarEliminar() {

    mostrarConfirmacion.value = false

    mascotaEliminar.value = null

}

// Eliminar mascota
function eliminarMascota() {

    if (!mascotaEliminar.value) {
        return
    }

    mascotas.value = mascotas.value.filter(
        mascota =>
            mascota.id !== mascotaEliminar.value.id
    )

    mensaje.value =
        'Mascota eliminada correctamente.'

    cancelarEliminar()

}
</script>

<template>

    <div class="mis-mascotas">

        <!-- Encabezado -->

        <div class="encabezado-mascotas">

            <div>

                <h3>Mis compañeros peludos</h3>

                <p>

                    Tienes {{ mascotas.length }}

                    {{ mascotas.length === 1
                        ? 'mascota registrada'
                        : 'mascotas registradas' }}.

                </p>

            </div>

            <button
                type="button"
                class="btn-principal"
                @click="nuevaMascota"
            >

                <Plus :size="19" />

                Nueva mascota

            </button>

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

        <!-- Mascotas registradas -->

        <div
            v-if="mascotas.length"
            class="grid-mascotas"
        >

            <article
                v-for="mascota in mascotas"
                :key="mascota.id"
                class="tarjeta-mascota"
            >

                <!-- Encabezado visual -->

                <div
                    class="mascota-portada"
                    :class="{
                        perro: mascota.especie === 'Perro',
                        gato: mascota.especie === 'Gato',
                        otra: mascota.especie === 'Otro'
                    }"
                >

                    <PawPrint
                        class="huella-decorativa"
                        :size="140"
                        :stroke-width="1"
                    />

                    <div class="avatar-mascota">

                        <component
                            :is="obtenerIcono(mascota.especie)"
                            :size="55"
                            :stroke-width="1.5"
                        />

                    </div>

                    <span class="especie">

                        {{ mascota.especie }}

                    </span>

                </div>

                <!-- Información -->

                <div class="mascota-informacion">

                    <h3>{{ mascota.nombre }}</h3>

                    <p class="raza">

                        {{ mascota.raza }}

                    </p>

                    <div class="datos-mascota">

                        <div class="dato">

                            <span>Sexo</span>

                            <strong>{{ mascota.sexo }}</strong>

                        </div>

                        <div class="dato">

                            <span>

                                <CalendarDays :size="15" />

                                Edad

                            </span>

                            <strong>

                                {{ calcularEdad(
                                    mascota.fechaNacimiento
                                ) }}

                            </strong>

                        </div>

                        <div class="dato">

                            <span>Nacimiento</span>

                            <strong>

                                {{ formatearFecha(
                                    mascota.fechaNacimiento
                                ) }}

                            </strong>

                        </div>

                        <div class="dato">

                            <span>

                                <Weight :size="15" />

                                Peso

                            </span>

                            <strong>

                                {{ mascota.peso }} kg

                            </strong>

                        </div>

                        <div class="dato">

                            <span>Esterilización</span>

                            <strong>

                                {{ mascota.esterilizado
                                    ? 'Sí'
                                    : 'No' }}

                            </strong>

                        </div>

                    </div>

                    <div
                        v-if="mascota.observaciones"
                        class="observaciones"
                    >

                        <strong>Observaciones</strong>

                        <p>{{ mascota.observaciones }}</p>

                    </div>

                    <!-- Acciones -->

                    <div class="acciones-mascota">

                        <button
                            type="button"
                            class="btn-editar"
                            @click="editarMascota(mascota)"
                        >

                            <Pencil :size="16" />

                            Editar

                        </button>

                        <button
                            type="button"
                            class="btn-eliminar"
                            @click="solicitarEliminar(mascota)"
                        >

                            <Trash2 :size="16" />

                            Eliminar

                        </button>

                    </div>

                </div>

            </article>

        </div>

        <!-- Estado vacío -->

        <div v-else class="mascotas-vacias">

            <div class="icono-vacio">

                <PawPrint
                    :size="70"
                    :stroke-width="1.5"
                />

            </div>

            <h3>Todavía no tienes mascotas registradas</h3>

            <p>

                Registra a tus compañeros peludos
                para administrar su información y
                facilitar tus futuras citas veterinarias.

            </p>

            <button
                type="button"
                class="btn-principal"
                @click="nuevaMascota"
            >

                <Plus :size="19" />

                Registrar mi primera mascota

            </button>

        </div>

        <!-- Aviso provisional -->

        <div class="aviso-demo">

            <Info :size="19" />

            <p>

                Las mascotas registradas son temporales.
                Su información se almacenará de forma
                definitiva cuando conectemos la base de datos.

            </p>

        </div>

        <!-- Formulario -->

        <Teleport to="body">

            <Transition name="modal">

                <div
                    v-if="mostrarFormulario"
                    class="modal-fondo"
                    @click.self="cerrarFormulario"
                    @keydown.esc="cerrarFormulario"
                >

                    <div
                        class="modal-formulario"
                        role="dialog"
                        aria-modal="true"
                        aria-labelledby="titulo-mascota"
                    >

                        <div class="modal-encabezado">

                            <div>

                                <h2 id="titulo-mascota">

                                    {{ idEdicion !== null
                                        ? 'Editar mascota'
                                        : 'Registrar mascota' }}

                                </h2>

                                <p>

                                    Completa la información
                                    de tu compañero.

                                </p>

                            </div>

                            <button
                                type="button"
                                class="btn-cerrar"
                                aria-label="Cerrar formulario"
                                @click="cerrarFormulario"
                            >

                                <X :size="24" />

                            </button>

                        </div>

                        <form
                            @submit.prevent="guardarMascota"
                            novalidate
                        >

                            <div class="grid-formulario">

                                <!-- Nombre -->

                                <div class="campo">

                                    <label for="nombre-mascota">
                                        Nombre
                                    </label>

                                    <input
                                        id="nombre-mascota"
                                        v-model="formulario.nombre"
                                        type="text"
                                        maxlength="60"
                                        placeholder="Max, Luna..."
                                        :class="{ error: errores.nombre }"
                                    >

                                    <span
                                        v-if="errores.nombre"
                                        class="mensaje-error"
                                    >
                                        {{ errores.nombre }}
                                    </span>

                                </div>

                                <!-- Especie -->

                                <div class="campo">

                                    <label for="especie">
                                        Especie
                                    </label>

                                    <select
                                        id="especie"
                                        v-model="formulario.especie"
                                        :class="{ error: errores.especie }"
                                    >

                                        <option value="" disabled>
                                            Selecciona una especie
                                        </option>

                                        <option
                                            v-for="especie in especies"
                                            :key="especie"
                                            :value="especie"
                                        >

                                            {{ especie }}

                                        </option>

                                    </select>

                                    <span
                                        v-if="errores.especie"
                                        class="mensaje-error"
                                    >
                                        {{ errores.especie }}
                                    </span>

                                </div>

                                <!-- Raza -->

                                <div class="campo">

                                    <label for="raza">
                                        Raza
                                    </label>

                                    <input
                                        id="raza"
                                        v-model="formulario.raza"
                                        type="text"
                                        maxlength="80"
                                        placeholder="Golden Retriever, Mestizo..."
                                        :class="{ error: errores.raza }"
                                    >

                                    <span
                                        v-if="errores.raza"
                                        class="mensaje-error"
                                    >
                                        {{ errores.raza }}
                                    </span>

                                </div>

                                <!-- Sexo -->

                                <div class="campo">

                                    <label for="sexo">
                                        Sexo
                                    </label>

                                    <select
                                        id="sexo"
                                        v-model="formulario.sexo"
                                        :class="{ error: errores.sexo }"
                                    >

                                        <option value="" disabled>
                                            Selecciona el sexo
                                        </option>

                                        <option value="Macho">
                                            Macho
                                        </option>

                                        <option value="Hembra">
                                            Hembra
                                        </option>

                                    </select>

                                    <span
                                        v-if="errores.sexo"
                                        class="mensaje-error"
                                    >
                                        {{ errores.sexo }}
                                    </span>

                                </div>

                                <!-- Fecha de nacimiento -->

                                <div class="campo">

                                    <label for="fecha-nacimiento">

                                        Fecha de nacimiento
                                        (puede ser aproximada)

                                    </label>

                                    <input
                                        id="fecha-nacimiento"
                                        v-model="formulario.fechaNacimiento"
                                        type="date"
                                        min="1900-01-01"
                                        :max="hoy"
                                        :class="{
                                            error: errores.fechaNacimiento
                                        }"
                                    >

                                    <span
                                        v-if="errores.fechaNacimiento"
                                        class="mensaje-error"
                                    >
                                        {{ errores.fechaNacimiento }}
                                    </span>

                                </div>

                                <!-- Peso -->

                                <div class="campo">

                                    <label for="peso">
                                        Peso (kg)
                                    </label>

                                    <input
                                        id="peso"
                                        v-model="formulario.peso"
                                        type="number"
                                        min="0.01"
                                        max="300"
                                        step="0.01"
                                        placeholder="Ejemplo: 4.5"
                                        :class="{ error: errores.peso }"
                                    >

                                    <span
                                        v-if="errores.peso"
                                        class="mensaje-error"
                                    >
                                        {{ errores.peso }}
                                    </span>

                                </div>

                                <!-- Observaciones -->

                                <div class="campo campo-completo">

                                    <label for="observaciones">

                                        Observaciones adicionales
                                        (opcional)

                                    </label>

                                    <textarea
                                        id="observaciones"
                                        v-model="formulario.observaciones"
                                        maxlength="500"
                                        rows="4"
                                        placeholder="Alergias conocidas, comportamiento o cuidados especiales..."
                                    ></textarea>

                                </div>

                            </div>

                            <!-- Esterilización -->

                            <label class="opcion-esterilizado">

                                <input
                                    type="checkbox"
                                    v-model="formulario.esterilizado"
                                >

                                Mi mascota está esterilizada

                            </label>

                            <!-- Botones -->

                            <div class="modal-acciones">

                                <button
                                    type="button"
                                    class="btn-cancelar"
                                    @click="cerrarFormulario"
                                >

                                    Cancelar

                                </button>

                                <button
                                    type="submit"
                                    class="btn-principal"
                                >

                                    <Save :size="18" />

                                    {{ idEdicion !== null
                                        ? 'Guardar cambios'
                                        : 'Registrar mascota' }}

                                </button>

                            </div>

                        </form>

                    </div>

                </div>

            </Transition>

        </Teleport>

        <!-- Confirmación de eliminación -->

        <Teleport to="body">

            <Transition name="modal">

                <div
                    v-if="mostrarConfirmacion"
                    class="modal-fondo"
                    @click.self="cancelarEliminar"
                    @keydown.esc="cancelarEliminar"
                >

                    <div
                        class="modal-confirmacion"
                        role="dialog"
                        aria-modal="true"
                        aria-labelledby="titulo-eliminar-mascota"
                    >

                        <div class="icono-alerta">

                            <AlertTriangle :size="38" />

                        </div>

                        <h2 id="titulo-eliminar-mascota">

                            ¿Eliminar mascota?

                        </h2>

                        <p>

                            Se eliminará la información
                            de

                            <strong>

                                {{ mascotaEliminar?.nombre }}

                            </strong>

                            de tu lista de mascotas.

                        </p>

                        <div class="modal-acciones">

                            <button
                                type="button"
                                class="btn-cancelar"
                                @click="cancelarEliminar"
                            >

                                Cancelar

                            </button>

                            <button
                                type="button"
                                class="btn-confirmar"
                                @click="eliminarMascota"
                            >

                                Eliminar mascota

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

.mis-mascotas {
    display: flex;
    flex-direction: column;
    gap: 25px;
}

/* Encabezado */

.encabezado-mascotas {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 15px;
}

.encabezado-mascotas h3 {
    color: var(--color-primario);
    font-size: 19px;
    margin-bottom: 7px;
}

.encabezado-mascotas p {
    color: var(--color-texto-secundario);
    font-size: 13px;
}

/* Botón principal */

.btn-principal {
    display: inline-flex;
    justify-content: center;
    align-items: center;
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

.btn-principal:hover {
    background-color: #102D4D;
}

/* Distribución de mascotas */

.grid-mascotas {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 22px;
}

/* Tarjeta de mascota */

.tarjeta-mascota {
    display: flex;
    flex-direction: column;
    overflow: hidden;
    background-color: white;
    border: 1px solid var(--color-borde);
    border-radius: 16px;
    transition: var(--transicion);
}

.tarjeta-mascota:hover {
    box-shadow: var(--sombra);
}

/* Portada */

.mascota-portada {
    position: relative;
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 150px;
    overflow: hidden;
}

.mascota-portada.perro {
    background: linear-gradient(
        135deg,
        #E8EFF7,
        #C5D9EC
    );
    color: var(--color-primario);
}

.mascota-portada.gato {
    background: linear-gradient(
        135deg,
        #FFF3E8,
        #FFDCBF
    );
    color: #B85B20;
}

.mascota-portada.otra {
    background: linear-gradient(
        135deg,
        #E8F7EF,
        #C7E9D5
    );
    color: #21865C;
}

.huella-decorativa {
    position: absolute;
    right: -25px;
    bottom: -30px;
    opacity: 0.12;
    transform: rotate(-25deg);
    pointer-events: none;
}

.avatar-mascota {
    position: relative;
    display: flex;
    justify-content: center;
    align-items: center;
    width: 95px;
    height: 95px;
    background-color: rgba(255, 255, 255, 0.8);
    border-radius: 50%;
}

.especie {
    position: absolute;
    top: 13px;
    right: 13px;
    padding: 6px 12px;
    background-color: white;
    border-radius: 20px;
    font-size: 11px;
    font-weight: 700;
}

/* Información */

.mascota-informacion {
    display: flex;
    flex-direction: column;
    flex: 1;
    padding: 22px;
}

.mascota-informacion h3 {
    color: var(--color-primario);
    font-size: 25px;
    margin-bottom: 5px;
    overflow-wrap: anywhere;
}

.raza {
    color: var(--color-texto-secundario);
    font-size: 13px;
    margin-bottom: 20px;
    overflow-wrap: anywhere;
}

/* Datos individuales */

.datos-mascota {
    display: flex;
    flex-direction: column;
    gap: 15px;
    padding: 18px 0;
    border-top: 1px solid var(--color-borde);
}

.dato {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 10px;
    font-size: 12px;
}

.dato span {
    display: flex;
    align-items: center;
    gap: 6px;
    color: var(--color-texto-secundario);
}

.dato strong {
    color: var(--color-primario);
    text-align: right;
    font-weight: 600;
}

/* Observaciones */

.observaciones {
    padding: 12px;
    margin-bottom: 18px;
    background-color: #F4F7FB;
    border-radius: 8px;
    overflow-wrap: anywhere;
    white-space: pre-wrap;
}

.observaciones strong {
    color: var(--color-primario);
    font-size: 12px;
}

.observaciones p {
    margin-top: 7px;
    color: var(--color-texto-secundario);
    font-size: 12px;
    line-height: 1.6;
}

/* Acciones */

.acciones-mascota {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 12px;
    padding-top: 17px;
    margin-top: auto;
    border-top: 1px solid var(--color-borde);
}

.btn-editar,
.btn-eliminar {
    display: inline-flex;
    align-items: center;
    gap: 7px;
    background: transparent;
    border: none;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
}

.btn-editar {
    color: var(--color-primario);
}

.btn-eliminar {
    color: #DC2626;
}

.btn-editar:hover,
.btn-eliminar:hover {
    text-decoration: underline;
}

/* Estado vacío */

.mascotas-vacias {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 18px;
    min-height: 350px;
    padding: 30px 15px;
    text-align: center;
}

.icono-vacio {
    display: flex;
    justify-content: center;
    align-items: center;
    width: 130px;
    height: 130px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 50%;
}

.mascotas-vacias h3 {
    color: var(--color-primario);
    font-size: 21px;
}

.mascotas-vacias p {
    max-width: 420px;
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
    border-radius: 9px;
    font-size: 13px;
    line-height: 1.6;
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

/* Fondo de ventanas */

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

/* Formulario modal */

.modal-formulario {
    width: 100%;
    max-width: 700px;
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
    margin-bottom: 25px;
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
    color: #64748B;
    background: transparent;
    border: none;
    cursor: pointer;
}

/* Campos */

.grid-formulario {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 20px;
}

.campo {
    display: flex;
    flex-direction: column;
    gap: 8px;
    min-width: 0;
}

.campo-completo {
    grid-column: 1 / -1;
}

.campo label {
    color: var(--color-primario);
    font-size: 13px;
    font-weight: 600;
}

.campo input,
.campo select,
.campo textarea {
    width: 100%;
    min-width: 0;
    padding: 13px;
    border: 1px solid var(--color-borde);
    border-radius: 9px;
    background-color: #F8FAFC;
    color: var(--color-texto);
    font-size: 14px;
    font-family: inherit;
    outline: none;
    transition: var(--transicion);
}

.campo input:focus,
.campo select:focus,
.campo textarea:focus {
    border-color: var(--color-primario);
    background-color: white;
    box-shadow: 0 0 0 3px rgba(23, 59, 99, 0.08);
}

.campo textarea {
    resize: vertical;
}

.campo input.error,
.campo select.error {
    border-color: #DC2626;
    background-color: #FFF8F8;
}

.mensaje-error {
    color: #DC2626;
    font-size: 11px;
}

/* Esterilización */

.opcion-esterilizado {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-top: 22px;
    color: var(--color-primario);
    font-size: 13px;
    font-weight: 500;
}

.opcion-esterilizado input {
    width: 17px;
    height: 17px;
    accent-color: var(--color-primario);
}

/* Botones del modal */

.modal-acciones {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    margin-top: 25px;
    padding-top: 22px;
    border-top: 1px solid var(--color-borde);
}

.btn-cancelar,
.btn-confirmar {
    padding: 13px 18px;
    border-radius: 9px;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
}

.btn-cancelar {
    border: 1px solid var(--color-borde);
    color: var(--color-primario);
    background-color: white;
}

.btn-cancelar:hover {
    background-color: #F4F7FB;
}

.btn-confirmar {
    border: none;
    color: white;
    background-color: #DC2626;
}

.btn-confirmar:hover {
    background-color: #B91C1C;
}

/* Confirmación */

.modal-confirmacion {
    width: 100%;
    max-width: 430px;
    padding: 30px;
    background-color: white;
    border-radius: 20px;
    text-align: center;
}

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
    color: var(--color-primario);
    font-size: 23px;
    margin-bottom: 12px;
}

.modal-confirmacion p {
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.7;
}

.modal-confirmacion .modal-acciones button {
    flex: 1;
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

@media (max-width: 1050px) {

    .grid-mascotas {
        grid-template-columns: 1fr;
    }

}

@media (max-width: 550px) {

    .encabezado-mascotas {
        flex-direction: column;
        align-items: stretch;
    }

    .grid-formulario {
        grid-template-columns: 1fr;
    }

    .modal-formulario {
        padding: 20px;
    }

    .modal-acciones {
        flex-direction: column;
    }

    .mascotas-vacias h3 {
        font-size: 19px;
    }

    .mascota-informacion {
        padding: 18px;
    }

}

</style>
