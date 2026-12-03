<script setup>
import {
    ShoppingCart,
    Heart,
    Star,
    Package
} from 'lucide-vue-next'

import { ref } from 'vue'
import { RouterLink } from 'vue-router'

// Recibir la información del producto
defineProps({
    producto: {
        type: Object,
        required: true
    }
})

// Estado temporal de favoritos
const favorito = ref(false)

// Formatear precios en pesos colombianos
const formatearPrecio = (precio) => {
    return new Intl.NumberFormat('es-CO', {
        style: 'currency',
        currency: 'COP',
        maximumFractionDigits: 0
    }).format(precio)
}
</script>

<template>

    <article class="product-card">

        <!-- Imagen del producto -->

        <div class="producto-imagen">

            <!-- Descuento -->

            <span
                v-if="producto.descuento"
                class="descuento"
            >
                -{{ producto.descuento }}%
            </span>

            <!-- Botón de favoritos -->

            <button
                type="button"
                class="btn-favorito"
                :class="{ activo: favorito }"
                :aria-pressed="favorito"
                :aria-label="favorito
                    ? 'Quitar de favoritos'
                    : 'Marcar como favorito'"
                @click="favorito = !favorito"
            >

                <Heart
                    :size="20"
                    :fill="favorito ? 'currentColor' : 'none'"
                />

            </button>

            <!-- Enlace a los detalles del producto -->

            <RouterLink
                :to="{
                    name: 'detalle-producto',
                    params: { id: producto.id }
                }"
                class="enlace-imagen"
                :aria-label="'Ver detalles de ' + producto.nombre"
            >

                <img
                    v-if="producto.imagen"
                    :src="producto.imagen"
                    :alt="producto.nombre"
                >

                <Package v-else :size="80" />

            </RouterLink>

        </div>

        <!-- Información del producto -->

        <div class="producto-info">

            <span class="categoria">
                {{ producto.categoria }}
            </span>

            <!-- Nombre con enlace a los detalles -->

            <h3>

                <RouterLink
                    :to="{
                        name: 'detalle-producto',
                        params: { id: producto.id }
                    }"
                    class="enlace-nombre"
                >

                    {{ producto.nombre }}

                </RouterLink>

            </h3>

            <!-- Calificación -->

            <div class="calificacion">

                <Star
                    v-for="estrella in 5"
                    :key="estrella"
                    :size="15"
                    :fill="estrella <= producto.calificacion
                        ? 'currentColor'
                        : 'none'"
                />

                <span>
                    ({{ producto.calificacion }}/5)
                </span>

            </div>

            <!-- Precios -->

            <div class="precios">

                <span class="precio-actual">
                    {{ formatearPrecio(producto.precio) }}
                </span>

                <span
                    v-if="producto.precioAnterior"
                    class="precio-anterior"
                >
                    {{ formatearPrecio(producto.precioAnterior) }}
                </span>

            </div>

            <!-- Botón del carrito -->

            <button
                class="btn-carrito"
                type="button"
                disabled
                title="Disponible en el próximo módulo"
            >

                <ShoppingCart :size="18" />

                Agregar al carrito

            </button>

        </div>

    </article>

</template>

<style scoped>

/* Tarjeta del producto */

.product-card {
    background-color: var(--color-blanco);
    border: 1px solid var(--color-borde);
    border-radius: 18px;
    overflow: hidden;
    display: flex;
    flex-direction: column;
    transition: var(--transicion);
}

.product-card:hover {
    transform: translateY(-5px);
    box-shadow: var(--sombra);
}

/* Imagen del producto */

.producto-imagen {
    position: relative;
    height: 240px;
    display: flex;
    justify-content: center;
    align-items: center;
    background-color: #F8FAFC;
    color: #94A3B8;
    padding: 25px;
}

/* Enlace de la imagen */

.enlace-imagen {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 100%;
    height: 100%;
    color: inherit;
    cursor: pointer;
}

.producto-imagen img {
    width: 100%;
    height: 100%;
    object-fit: contain;
    transition: transform 0.3s ease;
}

.enlace-imagen:hover img {
    transform: scale(1.05);
}

/* Descuento */

.descuento {
    position: absolute;
    top: 15px;
    left: 15px;
    z-index: 2;
    background-color: #FF914D;
    color: #173B63;
    padding: 5px 10px;
    border-radius: 7px;
    font-size: 12px;
    font-weight: 700;
    pointer-events: none;
}

/* Favoritos */

.btn-favorito {
    position: absolute;
    top: 15px;
    right: 15px;
    z-index: 2;
    width: 38px;
    height: 38px;
    display: flex;
    align-items: center;
    justify-content: center;
    border: 1px solid var(--color-borde);
    border-radius: 50%;
    background-color: white;
    color: var(--color-primario);
    cursor: pointer;
    transition: var(--transicion);
}

.btn-favorito:hover,
.btn-favorito.activo {
    color: #E53935;
}

/* Información */

.producto-info {
    display: flex;
    flex-direction: column;
    flex: 1;
    padding: 20px;
}

.categoria {
    font-size: 12px;
    color: var(--color-texto-secundario);
    margin-bottom: 8px;
}

.producto-info h3 {
    font-size: 17px;
    font-weight: 600;
    color: var(--color-primario);
    margin-bottom: 12px;
}

/* Enlace del nombre */

.enlace-nombre {
    color: var(--color-primario);
    text-decoration: none;
    transition: var(--transicion);
    cursor: pointer;
}

.enlace-nombre:hover {
    color: #C65F20;
}

/* Navegación con teclado */

.enlace-imagen:focus-visible,
.enlace-nombre:focus-visible {
    outline: 2px solid var(--color-primario);
    outline-offset: 4px;
    border-radius: 5px;
}

/* Calificación */

.calificacion {
    display: flex;
    align-items: center;
    gap: 4px;
    color: #E6A023;
    margin-bottom: 15px;
}

.calificacion span {
    font-size: 12px;
    color: var(--color-texto-secundario);
}

/* Precios */

.precios {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 10px;
    margin-top: auto;
    margin-bottom: 18px;
}

.precio-actual {
    color: var(--color-primario);
    font-size: 22px;
    font-weight: 800;
}

.precio-anterior {
    color: #94A3B8;
    font-size: 13px;
    text-decoration: line-through;
}

/* Botón carrito */

.btn-carrito {
    display: flex;
    justify-content: center;
    align-items: center;
    gap: 8px;
    width: 100%;
    padding: 13px 8px;
    background-color: var(--color-primario);
    color: var(--color-blanco);
    border: none;
    border-radius: 10px;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-carrito:hover:not(:disabled) {
    background-color: #102D4D;
}

.btn-carrito:disabled {
    opacity: 0.65;
    cursor: not-allowed;
}

</style>
