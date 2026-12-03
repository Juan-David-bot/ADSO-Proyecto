
<script setup>
import {
    Send,
    Mail,
    MessageCircle,
    FileDown,
    Info
} from 'lucide-vue-next'

// Preferencias de notificación
const props = defineProps({

    modelValue: {
        type: Object,
        required: true
    }

})

// Eventos
const emit = defineEmits(['update:modelValue'])

// Actualizar preferencia
function actualizarCampo(campo, valor) {

    emit('update:modelValue', {

        ...props.modelValue,

        [campo]: valor

    })

}
</script>

<template>

    <section class="seccion-notificaciones">

        <!-- Encabezado -->

        <div class="encabezado-seccion">

            <div class="icono-seccion">

                <Send :size="25" />

            </div>

            <div>

                <h2>Comprobante y notificaciones</h2>

                <p>

                    Elige cómo deseas recibir la información
                    de tu cita veterinaria.

                </p>

            </div>

        </div>

        <!-- Correo electrónico -->

        <div
            class="opcion-notificacion"
            :class="{
                seleccionada: modelValue.enviarCorreo
            }"
        >

            <label class="selector-opcion">

                <input
                    type="checkbox"
                    :checked="modelValue.enviarCorreo"
                    @change="actualizarCampo(
                        'enviarCorreo',
                        $event.target.checked
                    )"
                >

                <div class="icono-opcion">

                    <Mail :size="26" />

                </div>

                <div class="informacion-opcion">

                    <strong>Correo electrónico</strong>

                    <span>

                        Recibe el comprobante PDF y las
                        actualizaciones de tu cita.

                    </span>

                </div>

            </label>

            <div
                v-if="modelValue.enviarCorreo"
                class="campo"
            >

                <label for="correo-comprobante">

                    Correo electrónico *

                </label>

                <input
                    id="correo-comprobante"
                    type="email"
                    autocomplete="email"
                    maxlength="150"
                    placeholder="correo@ejemplo.com"
                    :value="modelValue.correo"
                    @input="actualizarCampo(
                        'correo',
                        $event.target.value
                    )"
                    required
                >

                <small>

                    Verifica que el correo esté escrito correctamente.

                </small>

            </div>

        </div>

        <!-- WhatsApp -->

        <div
            class="opcion-notificacion opcion-whatsapp"
            :class="{
                seleccionada: modelValue.enviarWhatsapp
            }"
        >

            <label class="selector-opcion">

                <input
                    type="checkbox"
                    :checked="modelValue.enviarWhatsapp"
                    @change="actualizarCampo(
                        'enviarWhatsapp',
                        $event.target.checked
                    )"
                >

                <div class="icono-opcion">

                    <MessageCircle :size="26" />

                </div>

                <div class="informacion-opcion">

                    <strong>WhatsApp</strong>

                    <span>

                        Recibe el comprobante y los avisos
                        relacionados con tu cita.

                    </span>

                </div>

            </label>

            <div
                v-if="modelValue.enviarWhatsapp"
                class="campo"
            >

                <label for="whatsapp-comprobante">

                    Número de WhatsApp *

                </label>

                <div class="campo-telefono">

                    <span class="prefijo">+57</span>

                    <input
                        id="whatsapp-comprobante"
                        type="tel"
                        inputmode="numeric"
                        autocomplete="tel-national"
                        maxlength="10"
                        pattern="[0-9]{10}"
                        placeholder="Número de celular"
                        :value="modelValue.whatsapp"
                        @input="actualizarCampo(
                            'whatsapp',
                            $event.target.value
                        )"
                        required
                    >

                </div>

                <small>

                    Ingresa un número colombiano
                    de 10 dígitos.

                </small>

            </div>

        </div>

        <!-- Información del comprobante -->

        <div class="aviso-descarga">

            <FileDown :size="23" />

            <div>

                <strong>

                    Tu comprobante estará disponible en PetZone

                </strong>

                <p>

                    Cuando habilitemos el servidor, podrás
                    descargarlo desde la sección Mis citas
                    veterinarias de tu perfil.

                </p>

            </div>

        </div>

        <!-- Aviso de demostración -->

        <div class="aviso-notificaciones">

            <Info :size="19" />

            <p>

                Por ahora puedes seleccionar tus preferencias.
                El envío automático de documentos y mensajes
                se habilitará con la integración del servidor.

            </p>

        </div>

    </section>

</template>

<style scoped>

.seccion-notificaciones {
    padding: 28px;
    background-color: var(--color-blanco);
    border: 1px solid var(--color-borde);
    border-radius: 17px;
    box-shadow: 0 4px 15px rgba(23, 59, 99, 0.035);
}

/* Encabezado */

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
    margin-bottom: 7px;
    color: var(--color-primario);
    font-size: 20px;
}

.encabezado-seccion p {
    color: var(--color-texto-secundario);
    font-size: 13px;
    line-height: 1.7;
}

/* Opciones */

.opcion-notificacion {
    padding: 20px;
    margin-bottom: 15px;
    border: 1px solid var(--color-borde);
    border-radius: 12px;
    background-color: white;
    transition: var(--transicion);
}

.opcion-notificacion.seleccionada {
    border-color: var(--color-primario);
    background-color: #F4F7FB;
}

.selector-opcion {
    display: flex;
    align-items: center;
    gap: 14px;
    cursor: pointer;
}

.selector-opcion input {
    width: 18px;
    height: 18px;
    flex-shrink: 0;
    accent-color: var(--color-primario);
    cursor: pointer;
}

.icono-opcion {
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

.informacion-opcion {
    display: flex;
    flex-direction: column;
    gap: 7px;
    min-width: 0;
}

.informacion-opcion strong {
    color: var(--color-primario);
    font-size: 15px;
}

.informacion-opcion span {
    color: var(--color-texto-secundario);
    font-size: 12px;
    line-height: 1.7;
}

/* WhatsApp */

.opcion-whatsapp .icono-opcion {
    background-color: #E8F7EF;
    color: #26966A;
}

.opcion-whatsapp.seleccionada {
    border-color: #26966A;
    background-color: #F0FAF4;
}

.opcion-whatsapp .selector-opcion input {
    accent-color: #26966A;
}

/* Campos */

.campo {
    display: flex;
    flex-direction: column;
    gap: 9px;
    padding-top: 18px;
    margin-top: 18px;
    border-top: 1px solid var(--color-borde);
}

.campo label {
    color: var(--color-primario);
    font-size: 13px;
    font-weight: 600;
}

.campo input {
    box-sizing: border-box;
    width: 100%;
    min-width: 0;
    padding: 13px 15px;
    border: 1px solid var(--color-borde);
    border-radius: 9px;
    background-color: white;
    color: var(--color-texto);
    font-family: inherit;
    font-size: 14px;
    outline: none;
}

.campo input:focus {
    border-color: var(--color-primario);
    box-shadow: 0 0 0 3px rgba(23, 59, 99, 0.08);
}

.campo small {
    color: var(--color-texto-secundario);
    font-size: 11px;
    line-height: 1.7;
}

.campo-telefono {
    display: flex;
    align-items: center;
    gap: 10px;
}

.prefijo {
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: 44px;
    padding: 10px 15px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 9px;
    font-size: 14px;
    font-weight: 600;
}

/* Descarga */

.aviso-descarga {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    padding: 18px;
    margin-top: 20px;
    background-color: #F4F7FB;
    border-radius: 10px;
    color: var(--color-primario);
}

.aviso-descarga svg {
    flex-shrink: 0;
}

.aviso-descarga strong {
    display: block;
    margin-bottom: 7px;
    font-size: 13px;
}

.aviso-descarga p {
    color: var(--color-texto-secundario);
    font-size: 12px;
    line-height: 1.8;
}

/* Aviso de demostración */

.aviso-notificaciones {
    display: flex;
    align-items: flex-start;
    gap: 9px;
    margin-top: 17px;
    color: var(--color-texto-secundario);
}

.aviso-notificaciones svg {
    flex-shrink: 0;
}

.aviso-notificaciones p {
    font-size: 11px;
    line-height: 1.7;
}

/* Responsive */

@media (max-width: 600px) {

    .seccion-notificaciones {
        padding: 20px;
    }

    .encabezado-seccion h2 {
        font-size: 17px;
    }

    .opcion-notificacion {
        padding: 15px;
    }

    .selector-opcion {
        gap: 10px;
    }

    .icono-opcion {
        width: 40px;
        height: 40px;
    }

    .informacion-opcion strong {
        font-size: 13px;
    }

}

@media (prefers-reduced-motion: reduce) {

    .opcion-notificacion {
        transition: none;
    }

}

</style>
