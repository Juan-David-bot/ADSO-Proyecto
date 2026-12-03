
const panelesGenerales = {
    administrador: {
        descripcion: 'Consulta el rendimiento general de PetZone.',
        indicadores: [
            { titulo: 'Ventas del mes', valor: '$8.450.000', icono: 'ventas', color: 'verde' },
            { titulo: 'Pedidos registrados', valor: 124, icono: 'pedidos', color: 'azul' },
            { titulo: 'Empleados activos', valor: 5, icono: 'usuarios', color: 'morado' },
            { titulo: 'Citas programadas', valor: 38, icono: 'citas', color: 'naranja' }
        ],
        tituloActividad: 'Actividad reciente',
        actividades: [
            { titulo: 'Nuevo pedido #1024', descripcion: 'Pedido registrado', estado: 'Pendiente' },
            { titulo: 'Solicitud de adopción', descripcion: 'Nueva solicitud recibida', estado: 'En revisión' },
            { titulo: 'Cita veterinaria', descripcion: 'Consulta general', estado: 'Confirmada' },
            { titulo: 'Alimento para gatos', descripcion: 'Existencias bajas', estado: 'Stock bajo' }
        ],
        grafica: {
            titulo: 'Ventas de la semana',
            etiquetas: ['Lun', 'Mar', 'Mié', 'Jue', 'Vie', 'Sáb', 'Dom'],
            valores: [450000, 680000, 520000, 850000, 720000, 980000, 810000],
            monetario: true
        }
    },

    vendedor: {
        descripcion: 'Consulta las ventas y pedidos del área comercial.',
        indicadores: [
            { titulo: 'Ventas de hoy', valor: '$450.000', icono: 'ventas', color: 'verde' },
            { titulo: 'Pedidos pendientes', valor: 8, icono: 'pedidos', color: 'naranja' },
            { titulo: 'Clientes atendidos', valor: 12, icono: 'usuarios', color: 'azul' },
            { titulo: 'Pedidos completados', valor: 15, icono: 'completado', color: 'morado' }
        ],
        tituloActividad: 'Pedidos por gestionar',
        actividades: [
            { titulo: 'Pedido #1024', descripcion: 'Alimento para perros', estado: 'Pendiente' },
            { titulo: 'Pedido #1025', descripcion: 'Accesorios para mascotas', estado: 'En preparación' },
            { titulo: 'Pedido #1026', descripcion: 'Productos de higiene', estado: 'Confirmado' }
        ],
        grafica: {
            titulo: 'Pedidos de la semana',
            etiquetas: ['Lun', 'Mar', 'Mié', 'Jue', 'Vie', 'Sáb', 'Dom'],
            valores: [5, 8, 6, 12, 9, 15, 10],
            monetario: false
        }
    },

    inventario: {
        descripcion: 'Controla las existencias y movimientos del inventario.',
        indicadores: [
            { titulo: 'Productos registrados', valor: 120, icono: 'productos', color: 'azul' },
            { titulo: 'Productos con stock bajo', valor: 5, icono: 'alerta', color: 'naranja' },
            { titulo: 'Productos agotados', valor: 3, icono: 'agotado', color: 'rojo' },
            { titulo: 'Movimientos de hoy', valor: 18, icono: 'movimientos', color: 'verde' }
        ],
        tituloActividad: 'Alertas de inventario',
        actividades: [
            { titulo: 'Alimento para gatos', descripcion: '3 unidades disponibles', estado: 'Stock bajo' },
            { titulo: 'Arena sanitaria', descripcion: '2 unidades disponibles', estado: 'Stock bajo' },
            { titulo: 'Collar ajustable', descripcion: '0 unidades disponibles', estado: 'Agotado' }
        ],
        grafica: {
            titulo: 'Movimientos de inventario',
            etiquetas: ['Lun', 'Mar', 'Mié', 'Jue', 'Vie', 'Sáb', 'Dom'],
            valores: [10, 15, 9, 18, 12, 20, 8],
            monetario: false
        }
    }
}

// Citas ficticias asignadas a empleados
const citasDemo = [
    {
        id: 1,
        idEmpleado: 4,
        idMascota: 1,
        mascota: 'Max',
        hora: '08:00 a. m.',
        servicio: 'Consulta general',
        estado: 'Realizada'
    },
    {
        id: 2,
        idEmpleado: 4,
        idMascota: 2,
        mascota: 'Luna',
        hora: '10:00 a. m.',
        servicio: 'Vacunación',
        estado: 'Confirmada'
    },
    {
        id: 3,
        idEmpleado: 4,
        idMascota: 3,
        mascota: 'Toby',
        hora: '11:00 a. m.',
        servicio: 'Chequeo preventivo',
        estado: 'Pendiente'
    },
    {
        id: 4,
        idEmpleado: 4,
        idMascota: 4,
        mascota: 'Nala',
        hora: '02:00 p. m.',
        servicio: 'Control nutricional',
        estado: 'Confirmada'
    },
    {
        id: 5,
        idEmpleado: 4,
        idMascota: 5,
        mascota: 'Simba',
        hora: '03:00 p. m.',
        servicio: 'Desparasitación',
        estado: 'Realizada'
    }
]

// Solicitudes ficticias asignadas a empleados
const solicitudesDemo = [
    {
        id: 1001,
        idEmpleado: 5,
        mascota: 'Toby',
        solicitante: 'Cliente de demostración',
        estado: 'En revisión'
    },
    {
        id: 1002,
        idEmpleado: 5,
        mascota: 'Mía',
        solicitante: 'Cliente de demostración',
        estado: 'Entrevista programada'
    },
    {
        id: 1003,
        idEmpleado: 5,
        mascota: 'Lucas',
        solicitante: 'Cliente de demostración',
        estado: 'Finalizada'
    },
    {
        id: 1004,
        idEmpleado: 5,
        mascota: 'Bruno',
        solicitante: 'Cliente de demostración',
        estado: 'Pendiente'
    }
]

function obtenerPanelVeterinario(idEmpleado) {

    const citas = citasDemo.filter(
        cita => cita.idEmpleado === idEmpleado
    )

    const pendientes = citas.filter(
        cita => ['Pendiente', 'Confirmada'].includes(cita.estado)
    )

    const realizadas = citas.filter(
        cita => cita.estado === 'Realizada'
    )

    const pacientes = new Set(
        citas.map(cita => cita.idMascota)
    )

    return {
        descripcion: 'Consulta tus citas y pacientes asignados.',

        indicadores: [
            {
                titulo: 'Mis citas de ejemplo',
                valor: citas.length,
                icono: 'citas',
                color: 'azul'
            },
            {
                titulo: 'Citas por atender',
                valor: pendientes.length,
                icono: 'reloj',
                color: 'naranja'
            },
            {
                titulo: 'Citas realizadas',
                valor: realizadas.length,
                icono: 'completado',
                color: 'verde'
            },
            {
                titulo: 'Mis pacientes',
                valor: pacientes.size,
                icono: 'mascotas',
                color: 'morado'
            }
        ],

        tituloActividad: 'Mi agenda de demostración',

        actividades: citas.map(cita => ({
            titulo: `${cita.hora} · ${cita.mascota}`,
            descripcion: cita.servicio,
            estado: cita.estado
        })),

        grafica: {
            titulo: 'Estado de mis citas',
            etiquetas: ['Por atender', 'Realizadas'],
            valores: [pendientes.length, realizadas.length],
            monetario: false
        }
    }

}

function obtenerPanelAdopciones(idEmpleado) {

    const solicitudes = solicitudesDemo.filter(
        solicitud => solicitud.idEmpleado === idEmpleado
    )

    const revision = solicitudes.filter(
        solicitud => solicitud.estado === 'En revisión'
    )

    const entrevistas = solicitudes.filter(
        solicitud => solicitud.estado === 'Entrevista programada'
    )

    const finalizadas = solicitudes.filter(
        solicitud => solicitud.estado === 'Finalizada'
    )

    const pendientes = solicitudes.filter(
        solicitud => solicitud.estado === 'Pendiente'
    )

    return {
        descripcion: 'Gestiona las solicitudes de adopción asignadas a tu cuenta.',

        indicadores: [
            {
                titulo: 'Mis solicitudes',
                valor: solicitudes.length,
                icono: 'adopciones',
                color: 'azul'
            },
            {
                titulo: 'En revisión',
                valor: revision.length,
                icono: 'reloj',
                color: 'naranja'
            },
            {
                titulo: 'Entrevistas programadas',
                valor: entrevistas.length,
                icono: 'citas',
                color: 'morado'
            },
            {
                titulo: 'Adopciones finalizadas',
                valor: finalizadas.length,
                icono: 'completado',
                color: 'verde'
            }
        ],

        tituloActividad: 'Mis solicitudes de adopción',

        actividades: solicitudes.map(solicitud => ({
            titulo: solicitud.mascota,
            descripcion: solicitud.solicitante,
            estado: solicitud.estado
        })),

        grafica: {
            titulo: 'Estado de mis solicitudes',
            etiquetas: ['Pendientes', 'Revisión', 'Entrevistas', 'Finalizadas'],
            valores: [
                pendientes.length,
                revision.length,
                entrevistas.length,
                finalizadas.length
            ],
            monetario: false
        }
    }

}

export function obtenerDashboard(usuario) {

    if (!usuario) {
        return null
    }

    if (usuario.rol === 'veterinario') {
        return obtenerPanelVeterinario(usuario.id)
    }

    if (usuario.rol === 'adopciones') {
        return obtenerPanelAdopciones(usuario.id)
    }

    return panelesGenerales[usuario.rol] || null

}
