import {
    createRouter,
    createWebHistory
} from 'vue-router'

// LAYOUTS

import MainLayout from '../layouts/MainLayout.vue'
import AuthLayout from '../layouts/AuthLayout.vue'
import AdminLayout from '../layouts/AdminLayout.vue'
import AdminAuthLayout from '../layouts/AdminAuthLayout.vue'

// TIENDA

import HomeView from '../views/HomeView.vue'

import ProductsView from '../views/products/ProductsView.vue'

import ProductDetailView from '../views/products/ProductDetailView.vue'

import CartView from '../views/cart/CartView.vue'

import FavoritesView from '../views/favorites/FavoritesView.vue'

import ProfileView from '../views/profile/ProfileView.vue'

// VETERINARIA

import VeterinaryView from '../views/veterinary/VeterinaryView.vue'

import AppointmentView from '../views/veterinary/AppointmentView.vue'

// ADOPCIONES

import AdoptionView from '../views/adoption/AdoptionView.vue'

import AdoptionDetailView from '../views/adoption/AdoptionDetailView.vue'

import AdoptionRequestView from '../views/adoption/AdoptionRequestView.vue'

// AUTENTICACION

import RegisterView from '../views/auth/RegisterView.vue'

import LoginView from '../views/auth/LoginView.vue'

// ADMINISTRACION

import AdminDashboardView from '../views/admin/AdminDashboardView.vue'

import AdminLoginView from '../views/admin/AdminLoginView.vue'

import AdminClientsView from '../views/admin/AdminClientsView.vue'

import AdminEmployeesView from '../views/admin/AdminEmployeesView.vue'

// STORES

import { useAuthStore } from '../stores/auth'

import { useAdminAuthStore } from '../stores/adminAuth'

// FUNCION PARA RUTAS ADMINISTRATIVAS

function rutaAdmin(
    path,
    component,
    titulo
) {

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

    history: createWebHistory(
        import.meta.env.BASE_URL
    ),

    scrollBehavior(
        to,
        from,
        savedPosition
    ) {

        return savedPosition || {
            top: 0
        }

    },

    routes: [

        // TIENDA VIRTUAL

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

                    component: CartView,

                    meta: {
                        pendiente: true
                    }

                },

                {

                    path: 'favoritos',

                    name: 'favoritos',

                    component: FavoritesView,

                    meta: {
                        pendiente: true
                    }

                },

                {

                    path: 'perfil',

                    name: 'perfil',

                    component: ProfileView,

                    meta: {
                        requiereAuth: true
                    }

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

                    meta: {

                        requiereAuth: true,

                        pendiente: true

                    }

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

                    meta: {

                        requiereAuth: true,

                        pendiente: true

                    }

                }

            ]

        },

        // AUTENTICACION DEL CLIENTE

        {

            path: '/',

            component: AuthLayout,

            children: [

                {

                    path: 'registro',

                    name: 'registro',

                    component: RegisterView,

                    meta: {
                        soloInvitados: true
                    }

                },

                {

                    path: 'login',

                    name: 'login',

                    component: LoginView,

                    meta: {
                        soloInvitados: true
                    }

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

                    redirect: {
                        name: 'admin-dashboard'
                    }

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

                {

                    path: ':pathMatch(.*)*',

                    redirect: {
                        name: 'admin-dashboard'
                    }

                }

            ]

        },

        // RUTAS NO ENCONTRADAS

        {

            path: '/:pathMatch(.*)*',

            redirect: {
                name: 'inicio'
            }

        }

    ]

})

// SEGURIDAD DE RUTAS

router.beforeEach(async to => {

    const auth = useAuthStore()

    const adminAuth = useAdminAuthStore()

    // RECUPERAR SESION

    if (!auth.sesionVerificada) {

        await auth.recuperarSesion()

    }

    // FUNCIONES NO DISPONIBLES

    if (to.meta.pendiente) {

        window.alert(
            'Esta funcionalidad estará disponible en una próxima versión.'
        )

        return {
            name: 'inicio'
        }

    }

    // RUTAS ADMINISTRATIVAS

    if (to.meta.requiereAdminAuth) {

        if (!adminAuth.autenticado) {

            return {
                name: 'admin-login'
            }

        }

        if (
            to.meta.permiso &&
            !adminAuth.tienePermiso(to.meta.permiso)
        ) {

            return {
                name: 'admin-dashboard'
            }

        }

    }

    // LOGIN ADMINISTRATIVO

    if (
        to.meta.soloInvitadosAdmin &&
        adminAuth.autenticado
    ) {

        return {
            name: 'admin-dashboard'
        }

    }

    // RUTAS DEL CLIENTE

    if (
        to.meta.requiereAuth &&
        !auth.autenticado
    ) {

        return {
            name: 'login'
        }

    }

    // USUARIO YA AUTENTICADO

    if (
        to.meta.soloInvitados &&
        auth.autenticado
    ) {

        return {
            name: 'perfil'
        }

    }

    return true

})

export default router