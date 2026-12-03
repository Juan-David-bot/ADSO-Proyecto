
<script setup>
import { ref, computed } from 'vue'

import {
    Layers,
    Plus,
    Search,
    Pencil,
    Power,
    Package,
    CheckCircle,
    XCircle,
    X,
    Info
} from 'lucide-vue-next'

import CategoryForm from '../../components/admin/categorias/CategoryForm.vue'
import { useCatalogoStore } from '../../stores/catalogo'

const catalogo = useCatalogoStore()

const busqueda = ref('')
const filtroEstado = ref('todos')

const modal = ref('')
const seleccionada = ref(null)

const mensaje = ref('')
const mensajeError = ref('')

const estadisticas = computed(() => [
    {
        titulo: 'Total categorías',
        valor: catalogo.categorias.length,
        icono: Layers,
        clase: 'azul'
    },
    {
        titulo: 'Categorías activas',
        valor: catalogo.categoriasActivas.length,
        icono: CheckCircle,
        clase: 'verde'
    },
    {
        titulo: 'Categorías inactivas',
        valor: catalogo.categorias.filter(
            item => item.estado === 'inactivo'
        ).length,
        icono: XCircle,
        clase: 'rojo'
    }
])

function normalizar(texto) {
    return String(texto ?? '')
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .toLowerCase()
        .trim()
}

const filtradas = computed(() => {

    const termino = normalizar(busqueda.value)

    return catalogo.categorias.filter(item => {

        const texto = normalizar(
            `${item.nombre} ${item.descripcion}`
        )

        return texto.includes(termino) &&
            (
                filtroEstado.value === 'todos' ||
                item.estado === filtroEstado.value
            )

    })

})

function limpiarFiltros() {
    busqueda.value = ''
    filtroEstado.value = 'todos'
}

function abrirModal(tipo, categoria = null) {
    seleccionada.value = categoria
    mensajeError.value = ''
    mensaje.value = ''
    modal.value = tipo
}

function cerrarModal() {
    modal.value = ''
    seleccionada.value = null
    mensajeError.value = ''
}

function guardar(datos) {

    const resultado = catalogo.guardarCategoria(
        datos,
        seleccionada.value?.id ?? null
    )

    if (!resultado.exito) {
        mensajeError.value = resultado.mensaje
        return
    }

    mensaje.value = resultado.mensaje
    limpiarFiltros()
    cerrarModal()
}

function confirmarEstado() {

    if (!seleccionada.value) {
        return
    }

    const resultado = catalogo.cambiarEstadoCategoria(
        seleccionada.value.id
    )

    if (!resultado.exito) {
        mensajeError.value = resultado.mensaje
        return
    }

    mensaje.value = resultado.mensaje
    cerrarModal()
}
</script>

<template>

    <section
        class="admin-pagina categorias-pagina"
        @keydown.esc="cerrarModal"
    >

        <div class="admin-encabezado-pagina">

            <div>
                <h1>Gestión de categorías</h1>
                <p>Organiza los productos del catálogo de PetZone.</p>
            </div>

            <button
                v-if="catalogo.puedeGestionar"
                type="button"
                class="admin-btn admin-btn-primario"
                @click="abrirModal('formulario')"
            >
                <Plus :size="20" />
                Nueva categoría
            </button>

        </div>

        <div class="grid-estadisticas">

            <article
                v-for="item in estadisticas"
                :key="item.titulo"
                class="admin-tarjeta estadistica"
            >
                <div class="icono" :class="item.clase">
                    <component :is="item.icono" :size="26" />
                </div>

                <div>
                    <span>{{ item.titulo }}</span>
                    <strong>{{ item.valor }}</strong>
                </div>
            </article>

        </div>

        <div class="aviso">
            <Info :size="20" />
            Los registros son de demostración y se reinician al recargar la página.
        </div>

        <div v-if="mensaje" class="mensaje" role="status">
            <CheckCircle :size="20" />
            {{ mensaje }}
        </div>

        <section class="admin-tarjeta filtros">

            <div class="buscador">
                <Search :size="19" />

                <input
                    v-model="busqueda"
                    type="search"
                    aria-label="Buscar categorías"
                    placeholder="Buscar categoría..."
                />
            </div>

            <select
                v-model="filtroEstado"
                aria-label="Filtrar por estado"
            >
                <option value="todos">Todos los estados</option>
                <option value="activo">Activas</option>
                <option value="inactivo">Inactivas</option>
            </select>

            <button
                type="button"
                class="admin-btn admin-btn-secundario"
                @click="limpiarFiltros"
            >
                Limpiar
            </button>

        </section>

        <div v-if="filtradas.length" class="grid-categorias">

            <article
                v-for="categoria in filtradas"
                :key="categoria.id"
                class="admin-tarjeta tarjeta-categoria"
            >

                <div class="tarjeta-superior">

                    <div class="icono-categoria">
                        <Layers :size="28" />
                    </div>

                    <span
                        class="estado"
                        :class="categoria.estado"
                    >
                        {{ categoria.estado }}
                    </span>

                </div>

                <div class="informacion">

                    <small>Categoría #{{ categoria.id }}</small>

                    <h2>{{ categoria.nombre }}</h2>

                    <p>{{ categoria.descripcion }}</p>

                </div>

                <div class="cantidad">

                    <Package :size="20" />

                    <span>Productos asociados</span>

                    <strong>
                        {{ catalogo.cantidadProductos(categoria.id) }}
                    </strong>

                </div>

                <div
                    v-if="catalogo.puedeGestionar"
                    class="acciones"
                >

                    <button
                        type="button"
                        class="admin-btn admin-btn-secundario"
                        @click="abrirModal('formulario', categoria)"
                    >
                        <Pencil :size="17" />
                        Editar
                    </button>

                    <button
                        type="button"
                        class="admin-btn"
                        :class="categoria.estado === 'activo'
                            ? 'admin-btn-peligro'
                            : 'admin-btn-primario'"
                        @click="abrirModal('estado', categoria)"
                    >
                        <Power :size="17" />

                        {{ categoria.estado === 'activo'
                            ? 'Inactivar'
                            : 'Activar' }}
                    </button>

                </div>

            </article>

        </div>

        <div v-else class="admin-tarjeta vacio">
            <Layers :size="44" />
            <h2>No se encontraron categorías</h2>
            <p>Prueba con otros filtros de búsqueda.</p>
        </div>

        <!-- Ventanas modales -->

        <Transition name="modal">

            <div
                v-if="modal"
                class="modal-fondo"
                @click.self="cerrarModal"
            >

                <div
                    class="modal-contenido"
                    role="dialog"
                    aria-modal="true"
                    aria-labelledby="titulo-modal-categoria"
                >

                    <div class="modal-encabezado">

                        <h2 id="titulo-modal-categoria">
                            {{ modal === 'estado'
                                ? 'Cambiar estado'
                                : seleccionada
                                    ? 'Editar categoría'
                                    : 'Nueva categoría' }}
                        </h2>

                        <button
                            type="button"
                            aria-label="Cerrar ventana"
                            @click="cerrarModal"
                        >
                            <X :size="23" />
                        </button>

                    </div>

                    <CategoryForm
                        v-if="modal === 'formulario'"
                        :key="seleccionada?.id || 'nueva'"
                        :categoria="seleccionada"
                        :mensaje-error="mensajeError"
                        @guardar="guardar"
                        @cancelar="cerrarModal"
                    />

                    <div
                        v-else-if="seleccionada"
                        class="confirmacion"
                    >

                        <h3>
                            ¿{{ seleccionada.estado === 'activo'
                                ? 'Inactivar'
                                : 'Activar' }}
                            {{ seleccionada.nombre }}?
                        </h3>

                        <p>
                            No se eliminarán sus productos asociados.
                        </p>

                        <p
                            v-if="mensajeError"
                            class="error"
                            role="alert"
                        >
                            {{ mensajeError }}
                        </p>

                        <div class="acciones">

                            <button
                                type="button"
                                class="admin-btn admin-btn-secundario"
                                @click="cerrarModal"
                            >
                                Cancelar
                            </button>

                            <button
                                type="button"
                                class="admin-btn"
                                :class="seleccionada.estado === 'activo'
                                    ? 'admin-btn-peligro'
                                    : 'admin-btn-primario'"
                                @click="confirmarEstado"
                            >
                                Confirmar
                            </button>

                        </div>

                    </div>

                </div>

            </div>

        </Transition>

    </section>

</template>

<style scoped>

.categorias-pagina {
    display: flex;
    flex-direction: column;
    gap: 23px;
}

.admin-encabezado-pagina {
    margin-bottom: 0;
}

.grid-estadisticas {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 18px;
}

.estadistica {
    display: flex;
    align-items: center;
    gap: 16px;
}

.icono,
.icono-categoria {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 54px;
    height: 54px;
    flex-shrink: 0;
    border-radius: 12px;
}

.azul,
.icono-categoria {
    background: #E8EFF7;
    color: #173B63;
}

.verde,
.mensaje {
    background: #E8F7EF;
    color: #21865C;
}

.rojo {
    background: #FDECEC;
    color: #DC2626;
}

.estadistica span {
    display: block;
    margin-bottom: 9px;
    color: var(--admin-texto-secundario);
    font-size: 12px;
}

.estadistica strong {
    color: var(--admin-primario);
    font-size: 29px;
}

.aviso,
.mensaje {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 15px;
    border-radius: 9px;
    font-size: 12px;
    line-height: 1.7;
}

.aviso {
    background: #E8EFF7;
    color: #173B63;
}

.aviso svg,
.mensaje svg {
    flex-shrink: 0;
}

.filtros {
    display: flex;
    flex-wrap: wrap;
    gap: 14px;
    padding: 18px;
}

.buscador {
    flex: 1;
    display: flex;
    align-items: center;
    gap: 10px;
    min-width: 180px;
    padding: 0 13px;
    border: 1px solid var(--admin-borde);
    border-radius: 8px;
    color: var(--admin-texto-secundario);
}

.buscador input {
    width: 100%;
    min-width: 0;
    padding: 12px 0;
    border: none;
    outline: none;
    background: transparent;
    font-size: 13px;
}

.filtros select {
    padding: 12px;
    color: var(--admin-texto);
    border: 1px solid var(--admin-borde);
    border-radius: 8px;
    background: white;
    font-size: 13px;
}

.grid-categorias {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 20px;
}

.tarjeta-categoria {
    display: flex;
    flex-direction: column;
    gap: 20px;
}

.tarjeta-superior {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 10px;
}

.estado {
    padding: 6px 11px;
    border-radius: 20px;
    font-size: 11px;
    font-weight: 600;
    text-transform: capitalize;
}

.estado.activo {
    background: #E8F7EF;
    color: #21865C;
}

.estado.inactivo {
    background: #FDECEC;
    color: #DC2626;
}

.informacion {
    flex: 1;
}

.informacion small {
    color: var(--admin-texto-secundario);
    font-size: 11px;
}

.informacion h2 {
    margin: 10px 0;
    font-size: 19px;
    overflow-wrap: anywhere;
}

.informacion p {
    color: var(--admin-texto-secundario);
    font-size: 13px;
    line-height: 1.8;
    overflow-wrap: anywhere;
}

.cantidad {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 15px;
    background: #F8FAFC;
    color: var(--admin-primario);
    border-radius: 8px;
    font-size: 12px;
}

.cantidad span {
    flex: 1;
}

.cantidad strong {
    font-size: 19px;
}

.acciones {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
}

.acciones button {
    flex: 1;
}

.vacio {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 15px;
    padding: 45px;
    color: var(--admin-texto-secundario);
    text-align: center;
}

.modal-fondo {
    position: fixed;
    inset: 0;
    z-index: 2200;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 20px;
    background: rgba(15, 23, 42, 0.6);
    backdrop-filter: blur(3px);
}

.modal-contenido {
    width: 100%;
    max-width: 550px;
    max-height: 90vh;
    overflow-y: auto;
    padding: 26px;
    background: white;
    border-radius: 15px;
}

.modal-encabezado {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 15px;
    padding-bottom: 18px;
    margin-bottom: 23px;
    border-bottom: 1px solid var(--admin-borde);
}

.modal-encabezado h2 {
    font-size: 21px;
}

.modal-encabezado button {
    border: none;
    background: transparent;
    color: var(--admin-texto-secundario);
}

.confirmacion {
    display: flex;
    flex-direction: column;
    gap: 20px;
}

.confirmacion p {
    color: var(--admin-texto-secundario);
    font-size: 13px;
    line-height: 1.8;
}

.confirmacion .error {
    padding: 13px;
    background: #FEF2F2;
    color: #B91C1C;
    border-radius: 8px;
}

.modal-enter-active,
.modal-leave-active {
    transition: opacity 0.2s ease;
}

.modal-enter-from,
.modal-leave-to {
    opacity: 0;
}

@media (max-width: 1350px) {
    .grid-categorias {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }
}

@media (max-width: 650px) {
    .grid-estadisticas,
    .grid-categorias {
        grid-template-columns: 1fr;
    }

    .filtros {
        flex-direction: column;
    }

    .buscador {
        min-width: 0;
    }
}

</style>
