
<script setup>
import { ref, computed, watch } from 'vue'

import {
    Users,
    UserRoundPlus,
    UserRoundCheck,
    UserRoundX,
    Stethoscope,
    Search,
    Filter,
    Eye,
    Pencil,
    X,
    Info,
    AlertTriangle,
    ChevronLeft,
    ChevronRight,
    ShieldCheck
} from 'lucide-vue-next'

import EmployeeForm from '../../components/admin/empleados/EmployeeForm.vue'
import { rolesEmpleados } from '../../data/admin/empleadosAdmin'
import { useAdminAuthStore } from '../../stores/adminAuth'

const adminAuth = useAdminAuthStore()

const empleados = computed(() => {
    return adminAuth.listadoEmpleados
})

// Filtros
const busqueda = ref('')
const filtroRol = ref('todos')
const filtroEstado = ref('todos')

// Paginación
const paginaActual = ref(1)
const registrosPorPagina = 5

// Ventanas
const modal = ref('')
const seleccionado = ref(null)
const errores = ref({})
const mensajeError = ref('')
const mensaje = ref('')

// Estadísticas
const estadisticas = computed(() => [
    {
        titulo: 'Total empleados',
        valor: empleados.value.length,
        icono: Users,
        clase: 'azul'
    },
    {
        titulo: 'Empleados activos',
        valor: empleados.value.filter(
            item => item.estado === 'activo'
        ).length,
        icono: UserRoundCheck,
        clase: 'verde'
    },
    {
        titulo: 'Empleados inactivos',
        valor: empleados.value.filter(
            item => item.estado === 'inactivo'
        ).length,
        icono: UserRoundX,
        clase: 'rojo'
    },
    {
        titulo: 'Veterinarios activos',
        valor: empleados.value.filter(
            item =>
                item.rol === 'veterinario' &&
                item.estado === 'activo'
        ).length,
        icono: Stethoscope,
        clase: 'morado'
    }
])

function nombreRol(rol) {
    return rolesEmpleados.find(
        item => item.id === rol
    )?.nombre || rol
}

function normalizar(texto) {
    return String(texto ?? '')
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .toLowerCase()
        .trim()
}

const filtrados = computed(() => {
    const termino = normalizar(busqueda.value)

    return empleados.value.filter(empleado => {
        const texto = normalizar(
            `${empleado.nombre} ${empleado.apellido}
            ${empleado.numeroDocumento} ${empleado.correo}
            ${nombreRol(empleado.rol)}`
        )

        return texto.includes(termino) &&
            (
                filtroRol.value === 'todos' ||
                empleado.rol === filtroRol.value
            ) &&
            (
                filtroEstado.value === 'todos' ||
                empleado.estado === filtroEstado.value
            )
    })
})

const totalPaginas = computed(() => {
    return Math.max(
        1,
        Math.ceil(filtrados.value.length / registrosPorPagina)
    )
})

const paginados = computed(() => {
    const inicio =
        (paginaActual.value - 1) * registrosPorPagina

    return filtrados.value.slice(
        inicio,
        inicio + registrosPorPagina
    )
})

watch([busqueda, filtroRol, filtroEstado], () => {
    paginaActual.value = 1
})

watch(totalPaginas, valor => {
    paginaActual.value = Math.min(
        paginaActual.value,
        valor
    )
})

function limpiarFiltros() {
    busqueda.value = ''
    filtroRol.value = 'todos'
    filtroEstado.value = 'todos'
    paginaActual.value = 1
}

function iniciales(empleado) {
    return (
        empleado.nombre.charAt(0) +
        empleado.apellido.charAt(0)
    ).toUpperCase()
}

function esCuentaPropia(empleado) {
    return empleado.id === adminAuth.usuario?.id
}

function abrirModal(tipo, empleado = null) {
    seleccionado.value = empleado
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

function guardarEmpleado(datos) {
    const resultado = modal.value === 'editar'
        ? adminAuth.actualizarEmpleado(
            seleccionado.value.id,
            datos
        )
        : adminAuth.registrarEmpleado(datos)

    if (!resultado.exito) {
        errores.value = resultado.errores || {}
        mensajeError.value = resultado.mensaje
        return
    }

    mensaje.value = resultado.mensaje

    limpiarFiltros()

    if (modal.value === 'registrar') {
        paginaActual.value = totalPaginas.value
    }

    cerrarModal()
}

function confirmarEstado() {
    if (!seleccionado.value) {
        return
    }

    const resultado = adminAuth.cambiarEstadoEmpleado(
        seleccionado.value.id
    )

    if (!resultado.exito) {
        mensajeError.value = resultado.mensaje
        return
    }

    mensaje.value = resultado.mensaje

    cerrarModal()
}

function formatearFecha(fecha) {
    if (!fecha) {
        return 'Sin información'
    }

    return new Intl.DateTimeFormat('es-CO', {
        day: 'numeric',
        month: 'short',
        year: 'numeric'
    }).format(new Date(`${fecha}T12:00:00`))
}

const datosDetalles = computed(() => {
    const empleado = seleccionado.value

    if (!empleado) {
        return []
    }

    const datos = [
        {
            titulo: 'Documento',
            valor: `${empleado.tipoDocumento} ${empleado.numeroDocumento}`
        },
        {
            titulo: 'Fecha de nacimiento',
            valor: formatearFecha(empleado.fechaNacimiento)
        },
        {
            titulo: 'Correo electrónico',
            valor: empleado.correo
        },
        {
            titulo: 'Teléfono',
            valor: empleado.telefono
        },
        {
            titulo: 'Rol',
            valor: nombreRol(empleado.rol)
        },
        {
            titulo: 'Fecha de registro',
            valor: formatearFecha(empleado.fechaRegistro)
        }
    ]

    if (empleado.rol === 'veterinario') {
        datos.push(
            {
                titulo: 'Tarjeta profesional',
                valor: empleado.tarjetaProfesional
            },
            {
                titulo: 'Especialidad',
                valor: empleado.especialidad
            }
        )
    }

    return datos
})
</script>

<template>

    <section
        v-if="adminAuth.esAdministrador"
        class="admin-pagina empleados-pagina"
        @keydown.esc="cerrarModal"
    >

        <div class="admin-encabezado-pagina">

            <div>
                <h1>Gestión de empleados</h1>
                <p>
                    Administra el personal, sus roles y el acceso a PetZone.
                </p>
            </div>

            <button
                type="button"
                class="admin-btn admin-btn-primario"
                @click="abrirModal('registrar')"
            >
                <UserRoundPlus :size="20" />
                Nuevo empleado
            </button>

        </div>

        <!-- Estadísticas -->

        <div class="grid-estadisticas">

            <article
                v-for="item in estadisticas"
                :key="item.titulo"
                class="admin-tarjeta estadistica"
            >

                <div
                    class="icono-estadistica"
                    :class="item.clase"
                >
                    <component
                        :is="item.icono"
                        :size="25"
                    />
                </div>

                <div>
                    <span>{{ item.titulo }}</span>
                    <strong>{{ item.valor }}</strong>
                </div>

            </article>

        </div>

        <div class="aviso">
            <Info :size="21" />
            <p>
                Modo demostración. Los empleados registrados pueden iniciar
                sesión durante la ejecución actual, pero los cambios se
                perderán al recargar la página. No utilices datos reales.
            </p>
        </div>

        <div
            v-if="mensaje"
            class="mensaje-exito"
            role="status"
        >
            <UserRoundCheck :size="21" />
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
                    <h2>Empleados registrados</h2>
                    <p>{{ filtrados.length }} registros encontrados</p>
                </div>
                <Users :size="25" />
            </div>

            <div class="filtros">

                <div class="buscador">
                    <Search :size="19" />
                    <input
                        v-model="busqueda"
                        type="search"
                        aria-label="Buscar empleado"
                        placeholder="Buscar nombre, documento o correo..."
                    />
                </div>

                <div class="filtro">
                    <Filter :size="17" />
                    <select
                        v-model="filtroRol"
                        aria-label="Filtrar por rol"
                    >
                        <option value="todos">Todos los roles</option>
                        <option
                            v-for="rol in rolesEmpleados"
                            :key="rol.id"
                            :value="rol.id"
                        >
                            {{ rol.nombre }}
                        </option>
                    </select>
                </div>

                <div class="filtro">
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

            <div
                v-if="paginados.length"
                class="tabla-scroll"
            >

                <table>

                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Empleado</th>
                            <th>Documento</th>
                            <th>Rol</th>
                            <th>Teléfono</th>
                            <th>Estado</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>

                    <tbody>

                        <tr
                            v-for="empleado in paginados"
                            :key="empleado.id"
                        >

                            <td>#{{ empleado.id }}</td>

                            <td>
                                <div class="empleado-info">

                                    <div class="avatar">
                                        {{ iniciales(empleado) }}
                                    </div>

                                    <div>
                                        <strong>
                                            {{ empleado.nombre }}
                                            {{ empleado.apellido }}
                                        </strong>
                                        <small>{{ empleado.correo }}</small>

                                        <span
                                            v-if="esCuentaPropia(empleado)"
                                            class="cuenta-propia"
                                        >
                                            Mi cuenta
                                        </span>
                                    </div>

                                </div>
                            </td>

                            <td>
                                {{ empleado.tipoDocumento }}
                                {{ empleado.numeroDocumento }}
                            </td>

                            <td>
                                <span class="rol">
                                    {{ nombreRol(empleado.rol) }}
                                </span>
                            </td>

                            <td>{{ empleado.telefono }}</td>

                            <td>
                                <span
                                    class="estado"
                                    :class="empleado.estado"
                                >
                                    {{ empleado.estado }}
                                </span>
                            </td>

                            <td>
                                <div class="acciones">

                                    <button
                                        type="button"
                                        class="btn-accion azul"
                                        title="Consultar empleado"
                                        aria-label="Consultar empleado"
                                        @click="abrirModal('detalles', empleado)"
                                    >
                                        <Eye :size="18" />
                                    </button>

                                    <button
                                        type="button"
                                        class="btn-accion naranja"
                                        title="Editar empleado"
                                        aria-label="Editar empleado"
                                        @click="abrirModal('editar', empleado)"
                                    >
                                        <Pencil :size="17" />
                                    </button>

                                    <button
                                        type="button"
                                        class="btn-accion"
                                        :class="empleado.estado === 'activo'
                                            ? 'rojo'
                                            : 'verde'"
                                        :disabled="esCuentaPropia(empleado)"
                                        :title="empleado.estado === 'activo'
                                            ? 'Inactivar empleado'
                                            : 'Activar empleado'"
                                        :aria-label="empleado.estado === 'activo'
                                            ? 'Inactivar empleado'
                                            : 'Activar empleado'"
                                        @click="abrirModal('estado', empleado)"
                                    >
                                        <UserRoundX
                                            v-if="empleado.estado === 'activo'"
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

            <div v-else class="estado-vacio">
                <Users :size="45" />
                <h3>No se encontraron empleados</h3>
                <p>Intenta cambiar los filtros.</p>
                <button
                    type="button"
                    class="admin-btn admin-btn-secundario"
                    @click="limpiarFiltros"
                >
                    Limpiar filtros
                </button>
            </div>

            <div class="paginacion">

                <span>
                    {{ filtrados.length }} empleados encontrados
                </span>

                <div class="controles-pagina">

                    <button
                        type="button"
                        aria-label="Página anterior"
                        :disabled="paginaActual === 1"
                        @click="paginaActual--"
                    >
                        <ChevronLeft :size="19" />
                    </button>

                    <span>
                        Página {{ paginaActual }} de {{ totalPaginas }}
                    </span>

                    <button
                        type="button"
                        aria-label="Página siguiente"
                        :disabled="paginaActual === totalPaginas"
                        @click="paginaActual++"
                    >
                        <ChevronRight :size="19" />
                    </button>

                </div>

            </div>

        </section>

        <!-- Ventanas modales -->

        <Transition name="modal">

            <div
                v-if="modal"
                class="modal-fondo"
                @click.self="cerrarModal"
            >

                <div
                    class="modal-contenido"
                    :class="{
                        'modal-pequeno': modal === 'estado'
                    }"
                    role="dialog"
                    aria-modal="true"
                    aria-labelledby="titulo-modal-empleado"
                >

                    <div class="modal-encabezado">

                        <h2 id="titulo-modal-empleado">
                            {{
                                modal === 'registrar'
                                    ? 'Registrar empleado'
                                    : modal === 'editar'
                                        ? 'Editar empleado'
                                        : modal === 'detalles'
                                            ? 'Información del empleado'
                                            : 'Cambiar estado'
                            }}
                        </h2>

                        <button
                            type="button"
                            aria-label="Cerrar ventana"
                            @click="cerrarModal"
                        >
                            <X :size="23" />
                        </button>

                    </div>

                    <!-- Formulario -->

                    <EmployeeForm
                        v-if="modal === 'registrar' || modal === 'editar'"
                        :key="seleccionado?.id || 'nuevo'"
                        :empleado="seleccionado"
                        :errores="errores"
                        :mensaje-error="mensajeError"
                        :bloquear-rol="seleccionado
                            ? esCuentaPropia(seleccionado)
                            : false"
                        @guardar="guardarEmpleado"
                        @cancelar="cerrarModal"
                    />

                    <!-- Detalles -->

                    <template
                        v-else-if="modal === 'detalles' && seleccionado"
                    >

                        <div class="perfil-empleado">

                            <div class="avatar-grande">
                                {{ iniciales(seleccionado) }}
                            </div>

                            <h3>
                                {{ seleccionado.nombre }}
                                {{ seleccionado.apellido }}
                            </h3>

                            <span
                                class="estado"
                                :class="seleccionado.estado"
                            >
                                {{ seleccionado.estado }}
                            </span>

                        </div>

                        <div class="grid-detalles">

                            <div
                                v-for="dato in datosDetalles"
                                :key="dato.titulo"
                                class="detalle"
                            >
                                <span>{{ dato.titulo }}</span>
                                <strong>{{ dato.valor }}</strong>
                            </div>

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

                    <!-- Confirmación de estado -->

                    <template
                        v-else-if="modal === 'estado' && seleccionado"
                    >

                        <div class="confirmacion">

                            <div class="icono-confirmacion">
                                <AlertTriangle :size="36" />
                            </div>

                            <h3>
                                {{ seleccionado.estado === 'activo'
                                    ? '¿Inactivar empleado?'
                                    : '¿Activar empleado?' }}
                            </h3>

                            <p>
                                {{ seleccionado.nombre }}
                                {{ seleccionado.apellido }}
                            </p>

                            <p>
                                {{ seleccionado.estado === 'activo'
                                    ? 'El empleado no podrá iniciar sesión durante esta demostración.'
                                    : 'El empleado podrá iniciar sesión nuevamente.' }}
                            </p>

                            <p
                                v-if="mensajeError"
                                class="error"
                                role="alert"
                            >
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

                    </template>

                </div>

            </div>

        </Transition>

    </section>

    <section v-else class="admin-pagina">
        <div class="admin-tarjeta estado-vacio">
            <ShieldCheck :size="42" />
            <h2>Acceso no autorizado</h2>
            <p>No tienes permisos para administrar empleados.</p>
        </div>
    </section>

</template>

<style scoped>

.empleados-pagina {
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

.estadistica {
    display: flex;
    align-items: center;
    gap: 15px;
    padding: 20px;
}

.icono-estadistica {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 50px;
    height: 50px;
    border-radius: 11px;
    flex-shrink: 0;
}

.estadistica > div:last-child {
    display: flex;
    flex-direction: column;
    gap: 9px;
}

.estadistica span {
    color: var(--admin-texto-secundario);
    font-size: 12px;
    line-height: 1.5;
}

.estadistica strong {
    color: var(--admin-primario);
    font-size: 28px;
    font-weight: 800;
}

.azul {
    background: #E8EFF7;
    color: #173B63;
}

.verde {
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

.morado {
    background: #F0EAFE;
    color: #7546B8;
}

/* Avisos */

.aviso,
.mensaje-exito {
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
    border: 1px solid #D6E3F2;
}

.mensaje-exito {
    background: #E8F7EF;
    color: #166534;
    border: 1px solid #BBF7D0;
}

.aviso svg,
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
    gap: 12px;
    padding: 20px 23px;
}

.buscador,
.filtro {
    display: flex;
    align-items: center;
    gap: 9px;
    min-height: 44px;
    padding: 0 12px;
    border: 1px solid var(--admin-borde);
    border-radius: 8px;
    color: var(--admin-texto-secundario);
}

.buscador {
    flex: 1;
    min-width: 220px;
}

.buscador input,
.filtro select {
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
.filtro:focus-within {
    border-color: var(--admin-primario);
}

.tabla-scroll {
    overflow-x: auto;
}

table {
    width: 100%;
    min-width: 1000px;
    border-collapse: collapse;
    text-align: left;
    font-size: 12px;
}

th {
    padding: 15px;
    background: #F1F5F9;
    color: var(--admin-primario);
    font-weight: 700;
    white-space: nowrap;
}

td {
    padding: 17px 15px;
    border-bottom: 1px solid var(--admin-borde);
    color: var(--admin-texto);
}

tbody tr:hover {
    background: #F8FAFC;
}

/* Empleados */

.empleado-info {
    display: flex;
    align-items: center;
    gap: 11px;
}

.avatar,
.avatar-grande {
    display: flex;
    align-items: center;
    justify-content: center;
    background: #E8EFF7;
    color: var(--admin-primario);
    border-radius: 50%;
    font-weight: 700;
    flex-shrink: 0;
}

.avatar {
    width: 40px;
    height: 40px;
}

.empleado-info > div:last-child {
    display: flex;
    flex-direction: column;
    gap: 5px;
}

.empleado-info strong {
    color: var(--admin-primario);
    white-space: nowrap;
}

.empleado-info small {
    color: var(--admin-texto-secundario);
    font-size: 11px;
}

.cuenta-propia {
    color: #2563EB;
    font-size: 10px;
    font-weight: 600;
}

.rol {
    display: inline-block;
    padding: 7px 10px;
    background: #E8EFF7;
    color: var(--admin-primario);
    border-radius: 6px;
    font-size: 11px;
    white-space: nowrap;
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

.btn-accion:hover:not(:disabled) {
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
    max-width: 760px;
    max-height: 90vh;
    overflow-y: auto;
    padding: 25px;
    background: white;
    border-radius: 15px;
}

.modal-pequeno {
    max-width: 450px;
}

.modal-encabezado {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 15px;
    padding-bottom: 18px;
    margin-bottom: 23px;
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

/* Detalles */

.perfil-empleado {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12px;
    padding: 10px 15px 25px;
}

.avatar-grande {
    width: 80px;
    height: 80px;
    background: linear-gradient(135deg, #173B63, #315D89);
    color: white;
    font-size: 28px;
}

.grid-detalles {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 20px;
    padding: 20px;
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
    font-size: 13px;
    overflow-wrap: anywhere;
}

.modal-pie {
    display: flex;
    justify-content: flex-end;
    flex-wrap: wrap;
    gap: 12px;
    margin-top: 25px;
}

/* Confirmación */

.confirmacion {
    text-align: center;
}

.icono-confirmacion {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 75px;
    height: 75px;
    margin: 0 auto 18px;
    background: #FFF3E8;
    color: #D97706;
    border-radius: 50%;
}

.confirmacion h3 {
    margin-bottom: 15px;
    font-size: 20px;
}

.confirmacion p {
    margin-bottom: 12px;
    color: var(--admin-texto-secundario);
    font-size: 13px;
    line-height: 1.8;
}

.confirmacion .error {
    color: var(--admin-error);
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

@media (max-width: 600px) {
    .estadistica {
        flex-direction: column;
        align-items: flex-start;
        padding: 15px;
    }

    .grid-estadisticas {
        gap: 12px;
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
