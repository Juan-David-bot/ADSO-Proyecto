
import { createRouter, createWebHistory } from 'vue-router'

// Layouts
import MainLayout from '../layouts/MainLayout.vue'
import AuthLayout from '../layouts/AuthLayout.vue'

// Vistas principales
import HomeView from '../views/HomeView.vue'

// Vistas de productos
import ProductsView from '../views/products/ProductsView.vue'
import ProductDetailView from '../views/products/ProductDetailView.vue'

// Vista del carrito
import CartView from '../views/cart/CartView.vue'

// Vistas de autenticación
import RegisterView from '../views/auth/RegisterView.vue'
import LoginView from '../views/auth/LoginView.vue'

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
                    component: RegisterView
                },

                {
                    path: 'login',
                    name: 'login',
                    component: LoginView
                }

            ]
        }

    ]

})

export default router
