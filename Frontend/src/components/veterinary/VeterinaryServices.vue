
<script setup>
import {
    Stethoscope,
    Syringe,
    ShieldCheck,
    HeartPulse,
    Smile,
    ClipboardCheck,
    CalendarDays,
    Clock,
    ArrowRight,
    PawPrint,
    Info,
    PhoneCall,
    Headset,
    MapPin
} from 'lucide-vue-next'

import {
    serviciosVeterinarios
} from '../../data/serviciosVeterinarios.js'

// Evento de agendamiento
const emit = defineEmits(['agendar-cita'])

// Separar los servicios por modalidad
const serviciosPresenciales = serviciosVeterinarios.filter(
    servicio => servicio.modalidad === 'Presencial'
)

const servicioTelefonico = serviciosVeterinarios.find(
    servicio => servicio.modalidad === 'Telefonica'
)

// Iconos disponibles
const iconos = {
    Stethoscope,
    Syringe,
    ShieldCheck,
    HeartPulse,
    Smile,
    ClipboardCheck,
    PhoneCall
}

// Obtener icono
function obtenerIcono(nombre) {

    return iconos[nombre] || PawPrint

}

// Formatear precios
function formatearPrecio(precio) {

    if (precio === 0) {
        return 'Gratis'
    }

    return new Intl.NumberFormat('es-CO', {
        style: 'currency',
        currency: 'COP',
        maximumFractionDigits: 0
    }).format(precio)

}

// Agendar servicio
function agendarServicio(servicio) {

    if (!servicio?.disponible) {
        return
    }

    emit('agendar-cita', servicio.id)

}
</script>

<template>

    <section
        id="servicios-veterinarios"
        class="servicios-veterinarios"
    >

        <div class="contenedor">

            <!-- Encabezado -->

            <div class="encabezado-seccion">

                <span class="etiqueta">
                    <PawPrint :size="16" />
                    CUIDADO INTEGRAL
                </span>

                <h2>Nuestros servicios veterinarios</h2>

                <p>
                    Encuentra el cuidado que tu mascota
                    necesita para disfrutar de una vida
                    saludable y feliz.
                </p>

            </div>

            <!-- Servicios presenciales -->

            <div class="grid-servicios">

                <article
                    v-for="servicio in serviciosPresenciales"
                    :key="servicio.id"
                    class="tarjeta-servicio"
                >

                    <div class="servicio-encabezado">

                        <div class="icono-servicio">

                            <component
                                :is="obtenerIcono(servicio.icono)"
                                :size="32"
                                :stroke-width="1.8"
                            />

                        </div>

                        <PawPrint
                            class="huella-decorativa"
                            :size="85"
                            :stroke-width="1"
                        />

                    </div>

                    <!-- Información -->

                    <div class="servicio-informacion">

                        <h3>{{ servicio.nombre }}</h3>

                        <p class="descripcion-servicio">
                            {{ servicio.descripcion }}
                        </p>

                        <div class="datos-servicio">

                            <div class="dato-servicio">

                                <Clock :size="16" />

                                {{ servicio.duracion }} minutos

                            </div>

                            <div class="dato-servicio">

                                <MapPin :size="16" />

                                Presencial

                            </div>

                        </div>

                    </div>

                    <!-- Precio y botón -->

                    <div class="servicio-pie">

                        <div class="precio-servicio">

                            <span>Precio estimado</span>

                            <strong>

                                {{ formatearPrecio(servicio.precio) }}

                            </strong>

                        </div>

                        <button
                            type="button"
                            class="btn-agendar"
                            :disabled="!servicio.disponible"
                            @click="agendarServicio(servicio)"
                        >

                            <CalendarDays :size="18" />

                            {{ servicio.disponible
                                ? 'Agendar cita'
                                : 'No disponible' }}

                            <ArrowRight
                                v-if="servicio.disponible"
                                :size="17"
                                class="flecha"
                            />

                        </button>

                    </div>

                </article>

            </div>

            <!-- Orientación telefónica gratuita -->

            <article
                v-if="servicioTelefonico"
                class="orientacion-telefonica"
            >

                <PawPrint
                    class="huella-telefonica"
                    :size="250"
                    :stroke-width="1"
                />

                <div class="orientacion-contenido">

                    <div class="icono-telefonico">

                        <Headset
                            :size="55"
                            :stroke-width="1.5"
                        />

                    </div>

                    <div class="orientacion-informacion">

                        <span class="etiqueta-orientacion">
                            ESTAMOS PARA AYUDARTE
                        </span>

                        <h2>{{ servicioTelefonico.nombre }}</h2>

                        <p>{{ servicioTelefonico.descripcion }}</p>

                        <div class="datos-orientacion">

                            <span>

                                <Clock :size="18" />

                                {{ servicioTelefonico.duracion }} minutos

                            </span>

                            <span>

                                <PhoneCall :size="18" />

                                Atención por llamada

                            </span>

                        </div>

                    </div>

                </div>

                <!-- Precio y acción -->

                <div class="orientacion-acciones">

                    <span class="texto-gratis">
                        SERVICIO SIN COSTO
                    </span>

                    <strong class="precio-gratis">
                        Gratis
                    </strong>

                    <button
                        type="button"
                        class="btn-orientacion"
                        :disabled="!servicioTelefonico.disponible"
                        @click="agendarServicio(servicioTelefonico)"
                    >

                        <PhoneCall :size="19" />

                        {{ servicioTelefonico.disponible
                            ? 'Solicitar orientación gratuita'
                            : 'No disponible' }}

                    </button>

                </div>

                <div class="aviso-orientacion">

                    <Info :size="17" />

                    <p>
                        Este servicio es informativo y no
                        sustituye una valoración clínica
                        presencial ni la atención de emergencias.
                    </p>

                </div>

            </article>

            <!-- Información adicional -->

            <div class="aviso-servicios">

                <Info :size="20" />

                <p>
                    Los precios y las duraciones son orientativos.
                    Los servicios presenciales podrán pagarse en
                    la veterinaria o mediante PSE cuando se habilite
                    la plataforma de pagos. Información de demostración.
                </p>

            </div>

        </div>

    </section>

</template>

<style scoped>

/* Sección principal */

.servicios-veterinarios {
    padding: 85px 0;
    background-color: var(--color-fondo);
    scroll-margin-top: 120px;
}

/* Encabezado */

.encabezado-seccion {
    max-width: 750px;
    margin: 0 auto 45px;
    text-align: center;
}

.etiqueta {
    display: inline-flex;
    align-items: center;
    gap: 7px;
    margin-bottom: 15px;
    color: #B85B20;
    font-size: 12px;
    font-weight: 700;
    letter-spacing: 1.2px;
}

.encabezado-seccion h2 {
    margin-bottom: 15px;
    color: var(--color-primario);
    font-family: var(--fuente-titulos);
    font-size: clamp(28px, 3vw, 40px);
    font-weight: 800;
}

.encabezado-seccion p {
    color: var(--color-texto-secundario);
    font-size: 15px;
    line-height: 1.8;
}

/* Cuadrícula de servicios */

.grid-servicios {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 25px;
}

.tarjeta-servicio {
    position: relative;
    display: flex;
    flex-direction: column;
    min-width: 0;
    padding: 28px;
    background-color: var(--color-blanco);
    border: 1px solid var(--color-borde);
    border-radius: 18px;
    overflow: hidden;
    transition: var(--transicion);
}

.tarjeta-servicio:hover {
    transform: translateY(-6px);
    border-color: #B5CBE0;
    box-shadow: 0 12px 30px rgba(23, 59, 99, 0.09);
}

/* Iconos */

.servicio-encabezado {
    margin-bottom: 24px;
}

.icono-servicio {
    position: relative;
    z-index: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    width: 68px;
    height: 68px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 16px;
    transition: var(--transicion);
}

.tarjeta-servicio:hover .icono-servicio {
    background-color: var(--color-primario);
    color: white;
}

.huella-decorativa {
    position: absolute;
    top: -10px;
    right: -12px;
    color: var(--color-primario);
    opacity: 0.045;
    transform: rotate(25deg);
    pointer-events: none;
}

/* Información */

.servicio-informacion {
    display: flex;
    flex-direction: column;
    flex: 1;
}

.servicio-informacion h3 {
    margin-bottom: 12px;
    color: var(--color-primario);
    font-size: 21px;
    font-weight: 700;
}

.descripcion-servicio {
    margin-bottom: 20px;
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.8;
}

.datos-servicio {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 8px;
    margin-top: auto;
}

.dato-servicio {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 8px 10px;
    background-color: #F4F7FB;
    color: #52677D;
    border-radius: 7px;
    font-size: 11px;
    font-weight: 500;
}

/* Precio */

.servicio-pie {
    display: flex;
    flex-direction: column;
    gap: 18px;
    padding-top: 22px;
    margin-top: 25px;
    border-top: 1px solid var(--color-borde);
}

.precio-servicio {
    display: flex;
    flex-direction: column;
    gap: 6px;
}

.precio-servicio span {
    color: var(--color-texto-secundario);
    font-size: 12px;
}

.precio-servicio strong {
    color: var(--color-primario);
    font-size: 27px;
    font-weight: 800;
}

/* Botón de agendamiento */

.btn-agendar {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 9px;
    width: 100%;
    padding: 14px 16px;
    background-color: var(--color-primario);
    color: white;
    border: none;
    border-radius: 9px;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-agendar svg {
    flex-shrink: 0;
}

.btn-agendar:hover:not(:disabled) {
    background-color: #102D4D;
}

.btn-agendar .flecha {
    transition: transform 0.2s ease;
}

.btn-agendar:hover:not(:disabled) .flecha {
    transform: translateX(4px);
}

/* Banner de orientación telefónica */

.orientacion-telefonica {
    position: relative;
    display: grid;
    grid-template-columns: 1fr auto;
    align-items: center;
    gap: 30px;
    margin-top: 35px;
    padding: 40px;
    background: linear-gradient(
        120deg,
        #173B63,
        #285783
    );
    border-radius: 22px;
    overflow: hidden;
}

.huella-telefonica {
    position: absolute;
    right: -45px;
    top: -60px;
    color: white;
    opacity: 0.05;
    transform: rotate(25deg);
    pointer-events: none;
}

.orientacion-contenido {
    position: relative;
    display: flex;
    align-items: center;
    gap: 25px;
}

.icono-telefonico {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 105px;
    height: 105px;
    flex-shrink: 0;
    background-color: rgba(255, 255, 255, 0.12);
    border: 1px solid rgba(255, 255, 255, 0.2);
    color: white;
    border-radius: 23px;
}

.etiqueta-orientacion {
    display: block;
    color: #FFB47C;
    font-size: 11px;
    font-weight: 700;
    letter-spacing: 1px;
    margin-bottom: 12px;
}

.orientacion-informacion h2 {
    color: white;
    font-size: clamp(23px, 2.5vw, 32px);
    line-height: 1.3;
    margin-bottom: 12px;
}

.orientacion-informacion p {
    color: #D7E5F3;
    font-size: 14px;
    line-height: 1.8;
}

.datos-orientacion {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 20px;
    margin-top: 20px;
}

.datos-orientacion span {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    color: #E8EFF7;
    font-size: 12px;
}

/* Acciones de orientación */

.orientacion-acciones {
    position: relative;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12px;
}

.texto-gratis {
    color: #CBD5E1;
    font-size: 11px;
    font-weight: 600;
    letter-spacing: 1px;
}

.precio-gratis {
    color: white;
    font-size: 38px;
    font-weight: 800;
}

.btn-orientacion {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 9px;
    padding: 15px 20px;
    background-color: var(--color-secundario);
    color: var(--color-primario);
    border: none;
    border-radius: 9px;
    font-size: 13px;
    font-weight: 700;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-orientacion:hover:not(:disabled) {
    background-color: #FFB47C;
    transform: translateY(-2px);
}

.btn-agendar:disabled,
.btn-orientacion:disabled {
    opacity: 0.55;
    cursor: not-allowed;
}

.btn-agendar:focus-visible,
.btn-orientacion:focus-visible {
    outline: 2px solid #FFB47C;
    outline-offset: 4px;
}

/* Avisos */

.aviso-orientacion {
    grid-column: 1 / -1;
    display: flex;
    align-items: flex-start;
    gap: 9px;
    padding-top: 20px;
    border-top: 1px solid rgba(255, 255, 255, 0.15);
    color: #CBD5E1;
    font-size: 11px;
    line-height: 1.7;
}

.aviso-servicios {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    max-width: 850px;
    padding: 18px 22px;
    margin: 35px auto 0;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 10px;
}

.aviso-servicios p {
    font-size: 12px;
    line-height: 1.8;
}

.aviso-orientacion svg,
.aviso-servicios svg {
    flex-shrink: 0;
}

/* Diseño responsive */

@media (max-width: 1050px) {

    .grid-servicios {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    .orientacion-telefonica {
        grid-template-columns: 1fr;
    }

    .orientacion-acciones {
        align-items: flex-start;
        margin-left: 130px;
    }

}

@media (max-width: 600px) {

    .servicios-veterinarios {
        padding: 50px 0;
    }

    .grid-servicios {
        grid-template-columns: 1fr;
        gap: 18px;
    }

    .tarjeta-servicio {
        padding: 22px;
    }

    .encabezado-seccion {
        margin-bottom: 30px;
    }

    .orientacion-telefonica {
        padding: 25px;
    }

    .orientacion-contenido {
        flex-direction: column;
        align-items: flex-start;
    }

    .icono-telefonico {
        width: 75px;
        height: 75px;
    }

    .orientacion-acciones {
        margin-left: 0;
        align-items: center;
    }

    .btn-orientacion {
        width: 100%;
    }

}

@media (prefers-reduced-motion: reduce) {

    .tarjeta-servicio,
    .icono-servicio,
    .btn-agendar,
    .btn-orientacion,
    .flecha {
        transition: none;
    }

    .tarjeta-servicio:hover,
    .btn-orientacion:hover:not(:disabled),
    .btn-agendar:hover:not(:disabled) .flecha {
        transform: none;
    }

}

</style>
