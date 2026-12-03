
<script setup>
import { ref, computed, watch } from 'vue'

import {
    ArrowDownToLine,
    ArrowUpFromLine,
    Package,
    Save,
    AlertCircle
} from 'lucide-vue-next'

import { useCatalogoStore } from '../../../stores/catalogo'

const catalogo = useCatalogoStore()

const props = defineProps({
    idProducto: {
        type: Number,
        default: null
    },
    mensajeError: {
        type: String,
        default: ''
    }
})

const emit = defineEmits(['guardar', 'cancelar'])

const formulario = ref({
    idProducto: props.idProducto ?? '',
    tipo: 'Entrada',
    cantidad: '',
    motivo: '',
    observaciones: ''
})

const producto = computed(() => {
    return catalogo.productos.find(
        item => item.id === Number(formulario.value.idProducto)
    )
})

const motivos = computed(() => {

    if (formulario.value.tipo === 'Entrada') {
        return [
            'Compra a proveedor',
            'Devolución de cliente',
            'Ajuste de inventario'
        ]
    }

    return [
        'Producto dañado',
        'Producto vencido',
        'Devolución a proveedor',
        'Ajuste de inventario'
    ]

})

watch(
    () => formulario.value.tipo,
    () => {
        formulario.value.motivo = ''
    }
)

const stockResultante = computed(() => {

    const cantidad = Number(formulario.value.cantidad)

    if (
        !producto.value ||
        !Number.isSafeInteger(cantidad) ||
        cantidad <= 0
    ) {
        return null
    }

    return formulario.value.tipo === 'Entrada'
        ? producto.value.stock + cantidad
        : producto.value.stock - cantidad

})

function guardar() {
    emit('guardar', { ...formulario.value })
}
</script>

<template>

    <form class="formulario" @submit.prevent="guardar">

        <div
            v-if="mensajeError"
            class="alerta-error"
            role="alert"
        >
            <AlertCircle :size="21" />
            {{ mensajeError }}
        </div>

        <div class="admin-campo">

            <label>Tipo de movimiento</label>

            <div class="tipos-movimiento">

                <button
                    type="button"
                    class="tipo entrada"
                    :class="{ seleccionado: formulario.tipo === 'Entrada' }"
                    :aria-pressed="formulario.tipo === 'Entrada'"
                    @click="formulario.tipo = 'Entrada'"
                >
                    <ArrowDownToLine :size="28" />
                    <strong>Entrada</strong>
                    <small>Aumentar existencias</small>
                </button>

                <button
                    type="button"
                    class="tipo salida"
                    :class="{ seleccionado: formulario.tipo === 'Salida' }"
                    :aria-pressed="formulario.tipo === 'Salida'"
                    @click="formulario.tipo = 'Salida'"
                >
                    <ArrowUpFromLine :size="28" />
                    <strong>Salida</strong>
                    <small>Disminuir existencias</small>
                </button>

            </div>

        </div>

        <div class="admin-campo">

            <label for="movimiento-producto">Producto *</label>

            <select
                id="movimiento-producto"
                v-model="formulario.idProducto"
                required
            >

                <option value="" disabled>
                    Selecciona un producto
                </option>

                <option
                    v-for="item in catalogo.productos"
                    :key="item.id"
                    :value="item.id"
                >
                    {{ item.codigo }} - {{ item.nombre }}
                    ({{ item.stock }} und.)
                </option>

            </select>

        </div>

        <div v-if="producto" class="stock-actual">

            <Package :size="27" />

            <div>
                <span>Stock actual</span>
                <strong>{{ producto.stock }} unidades</strong>
            </div>

        </div>

        <div class="grid-formulario">

            <div class="admin-campo">

                <label for="movimiento-cantidad">Cantidad *</label>

                <input
                    id="movimiento-cantidad"
                    v-model.number="formulario.cantidad"
                    type="number"
                    min="1"
                    step="1"
                    required
                    placeholder="Ej. 10"
                />

            </div>

            <div class="admin-campo">

                <label for="movimiento-motivo">Motivo *</label>

                <select
                    id="movimiento-motivo"
                    v-model="formulario.motivo"
                    required
                >

                    <option value="" disabled>
                        Selecciona el motivo
                    </option>

                    <option
                        v-for="motivo in motivos"
                        :key="motivo"
                        :value="motivo"
                    >
                        {{ motivo }}
                    </option>

                </select>

            </div>

        </div>

        <div class="admin-campo">

            <label for="movimiento-observaciones">
                Observaciones
            </label>

            <textarea
                id="movimiento-observaciones"
                v-model.trim="formulario.observaciones"
                maxlength="500"
                rows="4"
                :required="formulario.motivo === 'Ajuste de inventario'"
                placeholder="Información adicional del movimiento..."
            ></textarea>

        </div>

        <div
            v-if="stockResultante !== null"
            class="resumen"
            :class="{ negativo: stockResultante < 0 }"
        >

            <div>
                <span>Stock después del movimiento</span>
                <strong>{{ stockResultante }} unidades</strong>
            </div>

            <small v-if="stockResultante < 0">
                No hay existencias suficientes.
            </small>

        </div>

        <div class="acciones">

            <button
                type="button"
                class="admin-btn admin-btn-secundario"
                @click="emit('cancelar')"
            >
                Cancelar
            </button>

            <button
                type="submit"
                class="admin-btn admin-btn-primario"
                :disabled="stockResultante !== null && stockResultante < 0"
            >
                <Save :size="18" />
                Registrar movimiento
            </button>

        </div>

    </form>

</template>

<style scoped>

.formulario {
    display: flex;
    flex-direction: column;
    gap: 21px;
}

.tipos-movimiento,
.grid-formulario {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 15px;
}

.tipo {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 10px;
    padding: 20px 12px;
    background: white;
    border: 2px solid var(--admin-borde);
    border-radius: 10px;
    cursor: pointer;
}

.tipo.entrada {
    color: #21865C;
}

.tipo.salida {
    color: #DC2626;
}

.entrada.seleccionado {
    background: #E8F7EF;
    border-color: #21865C;
}

.salida.seleccionado {
    background: #FDECEC;
    border-color: #DC2626;
}

.tipo strong {
    font-size: 14px;
}

.tipo small {
    font-size: 11px;
}

.stock-actual {
    display: flex;
    align-items: center;
    gap: 15px;
    padding: 17px;
    background: #E8EFF7;
    color: var(--admin-primario);
    border-radius: 9px;
}

.stock-actual div,
.resumen div {
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.stock-actual span,
.resumen span {
    font-size: 12px;
}

.stock-actual strong,
.resumen strong {
    font-size: 21px;
}

.resumen {
    display: flex;
    flex-direction: column;
    gap: 12px;
    padding: 18px;
    background: #E8F7EF;
    color: #21865C;
    border-radius: 9px;
}

.resumen.negativo,
.alerta-error {
    background: #FDECEC;
    color: #B91C1C;
}

.alerta-error {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    padding: 15px;
    border-radius: 9px;
    font-size: 13px;
    line-height: 1.7;
}

.alerta-error svg {
    flex-shrink: 0;
}

textarea {
    resize: vertical;
}

.acciones {
    display: flex;
    flex-wrap: wrap;
    justify-content: flex-end;
    gap: 12px;
    padding-top: 20px;
    border-top: 1px solid var(--admin-borde);
}

@media (max-width: 550px) {
    .grid-formulario {
        grid-template-columns: 1fr;
    }

    .acciones button {
        flex: 1;
    }
}

</style>
