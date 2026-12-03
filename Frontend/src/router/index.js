
import { createRouter, createWebHistory } from 'vue-router'

// Layouts
import MainLayout from '../layouts/MainLayout.vue'
import AuthLayout from '../layouts/AuthLayout.vue'

// Vistas principales
import HomeView from '../views/HomeView.vue'
import ProductsView from '../views/products/ProductsView.vue'
import ProductDetailView from '../views/products/ProductDetailView.vue'
import CartView from '../views/cart/CartView.vue'
import FavoritesView from '../views/favorites/FavoritesView.vue'
import ProfileView from '../views/profile/ProfileView.vue'

// Vistas de veterinaria
import VeterinaryView from '../views/veterinary/VeterinaryView.vue'
import AppointmentView from '../views/veterinary/AppointmentView.vue'

// Vistas de autenticación
import RegisterView from '../views/auth/RegisterView.vue'
import LoginView from '../views/auth/LoginView.vue'

// Store de autenticación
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
                }

            ]

        },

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

        }

    ]

})

// Protección de rutas
router.beforeEach((to) => {

    const auth = useAuthStore()

    // Rutas que requieren sesión
    if (to.meta.requiereAuth && !auth.autenticado) {

        // Conservar el servicio elegido al iniciar sesión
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

        return {
            name: 'login'
        }

    }

    // Evitar entrar al login con sesión activa
    if (to.meta.soloInvitados && auth.autenticado) {

        return {
            name: 'perfil'
        }

    }

    return true

})

export default router
