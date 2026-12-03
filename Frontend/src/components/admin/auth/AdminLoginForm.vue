
<script setup>
import { ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'

import {
    ShieldCheck,
    Mail,
    LockKeyhole,
    Eye,
    EyeOff,
    LogIn,
    ArrowLeft,
    AlertCircle,
    LoaderCircle,
    Info
} from 'lucide-vue-next'

import { useAdminAuthStore } from '../../../stores/adminAuth'

const router = useRouter()
const adminAuth = useAdminAuthStore()

// Campos del formulario
const correo = ref('')
const contrasena = ref('')

// Estados
const mostrarContrasena = ref(false)
const procesando = ref(false)
const mensajeError = ref('')
const errores = ref({})

// Validar formulario
function validarFormulario() {

    errores.value = {}
    mensajeError.value = ''

    if (!correo.value.trim()) {

        errores.value.correo =
            'Ingresa tu correo electrónico.'

    } else if (
        !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(
            correo.value.trim()
        )
    ) {

        errores.value.correo =
            'Ingresa un correo electrónico válido.'

    }

    if (!contrasena.value) {

        errores.value.contrasena =
            'Ingresa tu contraseña.'

    }

    return Object.keys(errores.value).length === 0

}

// Limpiar error de un campo
function limpiarError(campo) {

    delete errores.value[campo]

    mensajeError.value = ''

}

// Iniciar sesión
async function iniciarSesion() {

    if (procesando.value) {
        return
    }

    if (!validarFormulario()) {
        return
    }

    procesando.value = true

    try {

        const resultado = adminAuth.iniciarSesionDemo(
            correo.value,
            contrasena.value
        )

        if (!resultado.exito) {

            mensajeError.value = resultado.mensaje

            return

        }

        contrasena.value = ''

        await router.replace({
            name: 'admin-dashboard'
        })

    } catch (error) {

        console.error(
            'Error en el inicio de sesión:',
            error
        )

        mensajeError.value =
            'Ocurrió un error. Inténtalo nuevamente.'

    } finally {

        procesando.value = false

    }

}
</script>

<template>

    <section class="admin-login">

        <!-- Encabezado -->

        <div class="login-encabezado">

            <div class="icono-principal">

                <ShieldCheck
                    :size="35"
                    :stroke-width="1.8"
                />

            </div>

            <span class="etiqueta">
                ACCESO ADMINISTRATIVO
            </span>

            <h2>Bienvenido de nuevo</h2>

            <p>
                Ingresa tus credenciales para acceder
                al panel administrativo de PetZone.
            </p>

        </div>

        <!-- Mensaje de error -->

        <div
            v-if="mensajeError"
            class="alerta-error"
            role="alert"
        >

            <AlertCircle :size="20" />

            <span>{{ mensajeError }}</span>

        </div>

        <!-- Formulario -->

        <form
            class="login-formulario"
            novalidate
            @submit.prevent="iniciarSesion"
        >

            <!-- Correo electrónico -->

            <div class="campo-formulario">

                <label for="admin-correo">

                    Correo electrónico

                    <span>*</span>

                </label>

                <div
                    class="campo-input"
                    :class="{ invalido: errores.correo }"
                >

                    <Mail :size="20" />

                    <input
                        id="admin-correo"
                        v-model="correo"
                        type="email"
                        placeholder="empleado@petzone.com"
                        autocomplete="username"
                        :disabled="procesando"
                        :aria-invalid="Boolean(errores.correo)"
                        :aria-describedby="
                            errores.correo
                                ? 'error-admin-correo'
                                : undefined
                        "
                        required
                        @input="limpiarError('correo')"
                    />

                </div>

                <span
                    v-if="errores.correo"
                    id="error-admin-correo"
                    class="error-campo"
                >
                    {{ errores.correo }}
                </span>

            </div>

            <!-- Contraseña -->

            <div class="campo-formulario">

                <label for="admin-contrasena">

                    Contraseña

                    <span>*</span>

                </label>

                <div
                    class="campo-input"
                    :class="{ invalido: errores.contrasena }"
                >

                    <LockKeyhole :size="20" />

                    <input
                        id="admin-contrasena"
                        v-model="contrasena"
                        :type="
                            mostrarContrasena
                                ? 'text'
                                : 'password'
                        "
                        placeholder="Ingresa tu contraseña"
                        autocomplete="current-password"
                        :disabled="procesando"
                        :aria-invalid="Boolean(errores.contrasena)"
                        :aria-describedby="
                            errores.contrasena
                                ? 'error-admin-contrasena'
                                : undefined
                        "
                        required
                        @input="limpiarError('contrasena')"
                    />

                    <button
                        type="button"
                        class="btn-contrasena"
                        :aria-label="
                            mostrarContrasena
                                ? 'Ocultar contraseña'
                                : 'Mostrar contraseña'
                        "
                        :aria-pressed="mostrarContrasena"
                        @click="
                            mostrarContrasena = !mostrarContrasena
                        "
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
                    id="error-admin-contrasena"
                    class="error-campo"
                >
                    {{ errores.contrasena }}
                </span>

            </div>

            <!-- Recuperación de contraseña -->

            <div class="recuperar-contrasena">

                <button
                    type="button"
                    title="Disponible al conectar el servidor"
                    disabled
                >
                    ¿Olvidaste tu contraseña?
                </button>

            </div>

            <!-- Iniciar sesión -->

            <button
                type="submit"
                class="btn-login"
                :disabled="procesando"
            >

                <LoaderCircle
                    v-if="procesando"
                    :size="21"
                    class="cargando"
                />

                <LogIn
                    v-else
                    :size="21"
                />

                {{
                    procesando
                        ? 'Iniciando sesión...'
                        : 'Iniciar sesión'
                }}

            </button>

        </form>

        <!-- Información de seguridad -->

        <div class="informacion-seguridad">

            <ShieldCheck :size="17" />

            <span>
                Acceso destinado al personal autorizado.
            </span>

        </div>

        <!-- Aviso de demostración -->

        <div class="aviso-demo">

            <Info :size="20" />

            <div>

                <strong>Modo demostración</strong>

                <p>
                    Actualmente se utilizan cuentas ficticias.
                    La autenticación real estará disponible
                    al conectar Spring Boot.
                </p>

            </div>

        </div>

        <!-- Regresar a la tienda -->

        <div class="regresar-tienda">

            <RouterLink to="/">

                <ArrowLeft :size="18" />

                Regresar a la tienda

            </RouterLink>

        </div>

    </section>

</template>

<style scoped>

/* Contenedor */

.admin-login {
    width: 100%;
}

/* Encabezado */

.login-encabezado {
    margin-bottom: 30px;
}

.icono-principal {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 68px;
    height: 68px;
    margin-bottom: 25px;
    background-color: #E8EFF7;
    color: #173B63;
    border-radius: 16px;
}

.etiqueta {
    display: inline-block;
    margin-bottom: 12px;
    color: #B85B20;
    font-size: 11px;
    font-weight: 700;
    letter-spacing: 0.8px;
}

.login-encabezado h2 {
    margin-bottom: 12px;
    color: #173B63;
    font-family: var(--fuente-titulos);
    font-size: clamp(26px, 3vw, 34px);
    font-weight: 800;
    line-height: 1.3;
}

.login-encabezado p {
    color: #64748B;
    font-size: 14px;
    line-height: 1.8;
}

/* Formulario */

.login-formulario {
    display: flex;
    flex-direction: column;
    gap: 23px;
}

.campo-formulario {
    display: flex;
    flex-direction: column;
    gap: 9px;
}

.campo-formulario label {
    color: #1E293B;
    font-size: 13px;
    font-weight: 600;
}

.campo-formulario label span {
    color: #DC2626;
}

/* Inputs */

.campo-input {
    display: flex;
    align-items: center;
    gap: 12px;
    min-height: 52px;
    padding: 0 14px;
    background-color: #F8FAFC;
    color: #64748B;
    border: 1px solid #E2E8F0;
    border-radius: 9px;
    transition: 0.2s ease;
}

.campo-input > svg {
    flex-shrink: 0;
}

.campo-input:focus-within {
    background-color: white;
    border-color: #173B63;
    box-shadow: 0 0 0 3px rgba(23, 59, 99, 0.08);
}

.campo-input input {
    flex: 1;
    width: 100%;
    min-width: 0;
    min-height: 50px;
    padding: 0;
    background-color: transparent;
    color: #1E293B;
    border: none;
    outline: none;
    font-family: inherit;
    font-size: 14px;
}

.campo-input input::placeholder {
    color: #94A3B8;
}

.campo-input.invalido {
    background-color: #FFF8F8;
    border-color: #DC2626;
}

/* Mostrar contraseña */

.btn-contrasena {
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    padding: 5px;
    background-color: transparent;
    color: #64748B;
    border: none;
    border-radius: 5px;
    cursor: pointer;
}

.btn-contrasena:hover {
    color: #173B63;
}

/* Errores */

.error-campo {
    color: #DC2626;
    font-size: 12px;
    line-height: 1.5;
}

.alerta-error {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    padding: 14px;
    margin-bottom: 22px;
    background-color: #FEF2F2;
    color: #B91C1C;
    border: 1px solid #FECACA;
    border-radius: 9px;
    font-size: 13px;
    line-height: 1.7;
}

.alerta-error svg {
    flex-shrink: 0;
}

/* Recuperar contraseña */

.recuperar-contrasena {
    display: flex;
    justify-content: flex-end;
    margin-top: -5px;
}

.recuperar-contrasena button {
    padding: 0;
    background-color: transparent;
    color: #64748B;
    border: none;
    font-family: inherit;
    font-size: 12px;
    cursor: not-allowed;
}

/* Botón de inicio de sesión */

.btn-login {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 11px;
    width: 100%;
    min-height: 53px;
    padding: 14px;
    background-color: #173B63;
    color: white;
    border: none;
    border-radius: 9px;
    font-family: inherit;
    font-size: 14px;
    font-weight: 600;
    cursor: pointer;
    transition: 0.25s ease;
}

.btn-login:hover:not(:disabled) {
    background-color: #102B48;
    box-shadow: 0 6px 18px rgba(23, 59, 99, 0.18);
}

.btn-login:disabled {
    opacity: 0.7;
    cursor: not-allowed;
}

/* Información de seguridad */

.informacion-seguridad {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    margin-top: 22px;
    color: #64748B;
    font-size: 11px;
    line-height: 1.6;
}

/* Aviso de demostración */

.aviso-demo {
    display: flex;
    align-items: flex-start;
    gap: 11px;
    padding: 15px;
    margin-top: 25px;
    background-color: #FFF7ED;
    color: #9A3412;
    border: 1px solid #FED7AA;
    border-radius: 9px;
}

.aviso-demo svg {
    flex-shrink: 0;
}

.aviso-demo strong {
    display: block;
    margin-bottom: 6px;
    font-size: 12px;
}

.aviso-demo p {
    font-size: 11px;
    line-height: 1.8;
}

/* Regresar a la tienda */

.regresar-tienda {
    display: flex;
    justify-content: center;
    padding-top: 23px;
    margin-top: 27px;
    border-top: 1px solid #E2E8F0;
}

.regresar-tienda a {
    display: flex;
    align-items: center;
    gap: 8px;
    color: #173B63;
    font-size: 13px;
    font-weight: 600;
    text-decoration: none;
}

.regresar-tienda a:hover {
    text-decoration: underline;
}

/* Accesibilidad */

.admin-login button:focus-visible,
.admin-login a:focus-visible {
    outline: 2px solid #FF914D;
    outline-offset: 4px;
}

/* Animación */

.cargando {
    animation: girar 0.8s linear infinite;
}

@keyframes girar {

    to {
        transform: rotate(360deg);
    }

}

@media (prefers-reduced-motion: reduce) {

    .cargando {
        animation: none;
    }

    .btn-login,
    .campo-input {
        transition: none;
    }

}

/* Responsive */

@media (max-width: 450px) {

    .icono-principal {
        width: 58px;
        height: 58px;
        margin-bottom: 20px;
    }

    .login-encabezado {
        margin-bottom: 25px;
    }

    .campo-input input {
        font-size: 16px;
    }

}

</style>
