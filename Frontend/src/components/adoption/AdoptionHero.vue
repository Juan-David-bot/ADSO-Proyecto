
<script setup>
import {
    Heart,
    PawPrint,
    ArrowRight,
    ShieldCheck,
    CircleCheck
} from 'lucide-vue-next'

import adoptionHero from '../../assets/img/adoption/adoption-hero.png'

// Eventos enviados a la vista principal
const emit = defineEmits([
    'ver-mascotas',
    'ver-proceso'
])
</script>

<template>

    <section
        class="adoption-hero"
        :style="{
            backgroundImage: `url(${adoptionHero})`
        }"
    >

        <div class="hero-overlay"></div>

        <div class="contenedor hero-contenedor">

            <div class="hero-contenido">

                <!-- Etiqueta -->

                <span class="hero-etiqueta">

                    <Heart :size="17" />

                    ADOPCIÓN RESPONSABLE

                </span>

                <!-- Título -->

                <h1>

                    Cambia una vida,

                    <span>adopta un amigo.</span>

                </h1>

                <!-- Descripción -->

                <p class="hero-descripcion">

                    Dale una segunda oportunidad a una
                    mascota que está esperando un hogar
                    lleno de amor. Encuentra a tu nuevo
                    compañero de vida con PetZone.

                </p>

                <!-- Botones -->

                <div class="hero-acciones">

                    <button
                        type="button"
                        class="btn-mascotas"
                        @click="emit('ver-mascotas')"
                    >

                        <PawPrint :size="22" />

                        Conoce a las mascotas

                        <ArrowRight :size="19" />

                    </button>

                    <button
                        type="button"
                        class="btn-proceso"
                        @click="emit('ver-proceso')"
                    >

                        <ShieldCheck :size="21" />

                        ¿Cómo adoptar?

                    </button>

                </div>

                <!-- Beneficios -->

                <div class="hero-beneficios">

                    <div>

                        <CircleCheck :size="19" />

                        <span>Adopciones 100 % gratuitas</span>

                    </div>

                    <div>

                        <CircleCheck :size="19" />

                        <span>Adopción responsable</span>

                    </div>

                </div>

            </div>

        </div>

    </section>

</template>

<style scoped>

/* Banner principal */

.adoption-hero {
    position: relative;
    display: flex;
    align-items: center;
    min-height: 560px;
    background-position: center;
    background-size: cover;
    background-repeat: no-repeat;
    overflow: hidden;
}

/* Capa de contraste */

.hero-overlay {
    position: absolute;
    inset: 0;
    background: linear-gradient(
        90deg,
        rgba(15, 42, 72, 0.98) 0%,
        rgba(23, 59, 99, 0.92) 25%,
        rgba(23, 59, 99, 0.74) 42%,
        rgba(23, 59, 99, 0.20) 68%,
        rgba(23, 59, 99, 0.02) 100%
    );
}

/* Contenido */

.hero-contenedor {
    position: relative;
    z-index: 1;
    width: 100%;
    padding-top: 70px;
    padding-bottom: 70px;
}

.hero-contenido {
    max-width: 650px;
}

/* Etiqueta */

.hero-etiqueta {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    padding: 10px 16px;
    margin-bottom: 23px;
    background-color: rgba(255, 180, 119, 0.14);
    border: 1px solid rgba(255, 180, 119, 0.35);
    border-radius: 30px;
    color: #FFB477;
    font-size: 12px;
    font-weight: 700;
    letter-spacing: 1px;
}

/* Título */

.hero-contenido h1 {
    margin-bottom: 24px;
    color: white;
    font-family: var(--fuente-titulos);
    font-size: clamp(38px, 5vw, 64px);
    font-weight: 800;
    line-height: 1.15;
    letter-spacing: -1.5px;
}

.hero-contenido h1 span {
    display: block;
    color: #FFB477;
}

/* Descripción */

.hero-descripcion {
    max-width: 530px;
    margin-bottom: 32px;
    color: #E5EDF6;
    font-size: 17px;
    line-height: 1.85;
}

/* Botones */

.hero-acciones {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 15px;
}

.btn-mascotas,
.btn-proceso {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 11px;
    min-height: 57px;
    padding: 15px 22px;
    border-radius: 10px;
    font-family: inherit;
    font-size: 14px;
    font-weight: 700;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-mascotas {
    background-color: #FF914D;
    color: #173B63;
    border: 1px solid #FF914D;
}

.btn-mascotas:hover {
    background-color: #FFB477;
    border-color: #FFB477;
    transform: translateY(-3px);
    box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
}

.btn-proceso {
    background-color: rgba(255, 255, 255, 0.06);
    color: white;
    border: 1px solid rgba(255, 255, 255, 0.65);
}

.btn-proceso:hover {
    background-color: white;
    color: var(--color-primario);
    transform: translateY(-3px);
}

.btn-mascotas svg,
.btn-proceso svg {
    flex-shrink: 0;
}

/* Beneficios */

.hero-beneficios {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 22px;
    margin-top: 32px;
}

.hero-beneficios div {
    display: flex;
    align-items: center;
    gap: 8px;
}

.hero-beneficios svg {
    color: #8EDDB0;
    flex-shrink: 0;
}

.hero-beneficios span {
    color: #E5EDF6;
    font-size: 12px;
    font-weight: 500;
}

/* Accesibilidad */

.btn-mascotas:focus-visible,
.btn-proceso:focus-visible {
    outline: 2px solid white;
    outline-offset: 4px;
}

/* Responsive */

@media (max-width: 1000px) {

    .adoption-hero {
        min-height: 520px;
        background-position: 60% center;
    }

    .hero-contenido {
        max-width: 580px;
    }

    .hero-overlay {
        background: linear-gradient(
            90deg,
            rgba(15, 42, 72, 0.96),
            rgba(23, 59, 99, 0.84) 45%,
            rgba(23, 59, 99, 0.25) 100%
        );
    }

}

@media (max-width: 768px) {

    .adoption-hero {
        min-height: 540px;
        background-position: 70% center;
    }

    .hero-overlay {
        background-color: rgba(15, 42, 72, 0.3);
    }

    .hero-contenedor {
        padding-top: 55px;
        padding-bottom: 55px;
    }

    .hero-descripcion {
        font-size: 15px;
    }

}

@media (max-width: 480px) {

    .hero-contenido h1 {
        font-size: 37px;
        letter-spacing: -0.5px;
    }

    .hero-etiqueta {
        font-size: 10px;
    }

    .hero-acciones {
        flex-direction: column;
        align-items: stretch;
        gap: 12px;
    }

    .btn-mascotas,
    .btn-proceso {
        width: 100%;
        font-size: 13px;
    }

    .hero-beneficios {
        flex-direction: column;
        align-items: flex-start;
        gap: 13px;
    }

}

@media (prefers-reduced-motion: reduce) {

    .btn-mascotas,
    .btn-proceso {
        transition: none;
    }

    .btn-mascotas:hover,
    .btn-proceso:hover {
        transform: none;
    }

}

</style>
