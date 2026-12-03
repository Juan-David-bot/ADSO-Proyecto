
<script setup>
import {
    Stethoscope,
    CircleCheck,
    CalendarDays,
    ArrowRight
} from 'lucide-vue-next'

import { useRouter } from 'vue-router'

const router = useRouter()

const servicios = [
    'Consultas veterinarias',
    'Vacunación y desparasitación',
    'Controles de salud',
    'Orientación telefónica gratuita'
]

const imagenVeterinaria = refImagen()

function refImagen() {
    const imagenes = import.meta.glob(
        '../../assets/img/banners/veterinaria.png',
        { eager: true, query: '?url', import: 'default' }
    )

    return imagenes[
        '../../assets/img/banners/veterinaria.png'
    ] || null
}

// Navegar a la página de veterinaria
function agendarCita() {

    router.push('/veterinaria')

}
</script>

<template>

    <section class="veterinaria contenedor">

        <div class="veterinaria-content">

            <!-- Imagen veterinaria -->

            <div class="veterinaria-imagen">

                <img
                    v-if="imagenVeterinaria"
                    :src="imagenVeterinaria"
                    alt="Atención veterinaria para mascotas"
                >

                <Stethoscope
                    v-else
                    :size="110"
                />

            </div>

            <!-- Información de los servicios -->

            <div class="veterinaria-info">

                <span class="etiqueta">

                    <Stethoscope :size="17" />

                    SALUD Y BIENESTAR ANIMAL

                </span>

                <h2>
                    Su salud,
                    <span>nuestra prioridad.</span>
                </h2>

                <p class="descripcion">
                    Cuidamos a quienes hacen tus días más felices.
                    Encuentra servicios veterinarios pensados
                    para el bienestar de tu mascota.
                </p>

                <!-- Lista de servicios -->

                <ul class="servicios">

                    <li
                        v-for="servicio in servicios"
                        :key="servicio"
                    >

                        <CircleCheck :size="21" />

                        <span>{{ servicio }}</span>

                    </li>

                </ul>

                <!-- Botón de agendamiento -->

                <button
                    class="btn-cita"
                    type="button"
                    @click="agendarCita"
                >

                    <CalendarDays :size="20" />

                    Agendar una cita

                    <ArrowRight :size="18" />

                </button>

            </div>

        </div>

    </section>

</template>

<style scoped>

/* Sección principal */

.veterinaria {
    padding: 70px 0;
}

.veterinaria-content {
    display: grid;
    grid-template-columns: 1fr 1fr;
    background-color: var(--color-blanco);
    border: 1px solid var(--color-borde);
    border-radius: 24px;
    overflow: hidden;
    box-shadow: var(--sombra);
}

/* Imagen */

.veterinaria-imagen {
    min-height: 450px;
    display: flex;
    align-items: center;
    justify-content: center;
    background-color: #E3ECF6;
    color: var(--color-primario);
}

.veterinaria-imagen img {
    width: 100%;
    height: 100%;
    object-fit: cover;
}

/* Información */

.veterinaria-info {
    padding: 50px;
}

.etiqueta {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    padding: 8px 15px;
    border-radius: 30px;
    background-color: #FFF0E5;
    color: #B85B20;
    font-size: 12px;
    font-weight: 700;
    letter-spacing: 0.5px;
    margin-bottom: 20px;
}

.veterinaria-info h2 {
    font-size: clamp(30px, 3.5vw, 45px);
    line-height: 1.2;
    color: var(--color-primario);
    margin-bottom: 20px;
}

.veterinaria-info h2 span {
    display: block;
    color: #D97732;
}

.descripcion {
    font-size: 15px;
    color: var(--color-texto-secundario);
    line-height: 1.8;
    margin-bottom: 25px;
}

/* Servicios */

.servicios {
    display: flex;
    flex-direction: column;
    gap: 16px;
    margin-bottom: 30px;
}

.servicios li {
    display: flex;
    align-items: center;
    gap: 12px;
    font-size: 15px;
    font-weight: 500;
    color: var(--color-primario);
}

.servicios li svg {
    color: #348866;
    flex-shrink: 0;
}

/* Botón */

.btn-cita {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 12px;
    padding: 15px 24px;
    border: none;
    border-radius: 10px;
    background-color: var(--color-primario);
    color: var(--color-blanco);
    font-size: 14px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-cita:hover {
    background-color: #102D4D;
    transform: translateY(-3px);
}

/* Diseño responsive */

@media (max-width: 900px) {

    .veterinaria-info {
        padding: 35px;
    }

}

@media (max-width: 768px) {

    .veterinaria-content {
        grid-template-columns: 1fr;
    }

    .veterinaria-imagen {
        min-height: 280px;
        max-height: 350px;
    }

    .veterinaria-info {
        padding: 30px 25px;
    }

    .veterinaria {
        padding: 40px 0;
    }

    .btn-cita {
        width: 100%;
    }

}

</style>
