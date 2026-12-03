
<script setup>
import { computed } from 'vue'

import {
    Dog,
    Cat,
    PawPrint,
    CalendarDays,
    Ruler,
    HeartHandshake,
    ArrowRight,
    CircleCheck,
    Clock,
    ShieldCheck
} from 'lucide-vue-next'

const props = defineProps({
    mascota: {
        type: Object,
        required: true
    }
})

const emit = defineEmits(['ver-detalle'])

// Icono de la especie
const iconoEspecie = computed(() => {
    if (props.mascota.especie === 'Perro') {
        return Dog
    }

    if (props.mascota.especie === 'Gato') {
        return Cat
    }

    return PawPrint
})

// Mostrar la edad en años y meses
const edadFormateada = computed(() => {
    const meses = props.mascota.edadMeses

    if (meses < 12) {
        return `${meses} ${meses === 1 ? 'mes' : 'meses'}`
    }

    const anios = Math.floor(meses / 12)
    const restantes = meses % 12

    let resultado =
        `${anios} ${anios === 1 ? 'año' : 'años'}`

    if (restantes > 0) {
        resultado +=
            ` y ${restantes} ${restantes === 1 ? 'mes' : 'meses'}`
    }

    return resultado
})

// Estado de disponibilidad
const disponible = computed(() => {
    return props.mascota.estado === 'Disponible'
})

// Consultar detalle de la mascota
function verDetalle() {
    emit('ver-detalle', props.mascota.id)
}
</script>

<template>
    <article class="tarjeta-adopcion">

        <!-- Imagen -->

        <div class="imagen-contenedor">

            <img
                :src="mascota.imagen"
                :alt="`Fotografía de demostración de ${mascota.nombre}`"
                loading="lazy"
                class="imagen-mascota"
            >

            <span
                class="estado-mascota"
                :class="{
                    disponible,
                    'no-disponible': !disponible
                }"
            >

                <CircleCheck
                    v-if="disponible"
                    :size="15"
                />

                <Clock
                    v-else
                    :size="15"
                />

                {{ mascota.estado }}

            </span>

            <span class="etiqueta-especie">

                <component
                    :is="iconoEspecie"
                    :size="18"
                />

                {{ mascota.especie }}

            </span>

        </div>

        <!-- Información -->

        <div class="contenido-tarjeta">

            <div class="identificacion">

                <h3>{{ mascota.nombre }}</h3>

                <p>{{ mascota.raza }}</p>

            </div>

            <!-- Características -->

            <div class="caracteristicas">

                <div class="caracteristica">

                    <CalendarDays :size="19" />

                    <span>Edad</span>

                    <strong>{{ edadFormateada }}</strong>

                </div>

                <div class="caracteristica">

                    <PawPrint :size="19" />

                    <span>Sexo</span>

                    <strong>{{ mascota.sexo }}</strong>

                </div>

                <div class="caracteristica">

                    <Ruler :size="19" />

                    <span>Tamaño</span>

                    <strong>{{ mascota.tamano }}</strong>

                </div>

            </div>

            <!-- Personalidad -->

            <div class="personalidades">

                <span
                    v-for="personalidad in mascota.personalidad"
                    :key="personalidad"
                    class="personalidad"
                >

                    {{ personalidad }}

                </span>

            </div>

            <!-- Descripción -->

            <p class="descripcion-mascota">

                {{ mascota.descripcion }}

            </p>

            <!-- Información veterinaria -->

            <div class="informacion-salud">

                <ShieldCheck :size="19" />

                <div>

                    <span v-if="mascota.vacunado">
                        Vacunado
                    </span>

                    <span v-if="mascota.desparasitado">
                        Desparasitado
                    </span>

                    <span v-if="mascota.esterilizado">
                        Esterilizado
                    </span>

                    <span
                        v-if="!mascota.vacunado
                            && !mascota.desparasitado
                            && !mascota.esterilizado"
                    >
                        Consulta su información veterinaria
                    </span>

                </div>

            </div>

            <!-- Adopción gratuita -->

            <div class="pie-tarjeta">

                <div class="adopcion-gratuita">

                    <HeartHandshake :size="25" />

                    <div>

                        <strong>Adopción gratuita</strong>

                        <span>Sin costos de adopción</span>

                    </div>

                </div>

                <button
                    type="button"
                    class="btn-detalle"
                    @click="verDetalle"
                >

                    Conocer a {{ mascota.nombre }}

                    <ArrowRight :size="19" />

                </button>

            </div>

        </div>

    </article>
</template>

<style scoped>

/* Tarjeta principal */

.tarjeta-adopcion {
    display: flex;
    flex-direction: column;
    height: 100%;
    background-color: white;
    border: 1px solid var(--color-borde);
    border-radius: 17px;
    overflow: hidden;
    transition: var(--transicion);
}

.tarjeta-adopcion:hover {
    transform: translateY(-5px);
    box-shadow: 0 12px 30px rgba(23, 59, 99, 0.11);
}

/* Imagen */

.imagen-contenedor {
    position: relative;
    height: 290px;
    background-color: #E8EFF7;
    overflow: hidden;
}

.imagen-mascota {
    display: block;
    width: 100%;
    height: 100%;
    object-fit: cover;
    object-position: center 32%;
    transition: transform 0.4s ease;
}

.tarjeta-adopcion:hover .imagen-mascota {
    transform: scale(1.04);
}

/* Estado */

.estado-mascota {
    position: absolute;
    top: 15px;
    right: 15px;
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 8px 11px;
    border-radius: 20px;
    font-size: 11px;
    font-weight: 700;
    box-shadow: 0 3px 10px rgba(0, 0, 0, 0.08);
}

.estado-mascota.disponible {
    background-color: #E8F7EF;
    color: #21865C;
}

.estado-mascota.no-disponible {
    background-color: #FFF3E8;
    color: #B85B20;
}

/* Especie */

.etiqueta-especie {
    position: absolute;
    bottom: 15px;
    left: 15px;
    display: inline-flex;
    align-items: center;
    gap: 7px;
    padding: 8px 12px;
    background-color: rgba(255, 255, 255, 0.95);
    color: var(--color-primario);
    border-radius: 8px;
    font-size: 12px;
    font-weight: 700;
}

/* Contenido */

.contenido-tarjeta {
    display: flex;
    flex-direction: column;
    flex: 1;
    gap: 18px;
    padding: 23px;
}

.identificacion h3 {
    margin-bottom: 6px;
    color: var(--color-primario);
    font-family: var(--fuente-titulos);
    font-size: 27px;
    font-weight: 800;
}

.identificacion p {
    color: var(--color-texto-secundario);
    font-size: 13px;
}

/* Características */

.caracteristicas {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 8px;
}

.caracteristica {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 7px;
    min-width: 0;
    padding: 13px 5px;
    background-color: #F4F7FB;
    border-radius: 9px;
    color: var(--color-primario);
    text-align: center;
}

.caracteristica span {
    color: var(--color-texto-secundario);
    font-size: 10px;
}

.caracteristica strong {
    font-size: 11px;
    font-weight: 700;
    line-height: 1.5;
}

/* Personalidades */

.personalidades {
    display: flex;
    flex-wrap: wrap;
    gap: 7px;
}

.personalidad {
    padding: 7px 11px;
    background-color: #FFF3E8;
    color: #B85B20;
    border-radius: 20px;
    font-size: 11px;
    font-weight: 600;
}

/* Descripción */

.descripcion-mascota {
    color: var(--color-texto-secundario);
    font-size: 13px;
    line-height: 1.8;
}

/* Salud */

.informacion-salud {
    display: flex;
    align-items: flex-start;
    gap: 8px;
    color: #21865C;
}

.informacion-salud svg {
    flex-shrink: 0;
}

.informacion-salud div {
    display: flex;
    flex-wrap: wrap;
    gap: 5px 10px;
}

.informacion-salud span {
    font-size: 10px;
    font-weight: 600;
    line-height: 1.8;
}

/* Adopción gratuita */

.pie-tarjeta {
    display: flex;
    flex-direction: column;
    gap: 17px;
    padding-top: 18px;
    margin-top: auto;
    border-top: 1px solid var(--color-borde);
}

.adopcion-gratuita {
    display: flex;
    align-items: center;
    gap: 11px;
    color: #21865C;
}

.adopcion-gratuita div {
    display: flex;
    flex-direction: column;
    gap: 5px;
}

.adopcion-gratuita strong {
    font-size: 15px;
    font-weight: 700;
}

.adopcion-gratuita span {
    color: var(--color-texto-secundario);
    font-size: 11px;
}

/* Botón */

.btn-detalle {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    width: 100%;
    min-height: 48px;
    padding: 14px;
    background-color: var(--color-primario);
    color: white;
    border: none;
    border-radius: 9px;
    font-family: inherit;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-detalle:hover {
    background-color: #102D4D;
}

.btn-detalle:focus-visible {
    outline: 2px solid var(--color-primario);
    outline-offset: 3px;
}

/* Responsive */

@media (max-width: 1000px) {
    .imagen-contenedor {
        height: 260px;
    }
}

@media (max-width: 600px) {
    .imagen-contenedor {
        height: 280px;
    }

    .contenido-tarjeta {
        padding: 20px;
    }

    .identificacion h3 {
        font-size: 24px;
    }
}

@media (prefers-reduced-motion: reduce) {
    .tarjeta-adopcion,
    .imagen-mascota,
    .btn-detalle {
        transition: none;
    }

    .tarjeta-adopcion:hover,
    .tarjeta-adopcion:hover .imagen-mascota {
        transform: none;
    }
}

</style>
