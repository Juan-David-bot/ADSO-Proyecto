
<script setup>
import { RouterLink } from 'vue-router'
import { UserRound, UserPlus } from 'lucide-vue-next'
import LoginForm from '../../components/auth/LoginForm.vue'
</script>

<template>

    <section class="login">

        <!-- Encabezado -->

        <div class="icono-login">

            <UserRound :size="30" />

        </div>

        <h1>¡Bienvenido de nuevo!</h1>

        <p class="descripcion">
            Inicia sesión para continuar en PetZone.
        </p>

        <!-- Formulario -->

        <LoginForm />

        <!-- Separador -->

        <div class="separador">

            <span></span>

            <p>¿Todavía no tienes una cuenta?</p>

            <span></span>

        </div>

        <!-- Acceso al registro -->

        <RouterLink
            to="/registro"
            class="btn-crear-cuenta"
        >

            <UserPlus :size="20" />

            Crear una cuenta

        </RouterLink>

    </section>

</template>

<style scoped>

.icono-login {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 65px;
    height: 65px;
    margin-bottom: 22px;
    border-radius: 18px;
    background-color: #E8EFF7;
    color: var(--color-primario);
}

.login h1 {
    color: var(--color-primario);
    font-size: clamp(28px, 3vw, 36px);
    font-weight: 800;
    line-height: 1.2;
    margin-bottom: 12px;
}

.descripcion {
    color: var(--color-texto-secundario);
    font-size: 15px;
}

/* Separador */

.separador {
    display: flex;
    align-items: center;
    gap: 12px;
    margin: 30px 0 20px;
}

.separador span {
    flex: 1;
    height: 1px;
    background-color: var(--color-borde);
}

.separador p {
    color: var(--color-texto-secundario);
    font-size: 12px;
    text-align: center;
}

/* Botón de registro */

.btn-crear-cuenta {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    width: 100%;
    padding: 14px;
    border: 1px solid var(--color-primario);
    border-radius: 10px;
    color: var(--color-primario);
    font-size: 14px;
    font-weight: 600;
    transition: var(--transicion);
}

.btn-crear-cuenta:hover {
    background-color: #E8EFF7;
}

</style>
