
<script setup>
import {
    Activity,
    Clock,
    CheckCircle2,
    AlertTriangle,
    CalendarDays,
    ClipboardList,
    Inbox
} from 'lucide-vue-next'

defineProps({
    titulo: {
        type: String,
        default: 'Actividad reciente'
    },
    actividades: {
        type: Array,
        default: () => []
    }
})

function obtenerClase(estado) {

    const estadosPositivos = [
        'Realizada',
        'Finalizada',
        'Confirmada',
        'Confirmado',
        'Completado'
    ]

    if (estadosPositivos.includes(estado)) {
        return 'verde'
    }

    if (['Agotado', 'Cancelado', 'Rechazada'].includes(estado)) {
        return 'rojo'
    }

    if (['Pendiente', 'Stock bajo', 'En revisión'].includes(estado)) {
        return 'naranja'
    }

    if (estado === 'Entrevista programada') {
        return 'morado'
    }

    return 'azul'

}

function obtenerIcono(estado) {

    const clase = obtenerClase(estado)

    if (clase === 'verde') {
        return CheckCircle2
    }

    if (clase === 'rojo' || estado === 'Stock bajo') {
        return AlertTriangle
    }

    if (clase === 'naranja') {
        return Clock
    }

    if (clase === 'morado') {
        return CalendarDays
    }

    return ClipboardList

}
</script>

<template>

    <section class="admin-tarjeta tarjeta-actividad">

        <div class="encabezado-actividad">

            <div>

                <h2>{{ titulo }}</h2>

                <p>Registros correspondientes a tu área.</p>

            </div>

            <Activity :size="23" />

        </div>

        <div
            v-if="actividades.length"
            class="lista-actividades"
        >

            <article
                v-for="(actividad, index) in actividades"
                :key="index"
                class="actividad"
            >

                <div
                    class="icono-actividad"
                    :class="obtenerClase(actividad.estado)"
                >

                    <component
                        :is="obtenerIcono(actividad.estado)"
                        :size="21"
                    />

                </div>

                <div class="informacion-actividad">

                    <strong>{{ actividad.titulo }}</strong>

                    <p>{{ actividad.descripcion }}</p>

                    <span
                        class="estado"
                        :class="obtenerClase(actividad.estado)"
                    >
                        {{ actividad.estado }}
                    </span>

                </div>

            </article>

        </div>

        <div
            v-else
            class="estado-vacio"
        >

            <Inbox :size="42" />

            <h3>No tienes registros asignados</h3>

            <p>
                Las actividades correspondientes a tu cuenta
                aparecerán en esta sección.
            </p>

        </div>

    </section>

</template>

<style scoped>

.tarjeta-actividad {
    display: flex;
    flex-direction: column;
    gap: 20px;
}

.encabezado-actividad {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 15px;
    color: var(--admin-primario);
}

.encabezado-actividad h2 {
    margin-bottom: 8px;
    font-size: 18px;
}

.encabezado-actividad p {
    color: var(--admin-texto-secundario);
    font-size: 12px;
    line-height: 1.7;
}

.encabezado-actividad > svg {
    flex-shrink: 0;
}

.lista-actividades {
    display: flex;
    flex-direction: column;
}

.actividad {
    display: flex;
    align-items: flex-start;
    gap: 13px;
    padding: 17px 0;
    border-bottom: 1px solid var(--admin-borde);
}

.actividad:first-child {
    padding-top: 5px;
}

.actividad:last-child {
    border-bottom: none;
}

.icono-actividad {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 43px;
    height: 43px;
    flex-shrink: 0;
    border-radius: 10px;
}

.informacion-actividad {
    flex: 1;
    min-width: 0;
}

.informacion-actividad strong {
    color: var(--admin-primario);
    font-size: 13px;
    line-height: 1.6;
}

.informacion-actividad p {
    margin: 5px 0 9px;
    color: var(--admin-texto-secundario);
    font-size: 12px;
    line-height: 1.6;
}

.estado {
    display: inline-block;
    padding: 5px 9px;
    border-radius: 20px;
    font-size: 10px;
    font-weight: 600;
}

.verde {
    background-color: #E8F7EF;
    color: #21865C;
}

.naranja {
    background-color: #FFF3E8;
    color: #B85B20;
}

.rojo {
    background-color: #FDECEC;
    color: #DC2626;
}

.morado {
    background-color: #F0EAFE;
    color: #7546B8;
}

.azul {
    background-color: #E8EFF7;
    color: #173B63;
}

.estado-vacio {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 15px;
    padding: 35px 15px;
    color: var(--admin-texto-secundario);
    text-align: center;
}

.estado-vacio h3 {
    font-size: 16px;
}

.estado-vacio p {
    font-size: 13px;
    line-height: 1.7;
}

</style>
