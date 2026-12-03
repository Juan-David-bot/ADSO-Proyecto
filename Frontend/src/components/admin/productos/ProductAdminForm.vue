
<script setup>
import { ref, computed } from 'vue'

import {
    Save,
    X,
    ImagePlus,
    Package,
    AlertCircle
} from 'lucide-vue-next'

import { useCatalogoStore } from '../../../stores/catalogo'

const catalogo = useCatalogoStore()

const props = defineProps({
    producto: {
        type: Object,
        default: null
    },
    errores: {
        type: Object,
        default: () => ({})
    },
    mensajeError: {
        type: String,
        default: ''
    }
})

const emit = defineEmits(['guardar', 'cancelar'])

const errorImagen = ref('')
const cargandoImagen = ref(false)

const formulario = ref({
    codigo: props.producto?.codigo || '',
    nombre: props.producto?.nombre || '',
    marca: props.producto?.marca || '',
    idCategoria: props.producto?.idCategoria || '',
    especie: props.producto?.especie || '',
    descripcion: props.producto?.descripcion || '',
    precio: props.producto?.precio ?? '',
    costo: props.producto?.costo ?? '',
    stock: props.producto?.stock ?? 0,
    stockMinimo: props.producto?.stockMinimo ?? 5,
    imagen: props.producto?.imagen || ''
})

const margen = computed(() => {

    const precio = Number(formulario.value.precio)
    const costo = Number(formulario.value.costo)

    if (
        formulario.value.costo === '' ||
        formulario.value.precio === '' ||
        precio <= 0 ||
        costo < 0 ||
        !Number.isFinite(precio) ||
        !Number.isFinite(costo)
    ) {
        return null
    }

    return ((precio - costo) / precio * 100).toFixed(1)

})

function seleccionarImagen(evento) {

    const archivo = evento.target.files?.[0]

    errorImagen.value = ''

    if (!archivo) {
        return
    }

    if (!['image/jpeg', 'image/png', 'image/webp'].includes(archivo.type)) {
        errorImagen.value = 'Selecciona una imagen JPG, PNG o WEBP.'
        evento.target.value = ''
        return
    }

    if (archivo.size > 2 * 1024 * 1024) {
        errorImagen.value = 'La imagen no puede superar los 2 MB.'
        evento.target.value = ''
        return
    }

    cargandoImagen.value = true

    const lector = new FileReader()

    lector.onload = () => {
        formulario.value.imagen = lector.result
        cargandoImagen.value = false
    }

    lector.onerror = () => {
        errorImagen.value = 'No se pudo cargar la imagen.'
        cargandoImagen.value = false
    }

    lector.readAsDataURL(archivo)

    evento.target.value = ''
}

function eliminarImagen() {
    formulario.value.imagen = ''
    errorImagen.value = ''
}

function guardar() {

    if (!cargandoImagen.value) {
        emit('guardar', { ...formulario.value })
    }

}
</script>

<template>

    <form
        class="formulario"
        novalidate
        @submit.prevent="guardar"
    >

        <div
            v-if="mensajeError"
            class="alerta-error"
            role="alert"
        >
            <AlertCircle :size="20" />
            {{ mensajeError }}
        </div>

        <section class="seccion">

            <h3>Información del producto</h3>

            <div class="grid-formulario">

                <div class="admin-campo">
                    <label for="codigo-producto">Código *</label>
                    <input
                        id="codigo-producto"
                        v-model.trim="formulario.codigo"
                        maxlength="30"
                        placeholder="PZ-006"
                    />
                    <small class="error">{{ errores.codigo }}</small>
                </div>

                <div class="admin-campo">
                    <label for="nombre-producto">Nombre *</label>
                    <input
                        id="nombre-producto"
                        v-model.trim="formulario.nombre"
                        maxlength="120"
                        placeholder="Nombre del producto"
                    />
                    <small class="error">{{ errores.nombre }}</small>
                </div>

                <div class="admin-campo">
                    <label for="marca-producto">Marca *</label>
                    <input
                        id="marca-producto"
                        v-model.trim="formulario.marca"
                        maxlength="80"
                        placeholder="Marca del producto"
                    />
                    <small class="error">{{ errores.marca }}</small>
                </div>

                <div class="admin-campo">
                    <label for="categoria-producto">Categoría *</label>
                    <select
                        id="categoria-producto"
                        v-model="formulario.idCategoria"
                    >
                        <option value="" disabled>
                            Selecciona una categoría
                        </option>

                        <option
                            v-for="categoria in catalogo.categoriasActivas"
                            :key="categoria.id"
                            :value="categoria.id"
                        >
                            {{ categoria.nombre }}
                        </option>
                    </select>

                    <small class="error">
                        {{ errores.idCategoria }}
                    </small>
                </div>

                <div class="admin-campo campo-completo">
                    <label for="especie-producto">
                        Especie *
                    </label>

                    <select
                        id="especie-producto"
                        v-model="formulario.especie"
                    >
                        <option value="" disabled>Selecciona una especie</option>
                        <option value="Perro">Perros</option>
                        <option value="Gato">Gatos</option>
                        <option value="Otros">Otras mascotas</option>
                        <option value="Todas">Todas las mascotas</option>
                    </select>

                    <small class="error">{{ errores.especie }}</small>
                </div>

                <div class="admin-campo campo-completo">
                    <label for="descripcion-producto">
                        Descripción *
                    </label>

                    <textarea
                        id="descripcion-producto"
                        v-model.trim="formulario.descripcion"
                        maxlength="1000"
                        rows="4"
                        placeholder="Describe las características del producto..."
                    ></textarea>

                    <small class="error">
                        {{ errores.descripcion }}
                    </small>
                </div>

            </div>

        </section>

        <section class="seccion">

            <h3>Precios y existencias</h3>

            <div class="grid-formulario">

                <div class="admin-campo">
                    <label for="costo-producto">
                        Costo de adquisición (COP) *
                    </label>

                    <input
                        id="costo-producto"
                        v-model.number="formulario.costo"
                        type="number"
                        min="0"
                        step="1"
                        placeholder="30000"
                    />

                    <small class="error">{{ errores.costo }}</small>
                </div>

                <div class="admin-campo">
                    <label for="precio-producto">
                        Precio de venta (COP) *
                    </label>

                    <input
                        id="precio-producto"
                        v-model.number="formulario.precio"
                        type="number"
                        min="1"
                        step="1"
                        placeholder="45000"
                    />

                    <small class="error">{{ errores.precio }}</small>
                </div>

                <div class="admin-campo">

                    <label for="stock-producto">
                        {{ producto ? 'Stock actual' : 'Stock inicial *' }}
                    </label>

                    <input
                        id="stock-producto"
                        v-model.number="formulario.stock"
                        type="number"
                        min="0"
                        step="1"
                        :disabled="Boolean(producto)"
                    />

                    <small class="error">{{ errores.stock }}</small>

                    <small v-if="producto" class="ayuda">
                        Las existencias se modifican desde Inventario.
                    </small>

                </div>

                <div class="admin-campo">
                    <label for="stock-minimo">
                        Stock mínimo *
                    </label>

                    <input
                        id="stock-minimo"
                        v-model.number="formulario.stockMinimo"
                        type="number"
                        min="0"
                        step="1"
                    />

                    <small class="error">
                        {{ errores.stockMinimo }}
                    </small>
                </div>

            </div>

            <div
                v-if="margen !== null"
                class="margen"
                :class="{ negativo: Number(margen) < 0 }"
            >
                <span>Margen bruto estimado sobre la venta</span>
                <strong>{{ margen }}%</strong>
            </div>

        </section>

        <section class="seccion">

            <h3>Imagen del producto</h3>

            <div class="imagen-contenedor">

                <div class="vista-previa">

                    <img
                        v-if="formulario.imagen"
                        :src="formulario.imagen"
                        alt="Vista previa del producto"
                    />

                    <Package
                        v-else
                        :size="55"
                        :stroke-width="1.3"
                    />

                </div>

                <div class="opciones-imagen">

                    <label
                        for="imagen-producto"
                        class="admin-btn admin-btn-secundario"
                    >
                        <ImagePlus :size="19" />
                        Seleccionar imagen
                    </label>

                    <input
                        id="imagen-producto"
                        type="file"
                        accept="image/jpeg,image/png,image/webp"
                        :disabled="cargandoImagen"
                        @change="seleccionarImagen"
                    />

                    <button
                        v-if="formulario.imagen"
                        type="button"
                        class="admin-btn admin-btn-peligro"
                        @click="eliminarImagen"
                    >
                        <X :size="17" />
                        Quitar imagen
                    </button>

                    <p class="ayuda">
                        JPG, PNG o WEBP. Máximo 2 MB.
                        La imagen no se sube a ningún servidor.
                    </p>

                    <small v-if="errorImagen" class="error" role="alert">
                        {{ errorImagen }}
                    </small>

                </div>

            </div>

        </section>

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
                :disabled="cargandoImagen"
            >
                <Save :size="18" />

                {{ producto
                    ? 'Guardar cambios'
                    : 'Registrar producto' }}
            </button>

        </div>

    </form>

</template>

<style scoped>

.formulario {
    display: flex;
    flex-direction: column;
    gap: 26px;
}

.seccion h3 {
    margin-bottom: 20px;
    padding-bottom: 12px;
    border-bottom: 1px solid var(--admin-borde);
    font-size: 16px;
}

.grid-formulario {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 18px;
}

.campo-completo {
    grid-column: 1 / -1;
}

textarea {
    resize: vertical;
}

.error {
    color: var(--admin-error);
    font-size: 11px;
    line-height: 1.6;
}

.error:empty {
    display: none;
}

.ayuda {
    color: var(--admin-texto-secundario);
    font-size: 11px;
    line-height: 1.7;
}

.alerta-error {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 15px;
    background: #FEF2F2;
    color: #B91C1C;
    border: 1px solid #FECACA;
    border-radius: 9px;
    font-size: 13px;
}

.alerta-error svg {
    flex-shrink: 0;
}

.margen {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 15px;
    padding: 16px;
    margin-top: 18px;
    background: #E8F7EF;
    color: #21865C;
    border-radius: 9px;
    font-size: 12px;
}

.margen.negativo {
    background: #FEF2F2;
    color: #B91C1C;
}

.margen strong {
    font-size: 20px;
}

.imagen-contenedor {
    display: flex;
    align-items: center;
    gap: 22px;
}

.vista-previa {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 145px;
    height: 145px;
    flex-shrink: 0;
    background: #F1F5F9;
    color: #94A3B8;
    border: 1px dashed #CBD5E1;
    border-radius: 12px;
    overflow: hidden;
}

.vista-previa img {
    width: 100%;
    height: 100%;
    object-fit: contain;
}

.opciones-imagen {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
    min-width: 0;
}

.opciones-imagen input {
    position: absolute;
    width: 1px;
    height: 1px;
    opacity: 0;
}

.opciones-imagen:focus-within label {
    outline: 2px solid var(--admin-primario);
    outline-offset: 3px;
}

.opciones-imagen label {
    cursor: pointer;
}

.acciones {
    display: flex;
    justify-content: flex-end;
    flex-wrap: wrap;
    gap: 12px;
    padding-top: 20px;
    border-top: 1px solid var(--admin-borde);
}

@media (max-width: 600px) {

    .grid-formulario {
        grid-template-columns: 1fr;
    }

    .imagen-contenedor {
        flex-direction: column;
        align-items: flex-start;
    }

    .acciones button {
        flex: 1;
    }

}

</style>
