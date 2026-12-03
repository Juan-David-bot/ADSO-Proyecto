
import { useAdminAuthStore } from '../stores/adminAuth'
import { useCatalogoStore } from '../stores/catalogo'
import { useInventarioStore } from '../stores/inventario'
import { useVentasStore } from '../stores/ventas'
import { useVeterinariaStore } from '../stores/veterinaria'
import { useAdopcionesStore } from '../stores/adopciones'

const moneda = new Intl.NumberFormat('es-CO', {
    style: 'currency',
    currency: 'COP',
    maximumFractionDigits: 0
})

const indicador = (titulo, valor, icono, color) => ({
    titulo, valor, icono, color
})

const actividad = (titulo, descripcion, estado) => ({
    titulo, descripcion, estado
})

const grafica = (titulo, etiquetas, valores, monetario = false) => ({
    titulo, etiquetas, valores, monetario
})

function cantidad(lista, estado) {
    return lista.filter(item => item.estado === estado).length
}

function obtenerPanelAdministrador() {
    const auth = useAdminAuthStore()
    const ventas = useVentasStore()
    const veterinaria = useVeterinariaStore()
    const adopciones = useAdopcionesStore()
    const inventario = useInventarioStore()

    const pendientes = cantidad(ventas.pedidos, 'Pendiente')

    const citasPendientes = veterinaria.citasVisibles.filter(item =>
        ['Pendiente', 'Confirmada'].includes(item.estado)
    ).length

    const solicitudesActivas = adopciones.solicitudesVisibles.filter(item =>
        !['Finalizada', 'Cancelada', 'Rechazada'].includes(item.estado)
    ).length

    return {
        descripcion: 'Consulta el rendimiento general de PetZone.',

        indicadores: [
            indicador('Total cobrado (demo)', moneda.format(ventas.totalCobrado), 'ventas', 'verde'),
            indicador('Pedidos registrados', ventas.pedidos.length, 'pedidos', 'azul'),
            indicador('Empleados activos', cantidad(auth.listadoEmpleados, 'activo'), 'usuarios', 'morado'),
            indicador('Citas por atender', citasPendientes, 'citas', 'naranja')
        ],

        tituloActividad: 'Resumen general',

        actividades: [
            actividad('Pedidos pendientes', `${pendientes} pedidos`, 'Pendiente'),
            actividad('Solicitudes de adopción activas', `${solicitudesActivas} solicitudes`, 'En revisión'),
            actividad('Citas por atender', `${citasPendientes} citas`, 'Confirmada'),
            actividad('Productos con stock bajo', `${inventario.productosStockBajo.length} productos`, 'Stock bajo')
        ],

        grafica: grafica(
            'Estado de los pedidos',
            ['Pendientes', 'Confirmados', 'Preparación', 'Enviados', 'Entregados', 'Cancelados'],
            [
                pendientes,
                cantidad(ventas.pedidos, 'Confirmado'),
                cantidad(ventas.pedidos, 'En preparación'),
                cantidad(ventas.pedidos, 'Enviado'),
                cantidad(ventas.pedidos, 'Entregado'),
                cantidad(ventas.pedidos, 'Cancelado')
            ]
        )
    }
}

function obtenerPanelVendedor() {
    const ventas = useVentasStore()

    const pendientes = cantidad(ventas.pedidos, 'Pendiente')

    const clientes = new Set(
        ventas.pedidos
            .filter(item => item.estado !== 'Cancelado')
            .map(item => item.idCliente)
    )

    return {
        descripcion: 'Consulta las ventas y pedidos del área comercial.',

        indicadores: [
            indicador('Total cobrado (demo)', moneda.format(ventas.totalCobrado), 'ventas', 'verde'),
            indicador('Pedidos pendientes', pendientes, 'pedidos', 'naranja'),
            indicador('Clientes con pedidos activos o completados', clientes.size, 'usuarios', 'azul'),
            indicador('Pedidos entregados', cantidad(ventas.pedidos, 'Entregado'), 'completado', 'morado')
        ],

        tituloActividad: 'Pedidos registrados',

        actividades: ventas.pedidos.map(item =>
            actividad(
                item.codigo,
                `${item.cliente} · ${moneda.format(ventas.totalPedido(item))}`,
                item.estado
            )
        ),

        grafica: grafica(
            'Estado de los pedidos',
            ['Pendientes', 'Confirmados', 'Preparación', 'Enviados', 'Entregados', 'Cancelados'],
            [
                pendientes,
                cantidad(ventas.pedidos, 'Confirmado'),
                cantidad(ventas.pedidos, 'En preparación'),
                cantidad(ventas.pedidos, 'Enviado'),
                cantidad(ventas.pedidos, 'Entregado'),
                cantidad(ventas.pedidos, 'Cancelado')
            ]
        )
    }
}

function obtenerPanelInventario() {
    const catalogo = useCatalogoStore()
    const inventario = useInventarioStore()

    return {
        descripcion: 'Controla las existencias y movimientos del inventario.',

        indicadores: [
            indicador('Productos registrados', catalogo.productos.length, 'productos', 'azul'),
            indicador('Productos con stock bajo', inventario.productosStockBajo.length, 'alerta', 'naranja'),
            indicador('Productos agotados', inventario.productosAgotados.length, 'agotado', 'rojo'),
            indicador('Movimientos registrados', inventario.movimientos.length, 'movimientos', 'verde')
        ],

        tituloActividad: 'Alertas de inventario',

        actividades: [
            ...inventario.productosStockBajo.map(item =>
                actividad(item.nombre, `${item.stock} unidades disponibles`, 'Stock bajo')
            ),
            ...inventario.productosAgotados.map(item =>
                actividad(item.nombre, 'Sin existencias', 'Agotado')
            )
        ],

        grafica: grafica(
            'Unidades ingresadas y retiradas',
            ['Entradas', 'Salidas'],
            [inventario.totalEntradas, inventario.totalSalidas]
        )
    }
}

function obtenerPanelVeterinario(idEmpleado) {
    const veterinaria = useVeterinariaStore()

    const citas = veterinaria.citasVisibles.filter(
        item => item.idEmpleado === idEmpleado
    )

    const pendientes = citas.filter(item =>
        ['Pendiente', 'Confirmada'].includes(item.estado)
    ).length

    const realizadas = cantidad(citas, 'Realizada')
    const canceladas = cantidad(citas, 'Cancelada')

    return {
        descripcion: 'Consulta tus citas y pacientes asignados.',

        indicadores: [
            indicador('Mis citas', citas.length, 'citas', 'azul'),
            indicador('Citas por atender', pendientes, 'reloj', 'naranja'),
            indicador('Citas realizadas', realizadas, 'completado', 'verde'),
            indicador('Mis pacientes', veterinaria.mascotasVisibles.length, 'mascotas', 'morado')
        ],

        tituloActividad: 'Mi agenda veterinaria',

        actividades: [...citas]
            .sort((a, b) =>
                `${a.fecha} ${a.hora}`.localeCompare(`${b.fecha} ${b.hora}`)
            )
            .map(item => actividad(
                `${item.hora} · ${veterinaria.obtenerMascota(item.idMascota)?.nombre || 'Paciente no disponible'}`,
                `${item.fecha} · ${veterinaria.obtenerServicio(item.idServicio)?.nombre || 'Consulta'}`,
                item.estado
            )),

        grafica: grafica(
            'Estado de mis citas',
            ['Por atender', 'Realizadas', 'Canceladas'],
            [pendientes, realizadas, canceladas]
        )
    }
}

function obtenerPanelAdopciones(idEmpleado) {
    const adopciones = useAdopcionesStore()

    const solicitudes = adopciones.solicitudesVisibles.filter(
        item => item.idEmpleado === idEmpleado
    )

    const estados = [
        'Pendiente',
        'En revisión',
        'Entrevista programada',
        'Aprobada',
        'Rechazada',
        'Cancelada',
        'Finalizada'
    ]

    return {
        descripcion: 'Gestiona las solicitudes asignadas a tu cuenta.',

        indicadores: [
            indicador('Mis solicitudes', solicitudes.length, 'adopciones', 'azul'),
            indicador('En revisión', cantidad(solicitudes, 'En revisión'), 'reloj', 'naranja'),
            indicador('Entrevistas programadas', cantidad(solicitudes, 'Entrevista programada'), 'citas', 'morado'),
            indicador('Adopciones finalizadas', cantidad(solicitudes, 'Finalizada'), 'completado', 'verde')
        ],

        tituloActividad: 'Mis solicitudes de adopción',

        actividades: solicitudes.map(item =>
            actividad(
                adopciones.obtenerMascota(item.idMascota)?.nombre || 'Mascota',
                adopciones.nombreCliente(item.idCliente),
                item.estado
            )
        ),

        grafica: grafica(
            'Estado de mis solicitudes',
            ['Pendientes', 'Revisión', 'Entrevistas', 'Aprobadas', 'Rechazadas', 'Canceladas', 'Finalizadas'],
            estados.map(estado => cantidad(solicitudes, estado))
        )
    }
}

export function obtenerDashboard(usuario) {
    const auth = useAdminAuthStore()

    if (!usuario || !auth.autenticado || usuario.id !== auth.usuario?.id) {
        return null
    }

    switch (auth.rol) {
        case 'administrador':
            return obtenerPanelAdministrador()

        case 'vendedor':
            return obtenerPanelVendedor()

        case 'inventario':
            return obtenerPanelInventario()

        case 'veterinario':
            return obtenerPanelVeterinario(auth.usuario.id)

        case 'adopciones':
            return obtenerPanelAdopciones(auth.usuario.id)

        default:
            return null
    }
}
