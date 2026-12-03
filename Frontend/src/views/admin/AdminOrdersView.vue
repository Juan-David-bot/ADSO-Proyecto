
<script setup>
import { ref, computed } from 'vue'
import { RouterLink } from 'vue-router'

import {
    ShoppingBag,
    Clock,
    Truck,
    PackageCheck,
    Search,
    Eye,
    X,
    Info,
    CheckCircle
} from 'lucide-vue-next'

import { useVentasStore } from '../../stores/ventas'
import { useAdminAuthStore } from '../../stores/adminAuth'

import '../../assets/css/ventas-admin.css'

const ventas = useVentasStore()
const adminAuth = useAdminAuthStore()

const busqueda = ref('')
const filtroEstado = ref('todos')
const seleccionado = ref(null)
const nuevoEstado = ref('')
const mensaje = ref('')
const error = ref('')

const moneda = new Intl.NumberFormat('es-CO', {
    style: 'currency',
    currency: 'COP',
    maximumFractionDigits: 0
})

const estados = [
    'Pendiente',
    'Confirmado',
    'En preparación',
    'Enviado',
    'Entregado',
    'Cancelado'
]

const estadisticas = computed(() => [
    {
        titulo: 'Total pedidos',
        valor: ventas.pedidos.length,
        icono: ShoppingBag,
        clase: 'azul'
    },
    {
        titulo: 'Pedidos pendientes',
        valor: ventas.pedidos.filter(
            item => item.estado === 'Pendiente'
        ).length,
        icono: Clock,
        clase: 'naranja'
    },
    {
        titulo: 'Pedidos enviados',
        valor: ventas.pedidos.filter(
            item => item.estado === 'Enviado'
        ).length,
        icono: Truck,
        clase: 'morado'
    },
    {
        titulo: 'Pedidos entregados',
        valor: ventas.pedidos.filter(
            item => item.estado === 'Entregado'
        ).length,
        icono: PackageCheck,
        clase: 'verde'
    }
])

function normalizar(texto) {
    return String(texto ?? '')
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .trim()
        .toLowerCase()
}

const filtrados = computed(() => {

    const termino = normalizar(busqueda.value)

    return ventas.pedidos.filter(pedido => {

        const texto = normalizar(
            `${pedido.codigo} ${pedido.cliente} ${pedido.correo}`
        )

        return texto.includes(termino) &&
            (
                filtroEstado.value === 'todos' ||
                pedido.estado === filtroEstado.value
            )
    })
})

const pedido = computed(() =>
    seleccionado.value === null
        ? null
        : ventas.obtenerPedido(seleccionado.value)
)

const pago = computed(() =>
    pedido.value
        ? ventas.obtenerPago(pedido.value.id)
        : null
)

function claseEstado(estado) {

    if (['Entregado', 'Aprobado'].includes(estado)) {
        return 'verde'
    }

    if (['Cancelado', 'Rechazado', 'Reembolsado'].includes(estado)) {
        return 'rojo'
    }

    if (estado === 'Pendiente') {
        return 'naranja'
    }

    if (estado === 'Enviado') {
        return 'morado'
    }

    return 'azul'
}

function fecha(valor) {
    if (!valor) return 'Sin registrar'

    return new Intl.DateTimeFormat('es-CO', {
        dateStyle: 'short',
        timeStyle: 'short'
    }).format(new Date(valor))
}

function verPedido(item) {
    seleccionado.value = item.id
    nuevoEstado.value = ''
    error.value = ''
    mensaje.value = ''
}

function cerrarModal() {
    seleccionado.value = null
    nuevoEstado.value = ''
    error.value = ''
}

function confirmarEstado() {

    if (!pedido.value || !nuevoEstado.value) return

    const resultado = ventas.cambiarEstadoPedido(
        pedido.value.id,
        nuevoEstado.value
    )

    if (!resultado.exito) {
        error.value = resultado.mensaje
        return
    }

    mensaje.value = resultado.mensaje
    nuevoEstado.value = ''
    error.value = ''
    cerrarModal()
}

const descripcionCambio = computed(() => {

    if (nuevoEstado.value === 'Confirmado') {
        return 'Se descontarán las unidades del inventario.'
    }

    if (nuevoEstado.value === 'Cancelado') {
        return 'Se devolverá el stock si fue descontado. Un pago aprobado se marcará como reembolsado de demostración.'
    }

    if (nuevoEstado.value === 'Enviado') {
        return 'Se marcará el pedido como enviado. No se volverá a descontar inventario.'
    }

    return 'Se actualizará el estado y se registrará el empleado responsable.'
})
</script>

<template>

    <section
        v-if="adminAuth.tienePermiso('pedidos')"
        class="admin-pagina ventas-pagina"
        @keydown.esc="cerrarModal"
    >

        <div class="admin-encabezado-pagina">
            <div>
                <h1>Gestión de pedidos</h1>
                <p>Administra las compras y el despacho de productos.</p>
            </div>
        </div>

        <div class="estadisticas">
            <article
                v-for="item in estadisticas"
                :key="item.titulo"
                class="admin-tarjeta estadistica"
            >
                <div class="icono" :class="item.clase">
                    <component :is="item.icono" :size="25" />
                </div>
                <div>
                    <span>{{ item.titulo }}</span>
                    <strong>{{ item.valor }}</strong>
                </div>
            </article>
        </div>

        <div class="aviso">
            <Info :size="20" />
            Los pedidos son ficticios. Los cambios de estado
            y existencias se reinician al recargar la página.
        </div>

        <div v-if="mensaje" class="mensaje" role="status">
            <CheckCircle :size="20" />
            {{ mensaje }}
        </div>

        <section class="admin-tarjeta tabla-contenedor">

            <div class="tabla-encabezado">
                <div>
                    <h2>Pedidos registrados</h2>
                    <p>{{ filtrados.length }} registros encontrados</p>
                </div>
                <ShoppingBag :size="26" />
            </div>

            <div class="filtros">

                <div class="buscador">
                    <Search :size="20" />
                    <input
                        v-model="busqueda"
                        type="search"
                        aria-label="Buscar pedidos"
                        placeholder="Buscar pedido, cliente o correo..."
                    />
                </div>

                <select
                    v-model="filtroEstado"
                    aria-label="Filtrar estado del pedido"
                >
                    <option value="todos">Todos los estados</option>
                    <option
                        v-for="estado in estados"
                        :key="estado"
                        :value="estado"
                    >
                        {{ estado }}
                    </option>
                </select>

                <button
                    type="button"
                    class="admin-btn admin-btn-secundario"
                    @click="busqueda = ''; filtroEstado = 'todos'"
                >
                    Limpiar
                </button>

            </div>

            <div v-if="filtrados.length" class="tabla-scroll">

                <table>
                    <thead>
                        <tr>
                            <th>Pedido</th>
                            <th>Cliente</th>
                            <th>Fecha</th>
                            <th>Total</th>
                            <th>Estado del pedido</th>
                            <th>Estado del pago</th>
                            <th>Acción</th>
                        </tr>
                    </thead>

                    <tbody>
                        <tr
                            v-for="item in filtrados"
                            :key="item.id"
                        >
                            <td class="codigo">{{ item.codigo }}</td>
                            <td>{{ item.cliente }}</td>
                            <td>{{ fecha(item.fecha) }}</td>
                            <td>{{ moneda.format(ventas.totalPedido(item)) }}</td>

                            <td>
                                <span
                                    class="etiqueta"
                                    :class="claseEstado(item.estado)"
                                >
                                    {{ item.estado }}
                                </span>
                            </td>

                            <td>
                                <span
                                    class="etiqueta"
                                    :class="claseEstado(
                                        ventas.obtenerPago(item.id)?.estado
                                    )"
                                >
                                    {{ ventas.obtenerPago(item.id)?.estado
                                        || 'Sin registrar' }}
                                </span>
                            </td>

                            <td>
                                <button
                                    type="button"
                                    class="btn-ver"
                                    @click="verPedido(item)"
                                >
                                    <Eye :size="17" />
                                    Gestionar
                                </button>
                            </td>
                        </tr>
                    </tbody>
                </table>

            </div>

            <div v-else class="vacio">
                <ShoppingBag :size="45" />
                <h3>No se encontraron pedidos</h3>
                <p>Intenta cambiar los filtros de búsqueda.</p>
            </div>

        </section>

        <Transition name="modal">

            <div
                v-if="pedido"
                class="modal-fondo"
                @click.self="cerrarModal"
            >

                <div
                    class="modal-contenido"
                    role="dialog"
                    aria-modal="true"
                    aria-labelledby="titulo-pedido"
                >

                    <div class="modal-encabezado">
                        <h2 id="titulo-pedido">
                            Pedido {{ pedido.codigo }}
                        </h2>
                        <button
                            type="button"
                            aria-label="Cerrar detalles"
                            @click="cerrarModal"
                        >
                            <X :size="23" />
                        </button>
                    </div>

                    <div class="grid-detalles">

                        <div class="detalle">
                            <span>Cliente</span>
                            <strong>{{ pedido.cliente }}</strong>
                        </div>

                        <div class="detalle">
                            <span>Correo</span>
                            <strong>{{ pedido.correo }}</strong>
                        </div>

                        <div class="detalle">
                            <span>Dirección de entrega</span>
                            <strong>{{ pedido.direccion }}</strong>
                        </div>

                        <div class="detalle">
                            <span>Fecha del pedido</span>
                            <strong>{{ fecha(pedido.fecha) }}</strong>
                        </div>

                        <div class="detalle">
                            <span>Estado del pedido</span>
                            <strong>{{ pedido.estado }}</strong>
                        </div>

                        <div class="detalle">
                            <span>Estado del pago</span>
                            <strong>{{ pago?.estado || 'Sin registrar' }}</strong>
                        </div>

                        <div class="detalle">
                            <span>Método de pago</span>
                            <strong>{{ pago?.metodo || 'Sin registrar' }}</strong>
                        </div>

                        <div class="detalle">
                            <span>Inventario descontado</span>
                            <strong>{{ pedido.stockDescontado ? 'Sí' : 'No' }}</strong>
                        </div>

                    </div>

                    <section class="seccion-modal">

                        <h3>Productos del pedido</h3>

                        <div class="tabla-scroll">

                            <table style="min-width: 480px">

                                <thead>
                                    <tr>
                                        <th>Producto</th>
                                        <th>Cantidad</th>
                                        <th>Precio</th>
                                        <th>Subtotal</th>
                                    </tr>
                                </thead>

                                <tbody>
                                    <tr
                                        v-for="item in pedido.detalles"
                                        :key="item.idProducto"
                                    >
                                        <td>{{ item.nombre }}</td>
                                        <td>{{ item.cantidad }}</td>
                                        <td>{{ moneda.format(item.precio) }}</td>
                                        <td>
                                            {{ moneda.format(
                                                item.precio * item.cantidad
                                            ) }}
                                        </td>
                                    </tr>
                                </tbody>

                            </table>

                        </div>

                        <div class="totales">

                            <div>
                                <span>Subtotal</span>
                                <strong>
                                    {{ moneda.format(ventas.subtotalPedido(pedido)) }}
                                </strong>
                            </div>

                            <div>
                                <span>Envío</span>
                                <strong>{{ moneda.format(pedido.envio) }}</strong>
                            </div>

                            <div class="total-final">
                                <span>Total del pedido</span>
                                <strong>
                                    {{ moneda.format(ventas.totalPedido(pedido)) }}
                                </strong>
                            </div>

                        </div>

                    </section>

                    <section class="seccion-modal">

                        <h3>Actualizar estado</h3>

                        <div
                            v-if="ventas.accionesPedido(pedido).length"
                            class="admin-campo"
                        >

                            <label for="nuevo-estado-pedido">
                                Seleccionar nuevo estado
                            </label>

                            <select
                                id="nuevo-estado-pedido"
                                v-model="nuevoEstado"
                                @change="error = ''"
                            >
                                <option value="">Seleccionar</option>

                                <option
                                    v-for="estado in ventas.accionesPedido(pedido)"
                                    :key="estado"
                                    :value="estado"
                                >
                                    {{ estado }}
                                </option>
                            </select>

                        </div>

                        <p v-else>
                            Este pedido no admite más cambios de estado.
                        </p>

                        <div v-if="nuevoEstado" class="confirmacion">
                            <strong>
                                Confirmar cambio a {{ nuevoEstado }}
                            </strong>

                            <p>{{ descripcionCambio }}</p>

                            <button
                                type="button"
                                class="admin-btn"
                                :class="nuevoEstado === 'Cancelado'
                                    ? 'admin-btn-peligro'
                                    : 'admin-btn-primario'"
                                @click="confirmarEstado"
                            >
                                Confirmar cambio
                            </button>
                        </div>

                        <div v-if="error" class="error" role="alert">
                            {{ error }}
                        </div>

                        <RouterLink
                            v-if="pago && adminAuth.tienePermiso('pagos')"
                            :to="{
                                name: 'admin-pagos',
                                query: { pedido: pedido.codigo }
                            }"
                            class="admin-btn admin-btn-secundario"
                        >
                            Consultar pago asociado
                        </RouterLink>

                    </section>

                    <section class="seccion-modal">
                        <h3>Historial del pedido</h3>

                        <ul class="historial">
                            <li
                                v-for="(item, index) in pedido.historial"
                                :key="index"
                            >
                                <strong>{{ item.estado }}</strong>
                                <small>
                                    {{ fecha(item.fecha) }} · {{ item.responsable }}
                                </small>
                            </li>
                        </ul>
                    </section>

                    <div class="modal-pie">
                        <button
                            type="button"
                            class="admin-btn admin-btn-secundario"
                            @click="cerrarModal"
                        >
                            Cerrar
                        </button>
                    </div>

                </div>

            </div>

        </Transition>

    </section>

    <section v-else class="admin-pagina">
        <div class="admin-tarjeta">
            <h2>Acceso no autorizado</h2>
        </div>
    </section>

</template>