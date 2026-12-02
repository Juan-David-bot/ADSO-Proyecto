
<script setup>
import { reactive, ref } from 'vue'

import {
    Mail,
    LockKeyhole,
    Eye,
    EyeOff,
    ArrowRight,
    CircleCheck
} from 'lucide-vue-next'

// Datos del inicio de sesión
const credenciales = reactive({
    correo: '',
    contrasena: '',
    recordarme: false
})

// Control de contraseña
const mostrarContrasena = ref(false)

// Mensajes del formulario
const errores = ref({})
const loginValidado = ref(false)

// Validar los campos
function validarFormulario() {

    errores.value = {}
    loginValidado.value = false

    if (!credenciales.correo.trim()) {

        errores.value.correo = 'Ingresa tu correo electrónico.'

    } else if (
        !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(
            credenciales.correo.trim()
        )
    ) {

        errores.value.correo = 'Ingresa un correo válido.'

    }

    if (!credenciales.contrasena) {

        errores.value.contrasena = 'Ingresa tu contraseña.'

    }

    return Object.keys(errores.value).length === 0
}

// Procesar el inicio de sesión
function iniciarSesion() {

    if (!validarFormulario()) {
        return
    }

    loginValidado.value = true
}
</script>

<template>

    <form
        class="formulario-login"
        @submit.prevent="iniciarSesion"
        novalidate
    >

        <!-- Correo electrónico -->

        <div class="campo">

            <label for="correo">
                Correo electrónico
            </label>

            <div
                class="input-group"
                :class="{ error: errores.correo }"
            >

                <Mail :size="19" />

                <input
                    id="correo"
                    type="email"
                    placeholder="correo@ejemplo.com"
                    v-model="credenciales.correo"
                    autocomplete="email"
                >

            </div>

            <span
                v-if="errores.correo"
                class="mensaje-error"
            >
                {{ errores.correo }}
            </span>

        </div>

        <!-- Contraseña -->

        <div class="campo">

            <label for="contrasena">
                Contraseña
            </label>

            <div
                class="input-group"
                :class="{ error: errores.contrasena }"
            >

                <LockKeyhole :size="19" />

                <input
                    id="contrasena"
                    :type="mostrarContrasena
                        ? 'text'
                        : 'password'"
                    placeholder="Ingresa tu contraseña"
                    v-model="credenciales.contrasena"
                    autocomplete="current-password"
                >

                <button
                    class="btn-ojo"
                    type="button"
                    :aria-label="mostrarContrasena
                        ? 'Ocultar contraseña'
                        : 'Mostrar contraseña'"
                    @click="mostrarContrasena = !mostrarContrasena"
                >

                    <EyeOff
                        v-if="mostrarContrasena"
                        :size="19"
                    />

                    <Eye
                        v-else
                        :size="19"
                    />

                </button>

            </div>

            <span
                v-if="errores.contrasena"
                class="mensaje-error"
            >
                {{ errores.contrasena }}
            </span>

        </div>

        <!-- Opciones adicionales -->

        <div class="opciones-login">

            <label class="recordarme">

                <input
                    type="checkbox"
                    v-model="credenciales.recordarme"
                >

                Recordarme

            </label>

            <span class="recuperar-contrasena">
                ¿Olvidaste tu contraseña?
            </span>

        </div>

        <!-- Botón de inicio de sesión -->

        <button
            type="submit"
            class="btn-login"
        >

            Iniciar sesión

            <ArrowRight :size="20" />

        </button>

        <!-- Mensaje provisional -->

        <div
            v-if="loginValidado"
            class="mensaje-exito"
            role="status"
        >

            <CircleCheck :size="22" />

            <span>
                Datos validados correctamente.
                Autenticación pendiente de conexión
                con el servidor.
            </span>

        </div>

    </form>

</template>

<style scoped>

/* Formulario */

.formulario-login {
    display: flex;
    flex-direction: column;
    gap: 22px;
    margin-top: 30px;
}

/* Campos */

.campo {
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.campo label {
    color: var(--color-primario);
    font-size: 14px;
    font-weight: 600;
}

/* Grupos de entrada */

.input-group {
    display: flex;
    align-items: center;
    gap: 12px;
    min-height: 52px;
    padding: 0 15px;
    border: 1px solid var(--color-borde);
    border-radius: 10px;
    background-color: #F8FAFC;
    color: #94A3B8;
    transition: var(--transicion);
}

.input-group:focus-within {
    border-color: var(--color-primario);
    background-color: white;
    box-shadow: 0 0 0 3px rgba(23, 59, 99, 0.08);
}

.input-group svg {
    flex-shrink: 0;
}

.input-group input {
    width: 100%;
    min-width: 0;
    padding: 15px 0;
    border: none;
    outline: none;
    background-color: transparent;
    font-size: 14px;
    color: var(--color-texto);
}

.input-group input::placeholder {
    color: #94A3B8;
}

/* Mostrar contraseña */

.btn-ojo {
    display: flex;
    align-items: center;
    justify-content: center;
    border: none;
    background-color: transparent;
    color: #64748B;
}

.btn-ojo:hover {
    color: var(--color-primario);
}

/* Opciones adicionales */

.opciones-login {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 15px;
    flex-wrap: wrap;
}

.recordarme {
    display: flex;
    align-items: center;
    gap: 8px;
    color: var(--color-texto-secundario);
    font-size: 13px;
}

.recordarme input {
    width: 17px;
    height: 17px;
    accent-color: var(--color-primario);
    cursor: pointer;
}

.recuperar-contrasena {
    color: var(--color-primario);
    font-size: 13px;
    font-weight: 600;
}

/* Botón principal */

.btn-login {
    display: flex;
    justify-content: center;
    align-items: center;
    gap: 12px;
    width: 100%;
    padding: 16px;
    border: none;
    border-radius: 10px;
    background-color: var(--color-primario);
    color: var(--color-blanco);
    font-size: 15px;
    font-weight: 600;
    transition: var(--transicion);
}

.btn-login:hover {
    background-color: #102D4D;
    transform: translateY(-2px);
}

/* Mensajes de error */

.input-group.error {
    border-color: #DC2626;
    background-color: #FFF8F8;
}

.mensaje-error {
    color: #DC2626;
    font-size: 12px;
}

/* Mensaje de validación */

.mensaje-exito {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 15px;
    background-color: #F0FDF4;
    border: 1px solid #BBF7D0;
    border-radius: 10px;
    color: #166534;
    font-size: 13px;
}

.mensaje-exito svg {
    flex-shrink: 0;
}

</style>
