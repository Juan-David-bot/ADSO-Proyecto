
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

export const gruposMenuAdmin = [
    {
        titulo: 'GENERAL',
        opciones: [
            {
                nombre: 'Dashboard',
                icono: LayoutDashboard,
                ruta: '/admin/dashboard',
                permiso: 'dashboard',
                habilitado: true
            }
        ]
    },
    {
        titulo: 'GESTIÓN COMERCIAL',
        opciones: [
            {
                nombre: 'Productos',
                icono: Package,
                ruta: '/admin/productos',
                permiso: 'productos',
                habilitado: false
            },
            {
                nombre: 'Categorías',
                icono: Layers,
                ruta: '/admin/categorias',
                permiso: 'categorias',
                habilitado: false
            },
            {
                nombre: 'Inventario',
                icono: Warehouse,
                ruta: '/admin/inventario',
                permiso: 'inventario',
                habilitado: false
            },
            {
                nombre: 'Pedidos',
                icono: ShoppingCart,
                ruta: '/admin/pedidos',
                permiso: 'pedidos',
                habilitado: false
            },
            {
                nombre: 'Pagos',
                icono: CreditCard,
                ruta: '/admin/pagos',
                permiso: 'pagos',
                habilitado: false
            }
        ]
    },
    {
        titulo: 'GESTIÓN DE PERSONAS',
        opciones: [
            {
                nombre: 'Clientes',
                icono: Users,
                ruta: '/admin/clientes',
                permiso: 'clientes',
                habilitado: true
            },
            {
                nombre: 'Empleados',
                icono: Contact,
                ruta: '/admin/empleados',
                permiso: 'empleados',
                habilitado: false
            }
        ]
    },
    {
        titulo: 'SERVICIOS Y BIENESTAR',
        opciones: [
            {
                nombre: 'Veterinaria',
                icono: Stethoscope,
                ruta: '/admin/veterinaria',
                permiso: 'veterinaria',
                habilitado: false
            },
            {
                nombre: 'Mascotas',
                icono: PawPrint,
                ruta: '/admin/mascotas',
                permiso: 'mascotas',
                habilitado: false
            },
            {
                nombre: 'Adopciones',
                icono: HeartHandshake,
                ruta: '/admin/adopciones',
                permiso: 'adopciones',
                habilitado: false
            }
        ]
    },
    {
        titulo: 'ADMINISTRACIÓN',
        opciones: [
            {
                nombre: 'Reportes',
                icono: ChartNoAxesCombined,
                ruta: '/admin/reportes',
                permiso: 'reportes',
                habilitado: false
            },
            {
                nombre: 'Configuración',
                icono: Settings,
                ruta: '/admin/configuracion',
                permiso: 'configuracion',
                habilitado: false
            }
        ]
    }
]
