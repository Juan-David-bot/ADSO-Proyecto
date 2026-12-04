import { createApp } from 'vue'
import { createPinia } from 'pinia'

import './assets/css/global.css'

import App from './App.vue'
import router from './router'

import { useAuthStore } from './stores/auth'

async function iniciarAplicacion() {

    const app = createApp(App)

    const pinia = createPinia()

    app.use(pinia)

    // Recuperar la sesion real antes de cargar las rutas

    const auth = useAuthStore(pinia)

    await auth.recuperarSesion()

    // Cargar las rutas de PetZone

    app.use(router)

    await router.isReady()

    // Mostrar la aplicacion

    app.mount('#app')

}

iniciarAplicacion()