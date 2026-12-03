<script setup>
import { reactive, watch } from 'vue'
import { SlidersHorizontal, RotateCcw } from 'lucide-vue-next'

const emit = defineEmits(['filtrar'])

const props = defineProps({
    filtrosActuales: {
        type: Object,
        required: true
    }
})

const mascotas = ['Todos', 'Perros', 'Gatos']

const categorias = [
    'Alimentos',
    'Accesorios',
    'Juguetes'
]

const marcas = ['PetZone']

const filtros = reactive({
    mascota: 'Todos',
    categorias: [],
    marcas: [],
    precioMaximo: 150000
})

// Sincronizar los filtros recibidos
watch(
    () => props.filtrosActuales,
    (nuevosFiltros) => {

        filtros.mascota = nuevosFiltros.mascota
        filtros.categorias = [...nuevosFiltros.categorias]
        filtros.marcas = [...nuevosFiltros.marcas]
        filtros.precioMaximo = nuevosFiltros.precioMaximo

    },
    { immediate: true, deep: true }
)

// Enviar los filtros seleccionados
function aplicarFiltros() {
    emit('filtrar', {
        mascota: filtros.mascota,
        categorias: [...filtros.categorias],
        marcas: [...filtros.marcas],
        precioMaximo: filtros.precioMaximo
    })
}

// Restablecer los filtros
function limpiarFiltros() {

    filtros.mascota = 'Todos'
    filtros.categorias = []
    filtros.marcas = []
    filtros.precioMaximo = 150000

    aplicarFiltros()
}

function formatearPrecio(precio) {
    return new Intl.NumberFormat('es-CO', {
        style: 'currency',
        currency: 'COP',
        maximumFractionDigits: 0
    }).format(precio)
}
</script>



<template>

    <aside class="panel-filtros">

        <div class="encabezado-filtros">

            <SlidersHorizontal :size="22" />

            <h2>Filtros</h2>

        </div>

        <!-- Filtro por mascota -->

        <div class="grupo-filtro">

            <h3>Mascotas</h3>

            <label
                v-for="mascota in mascotas"
                :key="mascota"
                class="opcion"
            >

                <input
                    type="radio"
                    name="mascota"
                    :value="mascota"
                    v-model="filtros.mascota"
                    @change="aplicarFiltros"
                >

                {{ mascota }}

            </label>

        </div>

        <!-- Filtro por categorías -->

        <div class="grupo-filtro">

            <h3>Categorías</h3>

            <label
                v-for="categoria in categorias"
                :key="categoria"
                class="opcion"
            >

                <input
                    type="checkbox"
                    :value="categoria"
                    v-model="filtros.categorias"
                    @change="aplicarFiltros"
                >

                {{ categoria }}

            </label>

        </div>

        <!-- Filtro por precio -->

        <div class="grupo-filtro">

            <h3>Precio máximo</h3>

            <div class="valor-precio">

                {{ formatearPrecio(filtros.precioMaximo) }}

            </div>

            <input
                type="range"
                min="0"
                max="150000"
                step="5000"
                v-model.number="filtros.precioMaximo"
                @input="aplicarFiltros"
                aria-label="Precio máximo"
                class="rango-precio"
            >

            <div class="limites-precio">

                <span>$0</span>

                <span>$150.000</span>

            </div>

        </div>

        <!-- Filtro por marcas -->

        <div class="grupo-filtro">

            <h3>Marcas</h3>

            <label
                v-for="marca in marcas"
                :key="marca"
                class="opcion"
            >

                <input
                    type="checkbox"
                    :value="marca"
                    v-model="filtros.marcas"
                    @change="aplicarFiltros"
                >

                {{ marca }}

            </label>

        </div>

        <!-- Limpiar filtros -->

        <button
            type="button"
            class="btn-limpiar"
            @click="limpiarFiltros"
        >

            <RotateCcw :size="17" />

            Limpiar filtros

        </button>

    </aside>

</template>

<style scoped>

.panel-filtros {
    background-color: var(--color-blanco);
    border: 1px solid var(--color-borde);
    border-radius: 18px;
    padding: 24px;
}

.encabezado-filtros {
    display: flex;
    align-items: center;
    gap: 12px;
    color: var(--color-primario);
    padding-bottom: 20px;
    border-bottom: 1px solid var(--color-borde);
}

.encabezado-filtros h2 {
    font-size: 20px;
    font-weight: 700;
}

/* Grupos de filtros */

.grupo-filtro {
    display: flex;
    flex-direction: column;
    gap: 13px;
    padding: 23px 0;
    border-bottom: 1px solid var(--color-borde);
}

.grupo-filtro h3 {
    color: var(--color-primario);
    font-size: 15px;
    font-weight: 600;
    margin-bottom: 4px;
}

.opcion {
    display: flex;
    align-items: center;
    gap: 10px;
    color: var(--color-texto-secundario);
    font-size: 14px;
    cursor: pointer;
}

.opcion input {
    width: 17px;
    height: 17px;
    accent-color: var(--color-primario);
    cursor: pointer;
}

.opcion:hover {
    color: var(--color-primario);
}

/* Filtro de precio */

.valor-precio {
    color: var(--color-primario);
    font-size: 20px;
    font-weight: 700;
}

.rango-precio {
    width: 100%;
    accent-color: var(--color-primario);
    cursor: pointer;
}

.limites-precio {
    display: flex;
    justify-content: space-between;
    color: var(--color-texto-secundario);
    font-size: 11px;
}

/* Botón limpiar */

.btn-limpiar {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 9px;
    width: 100%;
    margin-top: 24px;
    padding: 12px;
    border: 1px solid var(--color-primario);
    border-radius: 10px;
    background-color: transparent;
    color: var(--color-primario);
    font-size: 13px;
    font-weight: 600;
    transition: var(--transicion);
}

.btn-limpiar:hover {
    background-color: var(--color-primario);
    color: var(--color-blanco);
}

</style>
