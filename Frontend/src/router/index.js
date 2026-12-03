
import { createRouter, createWebHistory } from 'vue-router'

// Layouts
import MainLayout from '../layouts/MainLayout.vue'
import AuthLayout from '../layouts/AuthLayout.vue'
import AdminLayout from '../layouts/AdminLayout.vue'
import AdminAuthLayout from '../layouts/AdminAuthLayout.vue'

// Cliente
import HomeView from '../views/HomeView.vue'
import ProductsView from '../views/products/ProductsView.vue'
import ProductDetailView from '../views/products/ProductDetailView.vue'
import CartView from '../views/cart/CartView.vue'
import FavoritesView from '../views/favorites/FavoritesView.vue'
import ProfileView from '../views/profile/ProfileView.vue'

// Veterinaria
import VeterinaryView from '../views/veterinary/VeterinaryView.vue'
import AppointmentView from '../views/veterinary/AppointmentView.vue'

// Adopciones
import AdoptionView from '../views/adoption/AdoptionView.vue'
import AdoptionDetailView from '../views/adoption/AdoptionDetailView.vue'
import AdoptionRequestView from '../views/adoption/AdoptionRequestView.vue'

// Autenticación
import RegisterView from '../views/auth/RegisterView.vue'
import LoginView from '../views/auth/LoginView.vue'

// Administración
import AdminDashboardView from '../views/admin/AdminDashboardView.vue'
import AdminLoginView from '../views/admin/AdminLoginView.vue'
import AdminClientsView from '../views/admin/AdminClientsView.vue'
import AdminEmployeesView from '../views/admin/AdminEmployeesView.vue'
import AdminCategoriesView from '../views/admin/AdminCategoriesView.vue'
import AdminProductsView from '../views/admin/AdminProductsView.vue'
import AdminInventoryView from '../views/admin/AdminInventoryView.vue'
import AdminOrdersView from '../views/admin/AdminOrdersView.vue'
import AdminPaymentsView from '../views/admin/AdminPaymentsView.vue'
import AdminVeterinaryView from '../views/admin/AdminVeterinaryView.vue'
import AdminPetsView from '../views/admin/AdminPetsView.vue'

// Stores
import { useAuthStore } from '../stores/auth'
import { useAdminAuthStore } from '../stores/adminAuth'

function rutaAdmin(path, component, titulo) {
    return {
        path,
        name: `admin-${path}`,
        component,
        meta: {
            titulo,
            permiso: path
        }
    }
}

const router = createRouter({

    history: createWebHistory(import.meta.env.BASE_URL),

    scrollBehavior(to, from, savedPosition) {
        return savedPosition || { top: 0 }
    },

    routes: [

        // FRONTEND DEL CLIENTE

        {
            path: '/',
            component: MainLayout,
            children: [
                {
                    path: '',
                    name: 'inicio',
                    component: HomeView
                },
                {
                    path: 'productos',
                    name: 'productos',
                    component: ProductsView
                },
                {
                    path: 'productos/:id',
                    name: 'detalle-producto',
                    component: ProductDetailView
                },
                {
                    path: 'carrito',
                    name: 'carrito',
                    component: CartView
                },
                {
                    path: 'favoritos',
                    name: 'favoritos',
                    component: FavoritesView
                },
                {
                    path: 'perfil',
                    name: 'perfil',
                    component: ProfileView,
                    meta: { requiereAuth: true }
                },
                {
                    path: 'veterinaria',
                    name: 'veterinaria',
                    component: VeterinaryView
                },
                {
                    path: 'veterinaria/agendar',
                    name: 'agendar-cita',
                    component: AppointmentView,
                    meta: { requiereAuth: true }
                },
                {
                    path: 'adopciones',
                    name: 'adopciones',
                    component: AdoptionView
                },
                {
                    path: 'adopciones/:id',
                    name: 'detalle-adopcion',
                    component: AdoptionDetailView
                },
                {
                    path: 'adopciones/:id/solicitar',
                    name: 'solicitar-adopcion',
                    component: AdoptionRequestView,
                    meta: { requiereAuth: true }
                }
            ]
        },

        // AUTENTICACIÓN DEL CLIENTE

        {
            path: '/',
            component: AuthLayout,
            children: [
                {
                    path: 'registro',
                    name: 'registro',
                    component: RegisterView,
                    meta: { soloInvitados: true }
                },
                {
                    path: 'login',
                    name: 'login',
                    component: LoginView,
                    meta: { soloInvitados: true }
                }
            ]
        },

        // LOGIN ADMINISTRATIVO

        {
            path: '/admin/login',
            component: AdminAuthLayout,
            children: [
                {
                    path: '',
                    name: 'admin-login',
                    component: AdminLoginView,
                    meta: {
                        soloInvitadosAdmin: true,
                        titulo: 'Iniciar sesión'
                    }
                }
            ]
        },

        // PANEL ADMINISTRATIVO

        {
            path: '/admin',
            component: AdminLayout,

            meta: {
                requiereAdminAuth: true,
                administrativo: true
            },

            children: [
                {
                    path: '',
                    redirect: { name: 'admin-dashboard' }
                },

                rutaAdmin(
                    'dashboard',
                    AdminDashboardView,
                    'Dashboard'
                ),

                rutaAdmin(
                    'clientes',
                    AdminClientsView,
                    'Gestión de clientes'
                ),

                rutaAdmin(
                    'empleados',
                    AdminEmployeesView,
                    'Gestión de empleados'
                ),

                rutaAdmin(
                    'categorias',
                    AdminCategoriesView,
                    'Gestión de categorías'
                ),

                rutaAdmin(
                    'productos',
                    AdminProductsView,
                    'Gestión de productos'
                ),

                rutaAdmin(
                    'inventario',
                    AdminInventoryView,
                    'Gestión de inventario'
                ),

                rutaAdmin(
                    'pedidos',
                    AdminOrdersView,
                    'Gestión de pedidos'
                ),

                rutaAdmin(
                    'pagos',
                    AdminPaymentsView,
                    'Gestión de pagos'
                ),

                rutaAdmin(
                    'veterinaria',
                    AdminVeterinaryView,
                    'Gestión veterinaria'
                ),

                rutaAdmin(
                    'mascotas',
                    AdminPetsView,
                    'Gestión de mascotas'
                )
            ]
        }
    ]
})

// PROTECCIÓN DE RUTAS

router.beforeEach((to) => {

    const auth = useAuthStore()
    const adminAuth = useAdminAuthStore()

    // Rutas administrativas

    if (to.meta.requiereAdminAuth) {

        if (!adminAuth.autenticado) {
            return { name: 'admin-login' }
        }

        if (
            to.meta.permiso &&
            !adminAuth.tienePermiso(to.meta.permiso)
        ) {
            return { name: 'admin-dashboard' }
        }
    }

    // Login administrativo

    if (
        to.meta.soloInvitadosAdmin &&
        adminAuth.autenticado
    ) {
        return { name: 'admin-dashboard' }
    }

    // Rutas protegidas del cliente

    if (
        to.meta.requiereAuth &&
        !auth.autenticado
    ) {

        if (to.name === 'agendar-cita') {
            return {
                name: 'login',
                query: {
                    cita: '1',
                    ...(typeof to.query.servicio === 'string'
                        ? { servicio: to.query.servicio }
                        : {})
                }
            }
        }

        if (to.name === 'solicitar-adopcion') {
            return {
                name: 'login',
                query: {
                    adopcion: '1',
                    mascota: String(to.params.id)
                }
            }
        }

        return { name: 'login' }
    }

    // Login del cliente

    if (
        to.meta.soloInvitados &&
        auth.autenticado
    ) {
        return { name: 'perfil' }
    }

    return true
})

export default router
