
import { createRouter, createWebHistory } from 'vue-router'

// Layouts
import MainLayout from '../layouts/MainLayout.vue'
import AuthLayout from '../layouts/AuthLayout.vue'

// Vista principal
import HomeView from '../views/HomeView.vue'

// Vistas de productos
import ProductsView from '../views/products/ProductsView.vue'
import ProductDetailView from '../views/products/ProductDetailView.vue'

// Vista del carrito
import CartView from '../views/cart/CartView.vue'

// Vista de favoritos
import FavoritesView from '../views/favorites/FavoritesView.vue'

// Vista del perfil
import ProfileView from '../views/profile/ProfileView.vue'

// Vistas de autenticación
import RegisterView from '../views/auth/RegisterView.vue'
import LoginView from '../views/auth/LoginView.vue'

// Store de autenticación
import { useAuthStore } from '../stores/auth'

const router = createRouter({

    history: createWebHistory(import.meta.env.BASE_URL),

    // Controlar el desplazamiento
    scrollBehavior(to, from, savedPosition) {

        if (savedPosition) {
            return savedPosition
        }

        return { top: 0 }

    },

    routes: [

        // Páginas de la tienda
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
                }

            ]
        },

        // Páginas de autenticación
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

// Control de navegación
router.beforeEach((to) => {

    const auth = useAuthStore()

    // Evitar entrar al perfil sin sesión

    if (
        to.meta.requiereAuth &&
        !auth.autenticado
    ) {

        return {
            name: 'login'
        }

    }

    // Evitar entrar al login o registro
    // cuando ya existe una sesión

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
