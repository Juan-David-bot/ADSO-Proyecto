
<script setup>
import {
    Users,
    UserRoundCheck,
    UserRoundX,
    UserRoundPlus
} from 'lucide-vue-next'

defineProps({
    total: {
        type: Number,
        default: 0
    },
    activos: {
        type: Number,
        default: 0
    },
    inactivos: {
        type: Number,
        default: 0
    },
    nuevos: {
        type: Number,
        default: 0
    }
})
</script>

<template>
    <div class="estadisticas">

        <article class="admin-tarjeta estadistica">
            <div class="icono azul">
                <Users :size="25" />
            </div>
            <div>
                <span>Total de clientes</span>
                <strong>{{ total }}</strong>
            </div>
        </article>

        <article class="admin-tarjeta estadistica">
            <div class="icono verde">
                <UserRoundCheck :size="25" />
            </div>
            <div>
                <span>Clientes activos</span>
                <strong>{{ activos }}</strong>
            </div>
        </article>

        <article class="admin-tarjeta estadistica">
            <div class="icono rojo">
                <UserRoundX :size="25" />
            </div>
            <div>
                <span>Clientes inactivos</span>
                <strong>{{ inactivos }}</strong>
            </div>
        </article>

        <article class="admin-tarjeta estadistica">
            <div class="icono naranja">
                <UserRoundPlus :size="25" />
            </div>
            <div>
                <span>Nuevos este mes</span>
                <strong>{{ nuevos }}</strong>
            </div>
        </article>

    </div>
</template>

<style scoped>

.estadisticas {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 18px;
}

.estadistica {
    display: flex;
    align-items: center;
    gap: 15px;
    padding: 20px;
}

.icono {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 52px;
    height: 52px;
    flex-shrink: 0;
    border-radius: 12px;
}

.azul {
    background: #E8EFF7;
    color: #173B63;
}

.verde {
    background: #E8F7EF;
    color: #21865C;
}

.rojo {
    background: #FDECEC;
    color: #DC2626;
}

.naranja {
    background: #FFF3E8;
    color: #B85B20;
}

.estadistica > div:last-child {
    display: flex;
    flex-direction: column;
    gap: 9px;
    min-width: 0;
}

.estadistica span {
    color: var(--admin-texto-secundario);
    font-size: 12px;
    line-height: 1.5;
}

.estadistica strong {
    color: var(--admin-primario);
    font-size: 29px;
    font-weight: 800;
}

@media (max-width: 1350px) {
    .estadisticas {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }
}

@media (max-width: 550px) {
    .estadistica {
        flex-direction: column;
        align-items: flex-start;
        padding: 15px;
    }

    .estadisticas {
        gap: 12px;
    }
}

</style>
