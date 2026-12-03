<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

import {
    PawPrint,
    Search,
    UserRound,
    Heart,
    ShoppingCart
} from 'lucide-vue-next'

const busqueda = ref('')
const router = useRouter()

// Navegar al inicio de sesión
function irLogin() {
    router.push('/login')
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

            <!-- Logo de PetZone -->
            <div class="logo">

                <PawPrint :size="38" />

                <h1>Pet<span>Zone</span></h1>

            </div>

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

            <!-- Opciones del usuario -->
            <div class="acciones">

                <button class="accion" type="button" @click="irLogin">
                    <UserRound :size="26" />
                    <span>Mi cuenta</span>
                </button>

                <button class="accion" type="button">
                    <Heart :size="26" />
                    <span>Favoritos</span>
                </button>

                <button class="accion" type="button">

                    <div class="carrito-icono">
                        <ShoppingCart :size="26" />
                        <span class="contador">0</span>
                    </div>

                    <span>Carrito</span>

                </button>

            </div>

        </div>

    </header>

</template>

<style scoped>

.header {
    background-color: var(--color-blanco);
    border-bottom: 1px solid var(--color-borde);
    padding: 22px 0;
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
}

.logo h1 {
    color: var(--color-primario);
    font-size: 32px;
    font-weight: 800;
    letter-spacing: -1.5px;
}

.logo h1 span {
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
}

/* Opciones del usuario */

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
}

.accion span {
    font-size: 12px;
    font-weight: 500;
}

.accion:hover {
    color: var(--color-secundario);
}

/* Contador del carrito */

.carrito-icono {
    position: relative;
}

.carrito-icono .contador {
    position: absolute;
    top: -8px;
    right: -10px;
    width: 19px;
    height: 19px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
    background-color: var(--color-secundario);
    color: var(--color-primario);
    font-size: 11px;
    font-weight: 700;
}

/* Diseño responsive */

@media (max-width: 768px) {

    .header-content {
        flex-wrap: wrap;
        gap: 18px;
    }

    .logo h1 {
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

}

</style>
