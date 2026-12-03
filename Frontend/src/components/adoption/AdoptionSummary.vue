
<script setup>
import { computed } from 'vue'

import {
    ClipboardList,
    UserRound,
    Mail,
    Phone,
    MapPin,
    HeartHandshake,
    CircleCheck,
    Send,
    Info
} from 'lucide-vue-next'

const props = defineProps({
    mascota: {
        type: Object,
        required: true
    },
    solicitud: {
        type: Object,
        required: true
    },
    procesando: {
        type: Boolean,
        default: false
    }
})

// Nombre completo del solicitante
const nombreCompleto = computed(() => {
    return [
        props.solicitud.nombre,
        props.solicitud.apellido
    ].filter(Boolean).join(' ').trim()
})

// Información del solicitante
const datosSolicitante = computed(() => [
    {
        nombre: 'Nombre completo',
        valor: nombreCompleto.value,
        icono: UserRound
    },
    {
        nombre: 'Correo electrónico',
        valor: props.solicitud.correo,
        icono: Mail
    },
    {
        nombre: 'Teléfono',
        valor: props.solicitud.telefono,
        icono: Phone
    },
    {
        nombre: 'Ciudad',
        valor: props.solicitud.ciudad,
        icono: MapPin
    }
])

// Comprobar aceptación de compromisos
const compromisosAceptados = computed(() => {
    const campos = [
        'aceptaCuidado',
        'aceptaNoAbandono',
        'aceptaSeguimiento',
        'aceptaVeracidad',
        'aceptaCondiciones'
    ]

    return campos.filter(
        campo => props.solicitud[campo] === true
    ).length
})
</script>

<template>

    <aside class="resumen-adopcion">

        <!-- Encabezado -->

        <div class="encabezado">

            <ClipboardList :size="25" />

            <h2>Resumen de adopción</h2>

        </div>

        <!-- Mascota -->

        <div class="mascota-seleccionada">

            <img
                :src="mascota.imagen"
                :alt="mascota.nombre"
            >

            <div class="datos-mascota">

                <span>Mascota seleccionada</span>

                <h3>{{ mascota.nombre }}</h3>

                <p>
                    {{ mascota.especie }} · {{ mascota.raza }}
                </p>

                <p>
                    {{ mascota.sexo }} · {{ mascota.tamano }}
                </p>

            </div>

        </div>

        <!-- Solicitante -->

        <div class="seccion-resumen">

            <h3>Información del solicitante</h3>

            <div
                v-for="dato in datosSolicitante"
                :key="dato.nombre"
                class="dato-resumen"
            >

                <component
                    :is="dato.icono"
                    :size="19"
                />

                <div>

                    <span>{{ dato.nombre }}</span>

                    <strong :class="{ pendiente: !dato.valor }">

                        {{ dato.valor || 'Por completar' }}

                    </strong>

                </div>

            </div>

        </div>

        <!-- Compromisos -->

        <div class="seccion-resumen">

            <div class="encabezado-compromisos">

                <h3>Compromisos aceptados</h3>

                <strong>
                    {{ compromisosAceptados }}/5
                </strong>

            </div>

            <div
                class="barra-progreso"
                role="progressbar"
                aria-label="Compromisos aceptados"
                :aria-valuenow="compromisosAceptados"
                :aria-valuemin="0"
                :aria-valuemax="5"
            >

                <div
                    class="progreso"
                    :style="{
                        width: `${compromisosAceptados * 20}%`
                    }"
                ></div>

            </div>

            <p class="texto-compromisos">

                {{ compromisosAceptados === 5
                    ? 'Has aceptado todos los compromisos.'
                    : 'Debes aceptar todos los compromisos de adopción.' }}

            </p>

        </div>

        <!-- Adopción gratuita -->

        <div class="seccion-costo">

            <span>Costo de adopción</span>

            <strong>Gratis</strong>

        </div>

        <div class="aviso-gratuito">

            <HeartHandshake :size="28" />

            <div>

                <h3>Adopción 100 % gratuita</h3>

                <p>
                    No debes realizar ningún pago
                    para solicitar la adopción.
                </p>

            </div>

        </div>

        <!-- Enviar solicitud -->

        <button
            type="submit"
            class="btn-enviar"
            :disabled="
                procesando ||
                mascota.estado !== 'Disponible'
            "
        >

            <Send :size="20" />

            {{ procesando
                ? 'Procesando solicitud...'
                : 'Enviar solicitud de adopción' }}

        </button>

        <!-- Información -->

        <div class="nota-evaluacion">

            <Info :size="18" />

            <p>
                La solicitud será revisada por el personal
                autorizado. Su envío no garantiza la aprobación.
            </p>

        </div>

        <div class="nota-seguridad">

            <CircleCheck :size="17" />

            <span>
                Proceso de adopción responsable
            </span>

        </div>

    </aside>

</template>

<style scoped>

.resumen-adopcion {
    display: flex;
    flex-direction: column;
    gap: 20px;
    padding: 25px;
    background-color: white;
    border: 1px solid var(--color-borde);
    border-radius: 16px;
    box-shadow: 0 5px 20px rgba(23, 59, 99, 0.05);
}

.encabezado {
    display: flex;
    align-items: center;
    gap: 11px;
    color: var(--color-primario);
}

.encabezado svg {
    flex-shrink: 0;
}

.encabezado h2 {
    font-size: 19px;
}

/* Mascota seleccionada */

.mascota-seleccionada {
    display: flex;
    align-items: center;
    gap: 13px;
    padding: 15px;
    background-color: #F4F7FB;
    border-radius: 11px;
}

.mascota-seleccionada img {
    display: block;
    width: 85px;
    height: 95px;
    object-fit: cover;
    border-radius: 9px;
    flex-shrink: 0;
}

.datos-mascota {
    flex: 1;
    min-width: 0;
}

.datos-mascota span {
    color: var(--color-texto-secundario);
    font-size: 10px;
}

.datos-mascota h3 {
    margin: 5px 0 8px;
    color: var(--color-primario);
    font-size: 24px;
}

.datos-mascota p {
    color: var(--color-texto-secundario);
    font-size: 11px;
    line-height: 1.7;
}

/* Información del solicitante */

.seccion-resumen {
    display: flex;
    flex-direction: column;
    gap: 17px;
    padding-top: 20px;
    border-top: 1px solid var(--color-borde);
}

.seccion-resumen h3 {
    color: var(--color-primario);
    font-size: 14px;
}

.dato-resumen {
    display: flex;
    align-items: flex-start;
    gap: 11px;
    color: var(--color-primario);
}

.dato-resumen svg {
    flex-shrink: 0;
}

.dato-resumen div {
    display: flex;
    flex-direction: column;
    gap: 6px;
    min-width: 0;
}

.dato-resumen span {
    color: var(--color-texto-secundario);
    font-size: 11px;
}

.dato-resumen strong {
    color: var(--color-primario);
    font-size: 13px;
    overflow-wrap: anywhere;
}

.dato-resumen .pendiente {
    color: #94A3B8;
    font-weight: 500;
}

/* Compromisos */

.encabezado-compromisos {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 10px;
}

.encabezado-compromisos strong {
    color: #21865C;
    font-size: 13px;
}

.barra-progreso {
    height: 8px;
    overflow: hidden;
    background-color: #E8EFF7;
    border-radius: 20px;
}

.progreso {
    height: 100%;
    background-color: #26966A;
    border-radius: 20px;
    transition: width 0.3s ease;
}

.texto-compromisos {
    color: var(--color-texto-secundario);
    font-size: 11px;
    line-height: 1.7;
}

/* Costo */

.seccion-costo {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 10px;
    padding-top: 20px;
    border-top: 1px solid var(--color-borde);
}

.seccion-costo span {
    color: var(--color-primario);
    font-size: 14px;
    font-weight: 600;
}

.seccion-costo strong {
    color: #21865C;
    font-size: 29px;
    font-weight: 800;
}

/* Aviso gratuito */

.aviso-gratuito {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    padding: 16px;
    background-color: #E8F7EF;
    color: #21734F;
    border: 1px solid #BFE4CE;
    border-radius: 10px;
}

.aviso-gratuito svg {
    flex-shrink: 0;
}

.aviso-gratuito h3 {
    margin-bottom: 7px;
    font-size: 13px;
}

.aviso-gratuito p {
    font-size: 11px;
    line-height: 1.7;
}

/* Botón de solicitud */

.btn-enviar {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 9px;
    width: 100%;
    min-height: 52px;
    padding: 14px 12px;
    background-color: var(--color-primario);
    color: white;
    border: none;
    border-radius: 10px;
    font-family: inherit;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-enviar:hover:not(:disabled) {
    background-color: #102D4D;
}

.btn-enviar:disabled {
    opacity: 0.5;
    cursor: not-allowed;
}

.btn-enviar:focus-visible {
    outline: 2px solid var(--color-primario);
    outline-offset: 3px;
}

/* Notas */

.nota-evaluacion,
.nota-seguridad {
    display: flex;
    align-items: flex-start;
    gap: 8px;
}

.nota-evaluacion {
    color: var(--color-texto-secundario);
}

.nota-seguridad {
    justify-content: center;
    align-items: center;
    color: #21865C;
}

.nota-evaluacion svg,
.nota-seguridad svg {
    flex-shrink: 0;
}

.nota-evaluacion p,
.nota-seguridad span {
    font-size: 11px;
    line-height: 1.7;
}

@media (max-width: 500px) {
    .resumen-adopcion {
        padding: 20px;
    }
}

@media (prefers-reduced-motion: reduce) {
    .progreso,
    .btn-enviar {
        transition: none;
    }
}

</style>
