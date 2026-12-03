<script setup>
import {
    ShoppingCart,
    Heart,
    Star,
    Package,
    CheckCircle,
    AlertCircle
} from 'lucide-vue-next'

import { ref, computed, onUnmounted } from 'vue'
import { RouterLink } from 'vue-router'

import { useCarritoStore } from '../../stores/carrito'
import { useFavoritosStore } from '../../stores/favoritos'

// Recibir información del producto
const props = defineProps({
    producto: {
        type: Object,
        required: true
    }
})

// Conectar con los Stores de Pinia
const carrito = useCarritoStore()
const favoritos = useFavoritosStore()

// Consultar si el producto es favorito
const favorito = computed(() => {

    return favoritos.esFavorito(props.producto.id)

})

// Agregar o quitar de favoritos
function alternarFavorito() {

    favoritos.alternarFavorito(props.producto.id)

}

// Variables de los mensajes del carrito
const mensaje = ref('')
const tipoMensaje = ref('')
const agregado = ref(false)

let temporizador

// Agregar producto al carrito
function agregarAlCarrito() {

    const resultado = carrito.agregarProducto(
        props.producto,
        1
    )

    mensaje.value = resultado.mensaje

    tipoMensaje.value = resultado.exito
        ? 'exito'
        : 'error'

    agregado.value = resultado.exito

    clearTimeout(temporizador)

    temporizador = setTimeout(() => {

        mensaje.value = ''
        agregado.value = false

    }, 2500)

}

// Limpiar temporizador al salir del componente
onUnmounted(() => {
    clearTimeout(temporizador)
})

// Formatear precios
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
                :title="favorito
                    ? 'Quitar de favoritos'
                    : 'Agregar a favoritos'"
                @click="alternarFavorito"
            >

                <Heart
                    :size="20"
                    :fill="favorito
                        ? 'currentColor'
                        : 'none'"
                />

            </button>

            <!-- Enlace a los detalles -->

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
                :class="{ agregado: agregado }"
                type="button"
                :disabled="producto.stock <= 0"
                @click="agregarAlCarrito"
            >

                <CheckCircle
                    v-if="agregado"
                    :size="18"
                />

                <ShoppingCart
                    v-else
                    :size="18"
                />

                {{
                    producto.stock <= 0
                        ? 'Producto agotado'
                        : agregado
                            ? '¡Agregado!'
                            : 'Agregar al carrito'
                }}

            </button>

            <!-- Mensaje de confirmación -->

            <Transition name="mensaje">

                <div
                    v-if="mensaje"
                    class="mensaje-carrito"
                    :class="tipoMensaje"
                    role="status"
                >

                    <CheckCircle
                        v-if="tipoMensaje === 'exito'"
                        :size="16"
                    />

                    <AlertCircle
                        v-else
                        :size="16"
                    />

                    <span>{{ mensaje }}</span>

                </div>

            </Transition>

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

/* Botón de favoritos */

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

.btn-favorito:hover {
    color: #E53935;
    transform: scale(1.08);
}

.btn-favorito.activo {
    color: #E53935;
    border-color: #F5B9B9;
    background-color: #FFF1F1;
}

.btn-favorito:active {
    transform: scale(0.9);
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

.enlace-nombre {
    color: var(--color-primario);
    text-decoration: none;
    transition: var(--transicion);
    cursor: pointer;
}

.enlace-nombre:hover {
    color: #C65F20;
}

/* Accesibilidad */

.enlace-imagen:focus-visible,
.enlace-nombre:focus-visible,
.btn-favorito:focus-visible {
    outline: 2px solid var(--color-primario);
    outline-offset: 4px;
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

.btn-carrito.agregado,
.btn-carrito.agregado:hover {
    background-color: #26966A;
}

.btn-carrito:disabled {
    opacity: 0.65;
    cursor: not-allowed;
}

/* Mensajes del carrito */

.mensaje-carrito {
    display: flex;
    align-items: center;
    gap: 7px;
    padding: 10px;
    margin-top: 10px;
    border-radius: 8px;
    font-size: 12px;
    line-height: 1.5;
}

.mensaje-carrito svg {
    flex-shrink: 0;
}

.mensaje-carrito.exito {
    background-color: #E8F7EF;
    color: #21865C;
}

.mensaje-carrito.error {
    background-color: #FDECEC;
    color: #C62828;
}

/* Animaciones */

.mensaje-enter-active,
.mensaje-leave-active {
    transition: all 0.25s ease;
}

.mensaje-enter-from,
.mensaje-leave-to {
    opacity: 0;
    transform: translateY(-5px);
}

</style>
