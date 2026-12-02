
<script setup>
import {
    ShoppingCart,
    Heart,
    Star,
    Package
} from 'lucide-vue-next'

import { ref } from 'vue'

defineProps({
    producto: {
        type: Object,
        required: true
    }
})

const favorito = ref(false)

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

        <div class="producto-imagen">

            <span
                v-if="producto.descuento"
                class="descuento"
            >
                -{{ producto.descuento }}%
            </span>

            <button
                type="button"
                class="btn-favorito"
                :class="{ activo: favorito }"
                :aria-pressed="favorito"
                aria-label="Marcar como favorito"
                @click="favorito = !favorito"
            >
                <Heart
                    :size="20"
                    :fill="favorito ? 'currentColor' : 'none'"
                />
            </button>

            <img
                v-if="producto.imagen"
                :src="producto.imagen"
                :alt="producto.nombre"
            >

            <Package v-else :size="80" />

        </div>

        <div class="producto-info">

            <span class="categoria">
                {{ producto.categoria }}
            </span>

            <h3>{{ producto.nombre }}</h3>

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

            <button class="btn-carrito" type="button">

                <ShoppingCart :size="18" />

                Agregar al carrito

            </button>

        </div>

    </article>

</template>

<style scoped>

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

.producto-imagen img {
    width: 100%;
    height: 100%;
    object-fit: contain;
}

/* Descuento */

.descuento {
    position: absolute;
    top: 15px;
    left: 15px;
    background-color: #FF914D;
    color: #173B63;
    padding: 5px 10px;
    border-radius: 7px;
    font-size: 12px;
    font-weight: 700;
}

/* Favoritos */

.btn-favorito {
    position: absolute;
    top: 15px;
    right: 15px;
    width: 38px;
    height: 38px;
    display: flex;
    align-items: center;
    justify-content: center;
    border: 1px solid var(--color-borde);
    border-radius: 50%;
    background-color: white;
    color: var(--color-primario);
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
    transition: var(--transicion);
}

.btn-carrito:hover {
    background-color: #102D4D;
}

</style>
