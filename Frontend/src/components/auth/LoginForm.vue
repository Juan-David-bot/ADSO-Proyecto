<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'

import {
    Mail,
    LockKeyhole,
    Eye,
    EyeOff,
    LogIn,
    AlertCircle,
    Info,
    ArrowRight
} from 'lucide-vue-next'

import { useAuthStore } from '../../stores/auth'

const router = useRouter()
const auth = useAuthStore()

// DATOS DEL FORMULARIO

const credenciales = reactive({
    correo: '',
    contrasena: ''
})

// ESTADOS

const mostrarContrasena = ref(false)
const procesando = ref(false)
const errores = ref({})
const mensaje = ref('')

// MOSTRAR U OCULTAR CONTRASEÑA

function alternarContrasena() {

    mostrarContrasena.value =
        !mostrarContrasena.value

}

// VALIDAR FORMULARIO

function validarFormulario() {

    errores.value = {}
    mensaje.value = ''

    if (!credenciales.correo.trim()) {

        errores.value.correo =
            'Ingresa tu correo electrónico.'

    } else if (
        !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(
            credenciales.correo.trim()
        )
    ) {

        errores.value.correo =
            'Ingresa un correo electrónico válido.'

    }

    if (!credenciales.contrasena) {

        errores.value.contrasena =
            'Ingresa tu contraseña.'

    }

    return Object.keys(errores.value).length === 0

}

// INICIAR SESION REAL

async function iniciarSesion() {

    if (procesando.value) {
        return
    }

    if (!validarFormulario()) {
        return
    }

    procesando.value = true

    try {

        const resultado = await auth.iniciarSesion(
            credenciales.correo.trim(),
            credenciales.contrasena
        )

        if (!resultado.exito) {

            mensaje.value =
                resultado.mensaje ||
                'No fue posible iniciar sesión.'

            return

        }

        // LIMPIAR CONTRASEÑA

        credenciales.contrasena = ''

        mostrarContrasena.value = false

        // REDIRECCIONAR AL INICIO

        await router.replace({
            name: 'inicio'
        })

    } catch (error) {

        console.error(
            'Error al iniciar sesión:',
            error
        )

        mensaje.value =
            'Ocurrió un error al iniciar sesión. Inténtalo nuevamente.'

    } finally {

        procesando.value = false

    }

}

// RECUPERAR CONTRASEÑA

function recuperarContrasena() {

    mensaje.value =
        'La recuperación de contraseña aún no está disponible.'

}
</script>

<template>

    <form
        class="login-form"
        novalidate
        @submit.prevent="iniciarSesion"
    >

        <!-- CORREO ELECTRONICO -->

        <div class="campo">

            <label for="correo">
                Correo electrónico
            </label>

            <div
                class="input-contenedor"
                :class="{ invalido: errores.correo }"
            >

                <Mail
                    :size="20"
                    class="icono-input"
                />

                <input
                    id="correo"
                    v-model="credenciales.correo"
                    type="email"
                    placeholder="correo@ejemplo.com"
                    autocomplete="username"
                    :disabled="procesando"
                    :aria-invalid="!!errores.correo"
                    @input="delete errores.correo"
                    required
                />

            </div>

            <span
                v-if="errores.correo"
                class="mensaje-error"
            >

                <AlertCircle :size="15" />

                {{ errores.correo }}

            </span>

        </div>

        <!-- CONTRASEÑA -->

        <div class="campo">

            <label for="contrasena">
                Contraseña
            </label>

            <div
                class="input-contenedor"
                :class="{ invalido: errores.contrasena }"
            >

                <LockKeyhole
                    :size="20"
                    class="icono-input"
                />

                <input
                    id="contrasena"
                    v-model="credenciales.contrasena"
                    :type="
                        mostrarContrasena
                            ? 'text'
                            : 'password'
                    "
                    placeholder="Ingresa tu contraseña"
                    autocomplete="current-password"
                    :disabled="procesando"
                    :aria-invalid="!!errores.contrasena"
                    @input="delete errores.contrasena"
                    required
                />

                <button
                    type="button"
                    class="btn-ver-contrasena"
                    :aria-label="
                        mostrarContrasena
                            ? 'Ocultar contraseña'
                            : 'Mostrar contraseña'
                    "
                    @click="alternarContrasena"
                >

                    <EyeOff
                        v-if="mostrarContrasena"
                        :size="20"
                    />

                    <Eye
                        v-else
                        :size="20"
                    />

                </button>

            </div>

            <span
                v-if="errores.contrasena"
                class="mensaje-error"
            >

                <AlertCircle :size="15" />

                {{ errores.contrasena }}

            </span>

        </div>

        <!-- OPCIONES ADICIONALES -->

        <div class="opciones-login">

            <label
                class="recordarme"
                title="Funcionalidad todavía no disponible"
            >

                <input
                    type="checkbox"
                    disabled
                />

                <span>Recordarme</span>

            </label>

            <button
                type="button"
                class="recuperar-contrasena"
                @click="recuperarContrasena"
            >

                ¿Olvidaste tu contraseña?

            </button>

        </div>

        <!-- MENSAJES -->

        <div
            v-if="mensaje"
            class="mensaje-informativo"
            role="alert"
        >

            <Info :size="21" />

            <p>{{ mensaje }}</p>

        </div>

        <!-- BOTON INICIAR SESION -->

        <button
            type="submit"
            class="btn-login"
            :disabled="procesando"
        >

            <LogIn :size="21" />

            <span>

                {{
                    procesando
                        ? 'Iniciando sesión...'
                        : 'Iniciar sesión'
                }}

            </span>

            <ArrowRight :size="19" />

        </button>

        <!-- INFORMACION -->

        <div class="aviso-acceso">

            <Info :size="17" />

            <p>
                Inicia sesión con el correo y la contraseña
                de tu cuenta PetZone.
            </p>

        </div>

    </form>

</template>

<style scoped>

.login-form {
    display: flex;
    flex-direction: column;
    gap: 22px;
    width: 100%;
}

/* CAMPOS */

.campo {
    display: flex;
    flex-direction: column;
    gap: 9px;
}

.campo label {
    color: var(--color-primario);
    font-size: 14px;
    font-weight: 600;
}

.input-contenedor {
    position: relative;
    display: flex;
    align-items: center;
    width: 100%;
    min-height: 52px;
    background-color: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 10px;
    transition: var(--transicion);
}

.input-contenedor:focus-within {
    border-color: var(--color-primario);
    box-shadow: 0 0 0 3px rgba(23, 59, 99, 0.08);
}

.input-contenedor input {
    width: 100%;
    min-width: 0;
    padding: 15px 45px;
    background: transparent;
    border: none;
    outline: none;
    color: var(--color-texto);
    font-family: inherit;
    font-size: 14px;
}

.input-contenedor input::placeholder {
    color: #94A3B8;
}

.icono-input {
    position: absolute;
    left: 15px;
    color: #71859A;
    pointer-events: none;
}

/* MOSTRAR CONTRASEÑA */

.btn-ver-contrasena {
    position: absolute;
    right: 14px;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 0;
    background: transparent;
    border: none;
    color: #71859A;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-ver-contrasena:hover {
    color: var(--color-primario);
}

.btn-ver-contrasena:focus-visible {
    outline: 2px solid var(--color-primario);
    outline-offset: 4px;
    border-radius: 4px;
}

/* OPCIONES ADICIONALES */

.opciones-login {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 12px;
}

.recordarme {
    display: flex;
    align-items: center;
    gap: 8px;
    color: var(--color-texto-secundario);
    font-size: 13px;
}

.recordarme input {
    width: 16px;
    height: 16px;
    accent-color: var(--color-primario);
    cursor: not-allowed;
}

.recordarme span {
    opacity: 0.8;
}

.recuperar-contrasena {
    padding: 0;
    background-color: transparent;
    border: none;
    color: var(--color-primario);
    font-family: inherit;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.recuperar-contrasena:hover {
    color: #D97732;
}

/* VALIDACIONES */

.input-contenedor.invalido {
    border-color: #DC2626;
    background-color: #FFF8F8;
}

.input-contenedor.invalido:focus-within {
    box-shadow: 0 0 0 3px rgba(220, 38, 38, 0.08);
}

.mensaje-error {
    display: flex;
    align-items: center;
    gap: 6px;
    color: #DC2626;
    font-size: 12px;
    line-height: 1.6;
}

.mensaje-error svg {
    flex-shrink: 0;
}

/* MENSAJES */

.mensaje-informativo {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    padding: 15px;
    background-color: #E8EFF7;
    border: 1px solid #D5E3F0;
    color: var(--color-primario);
    border-radius: 10px;
}

.mensaje-informativo svg {
    flex-shrink: 0;
}

.mensaje-informativo p {
    font-size: 12px;
    line-height: 1.8;
}

/* BOTON INICIAR SESION */

.btn-login {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 12px;
    width: 100%;
    min-height: 53px;
    padding: 16px 20px;
    background-color: var(--color-primario);
    color: var(--color-blanco);
    border: none;
    border-radius: 10px;
    font-family: inherit;
    font-size: 15px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-login:hover:not(:disabled) {
    background-color: #102D4D;
    transform: translateY(-2px);
    box-shadow: 0 8px 20px rgba(23, 59, 99, 0.15);
}

.btn-login:disabled {
    opacity: 0.6;
    cursor: not-allowed;
}

.btn-login:focus-visible {
    outline: 2px solid var(--color-primario);
    outline-offset: 4px;
}

.btn-login svg {
    flex-shrink: 0;
}

/* INFORMACION */

.aviso-acceso {
    display: flex;
    align-items: flex-start;
    justify-content: center;
    gap: 8px;
    color: var(--color-texto-secundario);
}

.aviso-acceso svg {
    flex-shrink: 0;
}

.aviso-acceso p {
    font-size: 11px;
    line-height: 1.7;
}

/* RESPONSIVE */

@media (max-width: 480px) {

    .login-form {
        gap: 18px;
    }

    .opciones-login {
        gap: 15px;
    }

    .recordarme,
    .recuperar-contrasena {
        font-size: 12px;
    }

    .btn-login {
        font-size: 14px;
    }

}

@media (prefers-reduced-motion: reduce) {

    .btn-login,
    .input-contenedor,
    .btn-ver-contrasena,
    .recuperar-contrasena {
        transition: none;
    }

    .btn-login:hover:not(:disabled) {
        transform: none;
    }

}

</style>