<script setup>
import { ref, computed, watch } from 'vue'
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
    Package
} from 'lucide-vue-next'

import ProductCard from '../../components/products/ProductCard.vue'
import { productos } from '../../data/productos.js'

// Obtener la ruta actual
const route = useRoute()

// Variables del producto
const cantidad = ref(1)
const favorito = ref(false)

// Buscar el producto mediante su ID
const producto = computed(() => {

    return productos.find(
        item => item.id === Number(route.params.id)
    )

})

// Reiniciar los controles al cambiar de producto
watch(
    () => route.params.id,
    () => {
        cantidad.value = 1
        favorito.value = false
    }
)

// Calcular el subtotal
const subtotal = computed(() => {

    if (!producto.value) {
        return 0
    }

    return producto.value.precio * cantidad.value

})

// Aumentar la cantidad
function aumentarCantidad() {

    if (
        producto.value &&
        cantidad.value < producto.value.stock
    ) {
        cantidad.value++
    }

}

// Disminuir la cantidad
function disminuirCantidad() {

    if (cantidad.value > 1) {
        cantidad.value--
    }

}

// Formatear precios en pesos colombianos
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

        <!-- Producto encontrado -->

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

                    <!-- Selector de cantidad -->

                    <div
                        v-if="producto.stock > 0"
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
                                :disabled="cantidad >= producto.stock"
                                @click="aumentarCantidad"
                            >

                                <Plus :size="19" />

                            </button>

                        </div>

                    </div>

                    <!-- Subtotal -->

                    <div
                        v-if="producto.stock > 0"
                        class="subtotal"
                    >

                        <span>Subtotal</span>

                        <strong>
                            {{ formatearPrecio(subtotal) }}
                        </strong>

                    </div>

                    <!-- Botones -->

                    <div class="acciones-producto">

                        <button
                            type="button"
                            class="btn-carrito"
                            disabled
                            title="Disponible en el próximo módulo"
                        >

                            <ShoppingCart :size="21" />

                            Agregar al carrito

                        </button>

                        <button
                            type="button"
                            class="btn-favorito"
                            :class="{ activo: favorito }"
                            :aria-pressed="favorito"
                            @click="favorito = !favorito"
                        >

                            <Heart
                                :size="21"
                                :fill="favorito
                                    ? 'currentColor'
                                    : 'none'"
                            />

                            {{ favorito
                                ? 'Marcado como favorito'
                                : 'Agregar a favoritos' }}

                        </button>

                    </div>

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
    transition: var(--transicion);
}

.btn-carrito {
    border: none;
    background-color: var(--color-primario);
    color: white;
}

.btn-carrito:disabled {
    opacity: 0.65;
    cursor: not-allowed;
}

.btn-favorito {
    border: 1px solid var(--color-borde);
    background-color: transparent;
    color: var(--color-primario);
    cursor: pointer;
}

.btn-favorito:hover,
.btn-favorito.activo {
    color: #E53935;
    border-color: #E53935;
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
