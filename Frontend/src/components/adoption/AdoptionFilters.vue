
<script setup>
import {
    Search,
    PawPrint,
    Dog,
    Cat,
    SlidersHorizontal,
    RotateCcw
} from 'lucide-vue-next'

const props = defineProps({
    modelValue: {
        type: Object,
        required: true
    },
    cantidad: {
        type: Number,
        default: 0
    }
})

const emit = defineEmits(['update:modelValue'])

const especies = [
    {
        valor: 'Todas',
        nombre: 'Todas las mascotas',
        icono: PawPrint
    },
    {
        valor: 'Perro',
        nombre: 'Perros',
        icono: Dog
    },
    {
        valor: 'Gato',
        nombre: 'Gatos',
        icono: Cat
    }
]

const edades = [
    { valor: 'Todas', nombre: 'Todas las edades' },
    { valor: 'Cachorro', nombre: 'Menos de 1 año' },
    { valor: 'Adulto', nombre: 'De 1 a menos de 7 años' },
    { valor: 'Mayor', nombre: '7 años o más' }
]

const sexos = ['Todos', 'Macho', 'Hembra']

const tamanos = [
    'Todos',
    'Pequeño',
    'Mediano',
    'Grande'
]

// Actualizar un filtro
function actualizarFiltro(campo, valor) {
    emit('update:modelValue', {
        ...props.modelValue,
        [campo]: valor
    })
}

// Restablecer filtros
function limpiarFiltros() {
    emit('update:modelValue', {
        busqueda: '',
        especie: 'Todas',
        edad: 'Todas',
        sexo: 'Todos',
        tamano: 'Todos'
    })
}
</script>

<template>
    <section class="filtros-adopcion">

        <!-- Encabezado -->

        <div class="encabezado-filtros">

            <div class="icono-encabezado">
                <SlidersHorizontal :size="23" />
            </div>

            <div>
                <h3>Encuentra a tu nuevo amigo</h3>

                <p>
                    Filtra las mascotas según tus preferencias.
                </p>
            </div>

        </div>

        <!-- Buscador -->

        <div class="buscador">

            <Search :size="21" />

            <input
                type="search"
                aria-label="Buscar mascota por nombre"
                placeholder="Busca por el nombre de una mascota..."
                :value="modelValue.busqueda"
                @input="actualizarFiltro(
                    'busqueda',
                    $event.target.value
                )"
            >

        </div>

        <!-- Filtro de especie -->

        <div class="lista-especies">

            <button
                v-for="especie in especies"
                :key="especie.valor"
                type="button"
                class="btn-especie"
                :class="{
                    activa:
                        modelValue.especie === especie.valor
                }"
                :aria-pressed="
                    modelValue.especie === especie.valor
                "
                @click="actualizarFiltro(
                    'especie',
                    especie.valor
                )"
            >

                <component
                    :is="especie.icono"
                    :size="25"
                />

                <span>{{ especie.nombre }}</span>

            </button>

        </div>

        <!-- Filtros adicionales -->

        <div class="grid-filtros">

            <div class="campo">

                <label for="filtro-edad">
                    Edad
                </label>

                <select
                    id="filtro-edad"
                    :value="modelValue.edad"
                    @change="actualizarFiltro(
                        'edad',
                        $event.target.value
                    )"
                >

                    <option
                        v-for="edad in edades"
                        :key="edad.valor"
                        :value="edad.valor"
                    >
                        {{ edad.nombre }}
                    </option>

                </select>

            </div>

            <div class="campo">

                <label for="filtro-sexo">
                    Sexo
                </label>

                <select
                    id="filtro-sexo"
                    :value="modelValue.sexo"
                    @change="actualizarFiltro(
                        'sexo',
                        $event.target.value
                    )"
                >

                    <option
                        v-for="sexo in sexos"
                        :key="sexo"
                        :value="sexo"
                    >
                        {{ sexo }}
                    </option>

                </select>

            </div>

            <div class="campo">

                <label for="filtro-tamano">
                    Tamaño
                </label>

                <select
                    id="filtro-tamano"
                    :value="modelValue.tamano"
                    @change="actualizarFiltro(
                        'tamano',
                        $event.target.value
                    )"
                >

                    <option
                        v-for="tamano in tamanos"
                        :key="tamano"
                        :value="tamano"
                    >
                        {{ tamano }}
                    </option>

                </select>

            </div>

        </div>

        <!-- Resultados -->

        <div class="pie-filtros">

            <p aria-live="polite">

                <strong>{{ cantidad }}</strong>

                {{ cantidad === 1
                    ? 'mascota encontrada'
                    : 'mascotas encontradas' }}

            </p>

            <button
                type="button"
                class="btn-limpiar"
                @click="limpiarFiltros"
            >

                <RotateCcw :size="17" />

                Limpiar filtros

            </button>

        </div>

    </section>
</template>

<style scoped>

.filtros-adopcion {
    padding: 28px;
    background-color: white;
    border: 1px solid var(--color-borde);
    border-radius: 16px;
    box-shadow: 0 4px 15px rgba(23, 59, 99, 0.04);
}

/* Encabezado */

.encabezado-filtros {
    display: flex;
    align-items: center;
    gap: 14px;
    margin-bottom: 25px;
}

.icono-encabezado {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 48px;
    height: 48px;
    flex-shrink: 0;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 11px;
}

.encabezado-filtros h3 {
    margin-bottom: 7px;
    color: var(--color-primario);
    font-size: 20px;
}

.encabezado-filtros p {
    color: var(--color-texto-secundario);
    font-size: 13px;
    line-height: 1.6;
}

/* Buscador */

.buscador {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 0 16px;
    margin-bottom: 22px;
    background-color: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 10px;
    color: var(--color-primario);
}

.buscador:focus-within {
    border-color: var(--color-primario);
}

.buscador svg {
    flex-shrink: 0;
}

.buscador input {
    width: 100%;
    min-width: 0;
    padding: 16px 0;
    background-color: transparent;
    border: none;
    outline: none;
    font-family: inherit;
    font-size: 14px;
    color: var(--color-texto);
}

/* Especies */

.lista-especies {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 14px;
    margin-bottom: 24px;
}

.btn-especie {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    padding: 17px 12px;
    background-color: white;
    color: var(--color-primario);
    border: 1px solid var(--color-borde);
    border-radius: 11px;
    font-family: inherit;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-especie:hover {
    background-color: #E8EFF7;
    border-color: var(--color-primario);
}

.btn-especie.activa {
    background-color: var(--color-primario);
    color: white;
    border-color: var(--color-primario);
}

/* Filtros adicionales */

.grid-filtros {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 17px;
}

.campo {
    display: flex;
    flex-direction: column;
    gap: 9px;
    min-width: 0;
}

.campo label {
    color: var(--color-primario);
    font-size: 13px;
    font-weight: 600;
}

.campo select {
    width: 100%;
    min-width: 0;
    padding: 13px;
    background-color: #F8FAFC;
    color: var(--color-primario);
    border: 1px solid var(--color-borde);
    border-radius: 9px;
    font-family: inherit;
    font-size: 13px;
    cursor: pointer;
    outline: none;
}

.campo select:focus {
    border-color: var(--color-primario);
}

/* Pie de filtros */

.pie-filtros {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 12px;
    padding-top: 20px;
    margin-top: 24px;
    border-top: 1px solid var(--color-borde);
}

.pie-filtros p {
    color: var(--color-texto-secundario);
    font-size: 13px;
}

.pie-filtros strong {
    color: var(--color-primario);
}

.btn-limpiar {
    display: inline-flex;
    align-items: center;
    gap: 7px;
    padding: 8px 0;
    background-color: transparent;
    border: none;
    color: var(--color-primario);
    font-family: inherit;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
}

.btn-limpiar:hover {
    color: #B85B20;
}

.btn-especie:focus-visible,
.btn-limpiar:focus-visible {
    outline: 2px solid var(--color-primario);
    outline-offset: 3px;
}

/* Responsive */

@media (max-width: 650px) {
    .filtros-adopcion {
        padding: 20px;
    }

    .lista-especies {
        gap: 8px;
    }

    .btn-especie {
        flex-direction: column;
        font-size: 11px;
        padding: 14px 8px;
    }

    .grid-filtros {
        grid-template-columns: 1fr;
        gap: 13px;
    }

    .encabezado-filtros h3 {
        font-size: 17px;
    }

    .buscador input {
        font-size: 12px;
    }
}

@media (prefers-reduced-motion: reduce) {
    .btn-especie {
        transition: none;
    }
}

</style>
