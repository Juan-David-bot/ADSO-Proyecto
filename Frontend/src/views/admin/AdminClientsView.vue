
<script setup>
import { ref, computed, watch } from 'vue'

import {
    Users,
    Search,
    Filter,
    Eye,
    UserRoundCheck,
    UserRoundX,
    ChevronLeft,
    ChevronRight,
    X,
    Mail,
    Phone,
    MapPin,
    CalendarDays,
    ShoppingBag,
    PawPrint,
    HeartHandshake,
    Info,
    AlertTriangle
} from 'lucide-vue-next'

import ClientStats from '../../components/admin/clientes/ClientStats.vue'
import { clientesAdmin } from '../../data/admin/clientesAdmin'
import { useAdminAuthStore } from '../../stores/adminAuth'

const adminAuth = useAdminAuthStore()

// Datos de demostración
const clientes = ref(
    clientesAdmin.map(cliente => ({ ...cliente }))
)

// Filtros y paginación
const busqueda = ref('')
const filtroEstado = ref('todos')
const paginaActual = ref(1)
const registrosPorPagina = 5

// Ventanas modales
const clienteSeleccionado = ref(null)
const mostrarDetalles = ref(false)
const mostrarConfirmacion = ref(false)
const mensaje = ref('')

// Permisos
const puedeCambiarEstado = computed(() => {
    return adminAuth.esAdministrador
})

// Estadísticas
const totalClientes = computed(() => clientes.value.length)

const clientesActivos = computed(() => {
    return clientes.value.filter(
        cliente => cliente.estado === 'activo'
    ).length
})

const clientesInactivos = computed(() => {
    return clientes.value.filter(
        cliente => cliente.estado === 'inactivo'
    ).length
})

const clientesNuevos = computed(() => {

    const fecha = new Date()

    const mesActual =
        `${fecha.getFullYear()}-${String(fecha.getMonth() + 1).padStart(2, '0')}`

    return clientes.value.filter(
        cliente => cliente.fechaRegistro.startsWith(mesActual)
    ).length

})

// Normalizar búsquedas
function normalizar(texto) {

    return String(texto ?? '')
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .toLowerCase()
        .trim()

}

// Filtrar clientes
const clientesFiltrados = computed(() => {

    const termino = normalizar(busqueda.value)

    return clientes.value.filter(cliente => {

        const texto = normalizar(
            `${cliente.nombre} ${cliente.apellido} ${cliente.correo} ${cliente.telefono} ${cliente.ciudad}`
        )

        const coincideBusqueda = texto.includes(termino)

        const coincideEstado =
            filtroEstado.value === 'todos' ||
            cliente.estado === filtroEstado.value

        return coincideBusqueda && coincideEstado

    })

})

// Calcular páginas
const totalPaginas = computed(() => {
    return Math.max(
        1,
        Math.ceil(
            clientesFiltrados.value.length / registrosPorPagina
        )
    )
})

const clientesPaginados = computed(() => {

    const inicio =
        (paginaActual.value - 1) * registrosPorPagina

    return clientesFiltrados.value.slice(
        inicio,
        inicio + registrosPorPagina
    )

})

const inicioRegistro = computed(() => {

    if (!clientesFiltrados.value.length) {
        return 0
    }

    return (paginaActual.value - 1) * registrosPorPagina + 1

})

const finRegistro = computed(() => {

    return Math.min(
        paginaActual.value * registrosPorPagina,
        clientesFiltrados.value.length
    )

})

watch([busqueda, filtroEstado], () => {
    paginaActual.value = 1
})

watch(totalPaginas, valor => {
    paginaActual.value = Math.min(
        paginaActual.value,
        valor
    )
})

// Cambiar página
function cambiarPagina(pagina) {

    if (pagina >= 1 && pagina <= totalPaginas.value) {
        paginaActual.value = pagina
    }

}

// Limpiar filtros
function limpiarFiltros() {

    busqueda.value = ''
    filtroEstado.value = 'todos'
    paginaActual.value = 1

}

// Iniciales del cliente
function obtenerIniciales(cliente) {

    return (
        cliente.nombre.charAt(0) +
        cliente.apellido.charAt(0)
    ).toUpperCase()

}

// Formatear fecha
function formatearFecha(fecha) {

    return new Intl.DateTimeFormat('es-CO', {
        day: 'numeric',
        month: 'short',
        year: 'numeric'
    }).format(new Date(`${fecha}T12:00:00`))

}

// Consultar cliente
function verDetalles(cliente) {

    clienteSeleccionado.value = cliente
    mostrarDetalles.value = true

}

function cerrarDetalles() {

    mostrarDetalles.value = false
    clienteSeleccionado.value = null

}

// Solicitar cambio de estado
function solicitarCambioEstado(cliente) {

    if (!puedeCambiarEstado.value) {
        return
    }

    mensaje.value = ''
    clienteSeleccionado.value = cliente
    mostrarConfirmacion.value = true

}

function cancelarCambioEstado() {

    mostrarConfirmacion.value = false
    clienteSeleccionado.value = null

}

// Cambiar estado de demostración
function confirmarCambioEstado() {

    if (
        !puedeCambiarEstado.value ||
        !clienteSeleccionado.value
    ) {
        return
    }

    const cliente = clientes.value.find(
        item => item.id === clienteSeleccionado.value.id
    )

    if (!cliente) {
        cancelarCambioEstado()
        return
    }

    cliente.estado = cliente.estado === 'activo'
        ? 'inactivo'
        : 'activo'

    mensaje.value =
        `El cliente ${cliente.nombre} ${cliente.apellido} ahora está ${cliente.estado}. Cambio de demostración.`

    cancelarCambioEstado()

}

function cerrarVentanas() {

    if (mostrarConfirmacion.value) {
        cancelarCambioEstado()
    } else if (mostrarDetalles.value) {
        cerrarDetalles()
    }

}
</script>

<template>

    <section
        class="admin-pagina clientes-pagina"
        @keydown.esc="cerrarVentanas"
    >

        <!-- Encabezado -->

        <div class="admin-encabezado-pagina">
            <div>
                <h1>Gestión de clientes</h1>
                <p>
                    Consulta y administra los clientes registrados en PetZone.
                </p>
            </div>
        </div>

        <!-- Estadísticas -->

        <ClientStats
            :total="totalClientes"
            :activos="clientesActivos"
            :inactivos="clientesInactivos"
            :nuevos="clientesNuevos"
        />

        <!-- Información -->

        <div class="aviso-demo">
            <Info :size="20" />
            <p>
                Los clientes son ficticios.
                Los cambios realizados no se guardan en una base de datos.
            </p>
        </div>

        <!-- Mensaje de éxito -->

        <div
            v-if="mensaje"
            class="mensaje-exito"
            role="status"
        >
            <UserRoundCheck :size="20" />
            <span>{{ mensaje }}</span>
            <button
                type="button"
                aria-label="Cerrar mensaje"
                @click="mensaje = ''"
            >
                <X :size="18" />
            </button>
        </div>

        <!-- Tabla -->

        <section class="admin-tarjeta tabla-contenedor">

            <div class="tabla-encabezado">
                <div>
                    <h2>Clientes registrados</h2>
                    <p>
                        {{ clientesFiltrados.length }} registros encontrados
                    </p>
                </div>
                <Users :size="25" />
            </div>

            <!-- Filtros -->

            <div class="filtros">

                <div class="buscador">
                    <Search :size="20" />
                    <input
                        v-model="busqueda"
                        type="search"
                        aria-label="Buscar clientes"
                        placeholder="Buscar nombre, correo o teléfono..."
                    />
                </div>

                <div class="filtro-estado">
                    <Filter :size="18" />
                    <select
                        v-model="filtroEstado"
                        aria-label="Filtrar por estado"
                    >
                        <option value="todos">Todos los estados</option>
                        <option value="activo">Activos</option>
                        <option value="inactivo">Inactivos</option>
                    </select>
                </div>

                <button
                    type="button"
                    class="admin-btn admin-btn-secundario"
                    @click="limpiarFiltros"
                >
                    Limpiar
                </button>

            </div>

            <!-- Registros -->

            <div
                v-if="clientesPaginados.length"
                class="tabla-scroll"
            >

                <table class="tabla-clientes">

                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Cliente</th>
                            <th>Teléfono</th>
                            <th>Ciudad</th>
                            <th>Registro</th>
                            <th>Estado</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>

                    <tbody>

                        <tr
                            v-for="cliente in clientesPaginados"
                            :key="cliente.id"
                        >

                            <td>#{{ cliente.id }}</td>

                            <td>
                                <div class="cliente-info">

                                    <div class="avatar">
                                        {{ obtenerIniciales(cliente) }}
                                    </div>

                                    <div>
                                        <strong>
                                            {{ cliente.nombre }}
                                            {{ cliente.apellido }}
                                        </strong>

                                        <span>{{ cliente.correo }}</span>
                                    </div>

                                </div>
                            </td>

                            <td>{{ cliente.telefono }}</td>

                            <td>{{ cliente.ciudad }}</td>

                            <td>
                                {{ formatearFecha(cliente.fechaRegistro) }}
                            </td>

                            <td>
                                <span
                                    class="estado"
                                    :class="cliente.estado"
                                >
                                    {{ cliente.estado }}
                                </span>
                            </td>

                            <td>

                                <div class="acciones">

                                    <button
                                        type="button"
                                        class="btn-accion ver"
                                        title="Ver detalles"
                                        :aria-label="`Ver detalles de ${cliente.nombre}`"
                                        @click="verDetalles(cliente)"
                                    >
                                        <Eye :size="18" />
                                    </button>

                                    <button
                                        v-if="puedeCambiarEstado"
                                        type="button"
                                        class="btn-accion"
                                        :class="cliente.estado === 'activo'
                                            ? 'desactivar'
                                            : 'activar'"
                                        :title="cliente.estado === 'activo'
                                            ? 'Inactivar cliente'
                                            : 'Activar cliente'"
                                        :aria-label="cliente.estado === 'activo'
                                            ? `Inactivar a ${cliente.nombre}`
                                            : `Activar a ${cliente.nombre}`"
                                        @click="solicitarCambioEstado(cliente)"
                                    >

                                        <UserRoundX
                                            v-if="cliente.estado === 'activo'"
                                            :size="18"
                                        />

                                        <UserRoundCheck
                                            v-else
                                            :size="18"
                                        />

                                    </button>

                                </div>

                            </td>

                        </tr>

                    </tbody>

                </table>

            </div>

            <!-- Estado vacío -->

            <div v-else class="estado-vacio">
                <Users :size="45" />
                <h3>No se encontraron clientes</h3>
                <p>Intenta cambiar los filtros de búsqueda.</p>
                <button
                    type="button"
                    class="admin-btn admin-btn-secundario"
                    @click="limpiarFiltros"
                >
                    Limpiar filtros
                </button>
            </div>

            <!-- Paginación -->

            <div class="paginacion">

                <span>
                    Mostrando {{ inicioRegistro }} - {{ finRegistro }}
                    de {{ clientesFiltrados.length }} clientes
                </span>

                <div class="controles-paginacion">

                    <button
                        type="button"
                        aria-label="Página anterior"
                        :disabled="paginaActual === 1"
                        @click="cambiarPagina(paginaActual - 1)"
                    >
                        <ChevronLeft :size="19" />
                    </button>

                    <button
                        v-for="pagina in totalPaginas"
                        :key="pagina"
                        type="button"
                        :class="{ seleccionada: paginaActual === pagina }"
                        :aria-current="paginaActual === pagina ? 'page' : undefined"
                        @click="cambiarPagina(pagina)"
                    >
                        {{ pagina }}
                    </button>

                    <button
                        type="button"
                        aria-label="Página siguiente"
                        :disabled="paginaActual === totalPaginas"
                        @click="cambiarPagina(paginaActual + 1)"
                    >
                        <ChevronRight :size="19" />
                    </button>

                </div>

            </div>

        </section>

        <!-- Modal de detalles -->

        <Transition name="modal">

            <div
                v-if="mostrarDetalles && clienteSeleccionado"
                class="modal-fondo"
                @click.self="cerrarDetalles"
            >

                <div
                    class="modal-contenido"
                    role="dialog"
                    aria-modal="true"
                    aria-labelledby="titulo-detalles-cliente"
                >

                    <div class="modal-encabezado">

                        <h2 id="titulo-detalles-cliente">
                            Información del cliente
                        </h2>

                        <button
                            type="button"
                            class="btn-cerrar"
                            aria-label="Cerrar detalles"
                            @click="cerrarDetalles"
                        >
                            <X :size="23" />
                        </button>

                    </div>

                    <div class="perfil-cliente">

                        <div class="avatar-grande">
                            {{ obtenerIniciales(clienteSeleccionado) }}
                        </div>

                        <h3>
                            {{ clienteSeleccionado.nombre }}
                            {{ clienteSeleccionado.apellido }}
                        </h3>

                        <span
                            class="estado"
                            :class="clienteSeleccionado.estado"
                        >
                            {{ clienteSeleccionado.estado }}
                        </span>

                    </div>

                    <div class="datos-cliente">

                        <div class="dato">
                            <Mail :size="20" />
                            <div>
                                <span>Correo electrónico</span>
                                <strong>{{ clienteSeleccionado.correo }}</strong>
                            </div>
                        </div>

                        <div class="dato">
                            <Phone :size="20" />
                            <div>
                                <span>Teléfono</span>
                                <strong>{{ clienteSeleccionado.telefono }}</strong>
                            </div>
                        </div>

                        <div class="dato">
                            <MapPin :size="20" />
                            <div>
                                <span>Ciudad</span>
                                <strong>{{ clienteSeleccionado.ciudad }}</strong>
                            </div>
                        </div>

                        <div class="dato">
                            <CalendarDays :size="20" />
                            <div>
                                <span>Fecha de registro</span>
                                <strong>
                                    {{ formatearFecha(clienteSeleccionado.fechaRegistro) }}
                                </strong>
                            </div>
                        </div>

                    </div>

                    <!-- Resumen del cliente -->

                    <h3 class="titulo-resumen">
                        Actividad en PetZone
                    </h3>

                    <div class="resumen-cliente">

                        <div class="resumen-item">
                            <ShoppingBag :size="23" />
                            <strong>{{ clienteSeleccionado.pedidos }}</strong>
                            <span>Pedidos</span>
                        </div>

                        <template v-if="adminAuth.esAdministrador">

                            <div class="resumen-item">
                                <PawPrint :size="23" />
                                <strong>{{ clienteSeleccionado.mascotas }}</strong>
                                <span>Mascotas</span>
                            </div>

                            <div class="resumen-item">
                                <CalendarDays :size="23" />
                                <strong>{{ clienteSeleccionado.citas }}</strong>
                                <span>Citas</span>
                            </div>

                            <div class="resumen-item">
                                <HeartHandshake :size="23" />
                                <strong>{{ clienteSeleccionado.adopciones }}</strong>
                                <span>Adopciones</span>
                            </div>

                        </template>

                    </div>

                    <div class="modal-pie">

                        <button
                            type="button"
                            class="admin-btn admin-btn-primario"
                            @click="cerrarDetalles"
                        >
                            Cerrar
                        </button>

                    </div>

                </div>

            </div>

        </Transition>

        <!-- Modal de confirmación -->

        <Transition name="modal">

            <div
                v-if="mostrarConfirmacion && clienteSeleccionado"
                class="modal-fondo"
                @click.self="cancelarCambioEstado"
            >

                <div
                    class="modal-contenido modal-confirmacion"
                    role="dialog"
                    aria-modal="true"
                    aria-labelledby="titulo-cambio-estado"
                >

                    <div class="icono-confirmacion">
                        <AlertTriangle :size="35" />
                    </div>

                    <h2 id="titulo-cambio-estado">

                        {{ clienteSeleccionado.estado === 'activo'
                            ? '¿Inactivar cliente?'
                            : '¿Activar cliente?' }}

                    </h2>

                    <p>
                        ¿Deseas cambiar el estado de
                        {{ clienteSeleccionado.nombre }}
                        {{ clienteSeleccionado.apellido }}?
                    </p>

                    <p class="nota-confirmacion">
                        Sus pedidos, mascotas e historiales no serán eliminados.
                        Este cambio es únicamente de demostración.
                    </p>

                    <div class="modal-acciones">

                        <button
                            type="button"
                            class="admin-btn admin-btn-secundario"
                            @click="cancelarCambioEstado"
                        >
                            Cancelar
                        </button>

                        <button
                            type="button"
                            class="admin-btn"
                            :class="clienteSeleccionado.estado === 'activo'
                                ? 'admin-btn-peligro'
                                : 'admin-btn-primario'"
                            @click="confirmarCambioEstado"
                        >
                            Confirmar
                        </button>

                    </div>

                </div>

            </div>

        </Transition>

    </section>

</template>

<style scoped>

.clientes-pagina {
    display: flex;
    flex-direction: column;
    gap: 23px;
}

.admin-encabezado-pagina {
    margin-bottom: 0;
}

/* Mensajes */

.aviso-demo,
.mensaje-exito {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 16px;
    border-radius: 9px;
    font-size: 12px;
    line-height: 1.7;
}

.aviso-demo {
    background: #E8EFF7;
    color: #173B63;
    border: 1px solid #D6E3F2;
}

.mensaje-exito {
    background: #E8F7EF;
    color: #166534;
    border: 1px solid #BBF7D0;
}

.aviso-demo svg,
.mensaje-exito svg {
    flex-shrink: 0;
}

.mensaje-exito span {
    flex: 1;
}

.mensaje-exito button {
    background: transparent;
    border: none;
    color: inherit;
}

/* Encabezado de tabla */

.tabla-contenedor {
    padding: 0;
    overflow: hidden;
}

.tabla-encabezado {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 15px;
    padding: 23px;
    color: var(--admin-primario);
    border-bottom: 1px solid var(--admin-borde);
}

.tabla-encabezado h2 {
    margin-bottom: 7px;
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
    gap: 13px;
    padding: 20px 23px;
}

.buscador,
.filtro-estado {
    display: flex;
    align-items: center;
    gap: 10px;
    min-height: 44px;
    padding: 0 13px;
    border: 1px solid var(--admin-borde);
    border-radius: 8px;
    color: var(--admin-texto-secundario);
    background: #FFFFFF;
}

.buscador {
    flex: 1;
    min-width: 220px;
}

.buscador input,
.filtro-estado select {
    width: 100%;
    min-width: 0;
    padding: 12px 0;
    background: transparent;
    border: none;
    outline: none;
    color: var(--admin-texto);
    font-size: 12px;
}

.buscador:focus-within,
.filtro-estado:focus-within {
    border-color: var(--admin-primario);
}

/* Tabla */

.tabla-scroll {
    overflow-x: auto;
}

.tabla-clientes {
    width: 100%;
    min-width: 880px;
    border-collapse: collapse;
    font-size: 12px;
    text-align: left;
}

.tabla-clientes th {
    padding: 15px;
    background: #F1F5F9;
    color: var(--admin-primario);
    font-weight: 700;
    white-space: nowrap;
}

.tabla-clientes td {
    padding: 17px 15px;
    color: var(--admin-texto);
    border-bottom: 1px solid var(--admin-borde);
}

.tabla-clientes tbody tr:hover {
    background: #F8FAFC;
}

.cliente-info {
    display: flex;
    align-items: center;
    gap: 11px;
}

.avatar {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 39px;
    height: 39px;
    flex-shrink: 0;
    background: #E8EFF7;
    color: var(--admin-primario);
    border-radius: 50%;
    font-weight: 700;
}

.cliente-info > div:last-child {
    display: flex;
    flex-direction: column;
    gap: 5px;
}

.cliente-info strong {
    color: var(--admin-primario);
    white-space: nowrap;
}

.cliente-info span {
    color: var(--admin-texto-secundario);
    font-size: 11px;
}

/* Estados */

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

/* Acciones */

.acciones {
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

.ver {
    background: #E8EFF7;
    color: #173B63;
}

.desactivar {
    background: #FDECEC;
    color: #DC2626;
}

.activar {
    background: #E8F7EF;
    color: #21865C;
}

.btn-accion:hover {
    filter: brightness(0.93);
}

/* Paginación */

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

.controles-paginacion {
    display: flex;
    gap: 6px;
}

.controles-paginacion button {
    display: flex;
    align-items: center;
    justify-content: center;
    min-width: 34px;
    height: 34px;
    background: white;
    color: var(--admin-primario);
    border: 1px solid var(--admin-borde);
    border-radius: 7px;
    font-size: 12px;
}

.controles-paginacion button.seleccionada {
    background: var(--admin-primario);
    color: white;
}

/* Estado vacío */

.estado-vacio {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 15px;
    padding: 45px 20px;
    color: var(--admin-texto-secundario);
    text-align: center;
}

.estado-vacio p {
    font-size: 13px;
}

/* Modales */

.modal-fondo {
    position: fixed;
    inset: 0;
    z-index: 2100;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 20px;
    background: rgba(15, 23, 42, 0.6);
    backdrop-filter: blur(3px);
}

.modal-contenido {
    width: 100%;
    max-width: 620px;
    max-height: 90vh;
    overflow-y: auto;
    background: white;
    border-radius: 15px;
    padding: 25px;
}

.modal-encabezado {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 15px;
    padding-bottom: 18px;
    border-bottom: 1px solid var(--admin-borde);
}

.modal-encabezado h2 {
    font-size: 20px;
}

.btn-cerrar {
    background: transparent;
    color: var(--admin-texto-secundario);
    border: none;
}

/* Perfil del cliente */

.perfil-cliente {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12px;
    padding: 25px 15px;
}

.avatar-grande {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 75px;
    height: 75px;
    background: linear-gradient(135deg, #173B63, #315D89);
    color: white;
    border-radius: 50%;
    font-size: 27px;
    font-weight: 700;
}

.datos-cliente {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 20px;
    padding: 20px;
    background: #F8FAFC;
    border-radius: 10px;
}

.dato {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    color: var(--admin-primario);
}

.dato svg {
    flex-shrink: 0;
}

.dato > div {
    display: flex;
    flex-direction: column;
    gap: 8px;
    min-width: 0;
}

.dato span {
    color: var(--admin-texto-secundario);
    font-size: 11px;
}

.dato strong {
    font-size: 12px;
    overflow-wrap: anywhere;
}

/* Resumen */

.titulo-resumen {
    margin: 24px 0 15px;
    font-size: 17px;
}

.resumen-cliente {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 10px;
}

.resumen-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 10px;
    padding: 18px 10px;
    background: #E8EFF7;
    color: var(--admin-primario);
    border-radius: 9px;
    text-align: center;
}

.resumen-item strong {
    font-size: 22px;
}

.resumen-item span {
    font-size: 11px;
}

.modal-pie {
    display: flex;
    justify-content: flex-end;
    padding-top: 23px;
}

/* Confirmación */

.modal-confirmacion {
    max-width: 440px;
    text-align: center;
}

.icono-confirmacion {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 75px;
    height: 75px;
    margin: 0 auto 20px;
    background: #FFF3E8;
    color: #D97706;
    border-radius: 50%;
}

.modal-confirmacion h2 {
    margin-bottom: 15px;
    font-size: 22px;
}

.modal-confirmacion p {
    color: var(--admin-texto-secundario);
    font-size: 13px;
    line-height: 1.8;
}

.nota-confirmacion {
    margin-top: 15px;
    padding: 13px;
    background: #F1F5F9;
    border-radius: 8px;
}

.modal-acciones {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 12px;
    margin-top: 22px;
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

@media (max-width: 600px) {

    .filtros {
        flex-direction: column;
        padding: 16px;
    }

    .buscador {
        min-width: 0;
    }

    .datos-cliente {
        grid-template-columns: 1fr;
    }

    .resumen-cliente {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    .modal-contenido {
        padding: 20px;
    }

    .paginacion {
        justify-content: center;
    }

}

</style>
