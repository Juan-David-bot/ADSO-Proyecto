
<script setup>
import { RouterView } from 'vue-router'
import TopBar from '../components/common/TopBar.vue'
import AppHeader from '../components/common/AppHeader.vue'
import AppNavbar from '../components/common/AppNavbar.vue'
import AppFooter from '../components/common/AppFooter.vue'
</script>

<template>

    <div class="main-layout">

        <TopBar />

        <AppHeader />

        <AppNavbar />

        <main class="contenido-principal">

            <RouterView />

        </main>

        <AppFooter />

    </div>

</template>

<style scoped>

.main-layout {
    min-height: 100vh;
    display: flex;
    flex-direction: column;
}

.contenido-principal {
    flex: 1;
}

</style>
