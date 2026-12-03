
<script setup>
import { ref, computed } from 'vue'
import { RouterLink } from 'vue-router'

import {
    Package,
    PackageSearch,
    ShoppingBag,
    Truck,
    CircleCheck,
    Clock,
    XCircle,
    CalendarDays,
    ChevronRight,
    ArrowRight,
    X,
    Info
} from 'lucide-vue-next'

import { productos } from '../../data/productos.js'

// Pedidos ficticios para probar la interfaz
const pedidos = ref([
    {
        id: 1001,
        fecha: '2026-12-03',
        estado: 'Pendiente',
        envio: 0,
        items: [
            {
                idProducto: 1,
                cantidad: 1,
                precio: 89900
            }
        ]
    },
    {
        id: 1002,
        fecha: '2026-11-28',
        estado: 'Enviado',
        envio: 0,
        items: [
            {
                idProducto: 3,
                cantidad: 1,
                precio: 79900
            },
            {
                idProducto: 4,
                cantidad: 1,
                precio: 24900
            }
        ]
    },
    {
        id: 1003,
        fecha: '2026-11-20',
        estado: 'Entregado',
        envio: 0,
        items: [
            {
                idProducto: 2,
                cantidad: 1,
                precio: 65900
            }
        ]
    }
])

// Filtro seleccionado
const filtroEstado = ref('Todos')

// Pedido seleccionado
const pedidoSeleccionado = ref(null)

// Estados disponibles
const estados = [
    'Todos',
    'Pendiente',
    'Confirmado',
    'Enviado',
    'Entregado',
    'Cancelado'
]

// Configuración visual de los estados
const configuracionEstados = {
    Pendiente: {
        icono: Clock,
        clase: 'pendiente'
    },
    Confirmado: {
        icono: CircleCheck,
        clase: 'confirmado'
    },
    Enviado: {
        icono: Truck,
        clase: 'enviado'
    },
    Entregado: {
        icono: CircleCheck,
        clase: 'entregado'
    },
    Cancelado: {
        icono: XCircle,
        clase: 'cancelado'
    }
}

// Buscar información de un producto
function obtenerProducto(id) {

    return productos.find(
        producto => producto.id === id
    )

}

// Calcular subtotal del pedido
function calcularSubtotal(pedido) {

    return pedido.items.reduce(
        (total, item) =>
            total + item.precio * item.cantidad,
        0
    )

}

// Calcular total del pedido
function calcularTotal(pedido) {

    return calcularSubtotal(pedido) + pedido.envio

}

// Calcular cantidad de unidades
function calcularCantidad(pedido) {

    return pedido.items.reduce(
        (total, item) => total + item.cantidad,
        0
    )

}

// Formatear precios
function formatearPrecio(precio) {

    return new Intl.NumberFormat('es-CO', {
        style: 'currency',
        currency: 'COP',
        maximumFractionDigits: 0
    }).format(precio)

}

// Formatear fechas
function formatearFecha(fecha) {

    return new Intl.DateTimeFormat('es-CO', {
        day: 'numeric',
        month: 'long',
        year: 'numeric',
        timeZone: 'UTC'
    }).format(new Date(fecha))

}

// Total de pedidos
const totalPedidos = computed(() => {

    return pedidos.value.length

})

// Pedidos que todavía están en proceso
const pedidosEnProceso = computed(() => {

    return pedidos.value.filter(pedido =>

        ['Pendiente', 'Confirmado', 'Enviado']
            .includes(pedido.estado)

    ).length

})

// Pedidos entregados
const pedidosEntregados = computed(() => {

    return pedidos.value.filter(
        pedido => pedido.estado === 'Entregado'
    ).length

})

// Filtrar y ordenar pedidos
const pedidosFiltrados = computed(() => {

    return pedidos.value
        .filter(pedido =>

            filtroEstado.value === 'Todos' ||
            pedido.estado === filtroEstado.value

        )
        .sort((a, b) =>
            b.fecha.localeCompare(a.fecha)
        )

})

// Abrir detalles
function verDetalles(pedido) {

    pedidoSeleccionado.value = pedido

}

// Cerrar detalles
function cerrarDetalles() {

    pedidoSeleccionado.value = null

}
</script>

<template>

    <div class="mis-pedidos">

        <!-- Tarjetas de estadísticas -->

        <div class="estadisticas">

            <div class="tarjeta-estadistica">

                <div class="icono-estadistica total">

                    <ShoppingBag :size="24" />

                </div>

                <strong>{{ totalPedidos }}</strong>

                <span>Total de pedidos</span>

            </div>

            <div class="tarjeta-estadistica">

                <div class="icono-estadistica proceso">

                    <Truck :size="24" />

                </div>

                <strong>{{ pedidosEnProceso }}</strong>

                <span>En proceso</span>

            </div>

            <div class="tarjeta-estadistica">

                <div class="icono-estadistica entregado">

                    <CircleCheck :size="24" />

                </div>

                <strong>{{ pedidosEntregados }}</strong>

                <span>Entregados</span>

            </div>

        </div>

        <!-- Encabezado y filtros -->

        <div class="encabezado-pedidos">

            <div>

                <h3>Historial de compras</h3>

                <p>

                    {{ pedidosFiltrados.length }}

                    {{ pedidosFiltrados.length === 1
                        ? 'pedido encontrado'
                        : 'pedidos encontrados' }}

                </p>

            </div>

            <div class="filtro-estado">

                <label for="estado-pedido">
                    Estado
                </label>

                <select
                    id="estado-pedido"
                    v-model="filtroEstado"
                >

                    <option
                        v-for="estado in estados"
                        :key="estado"
                        :value="estado"
                    >

                        {{ estado }}

                    </option>

                </select>

            </div>

        </div>

        <!-- Lista de pedidos -->

        <div
            v-if="pedidosFiltrados.length"
            class="lista-pedidos"
        >

            <article
                v-for="pedido in pedidosFiltrados"
                :key="pedido.id"
                class="tarjeta-pedido"
            >

                <!-- Encabezado del pedido -->

                <div class="pedido-encabezado">

                    <div>

                        <h3>

                            Pedido #PZ-{{ pedido.id }}

                        </h3>

                        <div class="fecha-pedido">

                            <CalendarDays :size="15" />

                            {{ formatearFecha(pedido.fecha) }}

                        </div>

                    </div>

                    <span
                        class="estado-pedido"
                        :class="
                            configuracionEstados[pedido.estado]?.clase
                        "
                    >

                        <component
                            :is="
                                configuracionEstados[pedido.estado]?.icono
                            "
                            :size="15"
                        />

                        {{ pedido.estado }}

                    </span>

                </div>

                <!-- Productos del pedido -->

                <div class="productos-pedido">

                    <div
                        v-for="item in pedido.items"
                        :key="item.idProducto"
                        class="producto-pedido"
                    >

                        <div class="producto-imagen">

                            <img
                                v-if="
                                    obtenerProducto(item.idProducto)?.imagen
                                "
                                :src="
                                    obtenerProducto(item.idProducto).imagen
                                "
                                :alt="
                                    obtenerProducto(item.idProducto).nombre
                                "
                            >

                            <Package v-else :size="30" />

                        </div>

                        <div class="producto-informacion">

                            <RouterLink
                                v-if="obtenerProducto(item.idProducto)"
                                :to="{
                                    name: 'detalle-producto',
                                    params: {
                                        id: item.idProducto
                                    }
                                }"
                                class="nombre-producto"
                            >

                                {{ obtenerProducto(item.idProducto).nombre }}

                            </RouterLink>

                            <strong
                                v-else
                                class="nombre-producto"
                            >

                                Producto no disponible

                            </strong>

                            <span>

                                Cantidad: {{ item.cantidad }}

                            </span>

                        </div>

                        <strong class="precio-producto">

                            {{ formatearPrecio(
                                item.precio * item.cantidad
                            ) }}

                        </strong>

                    </div>

                </div>

                <!-- Total y acciones -->

                <div class="pedido-pie">

                    <div class="total-pedido">

                        <span>Total de la compra</span>

                        <strong>

                            {{ formatearPrecio(
                                calcularTotal(pedido)
                            ) }}

                        </strong>

                    </div>

                    <button
                        type="button"
                        class="btn-detalles"
                        @click="verDetalles(pedido)"
                    >

                        Ver detalles

                        <ChevronRight :size="18" />

                    </button>

                </div>

            </article>

        </div>

        <!-- Estado vacío -->

        <div
            v-else
            class="pedidos-vacios"
        >

            <div class="icono-vacio">

                <PackageSearch
                    :size="65"
                    :stroke-width="1.5"
                />

            </div>

            <h3>

                {{ pedidos.length === 0
                    ? 'Todavía no tienes pedidos'
                    : 'No se encontraron pedidos' }}

            </h3>

            <p>

                {{ pedidos.length === 0
                    ? 'Aquí podrás consultar tus próximas compras.'
                    : 'Prueba seleccionando otro estado.' }}

            </p>

            <button
                v-if="pedidos.length > 0"
                type="button"
                class="btn-principal"
                @click="filtroEstado = 'Todos'"
            >

                Ver todos los pedidos

            </button>

            <RouterLink
                v-else
                to="/productos"
                class="btn-principal"
            >

                Explorar productos

                <ArrowRight :size="18" />

            </RouterLink>

        </div>

        <!-- Aviso de demostración -->

        <div class="aviso-demo">

            <Info :size="19" />

            <p>

                Los pedidos mostrados son ejemplos de
                demostración. El historial real estará
                disponible cuando se implemente el
                proceso de compra y la conexión con
                la base de datos.

            </p>

        </div>

        <!-- Modal de detalles del pedido -->

        <Teleport to="body">

            <Transition name="modal">

                <div
                    v-if="pedidoSeleccionado"
                    class="modal-fondo"
                    @click.self="cerrarDetalles"
                    @keydown.esc="cerrarDetalles"
                >

                    <div
                        class="modal-pedido"
                        role="dialog"
                        aria-modal="true"
                        aria-labelledby="titulo-pedido"
                    >

                        <!-- Encabezado del modal -->

                        <div class="modal-encabezado">

                            <div>

                                <h2 id="titulo-pedido">

                                    Detalles del pedido

                                </h2>

                                <p>

                                    #PZ-{{ pedidoSeleccionado.id }}

                                </p>

                            </div>

                            <button
                                type="button"
                                class="btn-cerrar"
                                aria-label="Cerrar detalles"
                                @click="cerrarDetalles"
                            >

                                <X :size="24" />

                            </button>

                        </div>

                        <!-- Información general -->

                        <div class="informacion-general">

                            <div>

                                <span>Fecha del pedido</span>

                                <strong>

                                    {{ formatearFecha(
                                        pedidoSeleccionado.fecha
                                    ) }}

                                </strong>

                            </div>

                            <div>

                                <span>Estado actual</span>

                                <strong
                                    class="estado-pedido"
                                    :class="
                                        configuracionEstados[
                                            pedidoSeleccionado.estado
                                        ]?.clase
                                    "
                                >

                                    {{ pedidoSeleccionado.estado }}

                                </strong>

                            </div>

                            <div>

                                <span>Total de unidades</span>

                                <strong>

                                    {{ calcularCantidad(
                                        pedidoSeleccionado
                                    ) }}

                                </strong>

                            </div>

                        </div>

                        <!-- Productos comprados -->

                        <h3 class="titulo-productos">

                            Productos comprados

                        </h3>

                        <div class="detalle-productos">

                            <div
                                v-for="item in pedidoSeleccionado.items"
                                :key="item.idProducto"
                                class="producto-pedido"
                            >

                                <div class="producto-imagen">

                                    <img
                                        v-if="
                                            obtenerProducto(
                                                item.idProducto
                                            )?.imagen
                                        "
                                        :src="
                                            obtenerProducto(
                                                item.idProducto
                                            ).imagen
                                        "
                                        :alt="
                                            obtenerProducto(
                                                item.idProducto
                                            ).nombre
                                        "
                                    >

                                    <Package v-else :size="28" />

                                </div>

                                <div class="producto-informacion">

                                    <strong class="nombre-producto">

                                        {{
                                            obtenerProducto(
                                                item.idProducto
                                            )?.nombre ||
                                            'Producto no disponible'
                                        }}

                                    </strong>

                                    <span>

                                        {{ item.cantidad }}

                                        ×

                                        {{ formatearPrecio(item.precio) }}

                                    </span>

                                </div>

                                <strong class="precio-producto">

                                    {{ formatearPrecio(
                                        item.precio * item.cantidad
                                    ) }}

                                </strong>

                            </div>

                        </div>

                        <!-- Resumen de valores -->

                        <div class="resumen-pedido">

                            <div class="fila-resumen">

                                <span>Subtotal</span>

                                <strong>

                                    {{ formatearPrecio(
                                        calcularSubtotal(
                                            pedidoSeleccionado
                                        )
                                    ) }}

                                </strong>

                            </div>

                            <div class="fila-resumen">

                                <span>Envío</span>

                                <strong>

                                    {{ formatearPrecio(
                                        pedidoSeleccionado.envio
                                    ) }}

                                </strong>

                            </div>

                            <div class="fila-resumen total-final">

                                <span>Total del pedido</span>

                                <strong>

                                    {{ formatearPrecio(
                                        calcularTotal(
                                            pedidoSeleccionado
                                        )
                                    ) }}

                                </strong>

                            </div>

                        </div>

                        <div class="modal-acciones">

                            <button
                                type="button"
                                class="btn-principal"
                                @click="cerrarDetalles"
                            >

                                Cerrar detalles

                            </button>

                        </div>

                    </div>

                </div>

            </Transition>

        </Teleport>

    </div>

</template>

<style scoped>

/* Contenedor principal */

.mis-pedidos {
    display: flex;
    flex-direction: column;
    gap: 25px;
}

/* Estadísticas */

.estadisticas {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 15px;
}

.tarjeta-estadistica {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
    padding: 20px;
    background-color: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 12px;
}

.icono-estadistica {
    display: flex;
    justify-content: center;
    align-items: center;
    width: 45px;
    height: 45px;
    border-radius: 10px;
}

.icono-estadistica.total {
    background-color: #E8EFF7;
    color: var(--color-primario);
}

.icono-estadistica.proceso {
    background-color: #DBEAFE;
    color: #2563EB;
}

.icono-estadistica.entregado {
    background-color: #E8F7EF;
    color: #26966A;
}

.tarjeta-estadistica strong {
    color: var(--color-primario);
    font-size: 30px;
    font-weight: 800;
}

.tarjeta-estadistica span {
    color: var(--color-texto-secundario);
    font-size: 12px;
}

/* Encabezado y filtros */

.encabezado-pedidos {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 15px;
}

.encabezado-pedidos h3 {
    color: var(--color-primario);
    font-size: 19px;
    margin-bottom: 6px;
}

.encabezado-pedidos p {
    color: var(--color-texto-secundario);
    font-size: 13px;
}

.filtro-estado {
    display: flex;
    align-items: center;
    gap: 10px;
}

.filtro-estado label {
    color: var(--color-texto-secundario);
    font-size: 12px;
    font-weight: 600;
}

.filtro-estado select {
    min-width: 140px;
    padding: 11px 13px;
    border: 1px solid var(--color-borde);
    border-radius: 8px;
    background-color: #F8FAFC;
    color: var(--color-primario);
    font-size: 13px;
    outline: none;
    cursor: pointer;
}

.filtro-estado select:focus {
    border-color: var(--color-primario);
}

/* Lista de pedidos */

.lista-pedidos {
    display: flex;
    flex-direction: column;
    gap: 20px;
}

.tarjeta-pedido {
    border: 1px solid var(--color-borde);
    border-radius: 14px;
    overflow: hidden;
    background-color: white;
}

/* Encabezado del pedido */

.pedido-encabezado {
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px;
    padding: 18px 20px;
    border-bottom: 1px solid var(--color-borde);
    background-color: #F8FAFC;
}

.pedido-encabezado h3 {
    color: var(--color-primario);
    font-size: 16px;
    margin-bottom: 7px;
}

.fecha-pedido {
    display: flex;
    align-items: center;
    gap: 6px;
    color: var(--color-texto-secundario);
    font-size: 12px;
}

/* Estados */

.estado-pedido {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 6px;
    padding: 7px 11px;
    border-radius: 20px;
    font-size: 11px;
    font-weight: 700;
    white-space: nowrap;
}

.estado-pedido.pendiente {
    background-color: #FFF3E8;
    color: #B85B20;
}

.estado-pedido.confirmado {
    background-color: #E8EFF7;
    color: #173B63;
}

.estado-pedido.enviado {
    background-color: #DBEAFE;
    color: #2563EB;
}

.estado-pedido.entregado {
    background-color: #E8F7EF;
    color: #21865C;
}

.estado-pedido.cancelado {
    background-color: #FDECEC;
    color: #DC2626;
}

/* Productos */

.productos-pedido,
.detalle-productos {
    display: flex;
    flex-direction: column;
    padding: 8px 20px;
}

.producto-pedido {
    display: flex;
    align-items: center;
    gap: 14px;
    padding: 14px 0;
}

.producto-pedido:not(:last-child) {
    border-bottom: 1px solid var(--color-borde);
}

.producto-imagen {
    display: flex;
    justify-content: center;
    align-items: center;
    width: 65px;
    height: 65px;
    padding: 7px;
    background-color: #F4F7FB;
    border-radius: 9px;
    color: #94A3B8;
    flex-shrink: 0;
}

.producto-imagen img {
    width: 100%;
    height: 100%;
    object-fit: contain;
}

.producto-informacion {
    display: flex;
    flex-direction: column;
    gap: 7px;
    flex: 1;
    min-width: 0;
}

.nombre-producto {
    color: var(--color-primario);
    font-size: 13px;
    font-weight: 600;
    text-decoration: none;
    line-height: 1.5;
    overflow-wrap: anywhere;
}

a.nombre-producto:hover {
    color: #C65F20;
}

.producto-informacion span {
    color: var(--color-texto-secundario);
    font-size: 12px;
}

.precio-producto {
    color: var(--color-primario);
    font-size: 13px;
    flex-shrink: 0;
}

/* Pie del pedido */

.pedido-pie {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 15px;
    padding: 18px 20px;
    border-top: 1px solid var(--color-borde);
}

.total-pedido {
    display: flex;
    flex-direction: column;
    gap: 6px;
}

.total-pedido span {
    color: var(--color-texto-secundario);
    font-size: 12px;
}

.total-pedido strong {
    color: var(--color-primario);
    font-size: 22px;
    font-weight: 800;
}

/* Botones */

.btn-detalles,
.btn-principal {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    padding: 12px 16px;
    border-radius: 9px;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
    text-decoration: none;
    transition: var(--transicion);
}

.btn-detalles {
    border: 1px solid var(--color-borde);
    background-color: white;
    color: var(--color-primario);
}

.btn-detalles:hover {
    background-color: #E8EFF7;
    border-color: #9BB5D1;
}

.btn-principal {
    background-color: var(--color-primario);
    color: white;
    border: none;
}

.btn-principal:hover {
    background-color: #102D4D;
}

/* Estado vacío */

.pedidos-vacios {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    min-height: 330px;
    padding: 30px 15px;
    gap: 18px;
    text-align: center;
}

.icono-vacio {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 125px;
    height: 125px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 50%;
}

.pedidos-vacios h3 {
    color: var(--color-primario);
    font-size: 21px;
}

.pedidos-vacios p {
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.6;
}

/* Aviso */

.aviso-demo {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    padding: 15px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 10px;
}

.aviso-demo svg {
    flex-shrink: 0;
}

.aviso-demo p {
    font-size: 12px;
    line-height: 1.7;
}

/* Ventana de detalles */

.modal-fondo {
    position: fixed;
    inset: 0;
    z-index: 9999;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 20px;
    background-color: rgba(15, 23, 42, 0.55);
    backdrop-filter: blur(3px);
}

.modal-pedido {
    width: 100%;
    max-width: 650px;
    max-height: 90vh;
    overflow-y: auto;
    padding: 30px;
    background-color: white;
    border-radius: 20px;
    box-shadow: 0 15px 50px rgba(0, 0, 0, 0.15);
}

.modal-encabezado {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    gap: 15px;
    padding-bottom: 20px;
    border-bottom: 1px solid var(--color-borde);
}

.modal-encabezado h2 {
    color: var(--color-primario);
    font-size: 24px;
    margin-bottom: 7px;
}

.modal-encabezado p {
    color: var(--color-texto-secundario);
    font-size: 14px;
}

.btn-cerrar {
    background: transparent;
    border: none;
    color: #64748B;
    cursor: pointer;
}

/* Información general */

.informacion-general {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 20px;
    padding: 22px 0;
}

.informacion-general div {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
}

.informacion-general span {
    color: var(--color-texto-secundario);
    font-size: 12px;
}

.informacion-general strong {
    color: var(--color-primario);
    font-size: 14px;
}

.informacion-general strong.estado-pedido {
    font-size: 11px;
}

.titulo-productos {
    color: var(--color-primario);
    font-size: 17px;
    margin: 10px 0 15px;
}

.detalle-productos {
    border: 1px solid var(--color-borde);
    border-radius: 10px;
}

/* Resumen */

.resumen-pedido {
    display: flex;
    flex-direction: column;
    gap: 18px;
    margin-top: 25px;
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

.total-final {
    padding-top: 20px;
    border-top: 1px solid var(--color-borde);
    color: var(--color-primario);
    font-weight: 700;
}

.total-final strong {
    font-size: 25px;
}

.modal-acciones {
    display: flex;
    justify-content: flex-end;
    margin-top: 25px;
}

/* Animaciones */

.modal-enter-active,
.modal-leave-active {
    transition: opacity 0.25s ease;
}

.modal-enter-from,
.modal-leave-to {
    opacity: 0;
}

/* Diseño responsive */

@media (max-width: 650px) {

    .estadisticas {
        gap: 8px;
    }

    .tarjeta-estadistica {
        padding: 12px;
    }

    .tarjeta-estadistica strong {
        font-size: 25px;
    }

    .tarjeta-estadistica span {
        font-size: 10px;
    }

    .encabezado-pedidos {
        flex-direction: column;
        align-items: stretch;
    }

    .filtro-estado select {
        flex: 1;
    }

    .producto-imagen {
        width: 50px;
        height: 50px;
    }

    .producto-pedido {
        flex-wrap: wrap;
        gap: 10px;
    }

    .pedido-pie {
        flex-wrap: wrap;
    }

    .modal-pedido {
        padding: 20px;
    }

}

@media (max-width: 400px) {

    .estadisticas {
        grid-template-columns: 1fr;
    }

    .tarjeta-estadistica {
        flex-direction: row;
        align-items: center;
    }

    .tarjeta-estadistica span {
        font-size: 12px;
    }

    .informacion-general {
        grid-template-columns: 1fr;
    }

    .pedido-pie .btn-detalles {
        width: 100%;
    }

}

</style>
