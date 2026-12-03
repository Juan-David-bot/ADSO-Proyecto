
<script setup>
import { computed } from 'vue'

import {
    RouterLink,
    useRoute,
    useRouter
} from 'vue-router'

import {
    ChevronRight,
    ArrowLeft,
    PawPrint,
    SearchX
} from 'lucide-vue-next'

import AdoptionPetDetail from '../../components/adoption/AdoptionPetDetail.vue'
import AdoptionRequirements from '../../components/adoption/AdoptionRequirements.vue'

import { mascotasAdopcion } from '../../data/mascotasAdopcion.js'

const route = useRoute()
const router = useRouter()

// Recuperar mascota seleccionada
const mascota = computed(() => {

    return mascotasAdopcion.find(
        item => String(item.id) === route.params.id
    ) || null

})

// Regresar al catálogo
function volverAdopciones() {

    router.push({
        name: 'adopciones'
    })

}

// Consultar requisitos
function verRequisitos() {

    const seccion = document.getElementById(
        'requisitos-adopcion'
    )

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

// Acceder al formulario de adopción
function solicitarAdopcion(idMascota) {

    if (
        !mascota.value ||
        mascota.value.id !== idMascota ||
        mascota.value.estado !== 'Disponible'
    ) {
        return
    }

    router.push({

        name: 'solicitar-adopcion',

        params: {
            id: idMascota
        }

    })

}
</script>

<template>

    <div class="adoption-detail-view">

        <div class="contenedor">

            <!-- Ruta de navegación -->

            <nav
                class="breadcrumb"
                aria-label="Ruta de navegación"
            >

                <RouterLink to="/">
                    Inicio
                </RouterLink>

                <ChevronRight :size="15" />

                <RouterLink to="/adopciones">
                    Adopciones
                </RouterLink>

                <ChevronRight :size="15" />

                <span>
                    {{ mascota?.nombre
                        || 'Mascota no encontrada' }}
                </span>

            </nav>

            <!-- Volver -->

            <button
                type="button"
                class="btn-volver"
                @click="volverAdopciones"
            >

                <ArrowLeft :size="19" />

                Volver a Adopciones

            </button>

            <!-- Información de la mascota -->

            <AdoptionPetDetail
                v-if="mascota"
                :mascota="mascota"
                @solicitar-adopcion="solicitarAdopcion"
                @ver-requisitos="verRequisitos"
            />

            <!-- Mascota no encontrada -->

            <div
                v-else
                class="estado-no-encontrado"
            >

                <div class="icono-vacio">

                    <SearchX
                        :size="65"
                        :stroke-width="1.5"
                    />

                </div>

                <h1>Mascota no encontrada</h1>

                <p>
                    No encontramos la mascota que estás
                    buscando. Es posible que el identificador
                    sea incorrecto.
                </p>

                <RouterLink
                    to="/adopciones"
                    class="btn-principal"
                >

                    <PawPrint :size="21" />

                    Explorar mascotas

                </RouterLink>

            </div>

        </div>

        <!-- Requisitos de adopción -->

        <AdoptionRequirements v-if="mascota" />

    </div>

</template>

<style scoped>

.adoption-detail-view {
    min-height: 70vh;
    background-color: #F8FAFC;
}

.adoption-detail-view > .contenedor {
    padding-bottom: 55px;
}

/* Ruta de navegación */

.breadcrumb {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 8px;
    padding: 25px 0;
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

/* Volver */

.btn-volver {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    padding: 0;
    margin-bottom: 25px;
    background-color: transparent;
    color: var(--color-primario);
    border: none;
    font-family: inherit;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
}

.btn-volver:hover {
    color: #D97732;
}

/* Estado no encontrado */

.estado-no-encontrado {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 20px;
    min-height: 450px;
    padding: 40px 20px;
    background-color: white;
    border: 1px solid var(--color-borde);
    border-radius: 18px;
    text-align: center;
}

.icono-vacio {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 125px;
    height: 125px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 50%;
}

.estado-no-encontrado h1 {
    color: var(--color-primario);
    font-size: 28px;
}

.estado-no-encontrado p {
    max-width: 430px;
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.8;
}

/* Botón principal */

.btn-principal {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 9px;
    padding: 15px 23px;
    background-color: var(--color-primario);
    color: white;
    border: none;
    border-radius: 10px;
    font-family: inherit;
    font-size: 13px;
    font-weight: 600;
    text-decoration: none;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-principal:hover {
    background-color: #102D4D;
}

/* Responsive */

@media (max-width: 600px) {

    .adoption-detail-view > .contenedor {
        padding-bottom: 35px;
    }

    .estado-no-encontrado h1 {
        font-size: 23px;
    }

}

</style>
