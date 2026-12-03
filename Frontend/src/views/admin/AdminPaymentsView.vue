
<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute } from 'vue-router'

import {
    CreditCard,
    DollarSign,
    Clock,
    CheckCircle,
    Search,
    Eye,
    X,
    Info
} from 'lucide-vue-next'

import { useVentasStore } from '../../stores/ventas'
import { useAdminAuthStore } from '../../stores/adminAuth'

import '../../assets/css/ventas-admin.css'

const ventas = useVentasStore()
const adminAuth = useAdminAuthStore()
const route = useRoute()

const busqueda = ref('')
const filtroEstado = ref('todos')
const filtroMetodo = ref('todos')

const seleccionado = ref(null)
const nuevoEstado = ref('')
const mensaje = ref('')
const error = ref('')

const moneda = new Intl.NumberFormat('es-CO', {
    style: 'currency',
    currency: 'COP',
    maximumFractionDigits: 0
})

watch(
    () => route.query.pedido,
    valor => {
        busqueda.value = typeof valor === 'string'
            ? valor
            : ''
    },
    { immediate: true }
)

const estadisticas = computed(() => [
    {
        titulo: 'Pagos registrados',
        valor: ventas.pagos.length,
        icono: CreditCard,
        clase: 'azul'
    },
    {
        titulo: 'Pagos pendientes',
        valor: ventas.pagos.filter(
            item =>
                item.estado === 'Pendiente' &&
                ventas.obtenerPedido(item.idPedido)?.estado !== 'Cancelado'
        ).length,
        icono: Clock,
        clase: 'naranja'
    },
    {
        titulo: 'Pagos aprobados',
        valor: ventas.pagos.filter(
            item => item.estado === 'Aprobado'
        ).length,
        icono: CheckCircle,
        clase: 'verde'
    },
    {
        titulo: 'Total cobrado (demo)',
        valor: moneda.format(ventas.totalCobrado),
        icono: DollarSign,
        clase: 'morado'
    }
])

function normalizar(texto) {
    return String(texto ?? '')
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .trim()
        .toLowerCase()
}

function montoPago(pago) {
    const pedido = ventas.obtenerPedido(pago.idPedido)

    return pedido ? ventas.totalPedido(pedido) : 0
}

function estadoVisible(pago) {

    const pedido = ventas.obtenerPedido(pago.idPedido)

    if (
        pedido?.estado === 'Cancelado' &&
        pago.estado !== 'Reembolsado'
    ) {
        return 'Anulado'
    }

    return pago.estado
}

const filtrados = computed(() => {

    const termino = normalizar(busqueda.value)

    return ventas.pagos.filter(item => {

        const pedido = ventas.obtenerPedido(item.idPedido)

        const texto = normalizar(
            `${item.codigo} ${pedido?.codigo}
            ${pedido?.cliente} ${item.referencia}`
        )

        return texto.includes(termino) &&
            (
                filtroEstado.value === 'todos' ||
                estadoVisible(item) === filtroEstado.value
            ) &&
            (
                filtroMetodo.value === 'todos' ||
                item.metodo === filtroMetodo.value
            )
    })
})

const pago = computed(() =>
    ventas.pagos.find(item => item.id === seleccionado.value)
)

const pedido = computed(() =>
    pago.value
        ? ventas.obtenerPedido(pago.value.idPedido)
        : null
)

function claseEstado(estado) {

    if (estado === 'Aprobado') {
        return 'verde'
    }

    if (['Rechazado', 'Anulado'].includes(estado)) {
        return 'rojo'
    }

    if (estado === 'Reembolsado') {
        return 'morado'
    }

    return 'naranja'
}

function fecha(valor) {

    if (!valor) {
        return 'Sin registrar'
    }

    return new Intl.DateTimeFormat('es-CO', {
        dateStyle: 'short',
        timeStyle: 'short'
    }).format(new Date(valor))
}

function limpiarFiltros() {
    busqueda.value = ''
    filtroEstado.value = 'todos'
    filtroMetodo.value = 'todos'
}

function verPago(item) {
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

    if (!pago.value || !nuevoEstado.value) {
        return
    }

    const resultado = ventas.cambiarEstadoPago(
        pago.value.id,
        nuevoEstado.value
    )

    if (!resultado.exito) {
        error.value = resultado.mensaje
        return
    }

    mensaje.value = resultado.mensaje
    cerrarModal()
}
</script>

<template>

    <section
        v-if="adminAuth.tienePermiso('pagos')"
        class="admin-pagina ventas-pagina"
        @keydown.esc="cerrarModal"
    >

        <div class="admin-encabezado-pagina">
            <div>
                <h1>Gestión de pagos</h1>
                <p>Consulta las transacciones asociadas a los pedidos.</p>
            </div>
        </div>

        <!-- Estadísticas -->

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

            <span>
                Modo demostración. No se realizan cobros,
                transferencias ni reembolsos reales.
                Todos los cambios son simulados.
            </span>
        </div>

        <div v-if="mensaje" class="mensaje" role="status">
            <CheckCircle :size="20" />
            {{ mensaje }}
        </div>

        <!-- Tabla de pagos -->

        <section class="admin-tarjeta tabla-contenedor">

            <div class="tabla-encabezado">
                <div>
                    <h2>Transacciones registradas</h2>
                    <p>{{ filtrados.length }} registros encontrados</p>
                </div>
                <CreditCard :size="26" />
            </div>

            <div class="filtros">

                <div class="buscador">
                    <Search :size="20" />
                    <input
                        v-model="busqueda"
                        type="search"
                        aria-label="Buscar pagos"
                        placeholder="Buscar pago, pedido o cliente..."
                    />
                </div>

                <select
                    v-model="filtroEstado"
                    aria-label="Filtrar estado del pago"
                >
                    <option value="todos">Todos los estados</option>
                    <option value="Pendiente">Pendiente</option>
                    <option value="Aprobado">Aprobado</option>
                    <option value="Rechazado">Rechazado</option>
                    <option value="Reembolsado">Reembolsado</option>
                    <option value="Anulado">Anulado</option>
                </select>

                <select
                    v-model="filtroMetodo"
                    aria-label="Filtrar método de pago"
                >
                    <option value="todos">Todos los métodos</option>
                    <option value="PSE">PSE</option>
                    <option value="Presencial">Presencial</option>
                </select>

                <button
                    type="button"
                    class="admin-btn admin-btn-secundario"
                    @click="limpiarFiltros"
                >
                    Limpiar
                </button>

            </div>

            <div v-if="filtrados.length" class="tabla-scroll">

                <table>

                    <thead>
                        <tr>
                            <th>Código de pago</th>
                            <th>Pedido</th>
                            <th>Cliente</th>
                            <th>Método</th>
                            <th>Valor</th>
                            <th>Estado</th>
                            <th>Fecha de actualización</th>
                            <th>Acción</th>
                        </tr>
                    </thead>

                    <tbody>

                        <tr
                            v-for="item in filtrados"
                            :key="item.id"
                        >

                            <td class="codigo">{{ item.codigo }}</td>

                            <td>
                                {{ ventas.obtenerPedido(item.idPedido)?.codigo }}
                            </td>

                            <td>
                                {{ ventas.obtenerPedido(item.idPedido)?.cliente }}
                            </td>

                            <td>{{ item.metodo }}</td>

                            <td>{{ moneda.format(montoPago(item)) }}</td>

                            <td>
                                <span
                                    class="etiqueta"
                                    :class="claseEstado(estadoVisible(item))"
                                >
                                    {{ estadoVisible(item) }}
                                </span>
                            </td>

                            <td>{{ fecha(item.fecha) }}</td>

                            <td>
                                <button
                                    type="button"
                                    class="btn-ver"
                                    @click="verPago(item)"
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
                <CreditCard :size="45" />
                <h3>No se encontraron pagos</h3>
                <p>Intenta cambiar los filtros de búsqueda.</p>
            </div>

        </section>

        <!-- Detalles del pago -->

        <Transition name="modal">

            <div
                v-if="pago && pedido"
                class="modal-fondo"
                @click.self="cerrarModal"
            >

                <div
                    class="modal-contenido"
                    role="dialog"
                    aria-modal="true"
                    aria-labelledby="titulo-pago"
                >

                    <div class="modal-encabezado">

                        <h2 id="titulo-pago">
                            Pago {{ pago.codigo }}
                        </h2>

                        <button
                            type="button"
                            aria-label="Cerrar detalles"
                            @click="cerrarModal"
                        >
                            <X :size="23" />
                        </button>

                    </div>

                    <div class="totales">

                        <div class="total-final">
                            <span>Valor del pago</span>
                            <strong>
                                {{ moneda.format(montoPago(pago)) }}
                            </strong>
                        </div>

                        <div>
                            <span>Estado</span>

                            <strong
                                class="etiqueta"
                                :class="claseEstado(estadoVisible(pago))"
                            >
                                {{ estadoVisible(pago) }}
                            </strong>
                        </div>

                    </div>

                    <section class="seccion-modal">

                        <h3>Información de la transacción</h3>

                        <div class="grid-detalles">

                            <div class="detalle">
                                <span>Pedido asociado</span>
                                <strong>{{ pedido.codigo }}</strong>
                            </div>

                            <div class="detalle">
                                <span>Cliente</span>
                                <strong>{{ pedido.cliente }}</strong>
                            </div>

                            <div class="detalle">
                                <span>Método de pago</span>
                                <strong>{{ pago.metodo }}</strong>
                            </div>

                            <div class="detalle">
                                <span>Estado del pedido</span>
                                <strong>{{ pedido.estado }}</strong>
                            </div>

                            <div class="detalle">
                                <span>Referencia de demostración</span>
                                <strong>
                                    {{ pago.referencia || 'Sin referencia' }}
                                </strong>
                            </div>

                            <div class="detalle">
                                <span>Fecha de actualización</span>
                                <strong>{{ fecha(pago.fecha) }}</strong>
                            </div>

                            <div class="detalle">
                                <span>Empleado responsable</span>
                                <strong>
                                    {{ pago.responsable || 'Sin asignar' }}
                                </strong>
                            </div>

                        </div>

                    </section>

                    <!-- Acciones -->

                    <section class="seccion-modal">

                        <h3>Gestionar estado del pago</h3>

                        <div
                            v-if="ventas.accionesPago(pago).length"
                            class="admin-campo"
                        >

                            <label for="nuevo-estado-pago">
                                Seleccionar resultado de demostración
                            </label>

                            <select
                                id="nuevo-estado-pago"
                                v-model="nuevoEstado"
                                @change="error = ''"
                            >
                                <option value="">Seleccionar</option>

                                <option
                                    v-for="estado in ventas.accionesPago(pago)"
                                    :key="estado"
                                    :value="estado"
                                >
                                    {{ estado === 'Pendiente'
                                        ? 'Reintentar pago'
                                        : estado }}
                                </option>
                            </select>

                        </div>

                        <p v-else>
                            No hay cambios de estado disponibles.
                        </p>

                        <div
                            v-if="nuevoEstado"
                            class="confirmacion"
                        >

                            <strong>
                                Confirmar estado: {{ nuevoEstado }}
                            </strong>

                            <p>
                                Esta operación únicamente modificará
                                los datos de demostración.
                                No se procesará dinero real.
                            </p>

                            <button
                                type="button"
                                class="admin-btn"
                                :class="nuevoEstado === 'Rechazado'
                                    ? 'admin-btn-peligro'
                                    : 'admin-btn-primario'"
                                @click="confirmarEstado"
                            >
                                Confirmar simulación
                            </button>

                        </div>

                        <div v-if="error" class="error" role="alert">
                            {{ error }}
                        </div>

                    </section>

                    <!-- Historial -->

                    <section class="seccion-modal">

                        <h3>Historial de la transacción</h3>

                        <ul
                            v-if="pago.historial.length"
                            class="historial"
                        >
                            <li
                                v-for="(item, index) in pago.historial"
                                :key="index"
                            >
                                <strong>{{ item.estado }}</strong>

                                <small>
                                    {{ fecha(item.fecha) }}
                                    · {{ item.responsable }}
                                </small>

                                <small v-if="item.referencia">
                                    {{ item.referencia }}
                                </small>
                            </li>
                        </ul>

                        <p v-else>
                            Todavía no se han registrado movimientos de pago.
                        </p>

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