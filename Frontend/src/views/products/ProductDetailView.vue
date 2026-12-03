
<script setup>
import { ref, computed, watch, onUnmounted } from 'vue'
import { useRoute, RouterLink } from 'vue-router'

import {
    ChevronRight,
    Star,
    Minus,
    Plus,
    ShoppingCart,
    Heart,
    CircleCheck,
    PackageX,
    ArrowLeft,
    Truck,
    ShieldCheck,
    Package,
    AlertCircle
} from 'lucide-vue-next'

import ProductCard from '../../components/products/ProductCard.vue'
import { productos } from '../../data/productos.js'

import { useCarritoStore } from '../../stores/carrito'
import { useFavoritosStore } from '../../stores/favoritos'

// Obtener la ruta actual
const route = useRoute()

// Conectar con los Stores de Pinia
const carrito = useCarritoStore()
const favoritos = useFavoritosStore()

// Variables del producto
const cantidad = ref(1)
const mensaje = ref('')
const tipoMensaje = ref('')
const agregado = ref(false)

let temporizador

// Buscar el producto mediante su ID
const producto = computed(() => {

    return productos.find(
        item => item.id === Number(route.params.id)
    )

})

// Consultar si el producto está en favoritos
const favorito = computed(() => {

    if (!producto.value) {
        return false
    }

    return favoritos.esFavorito(producto.value.id)

})

// Agregar o quitar de favoritos
function alternarFavorito() {

    if (!producto.value) {
        return
    }

    favoritos.alternarFavorito(producto.value.id)

}

// Consultar las unidades que ya están en el carrito
const cantidadEnCarrito = computed(() => {

    if (!producto.value) {
        return 0
    }

    const item = carrito.items.find(
        item => item.id === producto.value.id
    )

    return item ? item.cantidad : 0

})

// Calcular las unidades restantes
const stockDisponible = computed(() => {

    if (!producto.value) {
        return 0
    }

    return Math.max(
        0,
        producto.value.stock - cantidadEnCarrito.value
    )

})

// Reiniciar los controles al cambiar de producto
watch(
    () => route.params.id,
    () => {

        clearTimeout(temporizador)

        cantidad.value = 1
        mensaje.value = ''
        agregado.value = false

    }
)

// Ajustar la cantidad según el stock restante
watch(
    stockDisponible,
    (nuevoStock) => {

        if (nuevoStock === 0) {

            cantidad.value = 1

        } else if (cantidad.value > nuevoStock) {

            cantidad.value = nuevoStock

        }

    }
)

// Calcular el subtotal
const subtotal = computed(() => {

    if (!producto.value || stockDisponible.value === 0) {
        return 0
    }

    return producto.value.precio * cantidad.value

})

// Aumentar cantidad
function aumentarCantidad() {

    if (cantidad.value < stockDisponible.value) {
        cantidad.value++
    }

}

// Disminuir cantidad
function disminuirCantidad() {

    if (cantidad.value > 1) {
        cantidad.value--
    }

}

// Agregar producto al carrito
function agregarAlCarrito() {

    if (!producto.value) {
        return
    }

    const resultado = carrito.agregarProducto(
        producto.value,
        cantidad.value
    )

    mensaje.value = resultado.mensaje

    tipoMensaje.value = resultado.exito
        ? 'exito'
        : 'error'

    agregado.value = resultado.exito

    if (resultado.exito) {
        cantidad.value = 1
    }

    clearTimeout(temporizador)

    temporizador = setTimeout(() => {

        mensaje.value = ''
        agregado.value = false

    }, 3000)

}

// Limpiar el temporizador al salir
onUnmounted(() => {
    clearTimeout(temporizador)
})

// Formatear precios
function formatearPrecio(precio) {

    return new Intl.NumberFormat('es-CO', {
        style: 'currency',
        currency: 'COP',
        maximumFractionDigits: 0
    }).format(precio)

}

// Obtener productos relacionados
const productosRelacionados = computed(() => {

    if (!producto.value) {
        return []
    }

    return productos
        .filter(item => item.id !== producto.value.id)
        .sort((a, b) => {

            const relacionA =
                Number(a.categoria === producto.value.categoria) +
                Number(a.mascota === producto.value.mascota)

            const relacionB =
                Number(b.categoria === producto.value.categoria) +
                Number(b.mascota === producto.value.mascota)

            return relacionB - relacionA

        })
        .slice(0, 3)

})
</script>

<template>

    <section class="detalle contenedor">

        <template v-if="producto">

            <!-- Ruta de navegación -->

            <div class="breadcrumb">

                <RouterLink to="/">Inicio</RouterLink>

                <ChevronRight :size="15" />

                <RouterLink to="/productos">
                    Productos
                </RouterLink>

                <ChevronRight :size="15" />

                <span>{{ producto.nombre }}</span>

            </div>

            <!-- Contenido principal -->

            <div class="detalle-grid">

                <!-- Imagen del producto -->

                <div class="imagen-producto">

                    <span
                        v-if="producto.descuento"
                        class="descuento"
                    >
                        -{{ producto.descuento }}%
                    </span>

                    <img
                        v-if="producto.imagen"
                        :src="producto.imagen"
                        :alt="producto.nombre"
                    >

                    <Package v-else :size="110" />

                </div>

                <!-- Información del producto -->

                <div class="informacion-producto">

                    <span class="categoria">

                        {{ producto.categoria }}
                        ·
                        {{ producto.marca }}

                    </span>

                    <h1>{{ producto.nombre }}</h1>

                    <!-- Calificación -->

                    <div class="calificacion">

                        <Star
                            v-for="estrella in 5"
                            :key="estrella"
                            :size="18"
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

                            {{ formatearPrecio(
                                producto.precioAnterior
                            ) }}

                        </span>

                    </div>

                    <!-- Descripción -->

                    <div class="descripcion">

                        <h3>Descripción del producto</h3>

                        <p>{{ producto.descripcion }}</p>

                    </div>

                    <!-- Disponibilidad -->

                    <div
                        v-if="producto.stock > 0"
                        class="disponibilidad"
                    >

                        <CircleCheck :size="19" />

                        {{ producto.stock }} unidades disponibles

                    </div>

                    <div v-else class="agotado">

                        <PackageX :size="19" />

                        Producto agotado

                    </div>

                    <!-- Unidades en el carrito -->

                    <div
                        v-if="cantidadEnCarrito > 0"
                        class="informacion-carrito"
                    >

                        <ShoppingCart :size="20" />

                        <div>

                            <strong>
                                {{ cantidadEnCarrito }}
                                unidades en tu carrito
                            </strong>

                            <span>
                                Puedes agregar
                                {{ stockDisponible }}
                                unidades adicionales.
                            </span>

                        </div>

                    </div>

                    <!-- Selector de cantidad -->

                    <div
                        v-if="stockDisponible > 0"
                        class="cantidad"
                    >

                        <h3>Cantidad</h3>

                        <div class="selector-cantidad">

                            <button
                                type="button"
                                aria-label="Disminuir cantidad"
                                :disabled="cantidad <= 1"
                                @click="disminuirCantidad"
                            >

                                <Minus :size="19" />

                            </button>

                            <span>{{ cantidad }}</span>

                            <button
                                type="button"
                                aria-label="Aumentar cantidad"
                                :disabled="cantidad >= stockDisponible"
                                @click="aumentarCantidad"
                            >

                                <Plus :size="19" />

                            </button>

                        </div>

                    </div>

                    <!-- Subtotal -->

                    <div
                        v-if="stockDisponible > 0"
                        class="subtotal"
                    >

                        <span>Subtotal</span>

                        <strong>

                            {{ formatearPrecio(subtotal) }}

                        </strong>

                    </div>

                    <!-- Botones -->

                    <div class="acciones-producto">

                        <!-- Agregar al carrito -->

                        <button
                            type="button"
                            class="btn-carrito"
                            :class="{ agregado: agregado }"
                            :disabled="stockDisponible === 0"
                            @click="agregarAlCarrito"
                        >

                            <CircleCheck
                                v-if="agregado"
                                :size="21"
                            />

                            <ShoppingCart
                                v-else
                                :size="21"
                            />

                            {{
                                producto.stock <= 0
                                    ? 'Producto agotado'
                                    : stockDisponible === 0
                                        ? 'Límite de stock alcanzado'
                                        : agregado
                                            ? '¡Agregado al carrito!'
                                            : 'Agregar al carrito'
                            }}

                        </button>

                        <!-- Favoritos sincronizados con Pinia -->

                        <button
                            type="button"
                            class="btn-favorito"
                            :class="{ activo: favorito }"
                            :aria-pressed="favorito"
                            :aria-label="favorito
                                ? 'Quitar de favoritos'
                                : 'Agregar a favoritos'"
                            @click="alternarFavorito"
                        >

                            <Heart
                                :size="21"
                                :fill="favorito
                                    ? 'currentColor'
                                    : 'none'"
                            />

                            {{ favorito
                                ? 'Quitar de favoritos'
                                : 'Agregar a favoritos' }}

                        </button>

                        <!-- Confirmación de favorito -->

                        <div
                            v-if="favorito"
                            class="confirmacion-favorito"
                            role="status"
                        >

                            <CircleCheck :size="17" />

                            Este producto está en tus favoritos.

                        </div>

                    </div>

                    <!-- Mensaje de confirmación del carrito -->

                    <Transition name="mensaje">

                        <div
                            v-if="mensaje"
                            class="mensaje-carrito"
                            :class="tipoMensaje"
                            role="status"
                        >

                            <CircleCheck
                                v-if="tipoMensaje === 'exito'"
                                :size="20"
                            />

                            <AlertCircle
                                v-else
                                :size="20"
                            />

                            <span>{{ mensaje }}</span>

                        </div>

                    </Transition>

                    <!-- Beneficios -->

                    <div class="beneficios">

                        <div>

                            <Truck :size="24" />

                            <span>Envíos a domicilio</span>

                        </div>

                        <div>

                            <ShieldCheck :size="24" />

                            <span>Compra segura</span>

                        </div>

                    </div>

                </div>

            </div>

            <!-- Información adicional -->

            <div class="informacion-adicional">

                <h2>Información adicional</h2>

                <div class="tabla-informacion">

                    <div>
                        <strong>Marca</strong>
                        <span>{{ producto.marca }}</span>
                    </div>

                    <div>
                        <strong>Categoría</strong>
                        <span>{{ producto.categoria }}</span>
                    </div>

                    <div>

                        <strong>Tipo de mascota</strong>

                        <span>

                            {{ producto.mascota === 'Ambos'
                                ? 'Perros y gatos'
                                : producto.mascota }}

                        </span>

                    </div>

                    <div>

                        <strong>Disponibilidad</strong>

                        <span>
                            {{ producto.stock }} unidades
                        </span>

                    </div>

                </div>

            </div>

            <!-- Productos relacionados -->

            <div
                v-if="productosRelacionados.length"
                class="relacionados"
            >

                <span class="subtitulo">
                    TAMBIÉN TE PUEDE INTERESAR
                </span>

                <h2>Productos relacionados</h2>

                <div class="grid-relacionados">

                    <ProductCard
                        v-for="item in productosRelacionados"
                        :key="item.id"
                        :producto="item"
                    />

                </div>

            </div>

        </template>

        <!-- Producto inexistente -->

        <div v-else class="no-encontrado">

            <PackageX :size="85" />

            <h1>Producto no encontrado</h1>

            <p>
                El producto que estás buscando no existe
                o ya no se encuentra disponible.
            </p>

            <RouterLink
                to="/productos"
                class="btn-volver"
            >

                <ArrowLeft :size="19" />

                Volver al catálogo

            </RouterLink>

        </div>

    </section>

</template>

<style scoped>

/* Sección principal */

.detalle {
    padding-top: 28px;
    padding-bottom: 70px;
}

/* Navegación */

.breadcrumb {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 8px;
    color: var(--color-texto-secundario);
    font-size: 13px;
    margin-bottom: 25px;
}

.breadcrumb a:hover {
    color: var(--color-primario);
}

.breadcrumb span {
    color: var(--color-primario);
    font-weight: 600;
}

/* Distribución principal */

.detalle-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    align-items: start;
    gap: 45px;
    padding: 30px;
    border: 1px solid var(--color-borde);
    border-radius: 22px;
    background-color: var(--color-blanco);
}

/* Imagen del producto */

.imagen-producto {
    position: relative;
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: 500px;
    padding: 40px;
    background-color: #F4F7FB;
    color: #94A3B8;
    border-radius: 18px;
}

.imagen-producto img {
    width: 100%;
    max-height: 470px;
    object-fit: contain;
}

.descuento {
    position: absolute;
    top: 20px;
    left: 20px;
    padding: 8px 15px;
    background-color: var(--color-secundario);
    color: var(--color-primario);
    border-radius: 8px;
    font-weight: 700;
    font-size: 14px;
}

/* Información del producto */

.categoria {
    display: block;
    color: #B85B20;
    font-size: 13px;
    font-weight: 600;
    text-transform: uppercase;
    letter-spacing: 1px;
    margin-bottom: 12px;
}

.informacion-producto h1 {
    font-size: clamp(28px, 3vw, 42px);
    line-height: 1.2;
    color: var(--color-primario);
    margin-bottom: 15px;
}

/* Calificación */

.calificacion {
    display: flex;
    align-items: center;
    gap: 5px;
    color: #E6A023;
    margin-bottom: 20px;
}

.calificacion span {
    color: var(--color-texto-secundario);
    font-size: 13px;
    margin-left: 7px;
}

/* Precios */

.precios {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 15px;
    margin-bottom: 25px;
}

.precio-actual {
    color: var(--color-primario);
    font-size: 36px;
    font-weight: 800;
}

.precio-anterior {
    color: #94A3B8;
    font-size: 18px;
    text-decoration: line-through;
}

/* Descripción */

.descripcion {
    padding: 22px 0;
    border-top: 1px solid var(--color-borde);
    border-bottom: 1px solid var(--color-borde);
}

.descripcion h3,
.cantidad h3 {
    color: var(--color-primario);
    font-size: 15px;
    margin-bottom: 10px;
}

.descripcion p {
    color: var(--color-texto-secundario);
    font-size: 15px;
    line-height: 1.8;
}

/* Disponibilidad */

.disponibilidad,
.agotado {
    display: flex;
    align-items: center;
    gap: 8px;
    margin: 23px 0;
    font-size: 14px;
    font-weight: 600;
}

.disponibilidad {
    color: #26966A;
}

.agotado {
    color: #DC2626;
}

/* Información del carrito */

.informacion-carrito {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 15px;
    margin-bottom: 22px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 10px;
}

.informacion-carrito svg {
    flex-shrink: 0;
}

.informacion-carrito div {
    display: flex;
    flex-direction: column;
    gap: 5px;
}

.informacion-carrito strong {
    font-size: 13px;
}

.informacion-carrito span {
    font-size: 12px;
    color: var(--color-texto-secundario);
}

/* Cantidad */

.selector-cantidad {
    display: inline-flex;
    align-items: center;
    border: 1px solid var(--color-borde);
    border-radius: 10px;
    overflow: hidden;
}

.selector-cantidad button {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 44px;
    height: 44px;
    border: none;
    background-color: #F4F7FB;
    color: var(--color-primario);
    cursor: pointer;
    transition: var(--transicion);
}

.selector-cantidad button:hover:not(:disabled) {
    background-color: var(--color-primario);
    color: white;
}

.selector-cantidad button:disabled {
    opacity: 0.4;
    cursor: not-allowed;
}

.selector-cantidad span {
    min-width: 48px;
    text-align: center;
    font-weight: 700;
    color: var(--color-primario);
}

/* Subtotal */

.subtotal {
    display: flex;
    flex-direction: column;
    gap: 5px;
    margin: 22px 0;
}

.subtotal span {
    color: var(--color-texto-secundario);
    font-size: 13px;
}

.subtotal strong {
    color: var(--color-primario);
    font-size: 25px;
}

/* Botones principales */

.acciones-producto {
    display: flex;
    flex-direction: column;
    gap: 12px;
    margin-top: 20px;
}

.btn-carrito,
.btn-favorito {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    width: 100%;
    padding: 16px;
    border-radius: 10px;
    font-size: 14px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-carrito {
    border: none;
    background-color: var(--color-primario);
    color: white;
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

/* Botón de favoritos */

.btn-favorito {
    border: 1px solid var(--color-borde);
    background-color: transparent;
    color: var(--color-primario);
}

.btn-favorito:hover {
    color: #E53935;
    border-color: #E53935;
}

.btn-favorito.activo {
    color: #E53935;
    border-color: #F5B9B9;
    background-color: #FFF1F1;
}

.btn-favorito:active {
    transform: scale(0.98);
}

/* Confirmación de favorito */

.confirmacion-favorito {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    color: #E53935;
    font-size: 12px;
    font-weight: 500;
    padding: 5px;
}

/* Mensajes del carrito */

.mensaje-carrito {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 15px;
    margin-top: 15px;
    border-radius: 10px;
    font-size: 13px;
    font-weight: 500;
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

.mensaje-enter-active,
.mensaje-leave-active {
    transition: all 0.25s ease;
}

.mensaje-enter-from,
.mensaje-leave-to {
    opacity: 0;
    transform: translateY(-5px);
}

/* Beneficios */

.beneficios {
    display: flex;
    flex-wrap: wrap;
    gap: 25px;
    margin-top: 25px;
    padding-top: 20px;
    border-top: 1px solid var(--color-borde);
}

.beneficios div {
    display: flex;
    align-items: center;
    gap: 10px;
    color: var(--color-primario);
}

.beneficios span {
    font-size: 13px;
    color: var(--color-texto-secundario);
}

/* Información adicional */

.informacion-adicional {
    margin-top: 35px;
    padding: 30px;
    border: 1px solid var(--color-borde);
    border-radius: 18px;
    background-color: var(--color-blanco);
}

.informacion-adicional h2 {
    font-size: 24px;
    color: var(--color-primario);
    margin-bottom: 25px;
}

.tabla-informacion div {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 15px;
    padding: 15px;
    border-bottom: 1px solid var(--color-borde);
    font-size: 14px;
}

.tabla-informacion div:nth-child(odd) {
    background-color: #F4F7FB;
}

.tabla-informacion strong {
    color: var(--color-primario);
}

.tabla-informacion span {
    color: var(--color-texto-secundario);
}

/* Productos relacionados */

.relacionados {
    margin-top: 60px;
}

.subtitulo {
    display: block;
    color: #B85B20;
    font-size: 12px;
    font-weight: 700;
    letter-spacing: 1px;
    margin-bottom: 10px;
}

.relacionados h2 {
    color: var(--color-primario);
    font-size: 30px;
    margin-bottom: 25px;
}

.grid-relacionados {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 22px;
}

/* Producto no encontrado */

.no-encontrado {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    min-height: 450px;
    padding: 40px;
    text-align: center;
    color: #94A3B8;
}

.no-encontrado h1 {
    color: var(--color-primario);
    font-size: 32px;
    margin: 20px 0 12px;
}

.no-encontrado p {
    color: var(--color-texto-secundario);
    font-size: 15px;
    margin-bottom: 25px;
}

.btn-volver {
    display: inline-flex;
    align-items: center;
    gap: 10px;
    padding: 14px 22px;
    background-color: var(--color-primario);
    color: white;
    border-radius: 10px;
    text-decoration: none;
}

/* Diseño responsive */

@media (max-width: 1000px) {

    .detalle-grid {
        gap: 25px;
        padding: 20px;
    }

    .imagen-producto {
        min-height: 400px;
        padding: 25px;
    }

}

@media (max-width: 768px) {

    .detalle-grid {
        grid-template-columns: 1fr;
    }

    .imagen-producto {
        min-height: 300px;
    }

    .imagen-producto img {
        max-height: 350px;
    }

    .grid-relacionados {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

}

@media (max-width: 500px) {

    .detalle-grid {
        padding: 15px;
    }

    .grid-relacionados {
        grid-template-columns: 1fr;
    }

    .informacion-adicional {
        padding: 18px;
    }

    .precio-actual {
        font-size: 28px;
    }

}

</style>
