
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

function opcion(nombre, icono, permiso, habilitado = false) {
    return {
        nombre,
        icono,
        ruta: `/admin/${permiso}`,
        permiso,
        habilitado
    }
}

export const gruposMenuAdmin = [
    {
        titulo: 'GENERAL',
        opciones: [
            opcion('Dashboard', LayoutDashboard, 'dashboard', true)
        ]
    },
    {
        titulo: 'GESTIÓN COMERCIAL',
        opciones: [
            opcion('Productos', Package, 'productos', true),
            opcion('Categorías', Layers, 'categorias', true),
            opcion('Inventario', Warehouse, 'inventario', true),
            opcion('Pedidos', ShoppingCart, 'pedidos', true),
            opcion('Pagos', CreditCard, 'pagos', true)
        ]
    },
    {
        titulo: 'GESTIÓN DE PERSONAS',
        opciones: [
            opcion('Clientes', Users, 'clientes', true),
            opcion('Empleados', Contact, 'empleados', true)
        ]
    },
    {
        titulo: 'SERVICIOS Y BIENESTAR',
        opciones: [
            opcion('Veterinaria', Stethoscope, 'veterinaria', true),
            opcion('Mascotas', PawPrint, 'mascotas', true),
            opcion('Adopciones', HeartHandshake, 'adopciones', true)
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
