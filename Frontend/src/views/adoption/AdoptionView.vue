
<script setup>
import { RouterLink, useRouter } from 'vue-router'

import { ChevronRight } from 'lucide-vue-next'

// Componentes de adopción
import AdoptionHero from '../../components/adoption/AdoptionHero.vue'
import AdoptionBenefits from '../../components/adoption/AdoptionBenefits.vue'
import AdoptionGrid from '../../components/adoption/AdoptionGrid.vue'
import AdoptionSteps from '../../components/adoption/AdoptionSteps.vue'
import AdoptionRequirements from '../../components/adoption/AdoptionRequirements.vue'
import AdoptionCTA from '../../components/adoption/AdoptionCTA.vue'

import { mascotasAdopcion } from '../../data/mascotasAdopcion.js'

const router = useRouter()

// Desplazamiento hacia una sección
function irSeccion(id) {

    const seccion = document.getElementById(id)

    if (seccion) {

        const reducirMovimiento = window.matchMedia(
            '(prefers-reduced-motion: reduce)'
        ).matches

        seccion.scrollIntoView({
            behavior: reducirMovimiento
                ? 'instant'
                : 'smooth',

            block: 'start'
        })

    }

}

// Ver catálogo
function verMascotas() {

    irSeccion('mascotas-adopcion')

}

// Ver proceso de adopción
function verProceso() {

    irSeccion('proceso-adopcion')

}

// Navegar al detalle de la mascota
function verDetalle(idMascota) {

    const mascota = mascotasAdopcion.find(
        item => item.id === Number(idMascota)
    )

    if (!mascota) {
        return
    }

    router.push({
        name: 'detalle-adopcion',

        params: {
            id: mascota.id
        }
    })

}
</script>

<template>

    <div class="adoption-view">

        <!-- Ruta de navegación -->

        <div class="contenedor">

            <nav
                class="breadcrumb"
                aria-label="Ruta de navegación"
            >

                <RouterLink to="/">

                    Inicio

                </RouterLink>

                <ChevronRight :size="15" />

                <span>Adopciones</span>

            </nav>

        </div>

        <!-- Banner principal -->

        <AdoptionHero
            @ver-mascotas="verMascotas"
            @ver-proceso="verProceso"
        />

        <!-- Beneficios -->

        <AdoptionBenefits />

        <!-- Catálogo -->

        <AdoptionGrid
            @ver-detalle="verDetalle"
        />

        <!-- Proceso de adopción -->

        <AdoptionSteps
            @ver-mascotas="verMascotas"
        />

        <!-- Requisitos -->

        <AdoptionRequirements />

        <!-- Banner final -->

        <AdoptionCTA
            @ver-mascotas="verMascotas"
        />

    </div>

</template>

<style scoped>

.adoption-view {
    min-height: 60vh;
    background-color: var(--color-blanco);
}

/* Ruta de navegación */

.breadcrumb {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 20px 0;
    color: var(--color-texto-secundario);
    font-size: 13px;
}

.breadcrumb a {
    color: var(--color-texto-secundario);
    text-decoration: none;
}

.breadcrumb a:hover {
    color: var(--color-primario);
}

.breadcrumb span {
    color: var(--color-primario);
    font-weight: 600;
}

</style>
