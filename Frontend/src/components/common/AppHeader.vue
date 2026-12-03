
<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

import {
    PawPrint,
    Search,
    UserRound,
    UserRoundCheck,
    Heart,
    ShoppingCart
} from 'lucide-vue-next'

import { useCarritoStore } from '../../stores/carrito'
import { useFavoritosStore } from '../../stores/favoritos'
import { useAuthStore } from '../../stores/auth'

// Configuración del Router
const router = useRouter()

// Stores de Pinia
const carrito = useCarritoStore()
const favoritos = useFavoritosStore()
const auth = useAuthStore()

// Buscador
const busqueda = ref('')

// Ir a la página principal
function irInicio() {

    router.push('/')

}

// Ir a la cuenta del usuario
function irMiCuenta() {

    if (auth.autenticado) {

        router.push('/perfil')

    } else {

        router.push('/login')

    }

}

// Ir a favoritos
function irFavoritos() {

    router.push('/favoritos')

}

// Ir al carrito
function irCarrito() {

    router.push('/carrito')

}

// Buscar productos
function buscarProductos() {

    const texto = busqueda.value.trim()

    router.push({
        path: '/productos',
        query: texto ? { buscar: texto } : {}
    })

}
</script>

<template>

    <header class="header">

        <div class="contenedor header-content">

            <!-- Logo -->

            <button
                class="logo"
                type="button"
                aria-label="Ir a la página principal"
                @click="irInicio"
            >

                <PawPrint :size="38" />

                <span class="nombre-logo">
                    Pet<span>Zone</span>
                </span>

            </button>

            <!-- Buscador -->

            <form
                class="buscador"
                @submit.prevent="buscarProductos"
            >

                <input
                    type="text"
                    placeholder="¿Qué necesita tu mascota?"
                    v-model="busqueda"
                    aria-label="Buscar productos"
                >

                <button
                    type="submit"
                    aria-label="Buscar"
                >

                    <Search :size="22" />

                </button>

            </form>

            <!-- Acciones -->

            <div class="acciones">

                <!-- Mi cuenta -->

                <button
                    class="accion accion-cuenta"
                    type="button"
                    :aria-label="auth.autenticado
                        ? 'Ir a mi perfil'
                        : 'Iniciar sesión'"
                    @click="irMiCuenta"
                >

                    <UserRoundCheck
                        v-if="auth.autenticado"
                        :size="26"
                        class="usuario-activo"
                    />

                    <UserRound
                        v-else
                        :size="26"
                    />

                    <span class="nombre-cuenta">

                        {{ auth.autenticado
                            ? 'Hola, ' + auth.usuario.nombre
                            : 'Mi cuenta' }}

                    </span>

                </button>

                <!-- Favoritos -->

                <button
                    class="accion accion-favoritos"
                    type="button"
                    :aria-label="'Favoritos, ' +
                        favoritos.totalFavoritos + ' productos'"
                    @click="irFavoritos"
                >

                    <div class="favoritos-icono">

                        <Heart
                            :size="26"
                            :class="{
                                'corazon-activo':
                                    favoritos.totalFavoritos > 0
                            }"
                        />

                        <Transition
                            name="contador"
                            mode="out-in"
                        >

                            <span
                                v-if="favoritos.totalFavoritos > 0"
                                :key="favoritos.totalFavoritos"
                                class="contador contador-favoritos"
                            >

                                {{ favoritos.totalFavoritos > 99
                                    ? '99+'
                                    : favoritos.totalFavoritos }}

                            </span>

                        </Transition>

                    </div>

                    <span>Favoritos</span>

                </button>

                <!-- Carrito -->

                <button
                    class="accion"
                    type="button"
                    :aria-label="'Carrito de compras, ' +
                        carrito.totalProductos + ' unidades'"
                    @click="irCarrito"
                >

                    <div class="carrito-icono">

                        <ShoppingCart :size="26" />

                        <Transition
                            name="contador"
                            mode="out-in"
                        >

                            <span
                                :key="carrito.totalProductos"
                                class="contador contador-carrito"
                            >

                                {{ carrito.totalProductos > 99
                                    ? '99+'
                                    : carrito.totalProductos }}

                            </span>

                        </Transition>

                    </div>

                    <span>Carrito</span>

                </button>

            </div>

        </div>

    </header>

</template>

<style scoped>

/* Encabezado flotante */

.header {
    position: sticky;
    top: 0;
    z-index: 1000;
    background-color: var(--color-blanco);
    border-bottom: 1px solid var(--color-borde);
    padding: 22px 0;
    box-shadow: 0 4px 15px rgba(0, 0, 0, 0.06);
}

.header-content {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 35px;
}

/* Logo */

.logo {
    display: flex;
    align-items: center;
    gap: 8px;
    color: var(--color-secundario);
    background: transparent;
    border: none;
    cursor: pointer;
    padding: 0;
}

.nombre-logo {
    color: var(--color-primario);
    font-size: 32px;
    font-weight: 800;
    letter-spacing: -1.5px;
}

.nombre-logo span {
    color: var(--color-secundario);
}

/* Buscador */

.buscador {
    display: flex;
    align-items: center;
    flex: 1;
    max-width: 600px;
    background-color: var(--color-fondo);
    border: 1px solid var(--color-borde);
    border-radius: 30px;
    overflow: hidden;
    transition: var(--transicion);
}

.buscador:focus-within {
    border-color: var(--color-primario);
}

.buscador input {
    width: 100%;
    min-width: 0;
    padding: 14px 20px;
    border: none;
    outline: none;
    background: transparent;
    font-size: 14px;
    color: var(--color-texto);
}

.buscador button {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 14px 20px;
    border: none;
    background: transparent;
    color: var(--color-primario);
    cursor: pointer;
    transition: var(--transicion);
}

.buscador button:hover {
    color: var(--color-secundario);
}

/* Acciones */

.acciones {
    display: flex;
    align-items: center;
    gap: 25px;
}

.accion {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 5px;
    border: none;
    background: transparent;
    color: var(--color-primario);
    transition: var(--transicion);
    white-space: nowrap;
    cursor: pointer;
}

.accion span {
    font-size: 12px;
    font-weight: 500;
}

.accion:hover {
    color: var(--color-secundario);
}

/* Cuenta del usuario */

.usuario-activo {
    color: #26966A;
}

.nombre-cuenta {
    display: block;
    max-width: 115px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

/* Iconos con contador */

.carrito-icono,
.favoritos-icono {
    position: relative;
    display: flex;
    align-items: center;
    justify-content: center;
}

/* Favoritos */

.accion-favoritos:hover {
    color: #E53935;
}

.corazon-activo {
    color: #E53935;
}

/* Contadores */

.accion .contador {
    position: absolute;
    top: -8px;
    right: -10px;
    min-width: 19px;
    height: 19px;
    padding: 0 4px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 20px;
    font-size: 11px;
    font-weight: 700;
}

.contador-carrito {
    background-color: var(--color-secundario);
    color: var(--color-primario);
}

.contador-favoritos {
    background-color: #E53935;
    color: white;
}

/* Animaciones */

.contador-enter-active,
.contador-leave-active {
    transition: all 0.15s ease;
}

.contador-enter-from {
    opacity: 0;
    transform: scale(0.5);
}

.contador-leave-to {
    opacity: 0;
    transform: scale(1.3);
}

/* Accesibilidad */

.logo:focus-visible,
.accion:focus-visible {
    outline: 2px solid var(--color-primario);
    outline-offset: 5px;
    border-radius: 5px;
}

/* Diseño responsive */

@media (max-width: 768px) {

    .header-content {
        flex-wrap: wrap;
        gap: 18px;
    }

    .nombre-logo {
        font-size: 25px;
    }

    .buscador {
        order: 3;
        flex-basis: 100%;
        max-width: none;
    }

    .acciones {
        gap: 15px;
    }

}

@media (max-width: 480px) {

    .header-content {
        justify-content: center;
    }

    .acciones {
        width: 100%;
        justify-content: center;
    }

    .nombre-cuenta {
        max-width: 90px;
    }

}

</style>
