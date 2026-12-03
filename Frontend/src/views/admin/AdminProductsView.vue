
<script setup>
import { ref, computed, watch } from 'vue'

import {
    Package,
    PackageCheck,
    PackageX,
    TriangleAlert,
    Search,
    Plus,
    Eye,
    Pencil,
    Power,
    X,
    Info,
    ChevronLeft,
    ChevronRight,
    CheckCircle
} from 'lucide-vue-next'

import ProductAdminForm from '../../components/admin/productos/ProductAdminForm.vue'
import { useCatalogoStore } from '../../stores/catalogo'

const catalogo = useCatalogoStore()

const busqueda = ref('')
const filtroCategoria = ref('todos')
const filtroEstado = ref('todos')
const filtroStock = ref('todos')

const pagina = ref(1)
const limite = 6

const modal = ref('')
const seleccionado = ref(null)
const errores = ref({})
const mensajeError = ref('')
const mensaje = ref('')

const moneda = new Intl.NumberFormat('es-CO', {
    style: 'currency',
    currency: 'COP',
    maximumFractionDigits: 0
})

const estadisticas = computed(() => [
    {
        titulo: 'Total productos',
        valor: catalogo.productos.length,
        icono: Package,
        clase: 'azul'
    },
    {
        titulo: 'Productos activos',
        valor: catalogo.productos.filter(
            item => item.estado === 'activo'
        ).length,
        icono: PackageCheck,
        clase: 'verde'
    },
    {
        titulo: 'Stock bajo',
        valor: catalogo.productos.filter(
            item =>
                item.estado === 'activo' &&
                item.stock > 0 &&
                item.stock <= item.stockMinimo
        ).length,
        icono: TriangleAlert,
        clase: 'naranja'
    },
    {
        titulo: 'Productos agotados',
        valor: catalogo.productos.filter(
            item => item.estado === 'activo' && item.stock === 0
        ).length,
        icono: PackageX,
        clase: 'rojo'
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

const filtrados = computed(() => {

    const termino = normalizar(busqueda.value)

    return catalogo.productos.filter(producto => {

        const texto = normalizar(
            `${producto.codigo} ${producto.nombre} ${producto.marca}
            ${catalogo.nombreCategoria(producto.idCategoria)}`
        )

        return texto.includes(termino) &&
            (
                filtroCategoria.value === 'todos' ||
                producto.idCategoria === Number(filtroCategoria.value)
            ) &&
            (
                filtroEstado.value === 'todos' ||
                producto.estado === filtroEstado.value
            ) &&
            (
                filtroStock.value === 'todos' ||
                estadoStock(producto) === filtroStock.value
            )

    })

})

const totalPaginas = computed(() => {
    return Math.max(1, Math.ceil(filtrados.value.length / limite))
})

const paginados = computed(() => {
    const inicio = (pagina.value - 1) * limite
    return filtrados.value.slice(inicio, inicio + limite)
})

watch(
    [busqueda, filtroCategoria, filtroEstado, filtroStock],
    () => {
        pagina.value = 1
    }
)

watch(totalPaginas, valor => {
    pagina.value = Math.min(pagina.value, valor)
})

function limpiarFiltros() {
    busqueda.value = ''
    filtroCategoria.value = 'todos'
    filtroEstado.value = 'todos'
    filtroStock.value = 'todos'
    pagina.value = 1
}

function abrirModal(tipo, producto = null) {

    if (
        tipo !== 'detalles' &&
        !catalogo.puedeGestionar
    ) {
        return
    }

    seleccionado.value = producto
    errores.value = {}
    mensajeError.value = ''
    mensaje.value = ''
    modal.value = tipo
}

function cerrarModal() {
    modal.value = ''
    seleccionado.value = null
    errores.value = {}
    mensajeError.value = ''
}

function guardar(datos) {

    const resultado = catalogo.guardarProducto(
        datos,
        seleccionado.value?.id ?? null
    )

    if (!resultado.exito) {
        errores.value = resultado.errores || {}
        mensajeError.value = resultado.mensaje
        return
    }

    mensaje.value = resultado.mensaje

    limpiarFiltros()
    cerrarModal()
}

function confirmarEstado() {

    if (!seleccionado.value) {
        return
    }

    const resultado = catalogo.cambiarEstadoProducto(
        seleccionado.value.id
    )

    if (!resultado.exito) {
        mensajeError.value = resultado.mensaje
        return
    }

    mensaje.value = resultado.mensaje
    cerrarModal()
}

const detalles = computed(() => {

    const producto = seleccionado.value

    if (!producto) {
        return []
    }

    const datos = [
        { titulo: 'Código', valor: producto.codigo },
        { titulo: 'Marca', valor: producto.marca },
        {
            titulo: 'Categoría',
            valor: catalogo.nombreCategoria(producto.idCategoria)
        },
        { titulo: 'Especie', valor: producto.especie },
        { titulo: 'Precio de venta', valor: moneda.format(producto.precio) },
        { titulo: 'Existencias', valor: `${producto.stock} unidades` }
    ]

    if (catalogo.puedeGestionar) {
        datos.push(
            {
                titulo: 'Costo de adquisición',
                valor: moneda.format(producto.costo)
            },
            {
                titulo: 'Stock mínimo',
                valor: `${producto.stockMinimo} unidades`
            }
        )
    }

    return datos

})
</script>

<template>

    <section
        class="admin-pagina productos-pagina"
        @keydown.esc="cerrarModal"
    >

        <div class="admin-encabezado-pagina">

            <div>
                <h1>Gestión de productos</h1>
                <p>Consulta y administra el catálogo de PetZone.</p>
            </div>

            <button
                v-if="catalogo.puedeGestionar"
                type="button"
                class="admin-btn admin-btn-primario"
                @click="abrirModal('formulario')"
            >
                <Plus :size="20" />
                Nuevo producto
            </button>

        </div>

        <!-- Estadísticas -->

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
                Catálogo administrativo de demostración.
                Los cambios permanecen en memoria hasta recargar la página.
            </span>
        </div>

        <div v-if="mensaje" class="mensaje" role="status">
            <CheckCircle :size="20" />
            {{ mensaje }}
        </div>

        <!-- Tabla de productos -->

        <section class="admin-tarjeta tabla-contenedor">

            <div class="tabla-encabezado">
                <div>
                    <h2>Productos registrados</h2>
                    <p>{{ filtrados.length }} registros encontrados</p>
                </div>
                <Package :size="26" />
            </div>

            <div class="filtros">

                <div class="buscador">
                    <Search :size="20" />
                    <input
                        v-model="busqueda"
                        type="search"
                        aria-label="Buscar producto"
                        placeholder="Buscar nombre, código o marca..."
                    />
                </div>

                <select
                    v-model="filtroCategoria"
                    aria-label="Filtrar por categoría"
                >

                    <option value="todos">Todas las categorías</option>

                    <option
                        v-for="categoria in catalogo.categorias"
                        :key="categoria.id"
                        :value="categoria.id"
                    >
                        {{ categoria.nombre }}
                    </option>

                </select>

                <select
                    v-model="filtroEstado"
                    aria-label="Filtrar por estado"
                >
                    <option value="todos">Todos los estados</option>
                    <option value="activo">Activos</option>
                    <option value="inactivo">Inactivos</option>
                </select>

                <select
                    v-model="filtroStock"
                    aria-label="Filtrar por existencias"
                >
                    <option value="todos">Todo el stock</option>
                    <option value="disponible">Disponible</option>
                    <option value="bajo">Stock bajo</option>
                    <option value="agotado">Agotado</option>
                </select>

                <button
                    type="button"
                    class="admin-btn admin-btn-secundario"
                    @click="limpiarFiltros"
                >
                    Limpiar
                </button>

            </div>

            <div v-if="paginados.length" class="tabla-scroll">

                <table>

                    <thead>
                        <tr>
                            <th>Producto</th>
                            <th>Categoría</th>
                            <th>Precio</th>
                            <th>Stock</th>
                            <th>Estado</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>

                    <tbody>

                        <tr
                            v-for="producto in paginados"
                            :key="producto.id"
                        >

                            <td>

                                <div class="producto-info">

                                    <div class="producto-imagen">

                                        <img
                                            v-if="producto.imagen"
                                            :src="producto.imagen"
                                            :alt="producto.nombre"
                                        />

                                        <Package v-else :size="26" />

                                    </div>

                                    <div>
                                        <strong>{{ producto.nombre }}</strong>
                                        <small>
                                            {{ producto.codigo }} · {{ producto.marca }}
                                        </small>
                                    </div>

                                </div>

                            </td>

                            <td>
                                {{ catalogo.nombreCategoria(producto.idCategoria) }}
                            </td>

                            <td class="precio">
                                {{ moneda.format(producto.precio) }}
                            </td>

                            <td>

                                <div class="stock-info">

                                    <strong>{{ producto.stock }} und.</strong>

                                    <span
                                        class="estado-stock"
                                        :class="estadoStock(producto)"
                                    >
                                        {{ textoStock(producto) }}
                                    </span>

                                </div>

                            </td>

                            <td>

                                <span
                                    class="estado"
                                    :class="producto.estado"
                                >
                                    {{ producto.estado }}
                                </span>

                            </td>

                            <td>

                                <div class="acciones-tabla">

                                    <button
                                        type="button"
                                        class="btn-accion azul"
                                        title="Consultar producto"
                                        aria-label="Consultar producto"
                                        @click="abrirModal('detalles', producto)"
                                    >
                                        <Eye :size="18" />
                                    </button>

                                    <template v-if="catalogo.puedeGestionar">

                                        <button
                                            type="button"
                                            class="btn-accion naranja"
                                            title="Editar producto"
                                            aria-label="Editar producto"
                                            @click="abrirModal('formulario', producto)"
                                        >
                                            <Pencil :size="17" />
                                        </button>

                                        <button
                                            type="button"
                                            class="btn-accion"
                                            :class="producto.estado === 'activo'
                                                ? 'rojo'
                                                : 'verde'"
                                            :title="producto.estado === 'activo'
                                                ? 'Inactivar producto'
                                                : 'Activar producto'"
                                            :aria-label="producto.estado === 'activo'
                                                ? 'Inactivar producto'
                                                : 'Activar producto'"
                                            @click="abrirModal('estado', producto)"
                                        >
                                            <Power :size="18" />
                                        </button>

                                    </template>

                                </div>

                            </td>

                        </tr>

                    </tbody>

                </table>

            </div>

            <div v-else class="vacio">
                <Package :size="45" />
                <h3>No se encontraron productos</h3>
                <p>Intenta cambiar los filtros de búsqueda.</p>

                <button
                    type="button"
                    class="admin-btn admin-btn-secundario"
                    @click="limpiarFiltros"
                >
                    Limpiar filtros
                </button>
            </div>

            <div class="paginacion">

                <span>{{ filtrados.length }} productos encontrados</span>

                <div class="controles-pagina">

                    <button
                        type="button"
                        aria-label="Página anterior"
                        :disabled="pagina === 1"
                        @click="pagina--"
                    >
                        <ChevronLeft :size="19" />
                    </button>

                    <span>Página {{ pagina }} de {{ totalPaginas }}</span>

                    <button
                        type="button"
                        aria-label="Página siguiente"
                        :disabled="pagina === totalPaginas"
                        @click="pagina++"
                    >
                        <ChevronRight :size="19" />
                    </button>

                </div>

            </div>

        </section>

        <!-- Modales -->

        <Transition name="modal">

            <div
                v-if="modal"
                class="modal-fondo"
                @click.self="cerrarModal"
            >

                <div
                    class="modal-contenido"
                    :class="{ pequeno: modal === 'estado' }"
                    role="dialog"
                    aria-modal="true"
                    aria-labelledby="titulo-modal-producto"
                >

                    <div class="modal-encabezado">

                        <h2 id="titulo-modal-producto">

                            {{ modal === 'detalles'
                                ? 'Información del producto'
                                : modal === 'estado'
                                    ? 'Cambiar estado'
                                    : seleccionado
                                        ? 'Editar producto'
                                        : 'Registrar producto' }}

                        </h2>

                        <button
                            type="button"
                            aria-label="Cerrar ventana"
                            @click="cerrarModal"
                        >
                            <X :size="23" />
                        </button>

                    </div>

                    <ProductAdminForm
                        v-if="modal === 'formulario'"
                        :key="seleccionado?.id || 'nuevo'"
                        :producto="seleccionado"
                        :errores="errores"
                        :mensaje-error="mensajeError"
                        @guardar="guardar"
                        @cancelar="cerrarModal"
                    />

                    <template
                        v-else-if="modal === 'detalles' && seleccionado"
                    >

                        <div class="producto-detalle">

                            <div class="imagen-detalle">

                                <img
                                    v-if="seleccionado.imagen"
                                    :src="seleccionado.imagen"
                                    :alt="seleccionado.nombre"
                                />

                                <Package v-else :size="65" />

                            </div>

                            <h2>{{ seleccionado.nombre }}</h2>

                            <span
                                class="estado"
                                :class="seleccionado.estado"
                            >
                                {{ seleccionado.estado }}
                            </span>

                        </div>

                        <div class="grid-detalles">

                            <div
                                v-for="dato in detalles"
                                :key="dato.titulo"
                                class="detalle"
                            >
                                <span>{{ dato.titulo }}</span>
                                <strong>{{ dato.valor }}</strong>
                            </div>

                        </div>

                        <div class="descripcion">

                            <h3>Descripción</h3>

                            <p>{{ seleccionado.descripcion }}</p>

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

                    <div
                        v-else-if="modal === 'estado' && seleccionado"
                        class="confirmacion"
                    >

                        <h3>
                            ¿{{ seleccionado.estado === 'activo'
                                ? 'Inactivar'
                                : 'Activar' }}
                            este producto?
                        </h3>

                        <p>{{ seleccionado.nombre }}</p>

                        <p>
                            Esta acción no eliminará su información
                            ni sus existencias.
                        </p>

                        <p v-if="mensajeError" class="error" role="alert">
                            {{ mensajeError }}
                        </p>

                        <div class="modal-pie">

                            <button
                                type="button"
                                class="admin-btn admin-btn-secundario"
                                @click="cerrarModal"
                            >
                                Cancelar
                            </button>

                            <button
                                type="button"
                                class="admin-btn"
                                :class="seleccionado.estado === 'activo'
                                    ? 'admin-btn-peligro'
                                    : 'admin-btn-primario'"
                                @click="confirmarEstado"
                            >
                                Confirmar
                            </button>

                        </div>

                    </div>

                </div>

            </div>

        </Transition>

    </section>

</template>

<style scoped>

.productos-pagina {
    display: flex;
    flex-direction: column;
    gap: 23px;
}

.admin-encabezado-pagina {
    margin-bottom: 0;
}

.grid-estadisticas {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 18px;
}

.estadistica {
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

.estadistica span {
    display: block;
    margin-bottom: 9px;
    color: var(--admin-texto-secundario);
    font-size: 12px;
    line-height: 1.5;
}

.estadistica strong {
    color: var(--admin-primario);
    font-size: 28px;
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

.naranja {
    background: #FFF3E8;
    color: #B85B20;
}

.rojo {
    background: #FDECEC;
    color: #DC2626;
}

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

.tabla-contenedor {
    padding: 0;
    overflow: hidden;
}

.tabla-encabezado {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 23px;
    gap: 15px;
    color: var(--admin-primario);
    border-bottom: 1px solid var(--admin-borde);
}

.tabla-encabezado h2 {
    font-size: 20px;
    margin-bottom: 7px;
}

.tabla-encabezado p {
    color: var(--admin-texto-secundario);
    font-size: 12px;
}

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
    min-width: 220px;
    gap: 10px;
    padding: 0 12px;
    color: var(--admin-texto-secundario);
    border: 1px solid var(--admin-borde);
    border-radius: 8px;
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
    min-width: 860px;
    border-collapse: collapse;
    font-size: 12px;
    text-align: left;
}

th {
    padding: 15px;
    background: #F1F5F9;
    color: var(--admin-primario);
    font-weight: 700;
}

td {
    padding: 16px 15px;
    border-bottom: 1px solid var(--admin-borde);
}

tbody tr:hover {
    background: #F8FAFC;
}

.producto-info {
    display: flex;
    align-items: center;
    gap: 12px;
}

.producto-imagen {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 56px;
    height: 56px;
    flex-shrink: 0;
    background: #F1F5F9;
    color: #94A3B8;
    border-radius: 9px;
    overflow: hidden;
}

.producto-imagen img {
    width: 100%;
    height: 100%;
    object-fit: contain;
}

.producto-info > div:last-child {
    display: flex;
    flex-direction: column;
    gap: 7px;
}

.producto-info strong,
.precio {
    color: var(--admin-primario);
    font-weight: 700;
}

.producto-info small {
    color: var(--admin-texto-secundario);
    font-size: 10px;
}

.stock-info {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
}

.estado-stock {
    font-size: 10px;
    font-weight: 600;
    white-space: nowrap;
}

.disponible {
    color: #21865C;
}

.bajo {
    color: #B85B20;
}

.agotado {
    color: #DC2626;
}

.estado {
    display: inline-block;
    padding: 6px 11px;
    border-radius: 20px;
    font-size: 11px;
    font-weight: 600;
    text-transform: capitalize;
}

.estado.activo {
    background: #E8F7EF;
    color: #21865C;
}

.estado.inactivo {
    background: #FDECEC;
    color: #DC2626;
}

.acciones-tabla {
    display: flex;
    align-items: center;
    gap: 7px;
}

.btn-accion {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 34px;
    height: 34px;
    border: none;
    border-radius: 7px;
}

.btn-accion:hover {
    filter: brightness(0.93);
}

.paginacion {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 15px;
    padding: 20px 23px;
    color: var(--admin-texto-secundario);
    font-size: 12px;
}

.controles-pagina {
    display: flex;
    align-items: center;
    gap: 12px;
}

.controles-pagina button {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 34px;
    height: 34px;
    background: white;
    color: var(--admin-primario);
    border: 1px solid var(--admin-borde);
    border-radius: 7px;
}

.vacio {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 15px;
    padding: 45px 20px;
    color: var(--admin-texto-secundario);
    text-align: center;
    font-size: 13px;
}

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
    max-width: 800px;
    max-height: 90vh;
    overflow-y: auto;
    padding: 26px;
    background: white;
    border-radius: 15px;
}

.modal-contenido.pequeno {
    max-width: 450px;
}

.modal-encabezado {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 15px;
    margin-bottom: 24px;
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

.producto-detalle {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 15px;
    margin-bottom: 25px;
    text-align: center;
}

.imagen-detalle {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 175px;
    height: 175px;
    background: #F1F5F9;
    color: #94A3B8;
    border-radius: 14px;
    overflow: hidden;
}

.imagen-detalle img {
    width: 100%;
    height: 100%;
    object-fit: contain;
}

.grid-detalles {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 22px;
    padding: 22px;
    background: #F8FAFC;
    border-radius: 10px;
}

.detalle {
    display: flex;
    flex-direction: column;
    gap: 9px;
    min-width: 0;
}

.detalle span {
    color: var(--admin-texto-secundario);
    font-size: 12px;
}

.detalle strong {
    color: var(--admin-primario);
    font-size: 14px;
    overflow-wrap: anywhere;
}

.descripcion {
    margin-top: 25px;
}

.descripcion h3 {
    margin-bottom: 12px;
    font-size: 17px;
}

.descripcion p,
.confirmacion p {
    color: var(--admin-texto-secundario);
    font-size: 13px;
    line-height: 1.8;
    overflow-wrap: anywhere;
}

.confirmacion {
    display: flex;
    flex-direction: column;
    gap: 15px;
}

.confirmacion .error {
    padding: 13px;
    background: #FEF2F2;
    color: #B91C1C;
    border-radius: 8px;
}

.modal-pie {
    display: flex;
    justify-content: flex-end;
    flex-wrap: wrap;
    gap: 12px;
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

@media (max-width: 1350px) {
    .grid-estadisticas {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }
}

@media (max-width: 600px) {

    .grid-estadisticas {
        gap: 12px;
    }

    .estadistica {
        flex-direction: column;
        align-items: flex-start;
        padding: 15px;
    }

    .filtros {
        flex-direction: column;
        padding: 16px;
    }

    .buscador {
        min-width: 0;
    }

    .grid-detalles {
        grid-template-columns: 1fr;
    }

    .modal-contenido {
        padding: 20px;
    }

    .paginacion {
        justify-content: center;
    }

}

</style>
