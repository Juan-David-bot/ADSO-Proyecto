
<script setup>
import {
    DollarSign,
    ShoppingCart,
    Users,
    CalendarDays,
    Package,
    PackageX,
    PackageCheck,
    TriangleAlert,
    ArrowLeftRight,
    Clock,
    PawPrint,
    HeartHandshake,
    ChartNoAxesCombined
} from 'lucide-vue-next'

defineProps({
    indicadores: {
        type: Array,
        default: () => []
    }
})

const iconos = {
    ventas: DollarSign,
    pedidos: ShoppingCart,
    usuarios: Users,
    citas: CalendarDays,
    productos: Package,
    agotado: PackageX,
    completado: PackageCheck,
    alerta: TriangleAlert,
    movimientos: ArrowLeftRight,
    reloj: Clock,
    mascotas: PawPrint,
    adopciones: HeartHandshake
}
</script>

<template>

    <div class="grid-indicadores">

        <article
            v-for="indicador in indicadores"
            :key="indicador.titulo"
            class="admin-tarjeta tarjeta-indicador"
        >

            <div
                class="icono-indicador"
                :class="indicador.color"
            >

                <component
                    :is="iconos[indicador.icono] || ChartNoAxesCombined"
                    :size="25"
                />

            </div>

            <div class="datos-indicador">

                <span>{{ indicador.titulo }}</span>

                <strong>{{ indicador.valor }}</strong>

                <small>Datos de demostración</small>

            </div>

        </article>

    </div>

</template>

<style scoped>

.grid-indicadores {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 18px;
}

.tarjeta-indicador {
    display: flex;
    flex-direction: column;
    gap: 18px;
    padding: 22px;
}

.icono-indicador {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 52px;
    height: 52px;
    border-radius: 12px;
}

.verde {
    background-color: #E8F7EF;
    color: #21865C;
}

.azul {
    background-color: #E8EFF7;
    color: #173B63;
}

.morado {
    background-color: #F0EAFE;
    color: #7546B8;
}

.naranja {
    background-color: #FFF3E8;
    color: #B85B20;
}

.rojo {
    background-color: #FDECEC;
    color: #DC2626;
}

.datos-indicador {
    display: flex;
    flex-direction: column;
    gap: 10px;
}

.datos-indicador span {
    color: var(--admin-texto-secundario);
    font-size: 12px;
    font-weight: 600;
}

.datos-indicador strong {
    color: var(--admin-primario);
    font-size: clamp(21px, 2vw, 29px);
    font-weight: 800;
    overflow-wrap: anywhere;
}

.datos-indicador small {
    color: var(--admin-texto-secundario);
    font-size: 11px;
}

@media (max-width: 1350px) {

    .grid-indicadores {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

}

@media (max-width: 600px) {

    .grid-indicadores {
        gap: 12px;
    }

    .tarjeta-indicador {
        padding: 16px;
    }

}

@media (max-width: 380px) {

    .grid-indicadores {
        grid-template-columns: 1fr;
    }

}

</style>
