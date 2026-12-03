
<script setup>
import {
    HeartHandshake,
    PawPrint,
    ArrowRight,
    CircleCheck
} from 'lucide-vue-next'

import adoptionCTA from '../../assets/img/adoption/adoption-cta.png'

const emit = defineEmits(['ver-mascotas'])
</script>

<template>
    <section class="adoption-cta">

        <div class="contenedor">

            <div class="banner-cta">

                <!-- Contenido -->

                <div class="contenido-cta">

                    <div class="icono-cta">

                        <HeartHandshake
                            :size="35"
                            :stroke-width="1.7"
                        />

                    </div>

                    <span class="etiqueta">

                        EL AMOR NO SE COMPRA

                    </span>

                    <h2>

                        Una segunda oportunidad,

                        <span>una vida de amor.</span>

                    </h2>

                    <p>
                        Adoptar no solo cambia la vida de
                        una mascota, también puede cambiar
                        la tuya. Dale un hogar a quien
                        está esperando una familia.
                    </p>

                    <button
                        type="button"
                        class="btn-adoptar"
                        @click="emit('ver-mascotas')"
                    >

                        <PawPrint :size="22" />

                        Encuentra a tu compañero

                        <ArrowRight :size="20" />

                    </button>

                    <div class="nota-gratuita">

                        <CircleCheck :size="18" />

                        <span>
                            Adopciones 100 % gratuitas
                        </span>

                    </div>

                </div>

                <!-- Imagen -->

                <div class="imagen-cta">

                    <img
                        :src="adoptionCTA"
                        alt="Una mano sosteniendo las patas de un perro y un gato"
                        loading="lazy"
                    >

                </div>

            </div>

        </div>

    </section>
</template>

<style scoped>

/* Sección */

.adoption-cta {
    padding: 75px 0;
    background-color: var(--color-blanco);
}

/* Banner */

.banner-cta {
    display: grid;
    grid-template-columns: 1fr 0.95fr;
    min-height: 420px;
    background-color: var(--color-primario);
    border-radius: 24px;
    overflow: hidden;
    box-shadow: 0 12px 30px rgba(23, 59, 99, 0.12);
}

/* Contenido */

.contenido-cta {
    position: relative;
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    justify-content: center;
    padding: 45px;
    background: linear-gradient(
        135deg,
        #173B63,
        #102D4D
    );
}

.icono-cta {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 65px;
    height: 65px;
    margin-bottom: 20px;
    background-color: rgba(255, 180, 119, 0.13);
    color: #FFB477;
    border-radius: 15px;
}

.etiqueta {
    margin-bottom: 13px;
    color: #FFB477;
    font-size: 11px;
    font-weight: 700;
    letter-spacing: 1.3px;
}

.contenido-cta h2 {
    margin-bottom: 20px;
    color: white;
    font-family: var(--fuente-titulos);
    font-size: clamp(27px, 3.5vw, 42px);
    font-weight: 800;
    line-height: 1.3;
}

.contenido-cta h2 span {
    display: block;
    color: #FFB477;
}

.contenido-cta p {
    margin-bottom: 27px;
    color: #D7E5F3;
    font-size: 14px;
    line-height: 1.9;
}

/* Botón */

.btn-adoptar {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    min-height: 54px;
    padding: 15px 22px;
    background-color: #FF914D;
    color: #173B63;
    border: none;
    border-radius: 10px;
    font-family: inherit;
    font-size: 13px;
    font-weight: 700;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-adoptar:hover {
    background-color: #FFB477;
    transform: translateY(-3px);
}

.btn-adoptar:focus-visible {
    outline: 2px solid white;
    outline-offset: 4px;
}

.btn-adoptar svg {
    flex-shrink: 0;
}

/* Nota gratuita */

.nota-gratuita {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-top: 19px;
    color: #D7E5F3;
    font-size: 12px;
}

.nota-gratuita svg {
    color: #8EDDB0;
    flex-shrink: 0;
}

/* Imagen */

.imagen-cta {
    position: relative;
    min-height: 100%;
    overflow: hidden;
}

.imagen-cta img {
    position: absolute;
    inset: 0;
    display: block;
    width: 100%;
    height: 100%;
    object-fit: cover;
    object-position: center;
}

/* Responsive */

@media (max-width: 900px) {
    .contenido-cta {
        padding: 35px;
    }
}

@media (max-width: 750px) {
    .adoption-cta {
        padding: 45px 0;
    }

    .banner-cta {
        grid-template-columns: 1fr;
        border-radius: 18px;
    }

    .imagen-cta {
        min-height: 280px;
        grid-row: 1;
    }

    .contenido-cta {
        padding: 30px;
    }
}

@media (max-width: 480px) {
    .contenido-cta {
        padding: 25px;
    }

    .contenido-cta h2 {
        font-size: 27px;
    }

    .imagen-cta {
        min-height: 220px;
    }

    .btn-adoptar {
        width: 100%;
        font-size: 12px;
        padding: 13px 10px;
    }
}

@media (prefers-reduced-motion: reduce) {
    .btn-adoptar {
        transition: none;
    }

    .btn-adoptar:hover {
        transform: none;
    }
}

</style>
