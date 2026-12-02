
<script setup>
import { RouterLink } from 'vue-router'
import RegisterForm from '../../components/auth/RegisterForm.vue'
</script>

<template>

    <section class="registro">

        <h1>Crea tu cuenta</h1>

        <p class="descripcion">
            Bienvenido a la familia PetZone.
            Completa tus datos para comenzar.
        </p>

        <RegisterForm />

        <p class="iniciar-sesion">

            ¿Ya tienes una cuenta?

            <RouterLink to="/login">
                Inicia sesión
            </RouterLink>

        </p>

    </section>

</template>

<style scoped>

.registro h1 {
    color: var(--color-primario);
    font-size: 36px;
    font-weight: 800;
    margin-bottom: 10px;
}

.descripcion {
    color: var(--color-texto-secundario);
    font-size: 15px;
}

.iniciar-sesion {
    margin-top: 25px;
    text-align: center;
    color: var(--color-texto-secundario);
    font-size: 14px;
}

.iniciar-sesion a {
    color: var(--color-primario);
    font-weight: 700;
    transition: var(--transicion);
}

.iniciar-sesion a:hover {
    color: var(--color-secundario);
    text-decoration: underline;
}

</style>
