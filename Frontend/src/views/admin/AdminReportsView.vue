
<script setup>
import { ref, computed } from 'vue'

import {
    ChartNoAxesCombined,
    DollarSign,
    ShoppingBag,
    Warehouse,
    HeartHandshake,
    Download,
    Search,
    FileSpreadsheet,
    Info,
    CheckCircle,
    ChevronLeft,
    ChevronRight
} from 'lucide-vue-next'

import { useReportesStore } from '../../stores/reportes'
import '../../assets/css/ventas-admin.css'

const reportes = useReportesStore()

const seleccionado = ref('ventas')
const busqueda = ref('')
const pagina = ref(1)
const limite = 10
const mensaje = ref('')
const error = ref('')

const iconos = {
    ventas: DollarSign,
    pedidos: ShoppingBag,
    inventario: Warehouse,
    adopciones: HeartHandshake
}

const moneda = new Intl.NumberFormat('es-CO', {
    style: 'currency',
    currency: 'COP',
    maximumFractionDigits: 0
})

const reporteActual = computed(() =>
    reportes.reportes.find(item => item.id === seleccionado.value)
)

const filasFiltradas = computed(() => {
    const termino = busqueda.value.trim().toLowerCase()

    return (reporteActual.value?.filas || []).filter(fila =>
        fila.join(' ').toLowerCase().includes(termino)
    )
})

const totalPaginas = computed(() =>
    Math.max(1, Math.ceil(filasFiltradas.value.length / limite))
)

const paginaVisible = computed(() =>
    Math.min(pagina.value, totalPaginas.value)
)

const filasVisibles = computed(() => {
    const inicio = (paginaVisible.value - 1) * limite

    return filasFiltradas.value.slice(inicio, inicio + limite)
})

function seleccionarReporte(id) {
    seleccionado.value = id
    busqueda.value = ''
    pagina.value = 1
    mensaje.value = ''
    error.value = ''
}

function exportar() {
    mensaje.value = ''
    error.value = ''

    const resultado = reportes.exportarCSV(
        seleccionado.value,
        busqueda.value
    )

    if (resultado.exito) {
        mensaje.value = resultado.mensaje
    } else {
        error.value = resultado.mensaje
    }
}
</script>

<template>
    <section
        v-if="reportes.autorizado"
        class="admin-pagina ventas-pagina"
    >
        <div class="admin-encabezado-pagina">
            <div>
                <h1>Reportes y estadísticas</h1>
                <p>Consulta y exporta la información administrativa de PetZone.</p>
            </div>

            <button
                class="admin-btn admin-btn-primario"
                :disabled="!filasFiltradas.length"
                @click="exportar"
            >
                <Download :size="19" />
                Exportar CSV
            </button>
        </div>

        <div class="estadisticas">
            <article
                v-for="item in reportes.indicadores"
                :key="item.titulo"
                class="admin-tarjeta estadistica"
            >
                <div class="icono" :class="item.clase">
                    <component :is="iconos[item.icono]" :size="25" />
                </div>

                <div>
                    <span>{{ item.titulo }}</span>
                    <strong>
                        {{ item.monetario
                            ? moneda.format(item.valor)
                            : item.valor }}
                    </strong>
                </div>
            </article>
        </div>

        <div class="aviso">
            <Info :size="20" />
            <span>
                Los reportes utilizan los datos de demostración actuales.
                Los valores monetarios están expresados en pesos colombianos.
            </span>
        </div>

        <div v-if="mensaje" class="mensaje" role="status">
            <CheckCircle :size="20" />
            {{ mensaje }}
        </div>

        <div v-if="error" class="error" role="alert">
            {{ error }}
        </div>

        <section class="admin-tarjeta">
            <h2 class="titulo-seccion">Seleccionar reporte</h2>

            <div class="grid-reportes">
                <button
                    v-for="item in reportes.reportes"
                    :key="item.id"
                    type="button"
                    class="reporte"
                    :class="{ activo: seleccionado === item.id }"
                    :aria-pressed="seleccionado === item.id"
                    @click="seleccionarReporte(item.id)"
                >
                    <FileSpreadsheet :size="24" />

                    <div>
                        <strong>{{ item.nombre }}</strong>
                        <small>{{ item.filas.length }} registros</small>
                    </div>
                </button>
            </div>
        </section>

        <section
            v-if="reporteActual"
            class="admin-tarjeta tabla-contenedor"
        >
            <div class="tabla-encabezado">
                <div>
                    <h2>{{ reporteActual.nombre }}</h2>
                    <p>{{ filasFiltradas.length }} registros encontrados</p>
                </div>

                <ChartNoAxesCombined :size="26" />
            </div>

            <div class="filtros">
                <div class="buscador">
                    <Search :size="20" />

                    <input
                        v-model="busqueda"
                        type="search"
                        placeholder="Buscar información..."
                        aria-label="Buscar en el reporte"
                        @input="pagina = 1"
                    />
                </div>

                <button
                    class="admin-btn admin-btn-secundario"
                    @click="busqueda = ''; pagina = 1"
                >
                    Limpiar
                </button>
            </div>

            <div v-if="filasVisibles.length" class="tabla-scroll">
                <table>
                    <thead>
                        <tr>
                            <th
                                v-for="columna in reporteActual.columnas"
                                :key="columna"
                            >
                                {{ columna }}
                            </th>
                        </tr>
                    </thead>

                    <tbody>
                        <tr
                            v-for="(fila, indice) in filasVisibles"
                            :key="indice"
                        >
                            <td
                                v-for="(valor, posicion) in fila"
                                :key="posicion"
                            >
                                {{ valor === '' ? '—' : valor }}
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <div v-else class="vacio">
                <FileSpreadsheet :size="45" />
                <h3>No hay registros disponibles</h3>
                <p>Realiza operaciones en el módulo correspondiente.</p>
            </div>

            <div class="paginacion">
                <span>Página {{ paginaVisible }} de {{ totalPaginas }}</span>

                <div class="controles">
                    <button
                        class="admin-btn admin-btn-secundario"
                        aria-label="Página anterior"
                        :disabled="paginaVisible === 1"
                        @click="pagina = paginaVisible - 1"
                    >
                        <ChevronLeft :size="18" />
                    </button>

                    <button
                        class="admin-btn admin-btn-secundario"
                        aria-label="Página siguiente"
                        :disabled="paginaVisible === totalPaginas"
                        @click="pagina = paginaVisible + 1"
                    >
                        <ChevronRight :size="18" />
                    </button>
                </div>
            </div>
        </section>
    </section>

    <section v-else class="admin-pagina">
        <div class="admin-tarjeta">
            <h2>Acceso no autorizado</h2>
        </div>
    </section>
</template>

<style scoped>
.titulo-seccion {
    font-size: 19px;
    margin-bottom: 20px;
}

.grid-reportes {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 15px;
}

.reporte {
    display: flex;
    align-items: center;
    gap: 12px;
    min-height: 85px;
    padding: 15px;
    background: white;
    color: var(--admin-primario);
    border: 1px solid var(--admin-borde);
    border-radius: 10px;
    text-align: left;
    cursor: pointer;
    transition: var(--admin-transicion);
}

.reporte svg {
    flex-shrink: 0;
}

.reporte:hover {
    background: #F1F5F9;
}

.reporte.activo {
    background: #E8EFF7;
    border-color: var(--admin-primario);
}

.reporte div {
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.reporte strong {
    font-size: 12px;
}

.reporte small {
    color: var(--admin-texto-secundario);
    font-size: 11px;
}

.paginacion {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 20px;
    color: var(--admin-texto-secundario);
    font-size: 12px;
}

.controles {
    display: flex;
    gap: 8px;
}

@media (max-width: 1250px) {
    .grid-reportes {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }
}

@media (max-width: 550px) {
    .grid-reportes {
        grid-template-columns: 1fr;
    }
}
</style>
