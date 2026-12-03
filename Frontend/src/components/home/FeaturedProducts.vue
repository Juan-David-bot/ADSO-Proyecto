<script setup>
import { computed } from 'vue'
import { RouterLink } from 'vue-router'
import { ArrowRight } from 'lucide-vue-next'

import ProductCard from '../products/ProductCard.vue'
import { productos } from '../../data/productos.js'

// Obtener únicamente los productos destacados
const productosDestacados = computed(() => {
    return productos.filter(producto => producto.destacado)
})
</script>

<template>

    <section class="destacados contenedor">

        <!-- Encabezado de la sección -->

        <div class="encabezado">

            <div>

                <span class="subtitulo">
                    LOS FAVORITOS DE TODOS
                </span>

                <h2>Productos destacados</h2>

                <p>
                    Todo lo que necesitas para consentir
                    a tu mascota.
                </p>

            </div>

            <!-- Acceso al catálogo de productos -->

            <RouterLink
                to="/productos"
                class="btn-ver-todos"
            >

                Ver todos los productos

                <ArrowRight :size="18" />

            </RouterLink>

        </div>

        <!-- Tarjetas de productos destacados -->

        <div class="grid-productos">

            <ProductCard
                v-for="producto in productosDestacados"
                :key="producto.id"
                :producto="producto"
            />

        </div>

    </section>

</template>

<style scoped>

/* Sección principal */

.destacados {
    padding: 35px 0 70px;
}

/* Encabezado */

.encabezado {
    display: flex;
    justify-content: space-between;
    align-items: flex-end;
    gap: 20px;
    margin-bottom: 30px;
}

.subtitulo {
    display: block;
    color: #C65F20;
    font-size: 12px;
    font-weight: 700;
    letter-spacing: 1px;
    margin-bottom: 8px;
}

.encabezado h2 {
    color: var(--color-primario);
    font-size: clamp(27px, 3vw, 38px);
    margin-bottom: 8px;
}

.encabezado p {
    color: var(--color-texto-secundario);
    font-size: 15px;
}

/* Enlace para ver todos los productos */

.btn-ver-todos {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 12px 0;
    border: none;
    background: transparent;
    color: var(--color-primario);
    font-size: 14px;
    font-weight: 600;
    text-decoration: none;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-ver-todos:hover {
    color: #C65F20;
}

/* Distribución de las tarjetas */

.grid-productos {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 22px;
}

/* Diseño responsive para tablets */

@media (max-width: 1100px) {

    .grid-productos {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

}

/* Diseño responsive para celulares */

@media (max-width: 600px) {

    .encabezado {
        flex-direction: column;
        align-items: flex-start;
    }

    .grid-productos {
        grid-template-columns: 1fr;
    }

}

</style>
