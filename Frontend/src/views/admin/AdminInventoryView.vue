
<script setup>
import { ref, computed } from 'vue'

import {
    Warehouse,
    Package,
    PackageX,
    TriangleAlert,
    DollarSign,
    Plus,
    Search,
    History,
    ArrowDownToLine,
    ArrowUpFromLine,
    CheckCircle,
    Info,
    X,
    Eye
} from 'lucide-vue-next'

import InventoryMovementForm from '../../components/admin/inventario/InventoryMovementForm.vue'

import { useCatalogoStore } from '../../stores/catalogo'
import { useInventarioStore } from '../../stores/inventario'

const catalogo = useCatalogoStore()
const inventario = useInventarioStore()

const pestana = ref('existencias')

const busqueda = ref('')
const filtroStock = ref('todos')

const busquedaMovimientos = ref('')
const filtroMovimiento = ref('todos')

const modal = ref('')
const idProductoSeleccionado = ref(null)
const movimientoSeleccionado = ref(null)

const mensaje = ref('')
const mensajeError = ref('')

const moneda = new Intl.NumberFormat('es-CO', {
    style: 'currency',
    currency: 'COP',
    maximumFractionDigits: 0
})

const estadisticas = computed(() => [
    {
        titulo: 'Unidades en inventario',
        valor: inventario.totalUnidades,
        icono: Package,
        clase: 'azul'
    },
    {
        titulo: 'Productos con stock bajo',
        valor: inventario.productosStockBajo.length,
        icono: TriangleAlert,
        clase: 'naranja'
    },
    {
        titulo: 'Productos agotados',
        valor: inventario.productosAgotados.length,
        icono: PackageX,
        clase: 'rojo'
    },
    {
        titulo: 'Valor del inventario',
        valor: moneda.format(inventario.valorInventario),
        icono: DollarSign,
        clase: 'verde'
    }
])

function normalizar(texto) {
    return String(texto ?? '')
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .toLowerCase()
        .trim()
}

function estadoStock(producto) {

    if (producto.stock === 0) {
        return 'agotado'
    }

    if (producto.stock <= producto.stockMinimo) {
        return 'bajo'
    }

    return 'disponible'

}

function textoStock(producto) {
    const estados = {
        agotado: 'Agotado',
        bajo: 'Stock bajo',
        disponible: 'Disponible'
    }

    return estados[estadoStock(producto)]
}

const productosFiltrados = computed(() => {

    const termino = normalizar(busqueda.value)

    return catalogo.productos.filter(producto => {

        const texto = normalizar(
            `${producto.codigo} ${producto.nombre} ${producto.marca}
            ${catalogo.nombreCategoria(producto.idCategoria)}`
        )

        return texto.includes(termino) &&
            (
                filtroStock.value === 'todos' ||
                estadoStock(producto) === filtroStock.value
            )

    })

})

const movimientosFiltrados = computed(() => {

    const termino = normalizar(busquedaMovimientos.value)

    return inventario.movimientos.filter(movimiento => {

        const texto = normalizar(
            `${movimiento.codigo} ${movimiento.codigoProducto}
            ${movimiento.nombreProducto} ${movimiento.empleado}
            ${movimiento.motivo}`
        )

        return texto.includes(termino) &&
            (
                filtroMovimiento.value === 'todos' ||
                movimiento.tipo === filtroMovimiento.value
            )

    })

})

function formatearFecha(fecha) {

    return new Intl.DateTimeFormat('es-CO', {
        dateStyle: 'short',
        timeStyle: 'short'
    }).format(new Date(fecha))

}

function abrirMovimiento(producto = null) {

    if (!inventario.puedeGestionar) {
        return
    }

    idProductoSeleccionado.value = producto?.id ?? null
    mensajeError.value = ''
    mensaje.value = ''
    modal.value = 'movimiento'

}

function guardarMovimiento(datos) {

    const resultado = inventario.registrarMovimiento(datos)

    if (!resultado.exito) {
        mensajeError.value = resultado.mensaje
        return
    }

    mensaje.value = resultado.mensaje

    cerrarModal()

}

function verMovimiento(movimiento) {

    movimientoSeleccionado.value = movimiento
    modal.value = 'detalles'

}

function cerrarModal() {

    modal.value = ''
    idProductoSeleccionado.value = null
    movimientoSeleccionado.value = null
    mensajeError.value = ''

}

const detallesMovimiento = computed(() => {

    const movimiento = movimientoSeleccionado.value

    if (!movimiento) {
        return []
    }

    return [
        { titulo: 'Código', valor: movimiento.codigo },
        { titulo: 'Producto', valor: movimiento.nombreProducto },
        { titulo: 'Tipo', valor: movimiento.tipo },
        { titulo: 'Cantidad', valor: movimiento.cantidad },
        { titulo: 'Stock anterior', valor: movimiento.stockAnterior },
        { titulo: 'Stock resultante', valor: movimiento.stockNuevo },
        { titulo: 'Motivo', valor: movimiento.motivo },
        { titulo: 'Empleado responsable', valor: movimiento.empleado },
        { titulo: 'Fecha', valor: formatearFecha(movimiento.fecha) }
    ]

})
</script>

<template>

    <section
        v-if="inventario.puedeGestionar"
        class="admin-pagina inventario-pagina"
        @keydown.esc="cerrarModal"
    >

        <div class="admin-encabezado-pagina">

            <div>
                <h1>Gestión de inventario</h1>
                <p>Controla las existencias y los movimientos de mercancía.</p>
            </div>

            <button
                type="button"
                class="admin-btn admin-btn-primario"
                @click="abrirMovimiento()"
            >
                <Plus :size="20" />
                Nuevo movimiento
            </button>

        </div>

        <!-- Indicadores -->

        <div class="grid-estadisticas">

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
                Modo demostración. Los movimientos y las existencias
                modificadas se reinician al recargar la página.
            </span>
        </div>

        <div v-if="mensaje" class="mensaje" role="status">
            <CheckCircle :size="20" />
            <span>{{ mensaje }}</span>
            <button
                type="button"
                aria-label="Cerrar mensaje"
                @click="mensaje = ''"
            >
                <X :size="18" />
            </button>
        </div>

        <!-- Pestañas -->

        <div class="pestanas">

            <button
                type="button"
                :class="{ activa: pestana === 'existencias' }"
                :aria-pressed="pestana === 'existencias'"
                @click="pestana = 'existencias'"
            >
                <Warehouse :size="19" />
                Existencias actuales
            </button>

            <button
                type="button"
                :class="{ activa: pestana === 'movimientos' }"
                :aria-pressed="pestana === 'movimientos'"
                @click="pestana = 'movimientos'"
            >
                <History :size="19" />
                Historial de movimientos
            </button>

        </div>

        <!-- Existencias -->

        <section
            v-if="pestana === 'existencias'"
            class="admin-tarjeta tabla-contenedor"
        >

            <div class="tabla-encabezado">

                <div>
                    <h2>Existencias por producto</h2>
                    <p>{{ productosFiltrados.length }} productos encontrados</p>
                </div>

                <Warehouse :size="26" />

            </div>

            <div class="filtros">

                <div class="buscador">
                    <Search :size="20" />
                    <input
                        v-model="busqueda"
                        type="search"
                        aria-label="Buscar producto"
                        placeholder="Buscar producto, código o categoría..."
                    />
                </div>

                <select
                    v-model="filtroStock"
                    aria-label="Filtrar existencias"
                >
                    <option value="todos">Todas las existencias</option>
                    <option value="disponible">Disponibles</option>
                    <option value="bajo">Stock bajo</option>
                    <option value="agotado">Agotados</option>
                </select>

                <button
                    type="button"
                    class="admin-btn admin-btn-secundario"
                    @click="busqueda = ''; filtroStock = 'todos'"
                >
                    Limpiar
                </button>

            </div>

            <div
                v-if="productosFiltrados.length"
                class="tabla-scroll"
            >

                <table>

                    <thead>
                        <tr>
                            <th>Código</th>
                            <th>Producto</th>
                            <th>Categoría</th>
                            <th>Stock actual</th>
                            <th>Stock mínimo</th>
                            <th>Disponibilidad</th>
                            <th>Estado</th>
                            <th>Acción</th>
                        </tr>
                    </thead>

                    <tbody>

                        <tr
                            v-for="producto in productosFiltrados"
                            :key="producto.id"
                        >

                            <td>{{ producto.codigo }}</td>

                            <td>
                                <strong>{{ producto.nombre }}</strong>
                            </td>

                            <td>
                                {{ catalogo.nombreCategoria(producto.idCategoria) }}
                            </td>

                            <td>
                                <strong class="cantidad">
                                    {{ producto.stock }} und.
                                </strong>
                            </td>

                            <td>{{ producto.stockMinimo }} und.</td>

                            <td>
                                <span
                                    class="etiqueta"
                                    :class="estadoStock(producto)"
                                >
                                    {{ textoStock(producto) }}
                                </span>
                            </td>

                            <td>
                                <span
                                    class="etiqueta"
                                    :class="producto.estado === 'activo'
                                        ? 'disponible'
                                        : 'agotado'"
                                >
                                    {{ producto.estado }}
                                </span>
                            </td>

                            <td>
                                <button
                                    type="button"
                                    class="btn-movimiento"
                                    @click="abrirMovimiento(producto)"
                                >
                                    <Plus :size="16" />
                                    Movimiento
                                </button>
                            </td>

                        </tr>

                    </tbody>

                </table>

            </div>

            <div v-else class="vacio">
                <Package :size="43" />
                <h3>No se encontraron productos</h3>
                <p>Intenta cambiar los filtros.</p>
            </div>

        </section>

        <!-- Historial -->

        <template v-else>

            <div class="resumen-movimientos">

                <article class="admin-tarjeta movimiento-resumen">
                    <div class="icono verde">
                        <ArrowDownToLine :size="25" />
                    </div>
                    <div>
                        <span>Unidades ingresadas</span>
                        <strong>{{ inventario.totalEntradas }}</strong>
                    </div>
                </article>

                <article class="admin-tarjeta movimiento-resumen">
                    <div class="icono rojo">
                        <ArrowUpFromLine :size="25" />
                    </div>
                    <div>
                        <span>Unidades retiradas</span>
                        <strong>{{ inventario.totalSalidas }}</strong>
                    </div>
                </article>

                <article class="admin-tarjeta movimiento-resumen">
                    <div class="icono azul">
                        <History :size="25" />
                    </div>
                    <div>
                        <span>Movimientos registrados</span>
                        <strong>{{ inventario.movimientos.length }}</strong>
                    </div>
                </article>

            </div>

            <section class="admin-tarjeta tabla-contenedor">

                <div class="tabla-encabezado">
                    <div>
                        <h2>Historial de movimientos</h2>
                        <p>Movimientos de la demostración actual.</p>
                    </div>
                    <History :size="25" />
                </div>

                <div class="filtros">

                    <div class="buscador">
                        <Search :size="20" />
                        <input
                            v-model="busquedaMovimientos"
                            type="search"
                            aria-label="Buscar movimientos"
                            placeholder="Buscar código, producto o empleado..."
                        />
                    </div>

                    <select
                        v-model="filtroMovimiento"
                        aria-label="Filtrar tipo de movimiento"
                    >
                        <option value="todos">Todos los movimientos</option>
                        <option value="Entrada">Entradas</option>
                        <option value="Salida">Salidas</option>
                    </select>

                    <button
                        type="button"
                        class="admin-btn admin-btn-secundario"
                        @click="busquedaMovimientos = ''; filtroMovimiento = 'todos'"
                    >
                        Limpiar
                    </button>

                </div>

                <div
                    v-if="movimientosFiltrados.length"
                    class="tabla-scroll"
                >

                    <table>

                        <thead>
                            <tr>
                                <th>Código</th>
                                <th>Producto</th>
                                <th>Tipo</th>
                                <th>Cantidad</th>
                                <th>Stock anterior</th>
                                <th>Stock nuevo</th>
                                <th>Responsable</th>
                                <th>Fecha</th>
                                <th>Acción</th>
                            </tr>
                        </thead>

                        <tbody>

                            <tr
                                v-for="movimiento in movimientosFiltrados"
                                :key="movimiento.id"
                            >

                                <td>{{ movimiento.codigo }}</td>

                                <td>{{ movimiento.nombreProducto }}</td>

                                <td>
                                    <span
                                        class="etiqueta"
                                        :class="movimiento.tipo === 'Entrada'
                                            ? 'disponible'
                                            : 'agotado'"
                                    >
                                        {{ movimiento.tipo }}
                                    </span>
                                </td>

                                <td>
                                    {{ movimiento.tipo === 'Entrada' ? '+' : '-' }}
                                    {{ movimiento.cantidad }}
                                </td>

                                <td>{{ movimiento.stockAnterior }}</td>

                                <td>{{ movimiento.stockNuevo }}</td>

                                <td>{{ movimiento.empleado }}</td>

                                <td>{{ formatearFecha(movimiento.fecha) }}</td>

                                <td>
                                    <button
                                        type="button"
                                        class="btn-ver"
                                        aria-label="Consultar movimiento"
                                        title="Ver detalles"
                                        @click="verMovimiento(movimiento)"
                                    >
                                        <Eye :size="18" />
                                    </button>
                                </td>

                            </tr>

                        </tbody>

                    </table>

                </div>

                <div v-else class="vacio">
                    <History :size="45" />
                    <h3>No se encontraron movimientos</h3>
                    <p>
                        Registra una entrada o salida,
                        o modifica los filtros.
                    </p>
                </div>

            </section>

        </template>

        <!-- Ventanas modales -->

        <Transition name="modal">

            <div
                v-if="modal"
                class="modal-fondo"
                @click.self="cerrarModal"
            >

                <div
                    class="modal-contenido"
                    role="dialog"
                    aria-modal="true"
                    aria-labelledby="titulo-modal-inventario"
                >

                    <div class="modal-encabezado">

                        <h2 id="titulo-modal-inventario">
                            {{ modal === 'movimiento'
                                ? 'Registrar movimiento'
                                : 'Detalles del movimiento' }}
                        </h2>

                        <button
                            type="button"
                            aria-label="Cerrar ventana"
                            @click="cerrarModal"
                        >
                            <X :size="23" />
                        </button>

                    </div>

                    <InventoryMovementForm
                        v-if="modal === 'movimiento'"
                        :id-producto="idProductoSeleccionado"
                        :mensaje-error="mensajeError"
                        @guardar="guardarMovimiento"
                        @cancelar="cerrarModal"
                    />

                    <template
                        v-else-if="movimientoSeleccionado"
                    >

                        <div class="grid-detalles">

                            <div
                                v-for="detalle in detallesMovimiento"
                                :key="detalle.titulo"
                                class="detalle"
                            >
                                <span>{{ detalle.titulo }}</span>
                                <strong>{{ detalle.valor }}</strong>
                            </div>

                        </div>

                        <div class="observaciones">
                            <h3>Observaciones</h3>
                            <p>
                                {{ movimientoSeleccionado.observaciones
                                    || 'Sin observaciones.' }}
                            </p>
                        </div>

                        <div class="modal-pie">
                            <button
                                type="button"
                                class="admin-btn admin-btn-primario"
                                @click="cerrarModal"
                            >
                                Cerrar
                            </button>
                        </div>

                    </template>

                </div>

            </div>

        </Transition>

    </section>

    <section v-else class="admin-pagina">
        <div class="admin-tarjeta vacio">
            <Warehouse :size="42" />
            <h2>Acceso no autorizado</h2>
            <p>No tienes permisos para gestionar inventario.</p>
        </div>
    </section>

</template>

<style scoped>

.inventario-pagina {
    display: flex;
    flex-direction: column;
    gap: 23px;
}

.admin-encabezado-pagina {
    margin-bottom: 0;
}

/* Estadísticas */

.grid-estadisticas {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 18px;
}

.estadistica,
.movimiento-resumen {
    display: flex;
    align-items: center;
    gap: 14px;
    padding: 20px;
}

.icono {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 50px;
    height: 50px;
    flex-shrink: 0;
    border-radius: 11px;
}

.azul {
    background: #E8EFF7;
    color: #173B63;
}

.verde,
.mensaje {
    background: #E8F7EF;
    color: #21865C;
}

.rojo {
    background: #FDECEC;
    color: #DC2626;
}

.naranja {
    background: #FFF3E8;
    color: #B85B20;
}

.estadistica > div:last-child,
.movimiento-resumen > div:last-child {
    min-width: 0;
}

.estadistica span,
.movimiento-resumen span {
    display: block;
    margin-bottom: 9px;
    color: var(--admin-texto-secundario);
    font-size: 12px;
    line-height: 1.5;
}

.estadistica strong,
.movimiento-resumen strong {
    color: var(--admin-primario);
    font-size: clamp(20px, 2vw, 28px);
    overflow-wrap: anywhere;
}

/* Avisos */

.aviso,
.mensaje {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 16px;
    border-radius: 9px;
    font-size: 12px;
    line-height: 1.7;
}

.aviso {
    background: #E8EFF7;
    color: #173B63;
}

.aviso svg,
.mensaje svg {
    flex-shrink: 0;
}

.mensaje span {
    flex: 1;
}

.mensaje button {
    background: transparent;
    border: none;
    color: inherit;
}

/* Pestañas */

.pestanas {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
    padding: 8px;
    background: white;
    border: 1px solid var(--admin-borde);
    border-radius: 10px;
}

.pestanas button {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 9px;
    padding: 13px 20px;
    background: transparent;
    border: none;
    border-radius: 7px;
    color: var(--admin-texto-secundario);
    font-size: 13px;
    font-weight: 600;
}

.pestanas button.activa {
    background: var(--admin-primario);
    color: white;
}

/* Tabla */

.tabla-contenedor {
    padding: 0;
    overflow: hidden;
}

.tabla-encabezado {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 15px;
    padding: 23px;
    color: var(--admin-primario);
    border-bottom: 1px solid var(--admin-borde);
}

.tabla-encabezado h2 {
    margin-bottom: 8px;
    font-size: 20px;
}

.tabla-encabezado p {
    color: var(--admin-texto-secundario);
    font-size: 12px;
}

/* Filtros */

.filtros {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    padding: 20px 23px;
}

.buscador {
    display: flex;
    align-items: center;
    flex: 1;
    gap: 10px;
    min-width: 200px;
    padding: 0 12px;
    border: 1px solid var(--admin-borde);
    border-radius: 8px;
    color: var(--admin-texto-secundario);
}

.buscador input {
    width: 100%;
    min-width: 0;
    padding: 12px 0;
    background: transparent;
    border: none;
    outline: none;
    font-size: 12px;
}

.buscador:focus-within {
    border-color: var(--admin-primario);
}

.filtros select {
    padding: 12px;
    background: white;
    border: 1px solid var(--admin-borde);
    border-radius: 8px;
    color: var(--admin-texto);
    font-size: 12px;
}

.tabla-scroll {
    overflow-x: auto;
}

table {
    width: 100%;
    min-width: 980px;
    border-collapse: collapse;
    text-align: left;
    font-size: 12px;
}

th {
    padding: 15px;
    background: #F1F5F9;
    color: var(--admin-primario);
    white-space: nowrap;
}

td {
    padding: 17px 15px;
    color: var(--admin-texto);
    border-bottom: 1px solid var(--admin-borde);
}

tbody tr:hover {
    background: #F8FAFC;
}

.cantidad {
    color: var(--admin-primario);
    font-size: 14px;
}

/* Estados */

.etiqueta {
    display: inline-block;
    padding: 6px 10px;
    border-radius: 20px;
    font-size: 11px;
    font-weight: 600;
    white-space: nowrap;
    text-transform: capitalize;
}

.disponible {
    background: #E8F7EF;
    color: #21865C;
}

.bajo {
    background: #FFF3E8;
    color: #B85B20;
}

.agotado {
    background: #FDECEC;
    color: #DC2626;
}

.btn-movimiento,
.btn-ver {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 7px;
    padding: 9px 11px;
    background: #E8EFF7;
    color: var(--admin-primario);
    border: none;
    border-radius: 7px;
    font-size: 11px;
    font-weight: 600;
}

.btn-movimiento:hover,
.btn-ver:hover {
    background: #D6E3F2;
}

/* Historial */

.resumen-movimientos {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 18px;
}

.vacio {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 15px;
    padding: 45px 20px;
    text-align: center;
    color: var(--admin-texto-secundario);
    font-size: 13px;
}

/* Ventanas modales */

.modal-fondo {
    position: fixed;
    inset: 0;
    z-index: 2200;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 20px;
    background: rgba(15, 23, 42, 0.6);
    backdrop-filter: blur(3px);
}

.modal-contenido {
    width: 100%;
    max-width: 650px;
    max-height: 90vh;
    overflow-y: auto;
    padding: 26px;
    background: white;
    border-radius: 15px;
}

.modal-encabezado {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 15px;
    margin-bottom: 23px;
    padding-bottom: 18px;
    border-bottom: 1px solid var(--admin-borde);
}

.modal-encabezado h2 {
    font-size: 21px;
}

.modal-encabezado button {
    background: transparent;
    color: var(--admin-texto-secundario);
    border: none;
}

.grid-detalles {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 22px;
    padding: 20px;
    background: #F8FAFC;
    border-radius: 10px;
}

.detalle {
    display: flex;
    flex-direction: column;
    gap: 8px;
    min-width: 0;
}

.detalle span {
    color: var(--admin-texto-secundario);
    font-size: 12px;
}

.detalle strong {
    color: var(--admin-primario);
    font-size: 13px;
    overflow-wrap: anywhere;
}

.observaciones {
    margin-top: 23px;
}

.observaciones h3 {
    margin-bottom: 12px;
    font-size: 16px;
}

.observaciones p {
    color: var(--admin-texto-secundario);
    font-size: 13px;
    line-height: 1.8;
    overflow-wrap: anywhere;
}

.modal-pie {
    display: flex;
    justify-content: flex-end;
    margin-top: 23px;
}

.modal-enter-active,
.modal-leave-active {
    transition: opacity 0.2s ease;
}

.modal-enter-from,
.modal-leave-to {
    opacity: 0;
}

/* Responsive */

@media (max-width: 1350px) {
    .grid-estadisticas {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }
}

@media (max-width: 750px) {
    .resumen-movimientos {
        grid-template-columns: 1fr;
    }
}

@media (max-width: 600px) {

    .estadistica {
        flex-direction: column;
        align-items: flex-start;
        padding: 15px;
    }

    .grid-estadisticas {
        gap: 12px;
    }

    .pestanas button {
        flex: 1;
        font-size: 11px;
        padding: 12px;
    }

    .filtros {
        flex-direction: column;
        padding: 16px;
    }

    .buscador {
        min-width: 0;
    }

    .modal-contenido {
        padding: 20px;
    }

    .grid-detalles {
        grid-template-columns: 1fr;
    }

}

</style>
