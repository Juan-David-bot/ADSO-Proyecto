
<script setup>
import { Truck } from 'lucide-vue-next'
</script>

<template>
    <div class="top-bar">
        <div class="contenedor top-bar-content">

            <Truck :size="18" />

            <p>
                Todo lo que tu mascota necesita, en un solo lugar.
            </p>

        </div>
    </div>
</template>

<style scoped>
.top-bar {
    background-color: var(--color-primario);
    color: var(--color-blanco);
    padding: 9px 0;
}

.top-bar-content {
    display: flex;
    justify-content: center;
    align-items: center;
    gap: 10px;
}

.top-bar p {
    font-size: 13px;
    font-weight: 500;
}
</style>
