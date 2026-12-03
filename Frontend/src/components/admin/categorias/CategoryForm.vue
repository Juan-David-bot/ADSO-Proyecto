
<script setup>
import { ref } from 'vue'
import { Save, X, AlertCircle } from 'lucide-vue-next'

const props = defineProps({
    categoria: {
        type: Object,
        default: null
    },
    mensajeError: {
        type: String,
        default: ''
    }
})

const emit = defineEmits(['guardar', 'cancelar'])

const formulario = ref({
    nombre: props.categoria?.nombre || '',
    descripcion: props.categoria?.descripcion || ''
})

function guardar() {
    emit('guardar', { ...formulario.value })
}
</script>

<template>

    <form class="formulario" @submit.prevent="guardar">

        <div
            v-if="mensajeError"
            class="error"
            role="alert"
        >
            <AlertCircle :size="20" />
            {{ mensajeError }}
        </div>

        <div class="admin-campo">
            <label for="nombre-categoria">
                Nombre de la categoría *
            </label>

            <input
                id="nombre-categoria"
                v-model.trim="formulario.nombre"
                maxlength="80"
                placeholder="Ej. Alimentación"
                required
            />
        </div>

        <div class="admin-campo">
            <label for="descripcion-categoria">
                Descripción *
            </label>

            <textarea
                id="descripcion-categoria"
                v-model.trim="formulario.descripcion"
                maxlength="500"
                rows="5"
                placeholder="Describe los productos de esta categoría..."
                required
            ></textarea>

            <small>
                {{ formulario.descripcion.length }}/500 caracteres
            </small>
        </div>

        <div class="acciones">

            <button
                type="button"
                class="admin-btn admin-btn-secundario"
                @click="emit('cancelar')"
            >
                <X :size="18" />
                Cancelar
            </button>

            <button
                type="submit"
                class="admin-btn admin-btn-primario"
            >
                <Save :size="18" />

                {{ categoria ? 'Guardar cambios' : 'Registrar categoría' }}
            </button>

        </div>

    </form>

</template>

<style scoped>

.formulario {
    display: flex;
    flex-direction: column;
    gap: 22px;
}

.admin-campo textarea {
    resize: vertical;
}

.admin-campo small {
    color: var(--admin-texto-secundario);
    font-size: 11px;
    text-align: right;
}

.error {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 14px;
    color: #B91C1C;
    background: #FEF2F2;
    border: 1px solid #FECACA;
    border-radius: 8px;
    font-size: 13px;
}

.error svg {
    flex-shrink: 0;
}

.acciones {
    display: flex;
    justify-content: flex-end;
    flex-wrap: wrap;
    gap: 12px;
    padding-top: 18px;
    border-top: 1px solid var(--admin-borde);
}

@media (max-width: 500px) {
    .acciones button {
        flex: 1;
    }
}

</style>
