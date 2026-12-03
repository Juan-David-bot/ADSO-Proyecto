<script setup>
import { ref } from 'vue'
import { RouterLink } from 'vue-router'

import {
    ChevronRight,
    ShoppingCart,
    ShoppingBag,
    Minus,
    Plus,
    Trash2,
    ArrowLeft,
    ArrowRight,
    Package,
    ShieldCheck,
    Truck,
    AlertTriangle,
    X
} from 'lucide-vue-next'

import { useCarritoStore } from '../../stores/carrito'

// Conectar con Pinia
const carrito = useCarritoStore()

// Controlar la ventana de confirmación
const mostrarConfirmacion = ref(false)

// Formatear precios
function formatearPrecio(precio) {

    return new Intl.NumberFormat('es-CO', {
        style: 'currency',
        currency: 'COP',
        maximumFractionDigits: 0
    }).format(precio)

}

// Aumentar cantidad
function aumentarCantidad(id) {

    carrito.aumentarCantidad(id)

}

// Disminuir cantidad
function disminuirCantidad(id) {

    carrito.disminuirCantidad(id)

}

// Eliminar un producto
function eliminarProducto(id) {

    carrito.eliminarProducto(id)

}

// Confirmar el vaciado del carrito
function confirmarVaciado() {

    carrito.vaciarCarrito()

    mostrarConfirmacion.value = false

}
</script>

<template>

    <section class="carrito contenedor">

        <!-- Ruta de navegación -->

        <div class="breadcrumb">

            <RouterLink to="/">Inicio</RouterLink>

            <ChevronRight :size="15" />

            <span>Carrito de compras</span>

        </div>

        <!-- Banner -->

        <div class="carrito-banner">

            <span class="etiqueta">
                TU COMPRA
            </span>

            <h1>Mi carrito</h1>

            <p>
                Revisa los productos seleccionados
                antes de continuar con tu compra.
            </p>

        </div>

        <!-- Carrito con productos -->

        <div
            v-if="!carrito.carritoVacio"
            class="carrito-contenido"
        >

            <!-- Lista de productos -->

            <div class="lista-productos">

                <div class="encabezado-lista">

                    <h2>

                        {{ carrito.totalProductos }}

                        {{ carrito.totalProductos === 1
                            ? 'unidad'
                            : 'unidades' }}

                        en tu carrito

                    </h2>

                    <button
                        class="btn-vaciar"
                        type="button"
                        @click="mostrarConfirmacion = true"
                    >

                        <Trash2 :size="17" />

                        Vaciar carrito

                    </button>

                </div>

                <!-- Encabezados de la lista -->

                <div class="encabezados-productos">

                    <span>Producto</span>

                    <span>Cantidad</span>

                    <span>Subtotal</span>

                    <span></span>

                </div>

                <!-- Productos agregados -->

                <div
                    v-for="item in carrito.items"
                    :key="item.id"
                    class="producto-carrito"
                >

                    <!-- Información del producto -->

                    <div class="producto-datos">

                        <RouterLink
                            :to="{
                                name: 'detalle-producto',
                                params: { id: item.id }
                            }"
                            class="producto-imagen"
                            :aria-label="'Ver ' + item.nombre"
                        >

                            <img
                                v-if="item.imagen"
                                :src="item.imagen"
                                :alt="item.nombre"
                            >

                            <Package v-else :size="45" />

                        </RouterLink>

                        <div class="producto-info">

                            <span class="categoria">

                                {{ item.categoria }}

                            </span>

                            <RouterLink
                                :to="{
                                    name: 'detalle-producto',
                                    params: { id: item.id }
                                }"
                                class="nombre-producto"
                            >

                                {{ item.nombre }}

                            </RouterLink>

                            <span class="precio-unitario">

                                {{ formatearPrecio(item.precio) }}

                                por unidad

                            </span>

                            <span class="stock">

                                {{ item.stock }} disponibles

                            </span>

                        </div>

                    </div>

                    <!-- Selector de cantidad -->

                    <div class="cantidad-producto">

                        <div class="selector-cantidad">

                            <button
                                type="button"
                                :disabled="item.cantidad <= 1"
                                :aria-label="'Disminuir cantidad de ' + item.nombre"
                                @click="disminuirCantidad(item.id)"
                            >

                                <Minus :size="16" />

                            </button>

                            <span>{{ item.cantidad }}</span>

                            <button
                                type="button"
                                :disabled="item.cantidad >= item.stock"
                                :aria-label="'Aumentar cantidad de ' + item.nombre"
                                @click="aumentarCantidad(item.id)"
                            >

                                <Plus :size="16" />

                            </button>

                        </div>

                        <span
                            v-if="item.cantidad >= item.stock"
                            class="limite-stock"
                        >

                            Stock máximo

                        </span>

                    </div>

                    <!-- Subtotal del producto -->

                    <strong class="subtotal-producto">

                        {{ formatearPrecio(
                            item.precio * item.cantidad
                        ) }}

                    </strong>

                    <!-- Eliminar producto -->

                    <button
                        type="button"
                        class="btn-eliminar"
                        :aria-label="'Eliminar ' + item.nombre"
                        title="Eliminar producto"
                        @click="eliminarProducto(item.id)"
                    >

                        <Trash2 :size="20" />

                    </button>

                </div>

                <!-- Regresar al catálogo -->

                <RouterLink
                    to="/productos"
                    class="seguir-comprando"
                >

                    <ArrowLeft :size="19" />

                    Seguir comprando

                </RouterLink>

            </div>

            <!-- Resumen del pedido -->

            <aside class="resumen-pedido">

                <div class="resumen-encabezado">

                    <ShoppingBag :size="24" />

                    <h2>Resumen del pedido</h2>

                </div>

                <div class="resumen-detalles">

                    <div class="fila-resumen">

                        <span>Productos</span>

                        <strong>

                            {{ carrito.totalProductos }}

                        </strong>

                    </div>

                    <div class="fila-resumen">

                        <span>Subtotal</span>

                        <strong>

                            {{ formatearPrecio(carrito.subtotal) }}

                        </strong>

                    </div>

                    <div class="fila-resumen">

                        <span>Envío</span>

                        <span>Por calcular</span>

                    </div>

                </div>

                <div class="total-pedido">

                    <span>Total de productos</span>

                    <strong>

                        {{ formatearPrecio(carrito.subtotal) }}

                    </strong>

                </div>

                <button
                    type="button"
                    class="btn-comprar"
                    disabled
                    title="El proceso de pedidos se implementará posteriormente"
                >

                    Continuar con la compra

                    <ArrowRight :size="19" />

                </button>

                <p class="nota-envio">

                    El costo de envío se calculará
                    durante el proceso de compra.

                </p>

                <!-- Beneficios -->

                <div class="beneficios">

                    <div>

                        <ShieldCheck :size="22" />

                        <span>Compra segura</span>

                    </div>

                    <div>

                        <Truck :size="22" />

                        <span>Envíos a domicilio</span>

                    </div>

                </div>

            </aside>

        </div>

        <!-- Carrito vacío -->

        <div v-else class="carrito-vacio">

            <div class="icono-vacio">

                <ShoppingCart :size="80" />

            </div>

            <h2>Tu carrito está vacío</h2>

            <p>

                Parece que todavía no has agregado productos.

                Descubre todo lo que tenemos para tu mascota.

            </p>

            <RouterLink
                to="/productos"
                class="btn-explorar"
            >

                Explorar productos

                <ArrowRight :size="20" />

            </RouterLink>

        </div>

        <!-- Confirmación para vaciar el carrito -->

        <Teleport to="body">

            <Transition name="modal">

                <div
                    v-if="mostrarConfirmacion"
                    class="modal-fondo"
                    @click.self="mostrarConfirmacion = false"
                    @keydown.esc="mostrarConfirmacion = false"
                >

                    <div
                        class="modal-contenido"
                        role="dialog"
                        aria-modal="true"
                        aria-labelledby="titulo-confirmacion"
                    >

                        <button
                            type="button"
                            class="btn-cerrar"
                            aria-label="Cerrar confirmación"
                            @click="mostrarConfirmacion = false"
                        >

                            <X :size="22" />

                        </button>

                        <div class="icono-alerta">

                            <AlertTriangle :size="38" />

                        </div>

                        <h2 id="titulo-confirmacion">

                            ¿Vaciar el carrito?

                        </h2>

                        <p>

                            Se eliminarán todos los productos
                            que has agregado a tu carrito.

                        </p>

                        <div class="modal-acciones">

                            <button
                                type="button"
                                class="btn-cancelar"
                                @click="mostrarConfirmacion = false"
                            >

                                Cancelar

                            </button>

                            <button
                                type="button"
                                class="btn-confirmar"
                                @click="confirmarVaciado"
                            >

                                Vaciar carrito

                            </button>

                        </div>

                    </div>

                </div>

            </Transition>

        </Teleport>

    </section>

</template>

<style scoped>

/* Sección principal */

.carrito {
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

.carrito-banner {
    background: linear-gradient(
        120deg,
        #E8EFF7,
        #D7E5F3
    );
    padding: 35px 40px;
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

.carrito-banner h1 {
    color: var(--color-primario);
    font-size: clamp(30px, 4vw, 45px);
    margin-bottom: 10px;
}

.carrito-banner p {
    color: var(--color-texto-secundario);
    font-size: 15px;
}

/* Distribución principal */

.carrito-contenido {
    display: grid;
    grid-template-columns: minmax(0, 1fr) 340px;
    align-items: start;
    gap: 25px;
}

/* Lista de productos */

.lista-productos {
    background-color: var(--color-blanco);
    border: 1px solid var(--color-borde);
    border-radius: 18px;
    padding: 24px;
}

.encabezado-lista {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 15px;
    margin-bottom: 25px;
}

.encabezado-lista h2 {
    color: var(--color-primario);
    font-size: 19px;
}

.btn-vaciar {
    display: flex;
    align-items: center;
    gap: 7px;
    background: transparent;
    border: none;
    color: #DC2626;
    cursor: pointer;
    font-size: 13px;
    font-weight: 600;
}

.btn-vaciar:hover {
    color: #991B1B;
}

/* Encabezados */

.encabezados-productos,
.producto-carrito {
    display: grid;
    grid-template-columns:
        minmax(0, 1fr) 120px 105px 35px;
    align-items: center;
    gap: 12px;
}

.encabezados-productos {
    padding: 15px 0;
    border-bottom: 1px solid var(--color-borde);
    font-size: 12px;
    font-weight: 600;
    color: var(--color-texto-secundario);
}

/* Producto */

.producto-carrito {
    padding: 22px 0;
    border-bottom: 1px solid var(--color-borde);
}

.producto-datos {
    display: flex;
    align-items: center;
    gap: 14px;
    min-width: 0;
}

.producto-imagen {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 90px;
    height: 95px;
    padding: 8px;
    flex-shrink: 0;
    background-color: #F4F7FB;
    border-radius: 12px;
    color: #94A3B8;
}

.producto-imagen img {
    width: 100%;
    height: 100%;
    object-fit: contain;
}

.producto-info {
    display: flex;
    flex-direction: column;
    gap: 6px;
    min-width: 0;
}

.categoria {
    color: #B85B20;
    font-size: 11px;
    font-weight: 600;
}

.nombre-producto {
    color: var(--color-primario);
    font-size: 14px;
    font-weight: 700;
    line-height: 1.5;
    text-decoration: none;
    overflow-wrap: anywhere;
}

.nombre-producto:hover {
    color: #C65F20;
}

.precio-unitario {
    color: var(--color-texto-secundario);
    font-size: 12px;
}

.stock {
    color: #26966A;
    font-size: 11px;
    font-weight: 500;
}

/* Selector de cantidad */

.cantidad-producto {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    gap: 7px;
}

.selector-cantidad {
    display: inline-flex;
    align-items: center;
    border: 1px solid var(--color-borde);
    border-radius: 8px;
    overflow: hidden;
}

.selector-cantidad button {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 32px;
    height: 35px;
    background-color: #F4F7FB;
    color: var(--color-primario);
    border: none;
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
    min-width: 33px;
    text-align: center;
    color: var(--color-primario);
    font-size: 13px;
    font-weight: 700;
}

.limite-stock {
    color: #B85B20;
    font-size: 10px;
    font-weight: 600;
}

/* Subtotal */

.subtotal-producto {
    color: var(--color-primario);
    font-size: 15px;
}

/* Eliminar producto */

.btn-eliminar {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 35px;
    height: 35px;
    background: transparent;
    border: none;
    border-radius: 8px;
    color: #DC2626;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-eliminar:hover {
    background-color: #FDECEC;
}

/* Seguir comprando */

.seguir-comprando {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    margin-top: 25px;
    color: var(--color-primario);
    text-decoration: none;
    font-size: 14px;
    font-weight: 600;
}

.seguir-comprando:hover {
    color: #C65F20;
}

/* Resumen del pedido */

.resumen-pedido {
    background-color: var(--color-blanco);
    border: 1px solid var(--color-borde);
    border-radius: 18px;
    padding: 25px;
    position: sticky;
    top: 20px;
}

.resumen-encabezado {
    display: flex;
    align-items: center;
    gap: 10px;
    color: var(--color-primario);
    padding-bottom: 20px;
    border-bottom: 1px solid var(--color-borde);
}

.resumen-encabezado h2 {
    font-size: 19px;
}

.resumen-detalles {
    display: flex;
    flex-direction: column;
    gap: 20px;
    padding: 25px 0;
    border-bottom: 1px solid var(--color-borde);
}

.fila-resumen {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 10px;
    color: var(--color-texto-secundario);
    font-size: 14px;
}

.fila-resumen strong {
    color: var(--color-primario);
}

.total-pedido {
    display: flex;
    flex-direction: column;
    gap: 8px;
    padding: 25px 0;
}

.total-pedido span {
    color: var(--color-primario);
    font-weight: 600;
    font-size: 14px;
}

.total-pedido strong {
    color: var(--color-primario);
    font-size: 30px;
    font-weight: 800;
}

/* Botón de compra */

.btn-comprar {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    width: 100%;
    padding: 16px 10px;
    background-color: var(--color-primario);
    color: white;
    border: none;
    border-radius: 10px;
    font-size: 13px;
    font-weight: 600;
}

.btn-comprar:disabled {
    opacity: 0.65;
    cursor: not-allowed;
}

.nota-envio {
    font-size: 12px;
    color: var(--color-texto-secundario);
    line-height: 1.6;
    text-align: center;
    margin-top: 15px;
}

/* Beneficios */

.beneficios {
    display: flex;
    flex-direction: column;
    gap: 14px;
    padding-top: 20px;
    margin-top: 20px;
    border-top: 1px solid var(--color-borde);
}

.beneficios div {
    display: flex;
    align-items: center;
    gap: 10px;
    color: var(--color-primario);
}

.beneficios span {
    color: var(--color-texto-secundario);
    font-size: 13px;
}

/* Carrito vacío */

.carrito-vacio {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    min-height: 420px;
    padding: 40px 25px;
    background-color: var(--color-blanco);
    border: 1px solid var(--color-borde);
    border-radius: 22px;
    text-align: center;
}

.icono-vacio {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 140px;
    height: 140px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 50%;
    margin-bottom: 25px;
}

.carrito-vacio h2 {
    color: var(--color-primario);
    font-size: 28px;
    margin-bottom: 15px;
}

.carrito-vacio p {
    max-width: 450px;
    color: var(--color-texto-secundario);
    font-size: 15px;
    line-height: 1.8;
    margin-bottom: 25px;
}

.btn-explorar {
    display: inline-flex;
    align-items: center;
    gap: 10px;
    padding: 15px 25px;
    background-color: var(--color-primario);
    color: white;
    text-decoration: none;
    border-radius: 10px;
    font-size: 14px;
    font-weight: 600;
    transition: var(--transicion);
}

.btn-explorar:hover {
    background-color: #102D4D;
}

/* Ventana de confirmación */

.modal-fondo {
    position: fixed;
    inset: 0;
    z-index: 9999;
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 20px;
    background-color: rgba(15, 23, 42, 0.55);
    backdrop-filter: blur(3px);
}

.modal-contenido {
    position: relative;
    width: 100%;
    max-width: 430px;
    padding: 35px;
    background-color: white;
    border-radius: 20px;
    text-align: center;
    box-shadow: 0 15px 50px rgba(0, 0, 0, 0.15);
}

.btn-cerrar {
    position: absolute;
    top: 15px;
    right: 15px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: transparent;
    color: #64748B;
    border: none;
    cursor: pointer;
}

.icono-alerta {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 75px;
    height: 75px;
    margin: 0 auto 20px;
    background-color: #FDECEC;
    color: #DC2626;
    border-radius: 50%;
}

.modal-contenido h2 {
    color: var(--color-primario);
    font-size: 23px;
    margin-bottom: 12px;
}

.modal-contenido p {
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.7;
    margin-bottom: 25px;
}

.modal-acciones {
    display: flex;
    gap: 12px;
}

.btn-cancelar,
.btn-confirmar {
    flex: 1;
    padding: 13px 10px;
    border-radius: 9px;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
}

.btn-cancelar {
    border: 1px solid var(--color-borde);
    background-color: white;
    color: var(--color-primario);
}

.btn-confirmar {
    border: none;
    background-color: #DC2626;
    color: white;
}

.btn-confirmar:hover {
    background-color: #B91C1C;
}

.modal-enter-active,
.modal-leave-active {
    transition: opacity 0.25s ease;
}

.modal-enter-from,
.modal-leave-to {
    opacity: 0;
}

/* Diseño responsive */

@media (max-width: 1100px) {

    .carrito-contenido {
        grid-template-columns: 1fr;
    }

    .resumen-pedido {
        position: static;
    }

}

@media (max-width: 650px) {

    .carrito-banner {
        padding: 25px;
    }

    .lista-productos {
        padding: 16px;
    }

    .encabezado-lista {
        flex-wrap: wrap;
    }

    .encabezados-productos {
        display: none;
    }

    .producto-carrito {
        grid-template-columns: 1fr auto 35px;
        gap: 15px;
    }

    .producto-datos {
        grid-column: 1 / -1;
    }

    .producto-imagen {
        width: 80px;
        height: 85px;
    }

    .subtotal-producto {
        font-size: 14px;
    }

    .resumen-pedido {
        padding: 20px;
    }

    .modal-contenido {
        padding: 25px;
    }

}

</style>
