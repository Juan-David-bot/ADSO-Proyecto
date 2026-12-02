
import { createRouter, createWebHistory } from 'vue-router'

// Layouts
import MainLayout from '../layouts/MainLayout.vue'
import AuthLayout from '../layouts/AuthLayout.vue'

// Vistas
import HomeView from '../views/HomeView.vue'
import RegisterView from '../views/auth/RegisterView.vue'

const router = createRouter({

    history: createWebHistory(import.meta.env.BASE_URL),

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
                }

            ]
        }

    ]

})

export default router
