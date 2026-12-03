import {
    LayoutDashboard,
    Package,
    Layers,
    Warehouse,
    ShoppingCart,
    CreditCard,
    Users,
    Contact,
    Stethoscope,
    PawPrint,
    HeartHandshake,
    ChartNoAxesCombined,
    Settings
} from 'lucide-vue-next'

function opcion(nombre, icono, permiso) {
    return {
        nombre,
        icono,
        ruta: `/admin/${permiso}`,
        permiso,
        habilitado: true
    }
}

export const gruposMenuAdmin = [
    {
        titulo: 'GENERAL',
        opciones: [
            opcion('Dashboard', LayoutDashboard, 'dashboard')
        ]
    },
    {
        titulo: 'GESTIÓN COMERCIAL',
        opciones: [
            opcion('Productos', Package, 'productos'),
            opcion('Categorías', Layers, 'categorias'),
            opcion('Inventario', Warehouse, 'inventario'),
            opcion('Pedidos', ShoppingCart, 'pedidos'),
            opcion('Pagos', CreditCard, 'pagos')
        ]
    },
    {
        titulo: 'GESTIÓN DE PERSONAS',
        opciones: [
            opcion('Clientes', Users, 'clientes'),
            opcion('Empleados', Contact, 'empleados')
        ]
    },
    {
        titulo: 'SERVICIOS Y BIENESTAR',
        opciones: [
            opcion('Veterinaria', Stethoscope, 'veterinaria'),
            opcion('Mascotas', PawPrint, 'mascotas'),
            opcion('Adopciones', HeartHandshake, 'adopciones')
        ]
    },
    {
        titulo: 'ADMINISTRACIÓN',
        opciones: [
            opcion('Reportes', ChartNoAxesCombined, 'reportes'),
            opcion('Configuración', Settings, 'configuracion')
        ]
    }
]