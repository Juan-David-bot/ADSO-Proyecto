
<script setup>
import { ref, computed, watch } from 'vue'
import { RouterLink, useRoute } from 'vue-router'

import {
    Search,
    PackageSearch,
    ChevronRight,
    SlidersHorizontal
} from 'lucide-vue-next'

import ProductCard from '../../components/products/ProductCard.vue'
import ProductFilters from '../../components/products/ProductFilters.vue'

import { productos } from '../../data/productos.js'

// Obtener la ruta actual
const route = useRoute()

// Variables del catálogo
const busqueda = ref('')
const orden = ref('destacados')
const mostrarFiltros = ref(false)
const soloOfertas = ref(false)

// Filtros iniciales
const filtros = ref({
    mascota: 'Todos',
    categorias: [],
    marcas: [],
    precioMaximo: 150000
})

// Recibir los parámetros de la URL
watch(
    () => route.query,
    (parametros) => {

        // Buscar productos desde el Header
        busqueda.value =
            typeof parametros.buscar === 'string'
                ? parametros.buscar
                : ''

        // Mostrar únicamente ofertas
        soloOfertas.value =
            parametros.ofertas === 'true'

        // Aplicar filtros recibidos desde la URL
        filtros.value = {
            mascota: ['Perros', 'Gatos'].includes(parametros.mascota)
                ? parametros.mascota
                : 'Todos',

            categorias: ['Alimentos', 'Accesorios', 'Juguetes']
                .includes(parametros.categoria)
                ? [parametros.categoria]
                : [],

            marcas: [],
            precioMaximo: 150000
        }

    },
    { immediate: true }
)

// Recibir los filtros del componente hijo
function actualizarFiltros(nuevosFiltros) {
    filtros.value = nuevosFiltros
}

// Filtrar y ordenar los productos
const productosFiltrados = computed(() => {

    const resultado = productos.filter(producto => {

        // Filtro por búsqueda
        const coincideBusqueda = producto.nombre
            .toLowerCase()
            .includes(busqueda.value.trim().toLowerCase())

        // Filtro por mascota
        const coincideMascota =
            filtros.value.mascota === 'Todos' ||
            producto.mascota === filtros.value.mascota ||
            producto.mascota === 'Ambos'

        // Filtro por categoría
        const coincideCategoria =
            filtros.value.categorias.length === 0 ||
            filtros.value.categorias.includes(producto.categoria)

        // Filtro por marca
        const coincideMarca =
            filtros.value.marcas.length === 0 ||
            filtros.value.marcas.includes(producto.marca)

        // Filtro por precio
        const coincidePrecio =
            producto.precio <= filtros.value.precioMaximo

        // Filtro por ofertas
        const coincideOferta =
            !soloOfertas.value || producto.descuento > 0

        // Comprobar todas las condiciones
        return coincideBusqueda &&
            coincideMascota &&
            coincideCategoria &&
            coincideMarca &&
            coincidePrecio &&
            coincideOferta

    })

    // Ordenar los resultados

    if (orden.value === 'menor-precio') {

        resultado.sort((a, b) => a.precio - b.precio)

    } else if (orden.value === 'mayor-precio') {

        resultado.sort((a, b) => b.precio - a.precio)

    } else if (orden.value === 'nombre') {

        resultado.sort((a, b) =>
            a.nombre.localeCompare(b.nombre)
        )

    } else {

        resultado.sort((a, b) =>
            Number(b.destacado) - Number(a.destacado)
        )

    }

    return resultado
})
</script>

<template>

    <section class="catalogo contenedor">

        <!-- Ruta de navegación -->

        <div class="breadcrumb">

            <RouterLink to="/">Inicio</RouterLink>

            <ChevronRight :size="15" />

            <span>
                {{ soloOfertas ? 'Ofertas' : 'Productos' }}
            </span>

        </div>

        <!-- Banner del catálogo -->

        <div class="catalogo-banner">

            <span class="etiqueta">
                TODO PARA ELLOS
            </span>

            <h1>
                {{ soloOfertas
                    ? 'Ofertas especiales'
                    : 'Nuestro catálogo' }}
            </h1>

            <p>
                Encuentra todo lo que tu mascota necesita
                para una vida feliz y saludable.
            </p>

        </div>

        <!-- Contenido principal -->

        <div class="catalogo-contenido">

            <!-- Panel lateral de filtros -->

            <div
                class="sidebar"
                :class="{ visible: mostrarFiltros }"
            >

                <ProductFilters
                    :filtros-actuales="filtros"
                    @filtrar="actualizarFiltros"
                />

            </div>

            <!-- Productos -->

            <div class="catalogo-productos">

                <!-- Botón de filtros para móviles -->

                <button
                    class="btn-filtros-movil"
                    type="button"
                    @click="mostrarFiltros = !mostrarFiltros"
                    :aria-expanded="mostrarFiltros"
                >

                    <SlidersHorizontal :size="19" />

                    {{ mostrarFiltros
                        ? 'Ocultar filtros'
                        : 'Mostrar filtros' }}

                </button>

                <!-- Buscador -->

                <div class="buscador">

                    <Search :size="21" />

                    <input
                        type="search"
                        placeholder="Buscar productos..."
                        v-model="busqueda"
                        aria-label="Buscar productos"
                    >

                </div>

                <!-- Resultados y ordenamiento -->

                <div class="barra-resultados">

                    <p>

                        <strong>
                            {{ productosFiltrados.length }}
                        </strong>

                        productos encontrados

                    </p>

                    <select
                        v-model="orden"
                        aria-label="Ordenar productos"
                    >

                        <option value="destacados">
                            Destacados
                        </option>

                        <option value="menor-precio">
                            Menor precio
                        </option>

                        <option value="mayor-precio">
                            Mayor precio
                        </option>

                        <option value="nombre">
                            Nombre A-Z
                        </option>

                    </select>

                </div>

                <!-- Tarjetas de productos -->

                <div
                    v-if="productosFiltrados.length"
                    class="grid-productos"
                >

                    <ProductCard
                        v-for="producto in productosFiltrados"
                        :key="producto.id"
                        :producto="producto"
                    />

                </div>

                <!-- Mensaje cuando no hay resultados -->

                <div v-else class="sin-resultados">

                    <PackageSearch :size="65" />

                    <h2>No encontramos productos</h2>

                    <p>
                        Intenta modificar tu búsqueda
                        o seleccionar otros filtros.
                    </p>

                </div>

            </div>

        </div>

    </section>

</template>

<style scoped>

/* Sección principal */

.catalogo {
    padding-top: 25px;
    padding-bottom: 70px;
}

/* Ruta de navegación */

.breadcrumb {
    display: flex;
    align-items: center;
    gap: 8px;
    color: var(--color-texto-secundario);
    font-size: 13px;
    margin-bottom: 22px;
}

.breadcrumb a:hover {
    color: var(--color-primario);
}

.breadcrumb span {
    color: var(--color-primario);
    font-weight: 600;
}

/* Banner */

.catalogo-banner {
    background: linear-gradient(
        120deg,
        #E8EFF7,
        #D7E5F3
    );
    padding: 40px;
    border-radius: 22px;
    margin-bottom: 35px;
}

.etiqueta {
    display: block;
    color: #B85B20;
    font-size: 12px;
    font-weight: 700;
    letter-spacing: 1px;
    margin-bottom: 8px;
}

.catalogo-banner h1 {
    font-size: clamp(30px, 4vw, 45px);
    color: var(--color-primario);
    margin-bottom: 10px;
}

.catalogo-banner p {
    color: var(--color-texto-secundario);
    font-size: 15px;
}

/* Distribución principal */

.catalogo-contenido {
    display: grid;
    grid-template-columns: 255px minmax(0, 1fr);
    align-items: start;
    gap: 28px;
}

/* Buscador */

.buscador {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 0 18px;
    border: 1px solid var(--color-borde);
    background-color: var(--color-blanco);
    color: var(--color-primario);
    border-radius: 12px;
}

.buscador:focus-within {
    border-color: var(--color-primario);
}

.buscador input {
    width: 100%;
    min-width: 0;
    padding: 16px 0;
    border: none;
    outline: none;
    background: transparent;
    font-size: 14px;
    color: var(--color-texto);
}

/* Barra de resultados */

.barra-resultados {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 15px;
    margin: 22px 0;
}

.barra-resultados p {
    color: var(--color-texto-secundario);
    font-size: 14px;
}

.barra-resultados strong {
    color: var(--color-primario);
}

.barra-resultados select {
    padding: 10px 14px;
    border: 1px solid var(--color-borde);
    border-radius: 8px;
    background-color: var(--color-blanco);
    color: var(--color-primario);
    font-size: 13px;
    cursor: pointer;
}

/* Distribución de productos */

.grid-productos {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 20px;
}

/* Sin resultados */

.sin-resultados {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    min-height: 350px;
    padding: 30px;
    text-align: center;
    border: 1px solid var(--color-borde);
    border-radius: 18px;
    background-color: var(--color-blanco);
    color: #94A3B8;
}

.sin-resultados h2 {
    color: var(--color-primario);
    font-size: 22px;
    margin: 20px 0 10px;
}

.sin-resultados p {
    color: var(--color-texto-secundario);
    font-size: 14px;
}

/* Filtros para móviles */

.btn-filtros-movil {
    display: none;
    align-items: center;
    justify-content: center;
    gap: 10px;
    width: 100%;
    margin-bottom: 18px;
    padding: 13px;
    border: 1px solid var(--color-primario);
    border-radius: 10px;
    background-color: var(--color-blanco);
    color: var(--color-primario);
    font-weight: 600;
    cursor: pointer;
}

/* Diseño responsive */

@media (max-width: 1200px) {

    .grid-productos {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

}

@media (max-width: 850px) {

    .catalogo-contenido {
        grid-template-columns: 1fr;
    }

    .sidebar {
        display: none;
    }

    .sidebar.visible {
        display: block;
    }

    .btn-filtros-movil {
        display: flex;
    }

}

@media (max-width: 550px) {

    .grid-productos {
        grid-template-columns: 1fr;
    }

    .catalogo-banner {
        padding: 25px;
    }

    .barra-resultados {
        flex-wrap: wrap;
    }

}

</style>
