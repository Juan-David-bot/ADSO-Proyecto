
<script setup>
import {
    CalendarDays,
    PhoneCall,
    ArrowRight,
    Heart,
    PawPrint
} from 'lucide-vue-next'

import imagenMascotas from '../../assets/img/veterinary/veterinary-cta.png'

// Eventos del componente
const emit = defineEmits([
    'agendar-cita',
    'contactar-telefono'
])
</script>

<template>

    <section class="veterinary-cta">

        <div class="contenedor">

            <div class="cta-contenido">

                <!-- Decoración -->

                <div class="circulo-decorativo"></div>

                <PawPrint
                    class="huella-decorativa"
                    :size="220"
                    :stroke-width="1"
                />

                <!-- Información -->

                <div class="cta-informacion">

                    <span class="etiqueta">

                        <Heart :size="17" />

                        POR ELLOS, SIEMPRE

                    </span>

                    <h2>

                        Tu mascota merece

                        <span>el mejor cuidado</span>

                    </h2>

                    <p>

                        Estamos para acompañarte en cada
                        etapa de su vida. Agenda una cita
                        veterinaria o solicita nuestra
                        orientación telefónica gratuita.

                    </p>

                    <!-- Botones -->

                    <div class="cta-acciones">

                        <button
                            type="button"
                            class="btn-agendar"
                            @click="emit('agendar-cita')"
                        >

                            <CalendarDays :size="20" />

                            Agendar mi cita

                            <ArrowRight :size="18" />

                        </button>

                        <button
                            type="button"
                            class="btn-contacto"
                            @click="emit('contactar-telefono')"
                        >

                            <PhoneCall :size="20" />

                            Contactarnos

                        </button>

                    </div>

                    <span class="mensaje-adicional">

                        Porque su felicidad también
                        es la nuestra.

                    </span>

                </div>

                <!-- Imagen -->

                <div class="cta-imagen">

                    <img
                        :src="imagenMascotas"
                        alt="Perro y gato juntos"
                        loading="lazy"
                    >

                </div>

            </div>

        </div>

    </section>

</template>

<style scoped>

/* Sección principal */

.veterinary-cta {
    padding: 20px 0 80px;
    background-color: var(--color-blanco);
}

/* Contenedor del banner */

.cta-contenido {
    position: relative;
    display: grid;
    grid-template-columns: 1.2fr 1fr;
    align-items: center;
    min-height: 380px;
    padding: 45px 55px;
    background: linear-gradient(
        120deg,
        #173B63,
        #285783
    );
    border-radius: 25px;
    overflow: hidden;
}

/* Información */

.cta-informacion {
    position: relative;
    z-index: 2;
}

.etiqueta {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 20px;
    color: #FFB47C;
    font-size: 12px;
    font-weight: 700;
    letter-spacing: 1.2px;
}

.cta-informacion h2 {
    max-width: 600px;
    margin-bottom: 20px;
    color: white;
    font-family: var(--fuente-titulos);
    font-size: clamp(30px, 3.5vw, 48px);
    font-weight: 800;
    line-height: 1.2;
}

.cta-informacion h2 span {
    color: var(--color-secundario);
}

.cta-informacion p {
    max-width: 520px;
    margin-bottom: 28px;
    color: #D7E5F3;
    font-size: 15px;
    line-height: 1.9;
}

/* Botones */

.cta-acciones {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 12px;
}

.btn-agendar,
.btn-contacto {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 9px;
    padding: 15px 20px;
    border-radius: 10px;
    font-size: 13px;
    font-weight: 700;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-agendar {
    background-color: var(--color-secundario);
    color: var(--color-primario);
    border: 1px solid var(--color-secundario);
}

.btn-agendar:hover {
    background-color: #FFB47C;
    border-color: #FFB47C;
    transform: translateY(-3px);
}

.btn-contacto {
    background-color: transparent;
    color: white;
    border: 1px solid rgba(255, 255, 255, 0.7);
}

.btn-contacto:hover {
    background-color: white;
    color: var(--color-primario);
}

.btn-agendar:focus-visible,
.btn-contacto:focus-visible {
    outline: 2px solid white;
    outline-offset: 4px;
}

.mensaje-adicional {
    display: block;
    margin-top: 22px;
    color: #CBD5E1;
    font-size: 12px;
}

/* Imagen */

.cta-imagen {
    position: relative;
    z-index: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    min-width: 0;
}

.cta-imagen img {
    display: block;
    width: 100%;
    max-width: 480px;
    max-height: 360px;
    object-fit: contain;
}

/* Elementos decorativos */

.circulo-decorativo {
    position: absolute;
    top: 50%;
    right: 5%;
    width: 380px;
    height: 380px;
    background-color: rgba(255, 255, 255, 0.05);
    border: 1px solid rgba(255, 255, 255, 0.08);
    border-radius: 50%;
    transform: translateY(-50%);
}

.huella-decorativa {
    position: absolute;
    top: -70px;
    right: -30px;
    color: white;
    opacity: 0.05;
    transform: rotate(25deg);
    pointer-events: none;
}

/* Diseño responsive */

@media (max-width: 950px) {

    .cta-contenido {
        padding: 35px;
    }

    .cta-informacion h2 {
        font-size: 36px;
    }

    .cta-informacion p {
        font-size: 14px;
    }

}

@media (max-width: 768px) {

    .cta-contenido {
        grid-template-columns: 1fr;
        gap: 25px;
        padding: 35px 25px 0;
    }

    .cta-informacion {
        text-align: center;
    }

    .cta-informacion h2,
    .cta-informacion p {
        margin-left: auto;
        margin-right: auto;
    }

    .cta-acciones {
        justify-content: center;
    }

    .cta-imagen img {
        max-height: 280px;
    }

    .circulo-decorativo {
        top: auto;
        bottom: -160px;
        right: 50%;
        transform: translateX(50%);
    }

}

@media (max-width: 480px) {

    .veterinary-cta {
        padding-bottom: 45px;
    }

    .cta-informacion h2 {
        font-size: 30px;
    }

    .btn-agendar,
    .btn-contacto {
        width: 100%;
    }

    .cta-imagen img {
        max-height: 240px;
    }

}

@media (prefers-reduced-motion: reduce) {

    .btn-agendar,
    .btn-contacto {
        transition: none;
    }

    .btn-agendar:hover {
        transform: none;
    }

}

</style>
