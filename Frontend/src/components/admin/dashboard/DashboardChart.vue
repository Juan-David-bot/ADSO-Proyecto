
<script setup>
import { computed } from 'vue'
import { ChartNoAxesCombined } from 'lucide-vue-next'

const props = defineProps({
    grafica: {
        type: Object,
        required: true
    }
})

const formatoMoneda = new Intl.NumberFormat('es-CO', {
    style: 'currency',
    currency: 'COP',
    maximumFractionDigits: 0
})

const maximo = computed(() => {

    return Math.max(
        1,
        ...props.grafica.valores
    )

})

const total = computed(() => {

    return props.grafica.valores.reduce(
        (acumulado, valor) => acumulado + valor,
        0
    )

})

function calcularAltura(valor) {
    return `${(valor / maximo.value) * 100}%`
}

function formatearValor(valor) {

    return props.grafica.monetario
        ? formatoMoneda.format(valor)
        : valor.toLocaleString('es-CO')

}
</script>

<template>

    <section class="admin-tarjeta tarjeta-grafica">

        <div class="encabezado-grafica">

            <div>

                <h2>{{ grafica.titulo }}</h2>

                <p>Resumen de información de demostración</p>

            </div>

            <div class="icono-grafica">

                <ChartNoAxesCombined :size="23" />

            </div>

        </div>

        <div class="resumen-total">

            <span>Total del gráfico</span>

            <strong>{{ formatearValor(total) }}</strong>

        </div>

        <div class="contenedor-grafica">

            <div
                class="grafica"
                :style="{
                    gridTemplateColumns:
                        `repeat(${grafica.valores.length}, minmax(0, 1fr))`
                }"
            >

                <div
                    v-for="(valor, index) in grafica.valores"
                    :key="index"
                    class="columna-grafica"
                >

                    <div class="pista-barra">

                        <div
                            class="barra"
                            :class="{
                                destacada: valor === maximo
                            }"
                            :style="{
                                height: calcularAltura(valor)
                            }"
                            :title="`${grafica.etiquetas[index]}: ${formatearValor(valor)}`"
                            role="img"
                            :aria-label="`${grafica.etiquetas[index]}: ${formatearValor(valor)}`"
                        ></div>

                    </div>

                    <span class="etiqueta-barra">
                        {{ grafica.etiquetas[index] }}
                    </span>

                    <span class="valor-barra">
                        {{ formatearValor(valor) }}
                    </span>

                </div>

            </div>

        </div>

    </section>

</template>

<style scoped>

.tarjeta-grafica {
    display: flex;
    flex-direction: column;
    gap: 25px;
}

.encabezado-grafica {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 15px;
}

.encabezado-grafica h2 {
    margin-bottom: 8px;
    font-size: 18px;
}

.encabezado-grafica p {
    color: var(--admin-texto-secundario);
    font-size: 12px;
    line-height: 1.7;
}

.icono-grafica {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 43px;
    height: 43px;
    flex-shrink: 0;
    background-color: #E8EFF7;
    color: var(--admin-primario);
    border-radius: 9px;
}

.resumen-total {
    display: flex;
    flex-direction: column;
    gap: 8px;
}

.resumen-total span {
    color: var(--admin-texto-secundario);
    font-size: 12px;
}

.resumen-total strong {
    color: var(--admin-primario);
    font-size: 28px;
    font-weight: 800;
}

.contenedor-grafica {
    min-width: 0;
    overflow-x: auto;
}

.grafica {
    display: grid;
    align-items: end;
    gap: 12px;
    min-width: 340px;
}

.columna-grafica {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 10px;
    min-width: 0;
}

.pista-barra {
    display: flex;
    align-items: flex-end;
    justify-content: center;
    width: 100%;
    height: 190px;
    background: repeating-linear-gradient(
        to top,
        #E2E8F0 0,
        #E2E8F0 1px,
        transparent 1px,
        transparent 25%
    );
}

.barra {
    width: 65%;
    max-width: 55px;
    background-color: #315D89;
    border-radius: 6px 6px 0 0;
    transition: height 0.3s ease;
}

.barra.destacada {
    background-color: #FF914D;
}

.etiqueta-barra {
    color: var(--admin-texto-secundario);
    font-size: 11px;
    text-align: center;
    overflow-wrap: anywhere;
}

.valor-barra {
    color: var(--admin-primario);
    font-size: 10px;
    font-weight: 700;
    text-align: center;
    overflow-wrap: anywhere;
}

@media (max-width: 600px) {

    .pista-barra {
        height: 150px;
    }

    .resumen-total strong {
        font-size: 23px;
    }

}

</style>
