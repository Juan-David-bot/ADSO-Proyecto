
import { createRouter, createWebHistory } from 'vue-router'

// Layouts
import MainLayout from '../layouts/MainLayout.vue'
import AuthLayout from '../layouts/AuthLayout.vue'
import AdminLayout from '../layouts/AdminLayout.vue'

// Vistas principales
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

// Autenticación del cliente
import RegisterView from '../views/auth/RegisterView.vue'
import LoginView from '../views/auth/LoginView.vue'

// Administración
import AdminDashboardView from '../views/admin/AdminDashboardView.vue'

// Store
import { useAuthStore } from '../stores/auth'

const router = createRouter({

    history: createWebHistory(import.meta.env.BASE_URL),

    scrollBehavior(to, from, savedPosition) {

        if (savedPosition) {
            return savedPosition
        }

        return { top: 0 }

    },

    routes: [

        // ==================================
        // FRONTEND DEL CLIENTE
        // ==================================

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
                        requiereAuth: true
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
                        requiereAuth: true
                    }
                }

            ]

        },

        // ==================================
        // AUTENTICACIÓN DEL CLIENTE
        // ==================================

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

        // ==================================
        // PANEL ADMINISTRATIVO
        // ==================================

        {
            path: '/admin',
            component: AdminLayout,

            children: [

                {
                    path: '',
                    redirect: {
                        name: 'admin-dashboard'
                    }
                },

                {
                    path: 'dashboard',
                    name: 'admin-dashboard',
                    component: AdminDashboardView,

                    meta: {
                        titulo: 'Dashboard',
                        administrativo: true
                    }
                }

            ]

        }

    ]

})

// Protección de rutas
router.beforeEach((to) => {

    const auth = useAuthStore()

    // Rutas del cliente que requieren autenticación
    if (to.meta.requiereAuth && !auth.autenticado) {

        // Veterinaria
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

        // Adopciones
        if (to.name === 'solicitar-adopcion') {

            return {

                name: 'login',

                query: {
                    adopcion: '1',
                    mascota: String(to.params.id)
                }

            }

        }

        // Otras rutas protegidas
        return {
            name: 'login'
        }

    }

    // Evitar acceder al Login con sesión activa
    if (to.meta.soloInvitados && auth.autenticado) {

        return {
            name: 'perfil'
        }

    }

    // La autenticación administrativa será
    // incorporada en el siguiente módulo.

    return true

})

export default router
