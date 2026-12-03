
<script setup>
import {
    HeartPulse,
    CalendarDays,
    ArrowRight,
    ShieldCheck,
    Heart,
    PawPrint,
    PhoneCall
} from 'lucide-vue-next'

import imagenVeterinaria from '../../assets/img/veterinary/veterinary-hero.png'

// Eventos del componente
const emit = defineEmits([
    'agendar-cita',
    'contactar-telefono'
])

// Agendar cita en línea
function agendarCita() {
    emit('agendar-cita')
}

// Agendar por teléfono
function contactarTelefono() {
    emit('contactar-telefono')
}
</script>

<template>

    <section class="veterinary-hero">

        <!-- Elementos decorativos -->

        <div class="circulo circulo-uno"></div>

        <div class="circulo circulo-dos"></div>

        <PawPrint
            class="huella-decorativa"
            :size="180"
            :stroke-width="1"
            aria-hidden="true"
        />

        <!-- Contenido principal -->

        <div class="contenedor hero-contenido">

            <!-- Información -->

            <div class="hero-informacion">

                <div class="etiqueta">

                    <HeartPulse :size="19" />

                    SERVICIOS VETERINARIOS

                </div>

                <h1>

                    Bienestar y salud para

                    <span>tu mascota</span>

                </h1>

                <p class="descripcion">

                    Porque sabemos lo importante que es
                    tu compañero, en PetZone queremos
                    brindarle el cuidado y la atención
                    que merece en cada etapa de su vida.

                </p>

                <!-- Botones de agendamiento -->

                <div class="hero-acciones">

                    <button
                        type="button"
                        class="btn-agendar"
                        @click="agendarCita"
                    >

                        <CalendarDays :size="21" />

                        Agendar en línea

                        <ArrowRight :size="20" />

                    </button>

                    <button
                        type="button"
                        class="btn-telefono"
                        @click="contactarTelefono"
                    >

                        <PhoneCall :size="21" />

                        Agendar por teléfono

                    </button>

                </div>

                <!-- Beneficios -->

                <div class="hero-beneficios">

                    <div class="beneficio">

                        <ShieldCheck :size="21" />

                        <span>Atención profesional</span>

                    </div>

                    <div class="beneficio">

                        <Heart :size="21" />

                        <span>Cuidado integral</span>

                    </div>

                </div>

            </div>

            <!-- Imagen principal -->

            <div class="hero-imagen">

                <div class="fondo-imagen"></div>

                <img
                    :src="imagenVeterinaria"
                    alt="Veterinaria acompañada de un perro y un gato"
                    fetchpriority="high"
                >

                <!-- Tarjeta flotante -->

                <div class="tarjeta-flotante">

                    <div class="icono-flotante">

                        <HeartPulse :size="27" />

                    </div>

                    <div>

                        <strong>Su bienestar</strong>

                        <span>Nuestra prioridad</span>

                    </div>

                </div>

            </div>

        </div>

    </section>

</template>

<style scoped>

/* ========================================
   BANNER PRINCIPAL
======================================== */

.veterinary-hero {
    position: relative;
    overflow: hidden;
    background: linear-gradient(
        120deg,
        #F0F5FB 0%,
        #E2EDF8 60%,
        #D2E2F2 100%
    );
}

/* Contenido principal */

.hero-contenido {
    position: relative;
    z-index: 1;
    display: grid;
    grid-template-columns: 1fr 1fr;
    align-items: center;
    gap: 35px;
    min-height: 510px;
}

/* ========================================
   INFORMACIÓN DEL BANNER
======================================== */

.hero-informacion {
    min-width: 0;
    padding: 65px 0;
}

.etiqueta {
    display: inline-flex;
    align-items: center;
    gap: 9px;
    padding: 10px 16px;
    margin-bottom: 22px;
    background-color: #FFF0E3;
    color: #B85B20;
    border-radius: 30px;
    font-size: 12px;
    font-weight: 700;
    letter-spacing: 0.8px;
}

.hero-informacion h1 {
    max-width: 650px;
    margin-bottom: 25px;
    color: var(--color-primario);
    font-family: var(--fuente-titulos);
    font-size: clamp(36px, 4.2vw, 62px);
    font-weight: 800;
    line-height: 1.15;
    letter-spacing: -1.5px;
}

.hero-informacion h1 span {
    color: var(--color-secundario);
}

.descripcion {
    max-width: 510px;
    margin-bottom: 30px;
    color: #52677D;
    font-size: 16px;
    line-height: 1.9;
}

/* ========================================
   BOTONES DE AGENDAMIENTO
======================================== */

.hero-acciones {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 15px;
}

/* Estilos compartidos */

.btn-agendar,
.btn-telefono {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    min-height: 57px;
    padding: 16px 22px;
    border-radius: 10px;
    font-family: inherit;
    font-size: 14px;
    font-weight: 600;
    line-height: 1.4;
    cursor: pointer;
    white-space: nowrap;
    transition: var(--transicion);
}

.btn-agendar svg,
.btn-telefono svg {
    flex-shrink: 0;
}

/* Botón de agendamiento en línea */

.btn-agendar {
    background-color: var(--color-primario);
    color: white;
    border: 1px solid var(--color-primario);
    box-shadow: 0 8px 20px rgba(23, 59, 99, 0.15);
}

.btn-agendar:hover {
    background-color: #102D4D;
    border-color: #102D4D;
    transform: translateY(-3px);
    box-shadow: 0 12px 25px rgba(23, 59, 99, 0.20);
}

/* Botón de agendamiento telefónico */

.btn-telefono {
    background-color: transparent;
    color: var(--color-primario);
    border: 1px solid var(--color-primario);
}

.btn-telefono:hover {
    background-color: var(--color-primario);
    color: white;
    transform: translateY(-3px);
    box-shadow: 0 8px 20px rgba(23, 59, 99, 0.15);
}

/* Accesibilidad */

.btn-agendar:focus-visible,
.btn-telefono:focus-visible {
    outline: 2px solid var(--color-primario);
    outline-offset: 4px;
}

/* ========================================
   BENEFICIOS
======================================== */

.hero-beneficios {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 25px;
    margin-top: 30px;
}

.beneficio {
    display: flex;
    align-items: center;
    gap: 8px;
    color: var(--color-primario);
    font-size: 12px;
    font-weight: 600;
}

.beneficio svg {
    color: #26966A;
    flex-shrink: 0;
}

/* ========================================
   IMAGEN PRINCIPAL
======================================== */

.hero-imagen {
    position: relative;
    display: flex;
    align-items: flex-end;
    justify-content: center;
    align-self: stretch;
    min-width: 0;
    padding-top: 35px;
}

.hero-imagen img {
    position: relative;
    z-index: 2;
    display: block;
    width: 100%;
    max-width: 650px;
    max-height: 510px;
    object-fit: contain;
    object-position: bottom center;
}

/* Fondo circular de la imagen */

.fondo-imagen {
    position: absolute;
    bottom: -35px;
    left: 50%;
    width: 85%;
    aspect-ratio: 1;
    background: linear-gradient(
        135deg,
        #FFFFFF,
        #BFD5EA
    );
    border-radius: 50%;
    opacity: 0.7;
    transform: translateX(-50%);
}

/* ========================================
   TARJETA FLOTANTE
======================================== */

.tarjeta-flotante {
    position: absolute;
    z-index: 3;
    right: 0;
    bottom: 45px;
    display: flex;
    align-items: center;
    gap: 13px;
    padding: 15px 20px;
    background-color: rgba(255, 255, 255, 0.96);
    border: 1px solid rgba(255, 255, 255, 0.7);
    border-radius: 14px;
    box-shadow: 0 12px 30px rgba(23, 59, 99, 0.13);
}

.icono-flotante {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 48px;
    height: 48px;
    background-color: #E8F7EF;
    color: #26966A;
    border-radius: 12px;
    flex-shrink: 0;
}

.tarjeta-flotante strong {
    display: block;
    margin-bottom: 5px;
    color: var(--color-primario);
    font-size: 14px;
}

.tarjeta-flotante span {
    color: var(--color-texto-secundario);
    font-size: 11px;
}

/* ========================================
   ELEMENTOS DECORATIVOS
======================================== */

.circulo {
    position: absolute;
    border: 1px solid rgba(23, 59, 99, 0.06);
    border-radius: 50%;
    pointer-events: none;
}

.circulo-uno {
    width: 350px;
    height: 350px;
    top: -200px;
    left: -140px;
}

.circulo-dos {
    width: 500px;
    height: 500px;
    right: -200px;
    bottom: -250px;
}

.huella-decorativa {
    position: absolute;
    top: 30px;
    right: 35px;
    color: var(--color-primario);
    opacity: 0.045;
    transform: rotate(25deg);
    pointer-events: none;
}

/* ========================================
   DISEÑO RESPONSIVE
======================================== */

@media (max-width: 1000px) {

    .hero-contenido {
        gap: 20px;
        min-height: 450px;
    }

    .hero-informacion {
        padding: 45px 0;
    }

    .descripcion {
        font-size: 14px;
    }

    .hero-acciones {
        gap: 12px;
    }

    .btn-agendar,
    .btn-telefono {
        padding: 14px 17px;
        font-size: 13px;
        min-height: 52px;
    }

    .tarjeta-flotante {
        right: 0;
        bottom: 20px;
        padding: 12px;
    }

}

@media (max-width: 768px) {

    .hero-contenido {
        grid-template-columns: 1fr;
        gap: 0;
    }

    .hero-informacion {
        padding: 45px 0 10px;
        text-align: center;
    }

    .hero-informacion h1 {
        margin-right: auto;
        margin-left: auto;
    }

    .descripcion {
        margin-right: auto;
        margin-left: auto;
    }

    .hero-acciones,
    .hero-beneficios {
        justify-content: center;
    }

    .hero-imagen {
        max-width: 500px;
        margin: 0 auto;
    }

    .hero-imagen img {
        max-height: 370px;
    }

}

@media (max-width: 480px) {

    .hero-informacion h1 {
        font-size: 36px;
    }

    .etiqueta {
        font-size: 10px;
    }

    .hero-beneficios {
        gap: 15px;
    }

    .hero-acciones {
        flex-direction: column;
        align-items: stretch;
    }

    .btn-agendar,
    .btn-telefono {
        width: 100%;
        padding: 15px;
        font-size: 14px;
        min-height: 53px;
        white-space: normal;
    }

    .tarjeta-flotante {
        display: none;
    }

    .hero-imagen img {
        max-height: 300px;
    }

}

/* Reducir animaciones */

@media (prefers-reduced-motion: reduce) {

    .btn-agendar,
    .btn-telefono {
        transition: none;
    }

    .btn-agendar:hover,
    .btn-telefono:hover {
        transform: none;
    }

}

</style>
