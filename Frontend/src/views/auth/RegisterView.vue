
<script setup>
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
            <span>Inicia sesión</span>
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

.iniciar-sesion span {
    color: var(--color-primario);
    font-weight: 700;
}

</style>
