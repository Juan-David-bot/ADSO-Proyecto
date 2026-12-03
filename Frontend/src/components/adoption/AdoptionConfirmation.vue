
<script setup>
import { computed } from 'vue'
import { RouterLink } from 'vue-router'

import {
    HeartHandshake,
    ClipboardCheck,
    UserRoundCheck,
    MessagesSquare,
    House,
    FileDown,
    Mail,
    MessageCircle,
    ArrowLeft,
    Pencil,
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
    }
})

const emit = defineEmits(['editar'])

const nombreCompleto = computed(() => {
    return `${props.solicitud.nombre} ${props.solicitud.apellido}`.trim()
})

// Información de la solicitud
const datos = computed(() => [
    {
        nombre: 'Solicitante',
        valor: nombreCompleto.value
    },
    {
        nombre: 'Correo electrónico',
        valor: props.solicitud.correo
    },
    {
        nombre: 'Teléfono',
        valor: props.solicitud.telefono
    },
    {
        nombre: 'Ciudad',
        valor: props.solicitud.ciudad
    },
    {
        nombre: 'Tipo de vivienda',
        valor: props.solicitud.tipoVivienda
    },
    {
        nombre: 'Estado previsto',
        valor: 'Pendiente de evaluación'
    }
])

// Etapas posteriores a la solicitud
const etapas = [
    {
        id: 1,
        titulo: 'Revisión de la solicitud',
        descripcion: 'El equipo autorizado revisará la información proporcionada.',
        icono: ClipboardCheck
    },
    {
        id: 2,
        titulo: 'Contacto y entrevista',
        descripcion: 'Podremos comunicarnos contigo para conocer mejor las condiciones del hogar.',
        icono: MessagesSquare
    },
    {
        id: 3,
        titulo: 'Evaluación y decisión',
        descripcion: 'Se determinará si las condiciones son adecuadas para la mascota.',
        icono: UserRoundCheck
    },
    {
        id: 4,
        titulo: 'Formalización de la adopción',
        descripcion: 'Si la solicitud es aprobada, se coordinará la entrega y el seguimiento.',
        icono: House
    }
]
</script>

<template>
    <section class="confirmacion-adopcion">

        <!-- Encabezado -->

        <div class="encabezado">

            <div class="icono-confirmacion">
                <HeartHandshake
                    :size="48"
                    :stroke-width="1.6"
                />
            </div>

            <span class="etiqueta">
                MODO DEMOSTRACIÓN
            </span>

            <h1>
                ¡Un paso más hacia un nuevo hogar!
            </h1>

            <p>
                Los datos de tu solicitud se han verificado
                correctamente y están listos para ser procesados
                cuando habilitemos el servidor.
            </p>

        </div>

        <!-- Mascota seleccionada -->

        <div class="mascota-seleccionada">

            <img
                :src="mascota.imagen"
                :alt="mascota.nombre"
            >

            <div class="datos-mascota">

                <span>Mascota seleccionada</span>

                <h2>{{ mascota.nombre }}</h2>

                <p>
                    {{ mascota.especie }} · {{ mascota.raza }}
                </p>

                <p>
                    {{ mascota.sexo }} · {{ mascota.tamano }}
                </p>

                <strong class="texto-gratuito">
                    Adopción 100 % gratuita
                </strong>

            </div>

        </div>

        <!-- Información del solicitante -->

        <section class="detalle-solicitud">

            <h2>
                <ClipboardCheck :size="23" />
                Información de la solicitud
            </h2>

            <div
                v-for="dato in datos"
                :key="dato.nombre"
                class="fila"
            >

                <span>{{ dato.nombre }}</span>

                <strong>{{ dato.valor }}</strong>

            </div>

            <div class="motivo">

                <span>Motivo de adopción</span>

                <p>{{ solicitud.motivo }}</p>

            </div>

            <div class="motivo">

                <span>Plan de cuidado</span>

                <p>{{ solicitud.planCuidado }}</p>

            </div>

            <div class="costo">

                <span>Costo de adopción</span>

                <strong>Gratis</strong>

            </div>

        </section>

        <!-- Etapas del proceso -->

        <section class="siguientes-pasos">

            <h2>¿Qué sigue después de solicitar?</h2>

            <div class="lista-etapas">

                <article
                    v-for="etapa in etapas"
                    :key="etapa.id"
                    class="etapa"
                >

                    <div class="icono-etapa">

                        <component
                            :is="etapa.icono"
                            :size="25"
                        />

                    </div>

                    <div>

                        <span class="numero-etapa">
                            PASO 0{{ etapa.id }}
                        </span>

                        <h3>{{ etapa.titulo }}</h3>

                        <p>{{ etapa.descripcion }}</p>

                    </div>

                </article>

            </div>

        </section>

        <!-- Comprobante -->

        <section class="comprobante">

            <h2>Comprobante de solicitud</h2>

            <p>
                Cuando el sistema esté conectado al servidor,
                podrás descargar o recibir el comprobante
                de tu solicitud de adopción.
            </p>

            <button
                type="button"
                class="btn-descarga"
                disabled
            >
                <FileDown :size="20" />

                Descargar comprobante PDF
            </button>

            <div class="grid-envios">

                <button
                    type="button"
                    class="btn-secundario"
                    disabled
                >
                    <Mail :size="19" />

                    Enviar por correo
                </button>

                <button
                    type="button"
                    class="btn-secundario whatsapp"
                    disabled
                >
                    <MessageCircle :size="19" />

                    Enviar por WhatsApp
                </button>

            </div>

        </section>

        <!-- Aviso de demostración -->

        <div class="aviso">

            <Info :size="22" />

            <p>
                Esta es una demostración de PetZone.
                No se ha registrado ni enviado una solicitud
                real. La mascota no ha sido reservada y los
                datos no se conservarán al salir de esta página.
            </p>

        </div>

        <!-- Acciones finales -->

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
                to="/adopciones"
                class="btn-principal"
            >
                <ArrowLeft :size="19" />

                Volver a Adopciones
            </RouterLink>

        </div>

<RouterLink
    :to="{
        name: 'perfil',
        query: {
            seccion: 'adopciones'
        }
    }"
    class="enlace-perfil"
>
    Ir a mis solicitudes de adopción
</RouterLink>

    </section>
</template>

<style scoped>

.confirmacion-adopcion {
    width: 100%;
    max-width: 780px;
    margin: 0 auto;
    padding: 38px;
    background-color: white;
    border: 1px solid var(--color-borde);
    border-radius: 22px;
    box-shadow: var(--sombra);
}

/* Encabezado */

.encabezado {
    margin-bottom: 30px;
    text-align: center;
}

.icono-confirmacion {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 95px;
    height: 95px;
    margin: 0 auto 22px;
    background-color: #E8F7EF;
    color: #21865C;
    border-radius: 50%;
}

.etiqueta {
    display: inline-block;
    padding: 8px 14px;
    margin-bottom: 16px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 25px;
    font-size: 11px;
    font-weight: 700;
    letter-spacing: 1px;
}

.encabezado h1 {
    margin-bottom: 15px;
    color: var(--color-primario);
    font-family: var(--fuente-titulos);
    font-size: clamp(25px, 4vw, 33px);
    line-height: 1.4;
}

.encabezado p {
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.8;
}

/* Mascota */

.mascota-seleccionada {
    display: flex;
    align-items: center;
    gap: 22px;
    padding: 20px;
    margin-bottom: 25px;
    background-color: #F4F7FB;
    border: 1px solid var(--color-borde);
    border-radius: 14px;
}

.mascota-seleccionada img {
    width: 125px;
    height: 140px;
    object-fit: cover;
    border-radius: 12px;
    flex-shrink: 0;
}

.datos-mascota {
    min-width: 0;
}

.datos-mascota > span {
    color: var(--color-texto-secundario);
    font-size: 12px;
}

.datos-mascota h2 {
    margin: 8px 0;
    color: var(--color-primario);
    font-size: 28px;
}

.datos-mascota p {
    color: var(--color-texto-secundario);
    font-size: 13px;
    line-height: 1.8;
}

.texto-gratuito {
    display: block;
    margin-top: 12px;
    color: #21865C;
    font-size: 13px;
}

/* Detalles */

.detalle-solicitud {
    padding: 23px;
    background-color: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 13px;
}

.detalle-solicitud h2 {
    display: flex;
    align-items: center;
    gap: 10px;
    padding-bottom: 17px;
    margin-bottom: 10px;
    border-bottom: 1px solid var(--color-borde);
    color: var(--color-primario);
    font-size: 19px;
}

.fila {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 15px;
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
    font-weight: 600;
    text-align: right;
    overflow-wrap: anywhere;
}

.motivo {
    padding-top: 17px;
    margin-top: 12px;
    border-top: 1px solid var(--color-borde);
    font-size: 13px;
}

.motivo p {
    margin-top: 9px;
    color: var(--color-texto);
    line-height: 1.8;
    overflow-wrap: anywhere;
}

.costo {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 15px;
    padding-top: 20px;
    margin-top: 20px;
    border-top: 1px solid var(--color-borde);
    color: var(--color-primario);
    font-weight: 700;
}

.costo strong {
    color: #21865C;
    font-size: 28px;
}

/* Etapas */

.siguientes-pasos {
    margin-top: 30px;
}

.siguientes-pasos h2,
.comprobante h2 {
    margin-bottom: 20px;
    color: var(--color-primario);
    font-size: 20px;
}

.lista-etapas {
    display: flex;
    flex-direction: column;
    gap: 14px;
}

.etapa {
    display: flex;
    align-items: flex-start;
    gap: 15px;
    padding: 18px;
    background-color: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 11px;
}

.icono-etapa {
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

.numero-etapa {
    color: #B85B20;
    font-size: 10px;
    font-weight: 700;
}

.etapa h3 {
    margin: 5px 0 8px;
    color: var(--color-primario);
    font-size: 15px;
}

.etapa p {
    color: var(--color-texto-secundario);
    font-size: 12px;
    line-height: 1.8;
}

/* Comprobante */

.comprobante {
    padding-top: 25px;
    margin-top: 30px;
    border-top: 1px solid var(--color-borde);
}

.comprobante > p {
    margin-bottom: 18px;
    color: var(--color-texto-secundario);
    font-size: 13px;
    line-height: 1.8;
}

.btn-descarga,
.btn-principal,
.btn-secundario {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 9px;
    min-height: 47px;
    padding: 14px;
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
    background-color: var(--color-primario);
    color: white;
    border: 1px solid var(--color-primario);
}

.btn-descarga {
    width: 100%;
}

.btn-secundario {
    background-color: white;
    color: var(--color-primario);
    border: 1px solid var(--color-borde);
}

.whatsapp {
    color: #21865C;
}

.btn-descarga:disabled,
.btn-secundario:disabled {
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
    padding: 18px;
    margin: 25px 0;
    background-color: #E8EFF7;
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
    background-color: #102D4D;
}

.btn-secundario:hover:not(:disabled) {
    background-color: #F4F7FB;
}

.enlace-perfil {
    display: block;
    margin-top: 22px;
    color: var(--color-primario);
    font-size: 13px;
    font-weight: 600;
    text-align: center;
}

/* Responsive */

@media (max-width: 600px) {

    .confirmacion-adopcion {
        padding: 20px;
    }

    .mascota-seleccionada {
        gap: 13px;
        padding: 14px;
    }

    .mascota-seleccionada img {
        width: 90px;
        height: 115px;
    }

    .datos-mascota h2 {
        font-size: 23px;
    }

    .detalle-solicitud {
        padding: 15px;
    }

    .grid-envios,
    .acciones {
        grid-template-columns: 1fr;
    }

    .fila {
        font-size: 12px;
    }

}

</style>
