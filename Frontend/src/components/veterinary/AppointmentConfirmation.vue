
<script setup>
import { computed } from 'vue'
import { RouterLink } from 'vue-router'

import {
    ClipboardCheck,
    FileDown,
    Mail,
    MessageCircle,
    CalendarDays,
    ArrowLeft,
    Pencil,
    Info
} from 'lucide-vue-next'

const props = defineProps({
    cita: {
        type: Object,
        required: true
    }
})

const emit = defineEmits(['editar'])

function formatearPrecio(precio) {
    return new Intl.NumberFormat('es-CO', {
        style: 'currency',
        currency: 'COP',
        maximumFractionDigits: 0
    }).format(precio)
}

function formatearFecha(fecha) {
    return new Intl.DateTimeFormat('es-CO', {
        day: 'numeric',
        month: 'long',
        year: 'numeric'
    }).format(new Date(`${fecha}T12:00:00`))
}

function formatearHora(hora) {
    return new Intl.DateTimeFormat('es-CO', {
        hour: 'numeric',
        minute: '2-digit',
        hour12: true
    }).format(new Date(`2000-01-01T${hora}:00`))
}

// Medios de notificación seleccionados
const mediosNotificacion = computed(() => {

    const medios = []

    if (props.cita.notificaciones.enviarCorreo) {
        medios.push('Correo electrónico')
    }

    if (props.cita.notificaciones.enviarWhatsapp) {
        medios.push('WhatsApp')
    }

    return medios.length
        ? medios.join(' y ')
        : 'Solo desde el perfil'

})
</script>

<template>

    <section class="confirmacion">

        <!-- Encabezado -->

        <div class="encabezado">

            <div class="icono-confirmacion">
                <ClipboardCheck :size="48" :stroke-width="1.6" />
            </div>

            <span class="etiqueta">
                MODO DEMOSTRACIÓN
            </span>

            <h1>¡Datos verificados correctamente!</h1>

            <p>
                La información de tu solicitud de cita
                está lista para ser procesada cuando
                habilitemos el servidor.
            </p>

        </div>

        <!-- Resumen -->

        <div class="detalle-cita">

            <h2>
                <CalendarDays :size="23" />
                Información de la cita
            </h2>

            <div class="fila">
                <span>Cliente</span>
                <strong>{{ cita.cliente }}</strong>
            </div>

            <div class="fila">
                <span>Mascota</span>
                <strong>{{ cita.nombreMascota }}</strong>
            </div>

            <div class="fila">
                <span>Especie</span>
                <strong>{{ cita.especie }}</strong>
            </div>

            <div class="fila">
                <span>Teléfono de contacto</span>
                <strong>{{ cita.telefono }}</strong>
            </div>

            <div class="fila">
                <span>Servicio</span>
                <strong>{{ cita.servicio }}</strong>
            </div>

            <div class="fila">
                <span>Modalidad</span>
                <strong>
                    {{ cita.modalidad === 'Telefonica'
                        ? 'Telefónica'
                        : 'Presencial' }}
                </strong>
            </div>

            <div class="fila">
                <span>Fecha</span>
                <strong>{{ formatearFecha(cita.fecha) }}</strong>
            </div>

            <div class="fila">
                <span>Hora</span>
                <strong>{{ formatearHora(cita.hora) }}</strong>
            </div>

            <div class="fila">
                <span>Duración estimada</span>
                <strong>{{ cita.duracion }} minutos</strong>
            </div>

            <div class="fila">
                <span>Método de pago</span>
                <strong>{{ cita.metodoPago }}</strong>
            </div>

            <div class="fila">
                <span>Estado del pago</span>
                <strong>
                    {{ cita.precio === 0
                        ? 'No aplica'
                        : 'Sin procesar' }}
                </strong>
            </div>

            <div class="fila">
                <span>Medio de agendamiento</span>
                <strong>Página web</strong>
            </div>

            <div class="fila">
                <span>Preferencias de envío</span>
                <strong>{{ mediosNotificacion }}</strong>
            </div>

            <div
                v-if="cita.notificaciones.enviarCorreo"
                class="fila"
            >
                <span>Correo electrónico</span>
                <strong>{{ cita.notificaciones.correo }}</strong>
            </div>

            <div
                v-if="cita.notificaciones.enviarWhatsapp"
                class="fila"
            >
                <span>WhatsApp</span>
                <strong>
                    +57 {{ cita.notificaciones.whatsapp }}
                </strong>
            </div>

            <div class="motivo">
                <span>Motivo de la cita</span>
                <p>{{ cita.motivo }}</p>
            </div>

            <div class="total">
                <span>Total estimado</span>

                <strong>
                    {{ cita.precio === 0
                        ? 'Gratis'
                        : formatearPrecio(cita.precio) }}
                </strong>
            </div>

        </div>

        <!-- Comprobante -->

        <div class="comprobante">

            <h2>Comprobante de agendamiento</h2>

            <p>
                Podrás descargar o recibir el comprobante
                una vez se registre la cita en el servidor.
            </p>

            <button type="button" class="btn-descarga" disabled>
                <FileDown :size="21" />
                Descargar comprobante PDF
            </button>

            <div class="grid-envios">

                <button type="button" class="btn-envio" disabled>
                    <Mail :size="20" />
                    Enviar por correo
                </button>

                <button type="button" class="btn-envio" disabled>
                    <MessageCircle :size="20" />
                    Enviar por WhatsApp
                </button>

            </div>

        </div>

        <!-- Aviso -->

        <div class="aviso">

            <Info :size="22" />

            <p>
                Esta es una demostración del proceso.
                No se ha registrado una cita real, realizado
                un cobro ni enviado ninguna notificación.
                Los datos no se guardarán al salir de esta página.
            </p>

        </div>

        <!-- Navegación -->

        <div class="acciones">

            <button
                type="button"
                class="btn-secundario"
                @click="emit('editar')"
            >
                <Pencil :size="18" />
                Editar solicitud
            </button>

            <RouterLink
                to="/veterinaria"
                class="btn-principal"
            >
                <ArrowLeft :size="19" />
                Volver a Veterinaria
            </RouterLink>

        </div>

        <RouterLink
            to="/perfil"
            class="enlace-perfil"
        >
            Ir a mi perfil
        </RouterLink>

    </section>

</template>

<style scoped>

.confirmacion {
    width: 100%;
    max-width: 760px;
    margin: 0 auto;
    padding: 40px;
    background: var(--color-blanco);
    border: 1px solid var(--color-borde);
    border-radius: 22px;
    box-shadow: var(--sombra);
}

/* Encabezado */

.encabezado {
    text-align: center;
    margin-bottom: 30px;
}

.icono-confirmacion {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 95px;
    height: 95px;
    margin: 0 auto 22px;
    background: #E8F7EF;
    color: #26966A;
    border-radius: 50%;
}

.etiqueta {
    display: inline-block;
    padding: 8px 14px;
    margin-bottom: 16px;
    background: #E8EFF7;
    color: var(--color-primario);
    border-radius: 30px;
    font-size: 11px;
    font-weight: 700;
    letter-spacing: 1px;
}

.encabezado h1 {
    margin-bottom: 14px;
    color: var(--color-primario);
    font-size: clamp(24px, 3vw, 32px);
    line-height: 1.3;
}

.encabezado p {
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.8;
}

/* Detalles */

.detalle-cita {
    padding: 25px;
    background: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 14px;
}

.detalle-cita h2 {
    display: flex;
    align-items: center;
    gap: 10px;
    padding-bottom: 18px;
    margin-bottom: 8px;
    border-bottom: 1px solid var(--color-borde);
    color: var(--color-primario);
    font-size: 19px;
}

.fila {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 18px;
    padding: 12px 0;
    font-size: 13px;
}

.fila span,
.motivo span {
    color: var(--color-texto-secundario);
}

.fila strong {
    max-width: 65%;
    color: var(--color-primario);
    text-align: right;
    font-weight: 600;
    overflow-wrap: anywhere;
}

.motivo {
    padding-top: 15px;
    margin-top: 10px;
    border-top: 1px solid var(--color-borde);
    font-size: 13px;
}

.motivo p {
    margin-top: 9px;
    color: var(--color-texto);
    line-height: 1.8;
    overflow-wrap: anywhere;
}

.total {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 15px;
    padding: 20px 0 0;
    margin-top: 20px;
    border-top: 1px solid var(--color-borde);
    color: var(--color-primario);
    font-weight: 700;
}

.total strong {
    font-size: 27px;
}

/* Comprobante */

.comprobante {
    margin-top: 30px;
}

.comprobante h2 {
    margin-bottom: 10px;
    color: var(--color-primario);
    font-size: 20px;
}

.comprobante p {
    margin-bottom: 18px;
    color: var(--color-texto-secundario);
    font-size: 13px;
    line-height: 1.8;
}

.btn-descarga,
.btn-envio,
.btn-principal,
.btn-secundario {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 9px;
    padding: 15px;
    border-radius: 9px;
    font-family: inherit;
    font-size: 13px;
    font-weight: 600;
    text-decoration: none;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-descarga,
.btn-principal {
    background: var(--color-primario);
    color: white;
    border: 1px solid var(--color-primario);
}

.btn-descarga {
    width: 100%;
}

.btn-envio,
.btn-secundario {
    background: white;
    color: var(--color-primario);
    border: 1px solid var(--color-borde);
}

.btn-descarga:disabled,
.btn-envio:disabled {
    opacity: 0.5;
    cursor: not-allowed;
}

.grid-envios,
.acciones {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 12px;
    margin-top: 12px;
}

/* Aviso */

.aviso {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    padding: 17px;
    margin: 25px 0;
    background: #E8EFF7;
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

.btn-principal:hover {
    background: #102D4D;
}

.btn-secundario:hover {
    background: #F4F7FB;
}

.enlace-perfil {
    display: block;
    margin-top: 22px;
    color: var(--color-primario);
    font-size: 14px;
    font-weight: 600;
    text-align: center;
}

@media (max-width: 600px) {

    .confirmacion {
        padding: 22px;
    }

    .detalle-cita {
        padding: 17px;
    }

    .grid-envios,
    .acciones {
        grid-template-columns: 1fr;
    }

    .total strong {
        font-size: 23px;
    }

}

</style>
