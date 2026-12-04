<script setup>
import {
    ref,
    computed,
    onMounted,
    watch
} from 'vue'

import {
    Users,
    UserRoundPlus,
    UserRoundCheck,
    UserRoundX,
    Search,
    Eye,
    Pencil,
    Power,
    X,
    Save,
    RefreshCw,
    ChevronLeft,
    ChevronRight,
    AlertCircle
} from 'lucide-vue-next'

import empleadoService from '../../../services/empleadoService'
import clienteService from '../../../services/clienteService'

import { useAdminAuthStore } from '../../../stores/adminAuth'

const props = defineProps({
    tipo: {
        type: String,
        required: true
    }
})

const adminAuth = useAdminAuthStore()

const esEmpleado = computed(
    () => props.tipo === 'empleados'
)

const servicio = computed(
    () => esEmpleado.value
        ? empleadoService
        : clienteService
)

const singular = computed(
    () => esEmpleado.value ? 'empleado' : 'cliente'
)

// PERMISOS

const puedeCrear = computed(() =>
    adminAuth.tienePermiso(`${props.tipo}.crear`)
)

const puedeEditar = computed(() =>
    adminAuth.tienePermiso(`${props.tipo}.editar`)
)

const puedeCambiarEstado = computed(() =>
    adminAuth.tienePermiso(`${props.tipo}.estado`)
)

// ESTADOS

const registros = ref([])
const cargando = ref(false)
const guardando = ref(false)
const errorGeneral = ref('')
const mensaje = ref('')
const mensajeError = ref('')
const errores = ref({})

// FILTROS

const busqueda = ref('')
const filtroEstado = ref('todos')
const filtroRol = ref('todos')

// PAGINACION

const pagina = ref(1)
const registrosPorPagina = 8

// MODALES

const modal = ref('')
const seleccionado = ref(null)

// ROLES DISPONIBLES

const roles = [
    { valor: 'administrador', nombre: 'Administrador' },
    { valor: 'recursos_humanos', nombre: 'Recursos humanos' },
    { valor: 'vendedor', nombre: 'Vendedor' },
    { valor: 'inventario', nombre: 'Inventario' },
    { valor: 'veterinario', nombre: 'Veterinario' },
    { valor: 'recepcionista', nombre: 'Recepcionista' },
    { valor: 'adopciones', nombre: 'Adopciones' }
]

const rolesDisponibles = computed(() => {

    if (
        adminAuth.tienePermiso(
            'usuarios.asignar_privilegiados'
        )
    ) {
        return roles
    }

    return roles.filter(
        rol => ![
            'administrador',
            'recursos_humanos'
        ].includes(rol.valor)
    )

})

// FORMULARIO

function formularioVacio() {

    return {
        tipoDocumento: esEmpleado.value ? 'CC' : '',
        numeroDocumento: '',
        nombre: '',
        apellido: '',
        correo: '',
        telefono: '',
        ciudad: '',
        fechaNacimiento: '',
        fechaContratacion: '',
        contrasena: '',
        rol: '',
        tarjetaProfesional: '',
        especialidad: ''
    }

}

const formulario = ref(formularioVacio())

// NORMALIZAR RESPUESTAS DEL BACKEND

function normalizarRegistro(datos) {

    const rol = datos.rol?.nombre ||
        datos.rol ||
        datos.roles?.[0]?.nombre ||
        datos.roles?.[0] ||
        ''

    return {
        ...datos,

        id: esEmpleado.value
            ? datos.idEmpleado ?? datos.id
            : datos.idCliente ?? datos.id,

        idUsuario: datos.idUsuario ?? null,

        nombre: datos.nombre || '',

        apellido: datos.apellido || '',

        correo: datos.correo || '',

        telefono: datos.telefono || '',

        ciudad: datos.ciudad || '',

        rol: typeof rol === 'string' ? rol : '',

        estado: String(
            datos.estado || ''
        ).toLowerCase()

    }

}

// CARGAR DATOS REALES

async function cargarRegistros() {

    if (cargando.value) {
        return false
    }

    cargando.value = true
    errorGeneral.value = ''

    try {

        const datos = await servicio.value.listar()

        const lista = Array.isArray(datos)
            ? datos
            : datos?.content

        if (!Array.isArray(lista)) {

            throw new Error(
                'Formato de respuesta no reconocido.'
            )

        }

        registros.value = lista.map(normalizarRegistro)

        return true

    } catch (error) {

        registros.value = []

        errorGeneral.value =
            obtenerMensajeError(error)

        return false

    } finally {

        cargando.value = false

    }

}

// ESTADISTICAS

const activos = computed(() =>
    registros.value.filter(
        item => item.estado === 'activo'
    ).length
)

const inactivos = computed(() =>
    registros.value.filter(
        item => item.estado === 'inactivo'
    ).length
)

// BUSQUEDA

function normalizarTexto(texto) {

    return String(texto ?? '')
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .toLowerCase()
        .trim()

}

const filtrados = computed(() => {

    const termino = normalizarTexto(busqueda.value)

    return registros.value.filter(item => {

        const texto = normalizarTexto(`
            ${item.nombre}
            ${item.apellido}
            ${item.correo}
            ${item.telefono}
            ${item.numeroDocumento || ''}
            ${item.ciudad}
            ${item.rol}
        `)

        return texto.includes(termino) &&

            (
                filtroEstado.value === 'todos' ||
                item.estado === filtroEstado.value
            ) &&

            (
                filtroRol.value === 'todos' ||
                item.rol === filtroRol.value
            )

    })

})

// PAGINACION

const totalPaginas = computed(() =>

    Math.max(
        1,
        Math.ceil(
            filtrados.value.length / registrosPorPagina
        )
    )

)

const paginados = computed(() => {

    const inicio =
        (pagina.value - 1) * registrosPorPagina

    return filtrados.value.slice(
        inicio,
        inicio + registrosPorPagina
    )

})

watch(
    [busqueda, filtroEstado, filtroRol],
    () => {
        pagina.value = 1
    }
)

watch(totalPaginas, valor => {
    pagina.value = Math.min(pagina.value, valor)
})

// MANEJO DE ERRORES

function obtenerMensajeError(error) {

    const datos = error.response?.data

    if (!error.response) {

        return 'No fue posible conectar con Spring Boot.'

    }

    if (error.response.status === 401) {

        return 'Tu sesión ha finalizado. Inicia sesión nuevamente.'

    }

    if (error.response.status === 403) {

        return 'No tienes permisos para realizar esta operación.'

    }

    return datos?.mensaje ||
        datos?.message ||
        datos?.detail ||
        'No fue posible completar la operación.'

}

function procesarError(error) {

    errores.value =
        error.response?.data?.errores || {}

    mensajeError.value =
        obtenerMensajeError(error)

}

// VERIFICAR CUENTAS PROTEGIDAS

function cuentaProtegida(item) {

    if (!esEmpleado.value) {
        return false
    }

    const cuentaPropia =
        item.id === adminAuth.usuario?.idEmpleado ||

        (
            item.idUsuario != null &&
            item.idUsuario === adminAuth.usuario?.idUsuario
        )

    if (cuentaPropia) {
        return true
    }

    const rolesProtegidos = [
        'superadministrador',
        'administrador',
        'recursos_humanos'
    ]

    const tieneRolProtegido = rolesProtegidos.some(
        rol => item.rol === rol ||
            item.roles?.includes(rol)
    )

    if (
        tieneRolProtegido &&
        !adminAuth.tienePermiso(
            'usuarios.asignar_privilegiados'
        )
    ) {
        return true
    }

    return item.rol === 'superadministrador'

}

// ABRIR FORMULARIOS

function abrirNuevo() {

    if (!puedeCrear.value) {
        return
    }

    formulario.value = formularioVacio()

    errores.value = {}
    mensajeError.value = ''
    mensaje.value = ''
    seleccionado.value = null

    modal.value = 'nuevo'

}

function abrirEditar(item) {

    if (
        !puedeEditar.value ||
        cuentaProtegida(item)
    ) {
        return
    }

    seleccionado.value = item

    formulario.value = {
        ...formularioVacio(),
        ...item,

        fechaNacimiento:
            item.fechaNacimiento?.slice(0, 10) || '',

        fechaContratacion:
            item.fechaContratacion?.slice(0, 10) || '',

        contrasena: ''
    }

    errores.value = {}
    mensajeError.value = ''
    mensaje.value = ''

    modal.value = 'editar'

}

function abrirDetalle(item) {

    seleccionado.value = item

    modal.value = 'detalle'

}

function abrirEstado(item) {

    if (
        !puedeCambiarEstado.value ||
        cuentaProtegida(item)
    ) {
        return
    }

    seleccionado.value = item
    mensajeError.value = ''
    mensaje.value = ''

    modal.value = 'estado'

}

function cerrarModal() {

    if (guardando.value) {
        return
    }

    modal.value = ''
    seleccionado.value = null
    errores.value = {}
    mensajeError.value = ''

    formulario.value = formularioVacio()

}

// VALIDACIONES

function validarFormulario() {

    errores.value = {}

    const datos = formulario.value

    if (!datos.nombre.trim()) {
        errores.value.nombre = 'Ingresa el nombre.'
    }

    if (!datos.apellido.trim()) {
        errores.value.apellido = 'Ingresa el apellido.'
    }

    if (
        !/^[^\s@]+@[^\s@]+\.[^\s@]+$/
            .test(datos.correo.trim())
    ) {
        errores.value.correo = 'Correo no válido.'
    }

    if (!/^\d{10}$/.test(datos.telefono.trim())) {
        errores.value.telefono =
            'Ingresa un teléfono de 10 dígitos.'
    }

    if (
        modal.value === 'nuevo' &&
        datos.contrasena.length < 15
    ) {
        errores.value.contrasena =
            'La contraseña debe tener mínimo 15 caracteres.'
    }

    if (esEmpleado.value) {

        if (!datos.tipoDocumento) {

            errores.value.tipoDocumento =
                'Selecciona el tipo de documento.'

        }

        if (!datos.numeroDocumento.trim()) {

            errores.value.numeroDocumento =
                'Ingresa el documento.'

        }

        if (!datos.fechaNacimiento) {

            errores.value.fechaNacimiento =
                'Ingresa la fecha de nacimiento.'

        } else {

            const fecha = new Date()

            fecha.setFullYear(
                fecha.getFullYear() - 18
            )

            const limite = [
                fecha.getFullYear(),
                String(fecha.getMonth() + 1).padStart(2, '0'),
                String(fecha.getDate()).padStart(2, '0')
            ].join('-')

            if (datos.fechaNacimiento > limite) {

                errores.value.fechaNacimiento =
                    'El empleado debe ser mayor de edad.'

            }

        }

        if (!datos.rol) {

            errores.value.rol =
                'Selecciona un rol.'

        }

        if (datos.rol === 'veterinario') {

            if (!datos.tarjetaProfesional.trim()) {

                errores.value.tarjetaProfesional =
                    'Ingresa la tarjeta profesional.'

            }

            if (!datos.especialidad.trim()) {

                errores.value.especialidad =
                    'Ingresa la especialidad.'

            }

        }

    } else {

        if (!datos.ciudad.trim()) {

            errores.value.ciudad =
                'Ingresa la ciudad.'

        }

        if (
            Boolean(datos.tipoDocumento) !==
            Boolean(datos.numeroDocumento.trim())
        ) {

            errores.value.numeroDocumento =
                'Completa el tipo y número de documento.'

        }

    }

    return Object.keys(errores.value).length === 0

}

// PREPARAR JSON PARA SPRING BOOT

function prepararDatos() {

    const f = formulario.value

    const datos = {

        nombre: f.nombre.trim(),

        apellido: f.apellido.trim(),

        correo: f.correo.trim(),

        telefono: f.telefono.trim(),

        tipoDocumento: f.tipoDocumento || null,

        numeroDocumento:
            f.numeroDocumento.trim() || null,

        fechaNacimiento:
            f.fechaNacimiento || null

    }

    if (modal.value === 'nuevo') {

        datos.contrasena = f.contrasena

    }

    if (esEmpleado.value) {

        datos.rol = f.rol

        datos.fechaContratacion =
            f.fechaContratacion || null

        datos.tarjetaProfesional =
            f.rol === 'veterinario'
                ? f.tarjetaProfesional.trim()
                : null

        datos.especialidad =
            f.rol === 'veterinario'
                ? f.especialidad.trim()
                : null

    } else {

        datos.ciudad = f.ciudad.trim()

    }

    return datos

}

// GUARDAR REGISTRO

async function guardar() {

    if (guardando.value) {
        return
    }

    if (!validarFormulario()) {

        mensajeError.value =
            'Revisa los campos del formulario.'

        return

    }

    const editando = modal.value === 'editar'

    if (
        editando
            ? !puedeEditar.value
            : !puedeCrear.value
    ) {
        return
    }

    guardando.value = true
    mensajeError.value = ''

    try {

        const datos = prepararDatos()

        if (editando) {

            await servicio.value.actualizar(
                seleccionado.value.id,
                datos
            )

        } else {

            await servicio.value.registrar(datos)

        }

        mensaje.value = editando
            ? 'Información actualizada correctamente.'
            : 'Registro creado correctamente.'

        guardando.value = false

        cerrarModal()

        await cargarRegistros()

    } catch (error) {

        procesarError(error)

    } finally {

        guardando.value = false

    }

}

// ACTIVAR O INACTIVAR

async function confirmarEstado() {

    if (
        guardando.value ||
        !seleccionado.value ||
        !puedeCambiarEstado.value ||
        cuentaProtegida(seleccionado.value)
    ) {
        return
    }

    const nuevoEstado =
        seleccionado.value.estado === 'activo'
            ? 'inactivo'
            : 'activo'

    guardando.value = true
    mensajeError.value = ''

    try {

        await servicio.value.cambiarEstado(
            seleccionado.value.id,
            nuevoEstado
        )

        mensaje.value =
            nuevoEstado === 'activo'
                ? 'Cuenta activada correctamente.'
                : 'Cuenta inactivada correctamente.'

        guardando.value = false

        cerrarModal()

        await cargarRegistros()

    } catch (error) {

        procesarError(error)

    } finally {

        guardando.value = false

    }

}

// FUNCIONES VISUALES

function iniciales(item) {

    return (
        item.nombre.charAt(0) +
        item.apellido.charAt(0)
    ).toUpperCase()

}

function nombreRol(rol) {

    return roles.find(
        item => item.valor === rol
    )?.nombre ||

        rol?.replaceAll('_', ' ') ||

        'Sin asignar'

}

function formatearFecha(fecha) {

    if (!fecha) {
        return 'Sin registrar'
    }

    const valor = new Date(
        String(fecha).slice(0, 10) + 'T12:00:00'
    )

    if (Number.isNaN(valor.getTime())) {
        return 'Sin registrar'
    }

    return new Intl.DateTimeFormat('es-CO', {
        day: 'numeric',
        month: 'short',
        year: 'numeric'
    }).format(valor)

}

onMounted(cargarRegistros)
</script>

<template>

    <section class="gestion-personas">

        <!-- Encabezado -->

        <div class="encabezado">

            <div>

                <h1>
                    Gestión de {{ tipo }}
                </h1>

                <p>
                    Administra la información y las cuentas
                    de {{ tipo }} de PetZone.
                </p>

            </div>

            <button
                v-if="puedeCrear"
                class="btn primario"
                @click="abrirNuevo"
            >

                <UserRoundPlus :size="19" />

                Nuevo {{ singular }}

            </button>

        </div>

        <!-- Mensajes -->

        <div
            v-if="mensaje"
            class="alerta exito"
            role="status"
        >

            {{ mensaje }}

            <button
                class="btn-icono"
                aria-label="Cerrar mensaje"
                @click="mensaje = ''"
            >

                <X :size="18" />

            </button>

        </div>

        <div
            v-if="errorGeneral"
            class="alerta error"
            role="alert"
        >

            <AlertCircle :size="20" />

            {{ errorGeneral }}

        </div>

        <!-- Estadísticas -->

        <div class="estadisticas">

            <article class="estadistica">

                <div class="icono azul">

                    <Users :size="25" />

                </div>

                <div>

                    <span>Total {{ tipo }}</span>

                    <strong>
                        {{ errorGeneral ? '—' : registros.length }}
                    </strong>

                </div>

            </article>

            <article class="estadistica">

                <div class="icono verde">

                    <UserRoundCheck :size="25" />

                </div>

                <div>

                    <span>Cuentas activas</span>

                    <strong>
                        {{ errorGeneral ? '—' : activos }}
                    </strong>

                </div>

            </article>

            <article class="estadistica">

                <div class="icono rojo">

                    <UserRoundX :size="25" />

                </div>

                <div>

                    <span>Cuentas inactivas</span>

                    <strong>
                        {{ errorGeneral ? '—' : inactivos }}
                    </strong>

                </div>

            </article>

        </div>

        <!-- Tabla -->

        <div class="panel">

            <div class="filtros">

                <div class="buscador">

                    <Search :size="19" />

                    <input
                        v-model="busqueda"
                        placeholder="Buscar por nombre, correo o documento..."
                    />

                </div>

                <select
                    v-model="filtroEstado"
                    aria-label="Filtrar por estado"
                >

                    <option value="todos">
                        Todos los estados
                    </option>

                    <option value="activo">
                        Activos
                    </option>

                    <option value="inactivo">
                        Inactivos
                    </option>

                </select>

                <select
                    v-if="esEmpleado"
                    v-model="filtroRol"
                    aria-label="Filtrar por rol"
                >

                    <option value="todos">
                        Todos los roles
                    </option>

                    <option
                        v-for="rol in roles"
                        :key="rol.valor"
                        :value="rol.valor"
                    >

                        {{ rol.nombre }}

                    </option>

                </select>

                <button
                    class="btn secundario"
                    :disabled="cargando"
                    @click="cargarRegistros"
                >

                    <RefreshCw
                        :size="17"
                        :class="{ girando: cargando }"
                    />

                    Actualizar

                </button>

            </div>

            <div v-if="cargando" class="estado-tabla">

                Cargando registros...

            </div>

            <div
                v-else-if="errorGeneral"
                class="estado-tabla"
            >

                No se pudo consultar la información.

            </div>

            <div v-else class="tabla-contenedor">

                <table>

                    <thead>

                        <tr>

                            <th>Nombre</th>

                            <th>Documento</th>

                            <th>Teléfono</th>

                            <th>
                                {{ esEmpleado ? 'Rol' : 'Ciudad' }}
                            </th>

                            <th>Estado</th>

                            <th>Acciones</th>

                        </tr>

                    </thead>

                    <tbody>

                        <tr
                            v-for="item in paginados"
                            :key="item.id"
                        >

                            <td>

                                <div class="persona">

                                    <div class="avatar">

                                        {{ iniciales(item) }}

                                    </div>

                                    <div class="datos-persona">

                                        <strong>
                                            {{ item.nombre }}
                                            {{ item.apellido }}
                                        </strong>

                                        <small>
                                            {{ item.correo }}
                                        </small>

                                    </div>

                                </div>

                            </td>

                            <td>

                                {{
                                    item.numeroDocumento

                                        ? `${item.tipoDocumento || ''} ${item.numeroDocumento}`

                                        : 'Sin registrar'
                                }}

                            </td>

                            <td>
                                {{ item.telefono || '—' }}
                            </td>

                            <td>

                                {{
                                    esEmpleado

                                        ? nombreRol(item.rol)

                                        : item.ciudad || '—'
                                }}

                            </td>

                            <td>

                                <span
                                    class="estado"
                                    :class="item.estado"
                                >

                                    {{ item.estado || 'Desconocido' }}

                                </span>

                            </td>

                            <td>

                                <div class="acciones">

                                    <button
                                        class="btn-icono"
                                        title="Consultar"
                                        aria-label="Consultar registro"
                                        @click="abrirDetalle(item)"
                                    >

                                        <Eye :size="18" />

                                    </button>

                                    <button
                                        v-if="
                                            puedeEditar &&
                                            !cuentaProtegida(item)
                                        "
                                        class="btn-icono"
                                        title="Editar"
                                        aria-label="Editar registro"
                                        @click="abrirEditar(item)"
                                    >

                                        <Pencil :size="18" />

                                    </button>

                                    <button
                                        v-if="
                                            puedeCambiarEstado &&
                                            !cuentaProtegida(item)
                                        "
                                        class="btn-icono"
                                        :class="
                                            item.estado === 'activo'
                                                ? 'peligro'
                                                : 'activar'
                                        "
                                        :title="
                                            item.estado === 'activo'
                                                ? 'Inactivar'
                                                : 'Activar'
                                        "
                                        :aria-label="
                                            item.estado === 'activo'
                                                ? 'Inactivar cuenta'
                                                : 'Activar cuenta'
                                        "
                                        @click="abrirEstado(item)"
                                    >

                                        <Power :size="18" />

                                    </button>

                                </div>

                            </td>

                        </tr>

                        <tr v-if="paginados.length === 0">

                            <td colspan="6" class="estado-tabla">

                                No se encontraron registros.

                            </td>

                        </tr>

                    </tbody>

                </table>

            </div>

            <!-- Paginación -->

            <div class="paginacion">

                <span>

                    {{ filtrados.length }}
                    registros encontrados

                </span>

                <div class="controles-pagina">

                    <button
                        class="btn-icono"
                        aria-label="Página anterior"
                        :disabled="pagina === 1"
                        @click="pagina--"
                    >

                        <ChevronLeft :size="20" />

                    </button>

                    <span>

                        {{ pagina }} de {{ totalPaginas }}

                    </span>

                    <button
                        class="btn-icono"
                        aria-label="Página siguiente"
                        :disabled="pagina === totalPaginas"
                        @click="pagina++"
                    >

                        <ChevronRight :size="20" />

                    </button>

                </div>

            </div>

        </div>

        <!-- Modal -->

        <Transition name="modal">

            <div
                v-if="modal"
                class="modal-fondo"
                @click.self="cerrarModal"
                @keydown.esc="cerrarModal"
            >

                <div
                    class="modal-contenido"
                    role="dialog"
                    aria-modal="true"
                    aria-labelledby="titulo-modal"
                >

                    <div class="modal-encabezado">

                        <h2 id="titulo-modal">

                            {{
                                modal === 'nuevo'
                                    ? `Registrar ${singular}`

                                    : modal === 'editar'
                                        ? `Editar ${singular}`

                                        : modal === 'detalle'
                                            ? `Información del ${singular}`

                                            : 'Confirmar cambio de estado'
                            }}

                        </h2>

                        <button
                            class="btn-icono"
                            aria-label="Cerrar ventana"
                            :disabled="guardando"
                            @click="cerrarModal"
                        >

                            <X :size="23" />

                        </button>

                    </div>

                    <div
                        v-if="mensajeError"
                        class="alerta error"
                        role="alert"
                    >

                        {{ mensajeError }}

                    </div>

                    <!-- Formulario -->

                    <form
                        v-if="['nuevo', 'editar'].includes(modal)"
                        novalidate
                        @submit.prevent="guardar"
                    >

                        <fieldset :disabled="guardando">

                            <div class="grid-formulario">

                                <label class="campo">

                                    Nombre *

                                    <input
                                        v-model.trim="formulario.nombre"
                                        maxlength="80"
                                    />

                                    <small>
                                        {{ errores.nombre }}
                                    </small>

                                </label>

                                <label class="campo">

                                    Apellido *

                                    <input
                                        v-model.trim="formulario.apellido"
                                        maxlength="80"
                                    />

                                    <small>
                                        {{ errores.apellido }}
                                    </small>

                                </label>

                                <label class="campo">

                                    Tipo de documento

                                    <select
                                        v-model="formulario.tipoDocumento"
                                    >

                                        <option value="">
                                            Seleccionar
                                        </option>

                                        <option value="CC">
                                            Cédula de ciudadanía
                                        </option>

                                        <option value="CE">
                                            Cédula de extranjería
                                        </option>

                                        <option
                                            v-if="!esEmpleado"
                                            value="TI"
                                        >
                                            Tarjeta de identidad
                                        </option>

                                        <option value="PAS">
                                            Pasaporte
                                        </option>

                                    </select>

                                    <small>
                                        {{ errores.tipoDocumento }}
                                    </small>

                                </label>

                                <label class="campo">

                                    Número de documento

                                    <input
                                        v-model.trim="formulario.numeroDocumento"
                                        maxlength="25"
                                    />

                                    <small>
                                        {{ errores.numeroDocumento }}
                                    </small>

                                </label>

                                <label class="campo">

                                    Correo electrónico *

                                    <input
                                        v-model.trim="formulario.correo"
                                        type="email"
                                        maxlength="150"
                                        :readonly="modal === 'editar'"
                                    />

                                    <small>
                                        {{ errores.correo }}
                                    </small>

                                </label>

                                <label class="campo">

                                    Teléfono *

                                    <input
                                        v-model.trim="formulario.telefono"
                                        type="tel"
                                        inputmode="numeric"
                                        maxlength="10"
                                    />

                                    <small>
                                        {{ errores.telefono }}
                                    </small>

                                </label>

                                <label class="campo">

                                    Fecha de nacimiento

                                    <input
                                        v-model="formulario.fechaNacimiento"
                                        type="date"
                                    />

                                    <small>
                                        {{ errores.fechaNacimiento }}
                                    </small>

                                </label>

                                <!-- Campos de cliente -->

                                <label
                                    v-if="!esEmpleado"
                                    class="campo"
                                >

                                    Ciudad *

                                    <input
                                        v-model.trim="formulario.ciudad"
                                        maxlength="80"
                                    />

                                    <small>
                                        {{ errores.ciudad }}
                                    </small>

                                </label>

                                <!-- Campos de empleado -->

                                <template v-if="esEmpleado">

                                    <label class="campo">

                                        Fecha de contratación

                                        <input
                                            v-model="formulario.fechaContratacion"
                                            type="date"
                                        />

                                    </label>

                                    <label class="campo">

                                        Rol *

                                        <select
                                            v-model="formulario.rol"
                                            :disabled="modal === 'editar'"
                                        >

                                            <option value="">
                                                Seleccionar rol
                                            </option>

                                            <option
                                                v-for="rol in (
                                                    modal === 'editar'
                                                        ? roles
                                                        : rolesDisponibles
                                                )"
                                                :key="rol.valor"
                                                :value="rol.valor"
                                            >

                                                {{ rol.nombre }}

                                            </option>

                                        </select>

                                        <small>
                                            {{ errores.rol }}
                                        </small>

                                    </label>

                                    <template
                                        v-if="formulario.rol === 'veterinario'"
                                    >

                                        <label class="campo">

                                            Tarjeta profesional *

                                            <input
                                                v-model.trim="formulario.tarjetaProfesional"
                                                maxlength="50"
                                            />

                                            <small>
                                                {{ errores.tarjetaProfesional }}
                                            </small>

                                        </label>

                                        <label class="campo">

                                            Especialidad *

                                            <input
                                                v-model.trim="formulario.especialidad"
                                                maxlength="120"
                                            />

                                            <small>
                                                {{ errores.especialidad }}
                                            </small>

                                        </label>

                                    </template>

                                </template>

                                <!-- Contraseña -->

                                <label
                                    v-if="modal === 'nuevo'"
                                    class="campo ancho-completo"
                                >

                                    Contraseña inicial *

                                    <input
                                        v-model="formulario.contrasena"
                                        type="password"
                                        maxlength="128"
                                        autocomplete="new-password"
                                        placeholder="Mínimo 15 caracteres"
                                    />

                                    <small>
                                        {{ errores.contrasena }}
                                    </small>

                                </label>

                            </div>

                        </fieldset>

                        <div class="modal-acciones">

                            <button
                                type="button"
                                class="btn secundario"
                                :disabled="guardando"
                                @click="cerrarModal"
                            >

                                Cancelar

                            </button>

                            <button
                                type="submit"
                                class="btn primario"
                                :disabled="guardando"
                            >

                                <Save :size="18" />

                                {{
                                    guardando

                                        ? 'Guardando...'

                                        : 'Guardar información'
                                }}

                            </button>

                        </div>

                    </form>

                    <!-- Consultar información -->

                    <div
                        v-else-if="modal === 'detalle'"
                        class="detalle"
                    >

                        <div class="perfil-persona">

                            <div class="avatar grande">

                                {{ iniciales(seleccionado) }}

                            </div>

                            <div>

                                <h3>

                                    {{ seleccionado.nombre }}

                                    {{ seleccionado.apellido }}

                                </h3>

                                <p>

                                    {{ seleccionado.correo }}

                                </p>

                            </div>

                        </div>

                        <div class="grid-formulario">

                            <div>

                                <small>Identificador</small>

                                <p>{{ seleccionado.id }}</p>

                            </div>

                            <div>

                                <small>Documento</small>

                                <p>

                                    {{ seleccionado.tipoDocumento }}

                                    {{ seleccionado.numeroDocumento || 'Sin registrar' }}

                                </p>

                            </div>

                            <div>

                                <small>Teléfono</small>

                                <p>{{ seleccionado.telefono }}</p>

                            </div>

                            <div>

                                <small>Fecha de nacimiento</small>

                                <p>

                                    {{
                                        formatearFecha(
                                            seleccionado.fechaNacimiento
                                        )
                                    }}

                                </p>

                            </div>

                            <div>

                                <small>
                                    {{ esEmpleado ? 'Rol' : 'Ciudad' }}
                                </small>

                                <p>

                                    {{
                                        esEmpleado

                                            ? nombreRol(seleccionado.rol)

                                            : seleccionado.ciudad
                                    }}

                                </p>

                            </div>

                            <div>

                                <small>Estado</small>

                                <p>{{ seleccionado.estado }}</p>

                            </div>

                            <template
                                v-if="
                                    esEmpleado &&
                                    seleccionado.rol === 'veterinario'
                                "
                            >

                                <div>

                                    <small>Tarjeta profesional</small>

                                    <p>{{ seleccionado.tarjetaProfesional }}</p>

                                </div>

                                <div>

                                    <small>Especialidad</small>

                                    <p>{{ seleccionado.especialidad }}</p>

                                </div>

                            </template>

                        </div>

                        <div class="modal-acciones">

                            <button
                                class="btn primario"
                                @click="cerrarModal"
                            >

                                Cerrar

                            </button>

                        </div>

                    </div>

                    <!-- Confirmar estado -->

                    <div v-else-if="modal === 'estado'">

                        <p class="confirmacion-texto">

                            ¿Deseas

                            {{
                                seleccionado.estado === 'activo'

                                    ? 'inactivar'

                                    : 'activar'
                            }}

                            la cuenta de

                            <strong>

                                {{ seleccionado.nombre }}

                                {{ seleccionado.apellido }}?

                            </strong>

                        </p>

                        <p class="confirmacion-nota">

                            La información permanecerá almacenada
                            en la base de datos.

                        </p>

                        <div class="modal-acciones">

                            <button
                                class="btn secundario"
                                :disabled="guardando"
                                @click="cerrarModal"
                            >

                                Cancelar

                            </button>

                            <button
                                class="btn"
                                :class="
                                    seleccionado.estado === 'activo'

                                        ? 'btn-peligro'

                                        : 'primario'
                                "
                                :disabled="guardando"
                                @click="confirmarEstado"
                            >

                                {{
                                    guardando

                                        ? 'Procesando...'

                                        : 'Confirmar'
                                }}

                            </button>

                        </div>

                    </div>

                </div>

            </div>

        </Transition>

    </section>

</template>

<style scoped>

.gestion-personas {
    color: #1E293B;
}

.encabezado {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 20px;
    margin-bottom: 28px;
}

.encabezado h1 {
    margin: 0 0 10px;
    font-size: 27px;
    color: #173B63;
}

.encabezado p {
    margin: 0;
    color: #64748B;
    font-size: 13px;
    line-height: 1.7;
}

/* BOTONES */

.btn {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    padding: 11px 17px;
    min-height: 42px;
    border: 1px solid transparent;
    border-radius: 9px;
    font-family: inherit;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
    transition: 0.2s ease;
}

.primario {
    background-color: #173B63;
    color: white;
}

.primario:hover:not(:disabled) {
    background-color: #102B48;
}

.secundario {
    background-color: white;
    border-color: #E2E8F0;
    color: #173B63;
}

.secundario:hover:not(:disabled) {
    background-color: #F1F5F9;
}

.btn-peligro {
    background-color: #DC2626;
    color: white;
}

.btn:disabled,
.btn-icono:disabled {
    opacity: 0.5;
    cursor: not-allowed;
}

/* ESTADISTICAS */

.estadisticas {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 20px;
    margin-bottom: 25px;
}

.estadistica {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 23px;
    background-color: white;
    border: 1px solid #E2E8F0;
    border-radius: 13px;
    box-shadow: 0 3px 12px rgba(15, 23, 42, 0.04);
}

.estadistica > div:last-child {
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.estadistica span {
    color: #64748B;
    font-size: 12px;
}

.estadistica strong {
    color: #173B63;
    font-size: 27px;
}

.icono {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 54px;
    height: 54px;
    flex-shrink: 0;
    border-radius: 12px;
}

.azul {
    background-color: #E8EFF7;
    color: #173B63;
}

.verde {
    background-color: #DCFCE7;
    color: #15803D;
}

.rojo {
    background-color: #FEE2E2;
    color: #DC2626;
}

/* PANEL */

.panel {
    background-color: white;
    border: 1px solid #E2E8F0;
    border-radius: 13px;
    overflow: hidden;
}

/* FILTROS */

.filtros {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px;
    padding: 20px;
}

.buscador {
    display: flex;
    align-items: center;
    flex: 1;
    gap: 10px;
    min-width: 220px;
    min-height: 42px;
    padding: 0 13px;
    border: 1px solid #E2E8F0;
    border-radius: 8px;
    color: #64748B;
}

.buscador input {
    width: 100%;
    min-width: 0;
    padding: 12px 0;
    border: none;
    outline: none;
    font-family: inherit;
    font-size: 13px;
}

.filtros select {
    min-height: 42px;
    padding: 9px 12px;
    border: 1px solid #E2E8F0;
    border-radius: 8px;
    background-color: white;
    color: #334155;
    font-family: inherit;
    font-size: 13px;
}

/* TABLA */

.tabla-contenedor {
    overflow-x: auto;
}

table {
    width: 100%;
    border-collapse: collapse;
    white-space: nowrap;
}

th {
    padding: 15px 18px;
    background-color: #F8FAFC;
    color: #64748B;
    border-top: 1px solid #E2E8F0;
    border-bottom: 1px solid #E2E8F0;
    font-size: 12px;
    font-weight: 600;
    text-align: left;
}

td {
    padding: 17px 18px;
    border-bottom: 1px solid #F1F5F9;
    color: #334155;
    font-size: 12px;
}

tbody tr:hover {
    background-color: #FAFCFF;
}

.persona {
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
    background-color: #E8EFF7;
    color: #173B63;
    border-radius: 50%;
    font-weight: 700;
}

.avatar.grande {
    width: 65px;
    height: 65px;
    font-size: 23px;
}

.datos-persona {
    display: flex;
    flex-direction: column;
    gap: 6px;
}

.datos-persona small {
    color: #64748B;
    font-size: 11px;
}

/* ESTADOS */

.estado {
    display: inline-block;
    padding: 6px 11px;
    border-radius: 20px;
    background-color: #F1F5F9;
    color: #64748B;
    font-size: 11px;
    font-weight: 600;
    text-transform: capitalize;
}

.estado.activo {
    background-color: #DCFCE7;
    color: #15803D;
}

.estado.inactivo {
    background-color: #FEE2E2;
    color: #B91C1C;
}

/* ACCIONES */

.acciones {
    display: flex;
    align-items: center;
    gap: 7px;
}

.btn-icono {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 33px;
    height: 33px;
    padding: 0;
    background-color: transparent;
    color: #173B63;
    border: none;
    border-radius: 7px;
    cursor: pointer;
}

.btn-icono:hover:not(:disabled) {
    background-color: #E8EFF7;
}

.btn-icono.peligro {
    color: #DC2626;
}

.btn-icono.activar {
    color: #15803D;
}

.estado-tabla {
    padding: 45px 20px;
    text-align: center;
    color: #64748B;
    font-size: 13px;
}

/* PAGINACION */

.paginacion {
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px;
    padding: 16px 20px;
    color: #64748B;
    font-size: 12px;
}

.controles-pagina {
    display: flex;
    align-items: center;
    gap: 8px;
}

/* MENSAJES */

.alerta {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 14px;
    margin-bottom: 18px;
    border-radius: 8px;
    font-size: 13px;
    line-height: 1.6;
}

.alerta.exito {
    justify-content: space-between;
    background-color: #DCFCE7;
    color: #166534;
}

.alerta.error {
    background-color: #FEF2F2;
    color: #B91C1C;
}

/* MODAL */

.modal-fondo {
    position: fixed;
    inset: 0;
    z-index: 3000;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 20px;
    background-color: rgba(15, 23, 42, 0.55);
    backdrop-filter: blur(3px);
}

.modal-contenido {
    width: 100%;
    max-width: 720px;
    max-height: 90vh;
    overflow-y: auto;
    padding: 27px;
    background-color: white;
    border-radius: 15px;
    box-shadow: 0 15px 50px rgba(15, 23, 42, 0.18);
}

.modal-encabezado {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 15px;
    padding-bottom: 18px;
    margin-bottom: 22px;
    border-bottom: 1px solid #E2E8F0;
}

.modal-encabezado h2 {
    margin: 0;
    color: #173B63;
    font-size: 21px;
}

/* FORMULARIO */

fieldset {
    padding: 0;
    margin: 0;
    border: none;
    min-width: 0;
}

.grid-formulario {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 19px;
}

.campo {
    display: flex;
    flex-direction: column;
    gap: 8px;
    font-size: 13px;
    font-weight: 600;
    color: #334155;
}

.campo input,
.campo select {
    width: 100%;
    min-height: 44px;
    padding: 10px 12px;
    box-sizing: border-box;
    border: 1px solid #CBD5E1;
    border-radius: 8px;
    background-color: #F8FAFC;
    font-family: inherit;
    font-size: 13px;
    color: #1E293B;
    outline: none;
}

.campo input:focus,
.campo select:focus {
    background-color: white;
    border-color: #173B63;
    box-shadow: 0 0 0 3px rgba(23, 59, 99, 0.08);
}

.campo input:read-only,
.campo select:disabled {
    background-color: #E2E8F0;
}

.campo small {
    color: #DC2626;
    font-size: 11px;
    font-weight: 400;
}

.ancho-completo {
    grid-column: 1 / -1;
}

.modal-acciones {
    display: flex;
    justify-content: flex-end;
    flex-wrap: wrap;
    gap: 12px;
    padding-top: 22px;
    margin-top: 24px;
    border-top: 1px solid #E2E8F0;
}

/* DETALLES */

.perfil-persona {
    display: flex;
    align-items: center;
    gap: 18px;
    margin-bottom: 25px;
}

.perfil-persona h3 {
    color: #173B63;
    margin: 0 0 7px;
}

.perfil-persona p {
    margin: 0;
    color: #64748B;
    font-size: 13px;
}

.detalle small {
    color: #64748B;
    font-size: 12px;
}

.detalle p {
    margin: 7px 0 0;
    color: #334155;
    font-size: 14px;
    overflow-wrap: anywhere;
}

.confirmacion-texto {
    color: #334155;
    line-height: 1.8;
    font-size: 15px;
}

.confirmacion-nota {
    padding: 14px;
    background-color: #F8FAFC;
    color: #64748B;
    border-radius: 8px;
    font-size: 13px;
}

/* ANIMACIONES */

.girando {
    animation: girar 1s linear infinite;
}

@keyframes girar {
    to {
        transform: rotate(360deg);
    }
}

.modal-enter-active,
.modal-leave-active {
    transition: opacity 0.2s ease;
}

.modal-enter-from,
.modal-leave-to {
    opacity: 0;
}

/* RESPONSIVE */

@media (max-width: 950px) {

    .estadisticas {
        gap: 12px;
    }

    .estadistica {
        padding: 16px;
    }

}

@media (max-width: 650px) {

    .estadisticas {
        grid-template-columns: 1fr;
    }

    .grid-formulario {
        grid-template-columns: 1fr;
    }

    .filtros {
        flex-direction: column;
        align-items: stretch;
    }

    .buscador {
        min-width: 0;
    }

    .modal-contenido {
        padding: 19px;
    }

    .modal-acciones {
        flex-direction: column;
    }

}

</style>