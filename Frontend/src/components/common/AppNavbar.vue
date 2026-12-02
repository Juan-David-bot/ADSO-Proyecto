
<script setup>
import {
    House,
    Dog,
    Cat,
    Package,
    Stethoscope,
    HeartHandshake,
    Tag,
    Menu,
    X
} from 'lucide-vue-next'

import { ref } from 'vue'

const menuAbierto = ref(false)

const opciones = [
    { nombre: 'Inicio', icono: House, ruta: '/' },
    { nombre: 'Perros', icono: Dog, ruta: '/perros' },
    { nombre: 'Gatos', icono: Cat, ruta: '/gatos' },
    { nombre: 'Productos', icono: Package, ruta: '/productos' },
    { nombre: 'Veterinaria', icono: Stethoscope, ruta: '/veterinaria' },
    { nombre: 'Adopciones', icono: HeartHandshake, ruta: '/adopciones' },
    { nombre: 'Ofertas', icono: Tag, ruta: '/ofertas' }
]
</script>

<template>

    <nav class="navbar">

        <div class="contenedor navbar-content">

            <!-- Botón para dispositivos móviles -->
            <button
                class="boton-menu"
                type="button"
                @click="menuAbierto = !menuAbierto"
                :aria-expanded="menuAbierto"
                aria-label="Mostrar u ocultar menú"
            >
                <X v-if="menuAbierto" :size="24" />
                <Menu v-else :size="24" />

                <span>Menú</span>
            </button>

            <!-- Opciones de navegación -->
            <ul
                class="nav-list"
                :class="{ abierto: menuAbierto }"
            >

                <li
                    v-for="opcion in opciones"
                    :key="opcion.ruta"
                >

                    <button
                        type="button"
                        class="nav-link"
                        :class="{ ofertas: opcion.nombre === 'Ofertas' }"
                        @click="menuAbierto = false"
                    >

                        <component
                            :is="opcion.icono"
                            :size="19"
                        />

                        <span>{{ opcion.nombre }}</span>

                    </button>

                </li>

            </ul>

        </div>

    </nav>

</template>

<style scoped>

.navbar {
    background-color: var(--color-blanco);
    border-bottom: 1px solid var(--color-borde);
    box-shadow: 0 3px 8px rgba(0, 0, 0, 0.03);
}

.navbar-content {
    display: flex;
    justify-content: center;
    align-items: center;
}

.nav-list {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 35px;
}

.nav-link {
    position: relative;
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 17px 5px;
    font-size: 14px;
    font-weight: 600;
    color: var(--color-primario);
    background: transparent;
    border: none;
    white-space: nowrap;
    transition: var(--transicion);
}

/* Animación inferior */

.nav-link::after {
    content: '';
    position: absolute;
    bottom: 0;
    left: 0;
    width: 0;
    height: 3px;
    border-radius: 5px;
    background-color: var(--color-secundario);
    transition: width 0.3s ease;
}

.nav-link:hover {
    color: var(--color-secundario);
}

.nav-link:hover::after {
    width: 100%;
}

/* Opción de ofertas */

.ofertas {
    color: #C65F20;
}

/* Botón del menú móvil */

.boton-menu {
    display: none;
    align-items: center;
    gap: 10px;
    padding: 12px 0;
    border: none;
    background: transparent;
    color: var(--color-primario);
    font-size: 15px;
    font-weight: 600;
}

/* Diseño responsive */

@media (max-width: 1050px) {

    .nav-list {
        gap: 18px;
    }

}

@media (max-width: 850px) {

    .navbar-content {
        flex-direction: column;
        align-items: flex-start;
    }

    .boton-menu {
        display: flex;
    }

    .nav-list {
        display: none;
        flex-direction: column;
        align-items: stretch;
        width: 100%;
        gap: 0;
        padding-bottom: 10px;
    }

    .nav-list.abierto {
        display: flex;
    }

    .nav-link {
        width: 100%;
        padding: 14px 10px;
        border-bottom: 1px solid var(--color-borde);
    }

    .nav-link:hover {
        background-color: var(--color-fondo);
    }

}

</style>
