<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import authService from '../../services/authService'

import {
    UserRound,
    Mail,
    Phone,
    MapPin,
    LockKeyhole,
    Eye,
    EyeOff,
    ArrowRight,
    CircleCheck
} from 'lucide-vue-next'

const router = useRouter()

// Datos del formulario

const usuario = reactive({
    nombre: '',
    apellido: '',
    correo: '',
    telefono: '',
    ciudad: '',
    contrasena: '',
    confirmarContrasena: '',
    aceptaTerminos: false
})

// Control de visibilidad de las contraseñas

const mostrarContrasena = ref(false)
const mostrarConfirmacion = ref(false)

// Control del registro

const procesando = ref(false)
const errores = ref({})
const mensajeError = ref('')
const registroValidado = ref(false)

// Validar los campos

function validarFormulario() {

    errores.value = {}
    mensajeError.value = ''

    if (!usuario.nombre.trim()) {
        errores.value.nombre = 'Ingresa tu nombre.'
    }

    if (!usuario.apellido.trim()) {
        errores.value.apellido = 'Ingresa tu apellido.'
    }

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(usuario.correo.trim())) {
        errores.value.correo = 'Ingresa un correo válido.'
    }

    if (!/^\d{10}$/.test(usuario.telefono.trim())) {
        errores.value.telefono = 'Ingresa un número de 10 dígitos.'
    }

    if (!usuario.ciudad.trim()) {
        errores.value.ciudad = 'Ingresa tu ciudad.'
    }

    if (
        usuario.contrasena.length < 15 ||
        usuario.contrasena.length > 128
    ) {
        errores.value.contrasena =
            'La contraseña debe tener entre 15 y 128 caracteres.'
    }

    if (
        !usuario.confirmarContrasena ||
        usuario.contrasena !== usuario.confirmarContrasena
    ) {
        errores.value.confirmarContrasena =
            'Las contraseñas deben coincidir.'
    }

    if (!usuario.aceptaTerminos) {
        errores.value.aceptaTerminos =
            'Debes aceptar los términos y condiciones.'
    }

    return Object.keys(errores.value).length === 0
}

// Registrar usuario en Spring Boot

async function registrarUsuario() {

    if (procesando.value || registroValidado.value) {
        return
    }

    if (!validarFormulario()) {
        return
    }

    procesando.value = true

    try {

        await authService.registrar({
            nombre: usuario.nombre.trim(),
            apellido: usuario.apellido.trim(),
            correo: usuario.correo.trim(),
            telefono: usuario.telefono.trim(),
            ciudad: usuario.ciudad.trim(),
            contrasena: usuario.contrasena
        })

        registroValidado.value = true

        // Limpiar contraseñas

        usuario.contrasena = ''
        usuario.confirmarContrasena = ''

    } catch (error) {

        const respuesta = error.response?.data

        if (
            respuesta?.errores &&
            typeof respuesta.errores === 'object' &&
            !Array.isArray(respuesta.errores)
        ) {
            errores.value = respuesta.errores
        }

        if (error.response?.status === 409) {

            mensajeError.value =
                respuesta?.mensaje ||
                'El correo electrónico ya se encuentra registrado.'

        } else if (!error.response) {

            mensajeError.value =
                'No fue posible conectar con el servidor. Inténtalo nuevamente.'

        } else {

            mensajeError.value =
                respuesta?.mensaje ||
                respuesta?.message ||
                'No fue posible crear la cuenta.'

        }

    } finally {

        procesando.value = false

    }

    // Redireccionar únicamente si el registro fue exitoso

    if (registroValidado.value) {

        try {

            await router.replace({ name: 'inicio' })

        } catch {

            // La cuenta ya fue creada.
            // No se debe volver a enviar el registro.

            mensajeError.value =
                'Tu cuenta fue creada. Puedes regresar al inicio.'

        }

    }

}
</script>

<template>

    <form
        class="formulario-registro"
        @submit.prevent="registrarUsuario"
        novalidate
    >

        <!-- Nombre y apellido -->

        <div class="fila">

            <div class="campo">

                <label for="nombre">Nombre</label>

                <div
                    class="input-group"
                    :class="{ error: errores.nombre }"
                >

                    <UserRound :size="19" />

                    <input
                        id="nombre"
                        type="text"
                        placeholder="Tu nombre"
                        v-model="usuario.nombre"
                        autocomplete="given-name"
                    >

                </div>

                <span
                    v-if="errores.nombre"
                    class="mensaje-error"
                >
                    {{ errores.nombre }}
                </span>

            </div>

            <div class="campo">

                <label for="apellido">Apellido</label>

                <div
                    class="input-group"
                    :class="{ error: errores.apellido }"
                >

                    <UserRound :size="19" />

                    <input
                        id="apellido"
                        type="text"
                        placeholder="Tu apellido"
                        v-model="usuario.apellido"
                        autocomplete="family-name"
                    >

                </div>

                <span
                    v-if="errores.apellido"
                    class="mensaje-error"
                >
                    {{ errores.apellido }}
                </span>

            </div>

        </div>

        <!-- Correo electrónico -->

        <div class="campo">

            <label for="correo">Correo electrónico</label>

            <div
                class="input-group"
                :class="{ error: errores.correo }"
            >

                <Mail :size="19" />

                <input
                    id="correo"
                    type="email"
                    placeholder="correo@ejemplo.com"
                    v-model="usuario.correo"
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

        <!-- Teléfono -->

        <div class="campo">

            <label for="telefono">Teléfono</label>

            <div
                class="input-group"
                :class="{ error: errores.telefono }"
            >

                <Phone :size="19" />

                <input
                    id="telefono"
                    type="tel"
                    placeholder="Número de celular"
                    v-model="usuario.telefono"
                    maxlength="10"
                    autocomplete="tel"
                    inputmode="numeric"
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

            <label for="ciudad">Ciudad</label>

            <div
                class="input-group"
                :class="{ error: errores.ciudad }"
            >

                <MapPin :size="19" />

                <input
                    id="ciudad"
                    type="text"
                    placeholder="Ingresa tu ciudad"
                    v-model="usuario.ciudad"
                    autocomplete="address-level2"
                >

            </div>

            <span
                v-if="errores.ciudad"
                class="mensaje-error"
            >
                {{ errores.ciudad }}
            </span>

        </div>

        <!-- Contraseña -->

        <div class="campo">

            <label for="contrasena">Contraseña</label>

            <div
                class="input-group"
                :class="{ error: errores.contrasena }"
            >

                <LockKeyhole :size="19" />

                <input
                    id="contrasena"
                    :type="mostrarContrasena ? 'text' : 'password'"
                    placeholder="Mínimo 15 caracteres"
                    v-model="usuario.contrasena"
                    autocomplete="new-password"
                    maxlength="128"
                >

                <button
                    type="button"
                    class="btn-ojo"
                    :aria-label="mostrarContrasena
                        ? 'Ocultar contraseña'
                        : 'Mostrar contraseña'"
                    @click="mostrarContrasena = !mostrarContrasena"
                >

                    <EyeOff
                        v-if="mostrarContrasena"
                        :size="19"
                    />

                    <Eye v-else :size="19" />

                </button>

            </div>

            <span
                v-if="errores.contrasena"
                class="mensaje-error"
            >
                {{ errores.contrasena }}
            </span>

        </div>

        <!-- Confirmar contraseña -->

        <div class="campo">

            <label for="confirmacion">
                Confirmar contraseña
            </label>

            <div
                class="input-group"
                :class="{ error: errores.confirmarContrasena }"
            >

                <LockKeyhole :size="19" />

                <input
                    id="confirmacion"
                    :type="mostrarConfirmacion ? 'text' : 'password'"
                    placeholder="Repite tu contraseña"
                    v-model="usuario.confirmarContrasena"
                    autocomplete="new-password"
                    maxlength="128"
                >

                <button
                    type="button"
                    class="btn-ojo"
                    :aria-label="mostrarConfirmacion
                        ? 'Ocultar confirmación'
                        : 'Mostrar confirmación'"
                    @click="mostrarConfirmacion = !mostrarConfirmacion"
                >

                    <EyeOff
                        v-if="mostrarConfirmacion"
                        :size="19"
                    />

                    <Eye v-else :size="19" />

                </button>

            </div>

            <span
                v-if="errores.confirmarContrasena"
                class="mensaje-error"
            >
                {{ errores.confirmarContrasena }}
            </span>

        </div>

        <!-- Términos y condiciones -->

        <div class="terminos">

            <label>

                <input
                    type="checkbox"
                    v-model="usuario.aceptaTerminos"
                >

                Acepto los términos y condiciones.

            </label>

            <span
                v-if="errores.aceptaTerminos"
                class="mensaje-error"
            >
                {{ errores.aceptaTerminos }}
            </span>

        </div>

        <!-- Botón registrar -->

        <button
            type="submit"
            class="btn-registro"
            :disabled="procesando || registroValidado"
        >

            {{
                registroValidado
                    ? 'Cuenta creada'
                    : procesando
                        ? 'Creando cuenta...'
                        : 'Crear mi cuenta'
            }}

            <ArrowRight :size="20" />

        </button>

        <!-- Mensaje de error -->

        <div
            v-if="mensajeError"
            class="alerta-error"
            role="alert"
        >

            {{ mensajeError }}

        </div>

        <!-- Mensaje de registro exitoso -->

        <div
            v-if="registroValidado"
            class="mensaje-exito"
            role="status"
        >

            <CircleCheck :size="22" />

            <span>
                ¡Cuenta creada correctamente!
                Ya puedes iniciar sesión.
            </span>

        </div>

        <RouterLink
            v-if="registroValidado"
            :to="{ name: 'inicio' }"
            replace
        >
            Regresar al inicio
        </RouterLink>

    </form>

</template>

<style scoped>

/* Formulario */

.formulario-registro {
    display: flex;
    flex-direction: column;
    gap: 17px;
    margin-top: 28px;
}

/* Nombre y apellido */

.fila {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 15px;
}

/* Campos */

.campo {
    display: flex;
    flex-direction: column;
    gap: 7px;
}

.campo label {
    color: var(--color-primario);
    font-size: 13px;
    font-weight: 600;
}

/* Grupo de entrada */

.input-group {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 0 14px;
    min-height: 47px;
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
    padding: 13px 0;
    border: none;
    outline: none;
    background: transparent;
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
    background: transparent;
    color: #64748B;
    cursor: pointer;
}

.btn-ojo:hover {
    color: var(--color-primario);
}

/* Términos y condiciones */

.terminos {
    display: flex;
    flex-direction: column;
    gap: 7px;
}

.terminos label {
    display: flex;
    align-items: center;
    gap: 9px;
    font-size: 13px;
    color: var(--color-texto-secundario);
}

.terminos input {
    width: 17px;
    height: 17px;
    accent-color: var(--color-primario);
    cursor: pointer;
}

/* Botón de registro */

.btn-registro {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 12px;
    width: 100%;
    padding: 15px;
    border: none;
    border-radius: 10px;
    background-color: var(--color-primario);
    color: white;
    font-size: 15px;
    font-weight: 600;
    transition: var(--transicion);
    cursor: pointer;
}

.btn-registro:hover:not(:disabled) {
    background-color: #102D4D;
    transform: translateY(-2px);
}

.btn-registro:disabled {
    opacity: 0.7;
    cursor: not-allowed;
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

.alerta-error {
    padding: 14px;
    border: 1px solid #FECACA;
    border-radius: 10px;
    background-color: #FEF2F2;
    color: #B91C1C;
    font-size: 13px;
}

/* Mensaje de registro exitoso */

.mensaje-exito {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 15px;
    border: 1px solid #BBF7D0;
    border-radius: 10px;
    background-color: #F0FDF4;
    color: #166534;
    font-size: 13px;
}

.mensaje-exito svg {
    flex-shrink: 0;
}

/* Diseño responsive */

@media (max-width: 480px) {

    .fila {
        grid-template-columns: 1fr;
    }

}

</style>