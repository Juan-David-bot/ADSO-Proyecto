
<script setup>
import { ref, computed } from 'vue'

import {
    Heart,
    PawPrint,
    SearchX,
    RotateCcw,
    Info
} from 'lucide-vue-next'

import AdoptionFilters from './AdoptionFilters.vue'
import AdoptionCard from './AdoptionCard.vue'

import { mascotasAdopcion } from '../../data/mascotasAdopcion.js'

// Eventos hacia la vista principal
const emit = defineEmits(['ver-detalle'])

// Valores iniciales de los filtros
function filtrosIniciales() {
    return {
        busqueda: '',
        especie: 'Todas',
        edad: 'Todas',
        sexo: 'Todos',
        tamano: 'Todos'
    }
}

const filtros = ref(filtrosIniciales())

// Mascotas disponibles
const mascotasDisponibles = computed(() => {
    return mascotasAdopcion.filter(
        mascota => mascota.estado === 'Disponible'
    )
})

// Normalizar texto para facilitar búsquedas
function normalizarTexto(texto) {
    return String(texto || '')
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .toLowerCase()
        .trim()
}

// Comprobar el rango de edad
function coincideEdad(mascota, edad) {
    if (edad === 'Todas') {
        return true
    }

    if (edad === 'Cachorro') {
        return mascota.edadMeses < 12
    }

    if (edad === 'Adulto') {
        return mascota.edadMeses >= 12
            && mascota.edadMeses < 84
    }

    if (edad === 'Mayor') {
        return mascota.edadMeses >= 84
    }

    return false
}

// Aplicar filtros
const mascotasFiltradas = computed(() => {

    const datos = filtros.value
    const texto = normalizarTexto(datos.busqueda)

    return mascotasDisponibles.value.filter(mascota => {

        const coincideBusqueda =
            normalizarTexto(mascota.nombre).includes(texto)

        const coincideEspecie =
            datos.especie === 'Todas'
            || mascota.especie === datos.especie

        const coincideSexo =
            datos.sexo === 'Todos'
            || mascota.sexo === datos.sexo

        const coincideTamano =
            datos.tamano === 'Todos'
            || mascota.tamano === datos.tamano

        return (
            coincideBusqueda
            && coincideEspecie
            && coincideSexo
            && coincideTamano
            && coincideEdad(mascota, datos.edad)
        )

    })

})

// Limpiar filtros
function limpiarFiltros() {
    filtros.value = filtrosIniciales()
}

// Enviar mascota seleccionada
function verDetalle(idMascota) {
    emit('ver-detalle', idMascota)
}
</script>

<template>
    <section
        id="mascotas-adopcion"
        class="adoption-grid"
    >

        <div class="contenedor">

            <!-- Encabezado -->

            <div class="encabezado-seccion">

                <span class="etiqueta">

                    <Heart :size="17" />

                    ENCUENTRA A TU COMPAÑERO

                </span>

                <h2>Ellos esperan por ti</h2>

                <p>

                    Cada mascota tiene una historia y merece
                    una segunda oportunidad. Conoce a nuestros
                    amigos que están esperando un hogar.

                </p>

            </div>

            <!-- Filtros -->

            <AdoptionFilters
                v-model="filtros"
                :cantidad="mascotasFiltradas.length"
            />

            <!-- Catálogo -->

            <div
                v-if="mascotasFiltradas.length"
                class="grid-mascotas"
            >

                <AdoptionCard
                    v-for="mascota in mascotasFiltradas"
                    :key="mascota.id"
                    :mascota="mascota"
                    @ver-detalle="verDetalle"
                />

            </div>

            <!-- Sin resultados -->

            <div v-else class="estado-vacio">

                <div class="icono-vacio">

                    <SearchX
                        :size="55"
                        :stroke-width="1.5"
                    />

                </div>

                <h3>

                    {{ mascotasDisponibles.length
                        ? 'No encontramos mascotas'
                        : 'No hay mascotas disponibles' }}

                </h3>

                <p>

                    {{ mascotasDisponibles.length
                        ? 'Intenta modificar los filtros para encontrar a tu nuevo compañero.'
                        : 'Próximamente podrán incorporarse nuevas mascotas al programa de adopción.' }}

                </p>

                <button
                    v-if="mascotasDisponibles.length"
                    type="button"
                    class="btn-limpiar"
                    @click="limpiarFiltros"
                >

                    <RotateCcw :size="19" />

                    Ver todas las mascotas

                </button>

            </div>

            <!-- Información -->

            <div class="aviso-adopcion">

                <PawPrint
                    :size="30"
                    class="icono-aviso"
                />

                <div>

                    <h3>

                        Un hogar para toda la vida

                    </h3>

                    <p>

                        Todas nuestras adopciones son gratuitas.
                        Recuerda que adoptar implica un compromiso
                        con la alimentación, la salud y el bienestar
                        de tu nuevo compañero.

                    </p>

                </div>

            </div>

            <!-- Aviso de demostración -->

            <div class="aviso-demo">

                <Info :size="18" />

                <p>

                    Las mascotas y sus historias son ejemplos
                    de demostración. El catálogo real estará
                    disponible cuando conectemos el servidor.

                </p>

            </div>

        </div>

    </section>
</template>

<style scoped>

/* Sección principal */

.adoption-grid {
    padding: 75px 0;
    background-color: #F8FAFC;
    scroll-margin-top: 130px;
}

/* Encabezado */

.encabezado-seccion {
    max-width: 720px;
    margin: 0 auto 35px;
    text-align: center;
}

.etiqueta {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 16px;
    color: #B85B20;
    font-size: 12px;
    font-weight: 700;
    letter-spacing: 1px;
}

.encabezado-seccion h2 {
    margin-bottom: 17px;
    color: var(--color-primario);
    font-family: var(--fuente-titulos);
    font-size: clamp(30px, 4vw, 43px);
    font-weight: 800;
}

.encabezado-seccion p {
    color: var(--color-texto-secundario);
    font-size: 15px;
    line-height: 1.8;
}

/* Catálogo */

.grid-mascotas {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    align-items: stretch;
    gap: 25px;
    margin-top: 30px;
}

/* Estado vacío */

.estado-vacio {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 17px;
    min-height: 350px;
    padding: 35px 20px;
    margin-top: 25px;
    background-color: white;
    border: 1px solid var(--color-borde);
    border-radius: 15px;
    text-align: center;
}

.icono-vacio {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 105px;
    height: 105px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 50%;
}

.estado-vacio h3 {
    color: var(--color-primario);
    font-size: 23px;
}

.estado-vacio p {
    max-width: 420px;
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.8;
}

.btn-limpiar {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    padding: 14px 22px;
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

.btn-limpiar:hover {
    background-color: #102D4D;
}

/* Adopción responsable */

.aviso-adopcion {
    display: flex;
    align-items: center;
    gap: 20px;
    padding: 25px;
    margin-top: 35px;
    background-color: #E8F7EF;
    border: 1px solid #C5E8D4;
    border-radius: 13px;
    color: #21865C;
}

.icono-aviso {
    flex-shrink: 0;
}

.aviso-adopcion h3 {
    margin-bottom: 9px;
    font-size: 17px;
}

.aviso-adopcion p {
    font-size: 13px;
    line-height: 1.8;
}

/* Aviso de demostración */

.aviso-demo {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    padding: 15px;
    margin-top: 18px;
    color: var(--color-texto-secundario);
}

.aviso-demo svg {
    flex-shrink: 0;
}

.aviso-demo p {
    font-size: 11px;
    line-height: 1.8;
}

/* Responsive */

@media (max-width: 1050px) {
    .grid-mascotas {
        grid-template-columns: repeat(2, minmax(0, 1fr));
        gap: 20px;
    }
}

@media (max-width: 650px) {
    .adoption-grid {
        padding: 45px 0;
    }

    .grid-mascotas {
        grid-template-columns: 1fr;
        gap: 20px;
    }

    .encabezado-seccion {
        margin-bottom: 25px;
    }

    .encabezado-seccion p {
        font-size: 13px;
    }

    .aviso-adopcion {
        align-items: flex-start;
        gap: 13px;
        padding: 18px;
    }

    .aviso-adopcion h3 {
        font-size: 15px;
    }

    .aviso-adopcion p {
        font-size: 12px;
    }
}

</style>
