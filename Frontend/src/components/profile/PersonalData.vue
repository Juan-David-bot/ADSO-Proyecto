
<script setup>
import { reactive, ref } from 'vue'

import {
    UserRound,
    Mail,
    Phone,
    MapPin,
    Pencil,
    Save,
    X,
    ShieldCheck,
    CircleCheck,
    AlertCircle,
    Info
} from 'lucide-vue-next'

import { useAuthStore } from '../../stores/auth'

// Conectar con Pinia
const auth = useAuthStore()

// Estado del formulario
const editando = ref(false)

// Mensajes
const errores = ref({})
const mensaje = ref('')
const tipoMensaje = ref('')

// Datos temporales del formulario
const formulario = reactive({
    nombre: '',
    apellido: '',
    telefono: '',
    ciudad: ''
})

// Cargar los datos actuales
function cargarDatos() {

    formulario.nombre = auth.usuario?.nombre || ''
    formulario.apellido = auth.usuario?.apellido || ''
    formulario.telefono = auth.usuario?.telefono || ''
    formulario.ciudad = auth.usuario?.ciudad || ''

}

// Cargar información inicial
cargarDatos()

// Habilitar la edición
function editarInformacion() {

    cargarDatos()

    errores.value = {}
    mensaje.value = ''
    editando.value = true

}

// Cancelar los cambios
function cancelarEdicion() {

    cargarDatos()

    errores.value = {}
    mensaje.value = ''
    editando.value = false

}

// Validar el formulario
function validarFormulario() {

    errores.value = {}

    // Validar nombre

    if (!formulario.nombre.trim()) {

        errores.value.nombre = 'Ingresa tu nombre.'

    } else if (formulario.nombre.trim().length < 2) {

        errores.value.nombre =
            'El nombre debe tener mínimo 2 caracteres.'

    }

    // Validar apellido

    if (!formulario.apellido.trim()) {

        errores.value.apellido = 'Ingresa tu apellido.'

    } else if (formulario.apellido.trim().length < 2) {

        errores.value.apellido =
            'El apellido debe tener mínimo 2 caracteres.'

    }

    // Validar teléfono

    if (
        formulario.telefono.trim() &&
        !/^\d{10}$/.test(formulario.telefono.trim())
    ) {

        errores.value.telefono =
            'El teléfono debe contener 10 dígitos.'

    }

    // Validar ciudad

    if (
        formulario.ciudad.trim() &&
        formulario.ciudad.trim().length < 2
    ) {

        errores.value.ciudad =
            'Ingresa un nombre de ciudad válido.'

    }

    return Object.keys(errores.value).length === 0

}

// Guardar los datos personales
function guardarCambios() {

    mensaje.value = ''

    if (!validarFormulario()) {
        return
    }

    const resultado = auth.actualizarPerfil({

        nombre: formulario.nombre.trim(),
        apellido: formulario.apellido.trim(),
        telefono: formulario.telefono.trim(),
        ciudad: formulario.ciudad.trim()

    })

    mensaje.value = resultado.mensaje

    tipoMensaje.value = resultado.exito
        ? 'exito'
        : 'error'

    if (resultado.exito) {

        editando.value = false

        cargarDatos()

    }

}
</script>

<template>

    <form
        class="datos-personales"
        @submit.prevent="guardarCambios"
        novalidate
    >

        <div class="grid-datos">

            <!-- Nombre -->

            <div class="campo">

                <label for="nombre-perfil">
                    Nombre
                </label>

                <div
                    class="input-group"
                    :class="{ error: errores.nombre }"
                >

                    <UserRound :size="19" />

                    <input
                        id="nombre-perfil"
                        type="text"
                        v-model="formulario.nombre"
                        :readonly="!editando"
                        maxlength="60"
                        autocomplete="given-name"
                        placeholder="Ingresa tu nombre"
                    >

                </div>

                <span
                    v-if="errores.nombre"
                    class="mensaje-error"
                >

                    {{ errores.nombre }}

                </span>

            </div>

            <!-- Apellido -->

            <div class="campo">

                <label for="apellido-perfil">
                    Apellido
                </label>

                <div
                    class="input-group"
                    :class="{ error: errores.apellido }"
                >

                    <UserRound :size="19" />

                    <input
                        id="apellido-perfil"
                        type="text"
                        v-model="formulario.apellido"
                        :readonly="!editando"
                        maxlength="60"
                        autocomplete="family-name"
                        placeholder="Ingresa tu apellido"
                    >

                </div>

                <span
                    v-if="errores.apellido"
                    class="mensaje-error"
                >

                    {{ errores.apellido }}

                </span>

            </div>

            <!-- Correo electrónico -->

            <div class="campo">

                <label for="correo-perfil">
                    Correo electrónico
                </label>

                <div class="input-group bloqueado">

                    <Mail :size="19" />

                    <input
                        id="correo-perfil"
                        type="email"
                        :value="auth.usuario?.correo"
                        readonly
                    >

                </div>

                <span class="ayuda">

                    El correo está asociado a tu sesión.

                </span>

            </div>

            <!-- Teléfono -->

            <div class="campo">

                <label for="telefono-perfil">
                    Teléfono
                </label>

                <div
                    class="input-group"
                    :class="{ error: errores.telefono }"
                >

                    <Phone :size="19" />

                    <input
                        id="telefono-perfil"
                        type="tel"
                        v-model="formulario.telefono"
                        :readonly="!editando"
                        maxlength="10"
                        inputmode="numeric"
                        autocomplete="tel-national"
                        placeholder="Sin registrar"
                    >

                </div>

                <span
                    v-if="errores.telefono"
                    class="mensaje-error"
                >

                    {{ errores.telefono }}

                </span>

            </div>

            <!-- Ciudad -->

            <div class="campo">

                <label for="ciudad-perfil">
                    Ciudad
                </label>

                <div
                    class="input-group"
                    :class="{ error: errores.ciudad }"
                >

                    <MapPin :size="19" />

                    <input
                        id="ciudad-perfil"
                        type="text"
                        v-model="formulario.ciudad"
                        :readonly="!editando"
                        maxlength="80"
                        autocomplete="address-level2"
                        placeholder="Sin registrar"
                    >

                </div>

                <span
                    v-if="errores.ciudad"
                    class="mensaje-error"
                >

                    {{ errores.ciudad }}

                </span>

            </div>

            <!-- Tipo de cuenta -->

            <div class="campo">

                <label for="tipo-cuenta">
                    Tipo de cuenta
                </label>

                <div class="input-group bloqueado">

                    <ShieldCheck :size="19" />

                    <input
                        id="tipo-cuenta"
                        type="text"
                        value="Cliente"
                        readonly
                    >

                </div>

            </div>

        </div>

        <!-- Botones -->

        <div class="acciones-formulario">

            <button
                v-if="!editando"
                type="button"
                class="btn-editar"
                @click="editarInformacion"
            >

                <Pencil :size="18" />

                Editar información

            </button>

            <template v-else>

                <button
                    type="button"
                    class="btn-cancelar"
                    @click="cancelarEdicion"
                >

                    <X :size="18" />

                    Cancelar

                </button>

                <button
                    type="submit"
                    class="btn-guardar"
                >

                    <Save :size="18" />

                    Guardar cambios

                </button>

            </template>

        </div>

        <!-- Mensajes de respuesta -->

        <Transition name="mensaje">

            <div
                v-if="mensaje"
                class="mensaje-resultado"
                :class="tipoMensaje"
                role="status"
            >

                <CircleCheck
                    v-if="tipoMensaje === 'exito'"
                    :size="22"
                />

                <AlertCircle
                    v-else
                    :size="22"
                />

                <span>{{ mensaje }}</span>

            </div>

        </Transition>

        <!-- Aviso de demostración -->

        <div class="aviso-demo">

            <Info :size="20" />

            <p>

                Estás utilizando una cuenta de demostración.
                Los cambios se conservan durante la sesión
                actual del navegador. Utiliza datos ficticios
                para realizar las pruebas.

            </p>

        </div>

    </form>

</template>

<style scoped>

/* Distribución del formulario */

.datos-personales {
    display: flex;
    flex-direction: column;
    gap: 25px;
}

.grid-datos {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 23px;
}

/* Campos */

.campo {
    display: flex;
    flex-direction: column;
    gap: 9px;
    min-width: 0;
}

.campo label {
    color: var(--color-primario);
    font-size: 13px;
    font-weight: 600;
}

/* Grupos de entrada */

.input-group {
    display: flex;
    align-items: center;
    gap: 10px;
    min-height: 50px;
    padding: 0 13px;
    background-color: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 9px;
    color: #94A3B8;
    transition: var(--transicion);
}

.input-group svg {
    flex-shrink: 0;
}

.input-group input {
    width: 100%;
    min-width: 0;
    padding: 14px 0;
    background: transparent;
    border: none;
    outline: none;
    color: var(--color-texto);
    font-size: 14px;
}

.input-group input::placeholder {
    color: #94A3B8;
}

.input-group:has(input:not([readonly])) {
    background-color: white;
    border-color: #A9BDD2;
}

.input-group:has(input:not([readonly])):focus-within {
    border-color: var(--color-primario);
    box-shadow: 0 0 0 3px rgba(23, 59, 99, 0.08);
}

.input-group.bloqueado {
    background-color: #F1F5F9;
}

.input-group.bloqueado input {
    color: var(--color-texto-secundario);
    cursor: not-allowed;
}

/* Ayudas y errores */

.ayuda {
    font-size: 11px;
    color: var(--color-texto-secundario);
    line-height: 1.5;
}

.input-group.error {
    border-color: #DC2626;
    background-color: #FFF8F8;
}

.mensaje-error {
    color: #DC2626;
    font-size: 12px;
}

/* Acciones */

.acciones-formulario {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    justify-content: flex-end;
    gap: 12px;
    padding-top: 22px;
    border-top: 1px solid var(--color-borde);
}

.btn-editar,
.btn-guardar,
.btn-cancelar {
    display: inline-flex;
    justify-content: center;
    align-items: center;
    gap: 9px;
    padding: 14px 22px;
    border-radius: 9px;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-editar,
.btn-guardar {
    background-color: var(--color-primario);
    border: 1px solid var(--color-primario);
    color: white;
}

.btn-editar:hover,
.btn-guardar:hover {
    background-color: #102D4D;
    transform: translateY(-2px);
}

.btn-cancelar {
    background-color: white;
    color: var(--color-primario);
    border: 1px solid var(--color-borde);
}

.btn-cancelar:hover {
    background-color: #F4F7FB;
}

/* Mensajes */

.mensaje-resultado {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 15px;
    border-radius: 10px;
    font-size: 13px;
    line-height: 1.6;
}

.mensaje-resultado svg {
    flex-shrink: 0;
}

.mensaje-resultado.exito {
    background-color: #E8F7EF;
    color: #21865C;
    border: 1px solid #BBF7D0;
}

.mensaje-resultado.error {
    background-color: #FDECEC;
    color: #C62828;
}

/* Aviso informativo */

.aviso-demo {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    padding: 16px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 10px;
}

.aviso-demo svg {
    flex-shrink: 0;
}

.aviso-demo p {
    font-size: 12px;
    line-height: 1.7;
}

/* Animación */

.mensaje-enter-active,
.mensaje-leave-active {
    transition: all 0.25s ease;
}

.mensaje-enter-from,
.mensaje-leave-to {
    opacity: 0;
    transform: translateY(-5px);
}

/* Diseño responsive */

@media (max-width: 550px) {

    .grid-datos {
        grid-template-columns: 1fr;
    }

    .acciones-formulario {
        flex-direction: column;
        align-items: stretch;
    }

    .btn-editar,
    .btn-guardar,
    .btn-cancelar {
        width: 100%;
    }

}

</style>
