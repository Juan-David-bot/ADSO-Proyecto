
<script setup>
import { computed } from 'vue'

import {
    ClipboardList,
    PawPrint,
    Stethoscope,
    CalendarDays,
    Clock,
    MapPin,
    PhoneCall,
    Wallet,
    FileCheck,
    CalendarCheck,
    LockKeyhole,
    Info
} from 'lucide-vue-next'

// Datos recibidos desde AppointmentView
const props = defineProps({

    cita: {
        type: Object,
        required: true
    },

    servicio: {
        type: Object,
        default: null
    },

    procesando: {
        type: Boolean,
        default: false
    }

})

// Evento de confirmación
const emit = defineEmits(['confirmar'])

// Determinar si el servicio es gratuito
const esGratuito = computed(() => {

    return props.servicio?.precio === 0

})

// Total estimado
const total = computed(() => {

    return props.servicio?.precio || 0

})

// Valor previsto para pagar en línea
const pagarAhora = computed(() => {

    if (
        !props.servicio ||
        esGratuito.value ||
        props.cita.metodoPago !== 'PSE'
    ) {
        return 0
    }

    return total.value

})

// Formatear precio
function formatearPrecio(precio) {

    return new Intl.NumberFormat('es-CO', {
        style: 'currency',
        currency: 'COP',
        maximumFractionDigits: 0
    }).format(precio)

}

// Formatear fecha
function formatearFecha(fecha) {

    if (!fecha) {
        return 'Por seleccionar'
    }

    const valor = new Date(`${fecha}T12:00:00`)

    if (Number.isNaN(valor.getTime())) {
        return 'Fecha no válida'
    }

    return new Intl.DateTimeFormat('es-CO', {
        day: 'numeric',
        month: 'long',
        year: 'numeric'
    }).format(valor)

}

// Formatear hora
function formatearHora(hora) {

    if (!hora) {
        return 'Por seleccionar'
    }

    const valor = new Date(`2000-01-01T${hora}:00`)

    if (Number.isNaN(valor.getTime())) {
        return 'Hora no válida'
    }

    return new Intl.DateTimeFormat('es-CO', {
        hour: 'numeric',
        minute: '2-digit',
        hour12: true
    }).format(valor)

}

// Texto de modalidad
const modalidad = computed(() => {

    if (!props.servicio) {
        return 'Por seleccionar'
    }

    return props.servicio.modalidad === 'Telefonica'
        ? 'Telefónica'
        : 'Presencial'

})

// Texto del método de pago
const metodoPago = computed(() => {

    if (!props.servicio) {
        return 'Por seleccionar'
    }

    if (esGratuito.value) {
        return 'No aplica'
    }

    if (props.cita.metodoPago === 'Presencial') {
        return 'Pago en la veterinaria'
    }

    if (props.cita.metodoPago === 'PSE') {
        return 'Pago en línea con PSE'
    }

    return 'Por seleccionar'

})

// Texto del botón
const textoBoton = computed(() => {

    if (props.procesando) {
        return 'Procesando solicitud...'
    }

    if (esGratuito.value) {
        return 'Solicitar orientación gratuita'
    }

    if (props.cita.metodoPago === 'PSE') {
        return 'Continuar al pago'
    }

    return 'Confirmar solicitud'

})
</script>

<template>

    <aside class="resumen-cita">

        <!-- Encabezado -->

        <div class="encabezado-resumen">

            <div class="icono-encabezado">

                <ClipboardList :size="25" />

            </div>

            <div>

                <h2>Resumen de tu cita</h2>

                <p>Revisa la información ingresada.</p>

            </div>

        </div>

        <!-- Información -->

        <div class="datos-resumen">

            <div class="dato">

                <PawPrint :size="20" />

                <div>

                    <span>Mascota</span>

                    <strong>

                        {{ cita.nombreMascota.trim()
                            || 'Por ingresar' }}

                    </strong>

                    <small v-if="cita.especie">

                        {{ cita.especie }}

                    </small>

                </div>

            </div>

            <div class="dato">

                <Stethoscope :size="20" />

                <div>

                    <span>Servicio veterinario</span>

                    <strong>

                        {{ servicio?.nombre
                            || 'Por seleccionar' }}

                    </strong>

                </div>

            </div>

            <div class="dato">

                <component
                    :is="servicio?.modalidad === 'Telefonica'
                        ? PhoneCall
                        : MapPin"
                    :size="20"
                />

                <div>

                    <span>Modalidad</span>

                    <strong>{{ modalidad }}</strong>

                </div>

            </div>

            <div class="dato">

                <CalendarDays :size="20" />

                <div>

                    <span>Fecha de la cita</span>

                    <strong>

                        {{ formatearFecha(cita.fecha) }}

                    </strong>

                </div>

            </div>

            <div class="dato">

                <Clock :size="20" />

                <div>

                    <span>Horario y duración</span>

                    <strong>

                        {{ formatearHora(cita.hora) }}

                    </strong>

                    <small v-if="servicio">

                        {{ servicio.duracion }}
                        minutos aproximadamente

                    </small>

                </div>

            </div>

            <div class="dato">

                <Wallet :size="20" />

                <div>

                    <span>Método de pago</span>

                    <strong>{{ metodoPago }}</strong>

                </div>

            </div>

        </div>

        <!-- Total -->

        <div
            class="valores-resumen"
            :class="{ gratuito: esGratuito }"
        >

            <div class="fila-valor total">

                <span>Total estimado</span>

                <strong>

                    {{ !servicio
                        ? 'Por definir'
                        : esGratuito
                            ? 'Gratis'
                            : formatearPrecio(total) }}

                </strong>

            </div>

            <div class="fila-valor pago-actual">

                <span>Pagar ahora</span>

                <strong>

                    {{ formatearPrecio(pagarAhora) }}

                </strong>

            </div>

        </div>

        <!-- Comprobante -->

        <div class="aviso-comprobante">

            <FileCheck :size="22" />

            <p>

                Cuando el sistema esté conectado al servidor,
                podrás consultar el comprobante PDF y el
                historial de la cita desde tu perfil.

            </p>

        </div>

        <!-- Confirmar -->

        <button
            type="button"
            class="btn-confirmar"
            :disabled="procesando"
            @click="emit('confirmar')"
        >

            <component
                :is="cita.metodoPago === 'PSE' && !esGratuito
                    ? LockKeyhole
                    : CalendarCheck"
                :size="20"
            />

            {{ textoBoton }}

        </button>

        <!-- Aviso de demostración -->

        <div class="aviso-final">

            <Info :size="16" />

            <p>

                Formulario de demostración.
                Su envío no genera cobros ni reservas reales.

            </p>

        </div>

    </aside>

</template>

<style scoped>

.resumen-cita {
    padding: 25px;
    background-color: var(--color-blanco);
    border: 1px solid var(--color-borde);
    border-radius: 17px;
    box-shadow: 0 4px 18px rgba(23, 59, 99, 0.06);
}

/* Encabezado */

.encabezado-resumen {
    display: flex;
    align-items: center;
    gap: 12px;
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
    border-radius: 11px;
}

.encabezado-resumen h2 {
    color: var(--color-primario);
    font-size: 20px;
    margin-bottom: 6px;
}

.encabezado-resumen p {
    color: var(--color-texto-secundario);
    font-size: 12px;
}

/* Información */

.datos-resumen {
    display: flex;
    flex-direction: column;
    gap: 20px;
    padding: 25px 0;
}

.dato {
    display: flex;
    align-items: flex-start;
    gap: 12px;
}

.dato > svg {
    color: #71859A;
    flex-shrink: 0;
    margin-top: 3px;
}

.dato div {
    display: flex;
    flex-direction: column;
    gap: 6px;
    min-width: 0;
}

.dato span {
    color: var(--color-texto-secundario);
    font-size: 12px;
}

.dato strong {
    color: var(--color-primario);
    font-size: 14px;
    font-weight: 600;
    line-height: 1.5;
    overflow-wrap: anywhere;
}

.dato small {
    color: var(--color-texto-secundario);
    font-size: 11px;
}

/* Valores */

.valores-resumen {
    padding: 20px;
    background-color: #F4F7FB;
    border: 1px solid #DCE6F0;
    border-radius: 12px;
}

.fila-valor {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 10px;
}

.total span {
    color: var(--color-primario);
    font-size: 14px;
    font-weight: 600;
}

.total strong {
    color: var(--color-primario);
    font-size: 28px;
    font-weight: 800;
}

.pago-actual {
    padding-top: 16px;
    margin-top: 16px;
    border-top: 1px solid #DCE6F0;
}

.pago-actual span {
    color: var(--color-texto-secundario);
    font-size: 12px;
}

.pago-actual strong {
    color: #26966A;
    font-size: 19px;
}

.valores-resumen.gratuito {
    background-color: #F0FAF4;
    border-color: #BFE4CE;
}

.valores-resumen.gratuito .total strong {
    color: #21734F;
}

/* Comprobante */

.aviso-comprobante {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    padding: 18px 0;
}

.aviso-comprobante svg {
    color: #26966A;
    flex-shrink: 0;
}

.aviso-comprobante p {
    color: var(--color-texto-secundario);
    font-size: 12px;
    line-height: 1.8;
}

/* Botón */

.btn-confirmar {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 9px;
    width: 100%;
    padding: 16px 12px;
    background-color: var(--color-primario);
    color: white;
    border: none;
    border-radius: 10px;
    font-family: inherit;
    font-size: 14px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-confirmar svg {
    flex-shrink: 0;
}

.btn-confirmar:hover:not(:disabled) {
    background-color: #102D4D;
    transform: translateY(-2px);
}

.btn-confirmar:disabled {
    opacity: 0.6;
    cursor: not-allowed;
}

.btn-confirmar:focus-visible {
    outline: 2px solid var(--color-primario);
    outline-offset: 4px;
}

/* Aviso final */

.aviso-final {
    display: flex;
    align-items: flex-start;
    justify-content: center;
    gap: 7px;
    margin-top: 17px;
    color: var(--color-texto-secundario);
}

.aviso-final svg {
    flex-shrink: 0;
}

.aviso-final p {
    font-size: 11px;
    line-height: 1.7;
}

/* Responsive */

@media (max-width: 600px) {

    .resumen-cita {
        padding: 20px;
    }

    .total strong {
        font-size: 24px;
    }

}

@media (prefers-reduced-motion: reduce) {

    .btn-confirmar {
        transition: none;
    }

    .btn-confirmar:hover:not(:disabled) {
        transform: none;
    }

}

</style>
