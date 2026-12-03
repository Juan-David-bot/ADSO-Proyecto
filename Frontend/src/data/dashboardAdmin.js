
import { useVeterinariaStore } from '../stores/veterinaria'

const indicador = (titulo, valor, icono, color) => ({
    titulo, valor, icono, color
})

const actividad = (titulo, descripcion, estado) => ({
    titulo, descripcion, estado
})

const grafica = (titulo, etiquetas, valores, monetario = false) => ({
    titulo, etiquetas, valores, monetario
})

const dias = ['Lun', 'Mar', 'Mié', 'Jue', 'Vie', 'Sáb', 'Dom']

const panelesGenerales = {

    administrador: {
        descripcion: 'Consulta el rendimiento general de PetZone.',
        indicadores: [
            indicador('Ventas del mes', '$8.450.000', 'ventas', 'verde'),
            indicador('Pedidos registrados', 124, 'pedidos', 'azul'),
            indicador('Empleados activos', 5, 'usuarios', 'morado'),
            indicador('Citas programadas', 38, 'citas', 'naranja')
        ],
        tituloActividad: 'Actividad reciente',
        actividades: [
            actividad('Nuevo pedido #1024', 'Pedido registrado', 'Pendiente'),
            actividad('Solicitud de adopción', 'Nueva solicitud recibida', 'En revisión'),
            actividad('Cita veterinaria', 'Consulta general', 'Confirmada'),
            actividad('Alimento para gatos', 'Existencias bajas', 'Stock bajo')
        ],
        grafica: grafica(
            'Ventas de la semana',
            dias,
            [450000, 680000, 520000, 850000, 720000, 980000, 810000],
            true
        )
    },

    vendedor: {
        descripcion: 'Consulta las ventas y pedidos del área comercial.',
        indicadores: [
            indicador('Ventas de hoy', '$450.000', 'ventas', 'verde'),
            indicador('Pedidos pendientes', 8, 'pedidos', 'naranja'),
            indicador('Clientes atendidos', 12, 'usuarios', 'azul'),
            indicador('Pedidos completados', 15, 'completado', 'morado')
        ],
        tituloActividad: 'Pedidos por gestionar',
        actividades: [
            actividad('Pedido #1024', 'Alimento para perros', 'Pendiente'),
            actividad('Pedido #1025', 'Accesorios para mascotas', 'En preparación'),
            actividad('Pedido #1026', 'Productos de higiene', 'Confirmado')
        ],
        grafica: grafica(
            'Pedidos de la semana',
            dias,
            [5, 8, 6, 12, 9, 15, 10]
        )
    },

    inventario: {
        descripcion: 'Controla las existencias y movimientos del inventario.',
        indicadores: [
            indicador('Productos registrados', 120, 'productos', 'azul'),
            indicador('Productos con stock bajo', 5, 'alerta', 'naranja'),
            indicador('Productos agotados', 3, 'agotado', 'rojo'),
            indicador('Movimientos de hoy', 18, 'movimientos', 'verde')
        ],
        tituloActividad: 'Alertas de inventario',
        actividades: [
            actividad('Alimento para gatos', '3 unidades disponibles', 'Stock bajo'),
            actividad('Arena sanitaria', '2 unidades disponibles', 'Stock bajo'),
            actividad('Collar ajustable', '0 unidades disponibles', 'Agotado')
        ],
        grafica: grafica(
            'Movimientos de inventario',
            dias,
            [10, 15, 9, 18, 12, 20, 8]
        )
    }
}

const solicitudesDemo = [
    { id: 1001, idEmpleado: 5, mascota: 'Toby', estado: 'En revisión' },
    { id: 1002, idEmpleado: 5, mascota: 'Mía', estado: 'Entrevista programada' },
    { id: 1003, idEmpleado: 5, mascota: 'Lucas', estado: 'Finalizada' },
    { id: 1004, idEmpleado: 5, mascota: 'Bruno', estado: 'Pendiente' }
]

function obtenerPanelVeterinario(idEmpleado) {

    const veterinaria = useVeterinariaStore()

    const citas = veterinaria.citasVisibles.filter(
        item => item.idEmpleado === idEmpleado
    )

    const pendientes = citas.filter(
        item => ['Pendiente', 'Confirmada'].includes(item.estado)
    )

    const realizadas = citas.filter(
        item => item.estado === 'Realizada'
    )

    const canceladas = citas.filter(
        item => item.estado === 'Cancelada'
    )

    return {
        descripcion: 'Consulta tus citas y pacientes asignados.',

        indicadores: [
            indicador('Mis citas', citas.length, 'citas', 'azul'),
            indicador('Citas por atender', pendientes.length, 'reloj', 'naranja'),
            indicador('Citas realizadas', realizadas.length, 'completado', 'verde'),
            indicador('Mis pacientes', veterinaria.mascotasVisibles.length, 'mascotas', 'morado')
        ],

        tituloActividad: 'Mi agenda veterinaria',

        actividades: [...citas]
            .sort((a, b) =>
                `${a.fecha} ${a.hora}`.localeCompare(`${b.fecha} ${b.hora}`)
            )
            .map(cita => actividad(
                `${cita.hora} · ${veterinaria.obtenerMascota(cita.idMascota)?.nombre || 'Paciente no disponible'}`,
                `${cita.fecha} · ${veterinaria.obtenerServicio(cita.idServicio)?.nombre || 'Consulta'}`,
                cita.estado
            )),

        grafica: grafica(
            'Estado de mis citas',
            ['Por atender', 'Realizadas', 'Canceladas'],
            [pendientes.length, realizadas.length, canceladas.length]
        )
    }
}

function obtenerPanelAdopciones(idEmpleado) {

    const solicitudes = solicitudesDemo.filter(
        item => item.idEmpleado === idEmpleado
    )

    const cantidad = estado =>
        solicitudes.filter(item => item.estado === estado).length

    return {
        descripcion: 'Gestiona las solicitudes de adopción asignadas a tu cuenta.',

        indicadores: [
            indicador('Mis solicitudes', solicitudes.length, 'adopciones', 'azul'),
            indicador('En revisión', cantidad('En revisión'), 'reloj', 'naranja'),
            indicador('Entrevistas programadas', cantidad('Entrevista programada'), 'citas', 'morado'),
            indicador('Adopciones finalizadas', cantidad('Finalizada'), 'completado', 'verde')
        ],

        tituloActividad: 'Mis solicitudes de adopción',

        actividades: solicitudes.map(item =>
            actividad(item.mascota, 'Cliente de demostración', item.estado)
        ),

        grafica: grafica(
            'Estado de mis solicitudes',
            ['Pendientes', 'Revisión', 'Entrevistas', 'Finalizadas'],
            [
                cantidad('Pendiente'),
                cantidad('En revisión'),
                cantidad('Entrevista programada'),
                cantidad('Finalizada')
            ]
        )
    }
}

export function obtenerDashboard(usuario) {

    if (!usuario) return null

    if (usuario.rol === 'veterinario') {
        return obtenerPanelVeterinario(usuario.id)
    }

    if (usuario.rol === 'adopciones') {
        return obtenerPanelAdopciones(usuario.id)
    }

    if (usuario.rol === 'administrador') {

        const veterinaria = useVeterinariaStore()
        const panel = panelesGenerales.administrador

        return {
            ...panel,
            indicadores: panel.indicadores.map(item =>
                item.titulo === 'Citas programadas'
                    ? {
                        ...item,
                        valor: veterinaria.citasVisibles.filter(
                            cita => ['Pendiente', 'Confirmada'].includes(cita.estado)
                        ).length
                    }
                    : item
            )
        }
    }

    return panelesGenerales[usuario.rol] || null
}
