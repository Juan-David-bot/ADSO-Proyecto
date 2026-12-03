
<script setup>
import { ref, reactive, computed } from 'vue'

import {
    LockKeyhole,
    Eye,
    EyeOff,
    ShieldCheck,
    CircleCheck,
    Circle,
    Save,
    Monitor,
    Info,
    Mail
} from 'lucide-vue-next'

import { useAuthStore } from '../../stores/auth'

// Conectar con Pinia
const auth = useAuthStore()

// Datos del formulario
const formulario = reactive({
    contrasenaActual: '',
    nuevaContrasena: '',
    confirmarContrasena: ''
})

// Control de visibilidad
const mostrarActual = ref(false)
const mostrarNueva = ref(false)
const mostrarConfirmacion = ref(false)

// Mensajes
const errores = ref({})
const mensaje = ref('')

// Requisitos de la contraseña
const requisitos = computed(() => [

    {
        texto: 'Mínimo 8 caracteres',
        cumplido: formulario.nuevaContrasena.length >= 8
    },

    {
        texto: 'Al menos una letra mayúscula',
        cumplido: /[A-Z]/.test(
            formulario.nuevaContrasena
        )
    },

    {
        texto: 'Al menos una letra minúscula',
        cumplido: /[a-z]/.test(
            formulario.nuevaContrasena
        )
    },

    {
        texto: 'Al menos un número',
        cumplido: /[0-9]/.test(
            formulario.nuevaContrasena
        )
    }

])

// Calcular nivel de cumplimiento
const nivelSeguridad = computed(() => {

    return requisitos.value.filter(
        requisito => requisito.cumplido
    ).length

})

// Color del indicador
const colorSeguridad = computed(() => {

    if (nivelSeguridad.value <= 1) {
        return '#DC2626'
    }

    if (nivelSeguridad.value <= 3) {
        return '#E6A023'
    }

    return '#26966A'

})

// Texto del indicador
const textoSeguridad = computed(() => {

    if (!formulario.nuevaContrasena) {
        return 'Sin evaluar'
    }

    if (nivelSeguridad.value <= 1) {
        return 'Requisitos insuficientes'
    }

    if (nivelSeguridad.value <= 3) {
        return 'Requisitos parciales'
    }

    return 'Requisitos completos'

})

// Validar formulario
function validarFormulario() {

    errores.value = {}
    mensaje.value = ''

    // Contraseña actual

    if (!formulario.contrasenaActual.trim()) {

        errores.value.contrasenaActual =
            'Ingresa la contraseña actual.'

    }

    // Nueva contraseña

    if (!formulario.nuevaContrasena) {

        errores.value.nuevaContrasena =
            'Ingresa una nueva contraseña.'

    } else if (
        !requisitos.value.every(
            requisito => requisito.cumplido
        )
    ) {

        errores.value.nuevaContrasena =
            'La contraseña debe cumplir todos los requisitos.'

    } else if (
        formulario.nuevaContrasena ===
        formulario.contrasenaActual
    ) {

        errores.value.nuevaContrasena =
            'La nueva contraseña debe ser diferente a la actual.'

    }

    // Confirmación

    if (!formulario.confirmarContrasena) {

        errores.value.confirmarContrasena =
            'Confirma la nueva contraseña.'

    } else if (
        formulario.confirmarContrasena !==
        formulario.nuevaContrasena
    ) {

        errores.value.confirmarContrasena =
            'Las contraseñas no coinciden.'

    }

    return Object.keys(errores.value).length === 0

}

// Limpiar formulario
function limpiarFormulario() {

    Object.assign(formulario, {

        contrasenaActual: '',
        nuevaContrasena: '',
        confirmarContrasena: ''

    })

    mostrarActual.value = false
    mostrarNueva.value = false
    mostrarConfirmacion.value = false

    errores.value = {}

}

// Procesar el cambio de contraseña
function cambiarContrasena() {

    if (!validarFormulario()) {
        return
    }

    // Validación provisional del frontend.
    // Posteriormente se enviará la solicitud al backend.

    limpiarFormulario()

    mensaje.value =
        'Los datos cumplen las validaciones. El cambio real de contraseña estará disponible cuando conectemos el servidor.'

}
</script>

<template>

    <div class="seguridad-cuenta">

        <!-- Cambio de contraseña -->

        <section class="tarjeta-seguridad">

            <div class="tarjeta-encabezado">

                <div class="icono-encabezado">

                    <LockKeyhole :size="25" />

                </div>

                <div>

                    <h3>Cambiar contraseña</h3>

                    <p>

                        Actualiza las credenciales
                        de acceso a tu cuenta.

                    </p>

                </div>

            </div>

            <form
                class="formulario-seguridad"
                @submit.prevent="cambiarContrasena"
                novalidate
            >

                <!-- Contraseña actual -->

                <div class="campo">

                    <label for="contrasena-actual">

                        Contraseña actual

                    </label>

                    <div
                        class="input-group"
                        :class="{
                            error: errores.contrasenaActual
                        }"
                    >

                        <LockKeyhole :size="19" />

                        <input
                            id="contrasena-actual"
                            v-model="formulario.contrasenaActual"
                            :type="mostrarActual
                                ? 'text'
                                : 'password'"
                            placeholder="Ingresa tu contraseña actual"
                            autocomplete="current-password"
                        >

                        <button
                            type="button"
                            class="btn-ojo"
                            :aria-label="mostrarActual
                                ? 'Ocultar contraseña actual'
                                : 'Mostrar contraseña actual'"
                            @click="mostrarActual = !mostrarActual"
                        >

                            <EyeOff
                                v-if="mostrarActual"
                                :size="19"
                            />

                            <Eye v-else :size="19" />

                        </button>

                    </div>

                    <span
                        v-if="errores.contrasenaActual"
                        class="mensaje-error"
                    >

                        {{ errores.contrasenaActual }}

                    </span>

                </div>

                <!-- Nueva contraseña -->

                <div class="campo">

                    <label for="nueva-contrasena">

                        Nueva contraseña

                    </label>

                    <div
                        class="input-group"
                        :class="{
                            error: errores.nuevaContrasena
                        }"
                    >

                        <LockKeyhole :size="19" />

                        <input
                            id="nueva-contrasena"
                            v-model="formulario.nuevaContrasena"
                            :type="mostrarNueva
                                ? 'text'
                                : 'password'"
                            placeholder="Ingresa la nueva contraseña"
                            autocomplete="new-password"
                        >

                        <button
                            type="button"
                            class="btn-ojo"
                            :aria-label="mostrarNueva
                                ? 'Ocultar nueva contraseña'
                                : 'Mostrar nueva contraseña'"
                            @click="mostrarNueva = !mostrarNueva"
                        >

                            <EyeOff
                                v-if="mostrarNueva"
                                :size="19"
                            />

                            <Eye v-else :size="19" />

                        </button>

                    </div>

                    <span
                        v-if="errores.nuevaContrasena"
                        class="mensaje-error"
                    >

                        {{ errores.nuevaContrasena }}

                    </span>

                </div>

                <!-- Indicador de requisitos -->

                <div class="indicador-seguridad">

                    <div class="nivel-encabezado">

                        <span>

                            Requisitos de seguridad

                        </span>

                        <strong
                            :style="{
                                color: formulario.nuevaContrasena
                                    ? colorSeguridad
                                    : '#64748B'
                            }"
                        >

                            {{ textoSeguridad }}

                        </strong>

                    </div>

                    <div class="barras-seguridad">

                        <div
                            v-for="barra in 4"
                            :key="barra"
                            class="barra"
                            :style="{
                                backgroundColor:
                                    barra <= nivelSeguridad
                                        ? colorSeguridad
                                        : '#E2E8F0'
                            }"
                        ></div>

                    </div>

                    <div class="lista-requisitos">

                        <div
                            v-for="requisito in requisitos"
                            :key="requisito.texto"
                            class="requisito"
                            :class="{
                                cumplido: requisito.cumplido
                            }"
                        >

                            <CircleCheck
                                v-if="requisito.cumplido"
                                :size="16"
                            />

                            <Circle v-else :size="16" />

                            {{ requisito.texto }}

                        </div>

                    </div>

                </div>

                <!-- Confirmar contraseña -->

                <div class="campo">

                    <label for="confirmar-contrasena">

                        Confirmar nueva contraseña

                    </label>

                    <div
                        class="input-group"
                        :class="{
                            error: errores.confirmarContrasena
                        }"
                    >

                        <LockKeyhole :size="19" />

                        <input
                            id="confirmar-contrasena"
                            v-model="formulario.confirmarContrasena"
                            :type="mostrarConfirmacion
                                ? 'text'
                                : 'password'"
                            placeholder="Repite la nueva contraseña"
                            autocomplete="new-password"
                        >

                        <button
                            type="button"
                            class="btn-ojo"
                            :aria-label="mostrarConfirmacion
                                ? 'Ocultar confirmación'
                                : 'Mostrar confirmación'"
                            @click="
                                mostrarConfirmacion =
                                    !mostrarConfirmacion
                            "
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

                <!-- Botón de actualización -->

                <div class="acciones-formulario">

                    <button
                        type="submit"
                        class="btn-principal"
                    >

                        <Save :size="18" />

                        Actualizar contraseña

                    </button>

                </div>

                <!-- Resultado de validación -->

                <Transition name="mensaje">

                    <div
                        v-if="mensaje"
                        class="mensaje-exito"
                        role="status"
                    >

                        <CircleCheck :size="21" />

                        <span>{{ mensaje }}</span>

                    </div>

                </Transition>

            </form>

        </section>

        <!-- Información de sesión -->

        <section class="tarjeta-seguridad">

            <div class="tarjeta-encabezado">

                <div class="icono-encabezado">

                    <ShieldCheck :size="25" />

                </div>

                <div>

                    <h3>Sesión actual</h3>

                    <p>

                        Consulta la información de tu
                        sesión en PetZone.

                    </p>

                </div>

            </div>

            <div class="sesion-actual">

                <div class="icono-dispositivo">

                    <Monitor :size="30" />

                </div>

                <div class="informacion-sesion">

                    <h4>Navegador actual</h4>

                    <p>Sesión de demostración</p>

                </div>

                <span
                    v-if="auth.autenticado"
                    class="estado-activo"
                >

                    <CircleCheck :size="14" />

                    Activa

                </span>

            </div>

            <!-- Correo asociado -->

            <div class="correo-sesion">

                <Mail :size="19" />

                <div>

                    <span>Correo asociado a la sesión</span>

                    <strong>

                        {{ auth.usuario?.correo }}

                    </strong>

                </div>

            </div>

        </section>

        <!-- Recomendaciones -->

        <section class="tarjeta-seguridad">

            <div class="tarjeta-encabezado">

                <div class="icono-encabezado">

                    <ShieldCheck :size="25" />

                </div>

                <div>

                    <h3>Recomendaciones de seguridad</h3>

                    <p>

                        Protege el acceso a tu cuenta.

                    </p>

                </div>

            </div>

            <ul class="recomendaciones">

                <li>

                    <CircleCheck :size="18" />

                    Utiliza contraseñas largas y únicas.

                </li>

                <li>

                    <CircleCheck :size="18" />

                    No compartas tus credenciales.

                </li>

                <li>

                    <CircleCheck :size="18" />

                    Evita utilizar información personal
                    fácil de adivinar.

                </li>

                <li>

                    <CircleCheck :size="18" />

                    Cierra sesión en dispositivos compartidos.

                </li>

            </ul>

        </section>

        <!-- Aviso provisional -->

        <div class="aviso-demo">

            <Info :size="20" />

            <p>

                Esta sección funciona en modo de demostración.
                Utiliza contraseñas ficticias durante las pruebas.
                Ninguna contraseña será almacenada ni modificada
                hasta que se implemente la autenticación real.

            </p>

        </div>

    </div>

</template>

<style scoped>

/* Contenedor principal */

.seguridad-cuenta {
    display: flex;
    flex-direction: column;
    gap: 25px;
}

/* Tarjetas */

.tarjeta-seguridad {
    padding: 25px;
    border: 1px solid var(--color-borde);
    border-radius: 14px;
    background-color: white;
}

.tarjeta-encabezado {
    display: flex;
    align-items: center;
    gap: 13px;
    margin-bottom: 25px;
    padding-bottom: 20px;
    border-bottom: 1px solid var(--color-borde);
}

.icono-encabezado {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 48px;
    height: 48px;
    flex-shrink: 0;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 10px;
}

.tarjeta-encabezado h3 {
    color: var(--color-primario);
    font-size: 18px;
    margin-bottom: 7px;
}

.tarjeta-encabezado p {
    color: var(--color-texto-secundario);
    font-size: 12px;
    line-height: 1.6;
}

/* Formulario */

.formulario-seguridad {
    display: flex;
    flex-direction: column;
    gap: 22px;
    max-width: 650px;
}

.campo {
    display: flex;
    flex-direction: column;
    gap: 9px;
}

.campo label {
    color: var(--color-primario);
    font-size: 13px;
    font-weight: 600;
}

/* Campos de contraseña */

.input-group {
    display: flex;
    align-items: center;
    gap: 12px;
    min-height: 50px;
    padding: 0 14px;
    border: 1px solid var(--color-borde);
    border-radius: 9px;
    background-color: #F8FAFC;
    color: #94A3B8;
    transition: var(--transicion);
}

.input-group:focus-within {
    background-color: white;
    border-color: var(--color-primario);
    box-shadow: 0 0 0 3px rgba(23, 59, 99, 0.08);
}

.input-group svg {
    flex-shrink: 0;
}

.input-group input {
    width: 100%;
    min-width: 0;
    padding: 14px 0;
    border: none;
    outline: none;
    background-color: transparent;
    color: var(--color-texto);
    font-size: 14px;
}

.input-group input::placeholder {
    color: #94A3B8;
}

/* Mostrar y ocultar contraseña */

.btn-ojo {
    display: flex;
    align-items: center;
    justify-content: center;
    border: none;
    background-color: transparent;
    color: #64748B;
    cursor: pointer;
}

.btn-ojo:hover {
    color: var(--color-primario);
}

/* Errores */

.input-group.error {
    border-color: #DC2626;
    background-color: #FFF8F8;
}

.mensaje-error {
    color: #DC2626;
    font-size: 12px;
}

/* Indicador de seguridad */

.indicador-seguridad {
    display: flex;
    flex-direction: column;
    gap: 14px;
    padding: 17px;
    border: 1px solid var(--color-borde);
    border-radius: 10px;
    background-color: #F8FAFC;
}

.nivel-encabezado {
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
    gap: 10px;
    font-size: 12px;
}

.nivel-encabezado span {
    color: var(--color-primario);
    font-weight: 600;
}

.barras-seguridad {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 7px;
}

.barra {
    height: 6px;
    border-radius: 10px;
    transition: background-color 0.3s ease;
}

/* Requisitos */

.lista-requisitos {
    display: flex;
    flex-direction: column;
    gap: 10px;
}

.requisito {
    display: flex;
    align-items: center;
    gap: 8px;
    color: var(--color-texto-secundario);
    font-size: 12px;
    transition: var(--transicion);
}

.requisito.cumplido {
    color: #21865C;
}

/* Botón principal */

.acciones-formulario {
    display: flex;
    justify-content: flex-end;
}

.btn-principal {
    display: inline-flex;
    justify-content: center;
    align-items: center;
    gap: 9px;
    padding: 14px 22px;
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
    transform: translateY(-2px);
}

/* Información de la sesión */

.sesion-actual {
    display: flex;
    align-items: center;
    gap: 15px;
    padding: 17px;
    background-color: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 10px;
}

.icono-dispositivo {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 52px;
    height: 52px;
    flex-shrink: 0;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 10px;
}

.informacion-sesion {
    flex: 1;
    min-width: 0;
}

.informacion-sesion h4 {
    color: var(--color-primario);
    font-size: 14px;
    margin-bottom: 6px;
}

.informacion-sesion p {
    color: var(--color-texto-secundario);
    font-size: 12px;
}

.estado-activo {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 7px 11px;
    background-color: #E8F7EF;
    color: #21865C;
    border-radius: 20px;
    font-size: 11px;
    font-weight: 700;
}

/* Correo asociado */

.correo-sesion {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-top: 20px;
    color: var(--color-primario);
}

.correo-sesion div {
    display: flex;
    flex-direction: column;
    gap: 7px;
    min-width: 0;
}

.correo-sesion span {
    color: var(--color-texto-secundario);
    font-size: 12px;
}

.correo-sesion strong {
    font-size: 13px;
    overflow-wrap: anywhere;
}

/* Recomendaciones */

.recomendaciones {
    display: flex;
    flex-direction: column;
    gap: 16px;
    list-style: none;
    padding: 0;
    margin: 0;
}

.recomendaciones li {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    color: var(--color-texto-secundario);
    font-size: 13px;
    line-height: 1.6;
}

.recomendaciones svg {
    color: #26966A;
    flex-shrink: 0;
}

/* Mensajes */

.mensaje-exito,
.aviso-demo {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    padding: 16px;
    border-radius: 9px;
    font-size: 13px;
    line-height: 1.7;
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

/* Animaciones */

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

    .tarjeta-seguridad {
        padding: 17px;
    }

    .tarjeta-encabezado h3 {
        font-size: 16px;
    }

    .btn-principal {
        width: 100%;
    }

    .sesion-actual {
        flex-wrap: wrap;
    }

    .estado-activo {
        margin-left: auto;
    }

}

</style>
