
<script setup>
import { computed, watch } from 'vue'

import {
    Wallet,
    Banknote,
    Landmark,
    CircleCheck,
    Circle,
    Info,
    ShieldCheck,
    PhoneCall
} from 'lucide-vue-next'

// Propiedades recibidas
const props = defineProps({

    servicio: {
        type: Object,
        default: null
    },

    modelValue: {
        type: String,
        default: ''
    }

})

// Eventos
const emit = defineEmits(['update:modelValue'])

// Métodos de pago disponibles
const metodos = [
    {
        id: 'Presencial',
        nombre: 'Pagar en la veterinaria',
        descripcion: 'Realiza el pago cuando asistas a la cita de tu mascota.',
        icono: Banknote
    },
    {
        id: 'PSE',
        nombre: 'Pago en línea con PSE',
        descripcion: 'Realiza el pago anticipado desde tu cuenta bancaria.',
        icono: Landmark
    }
]

// Comprobar si el servicio es gratuito
const esGratuito = computed(() => {

    return props.servicio?.precio === 0

})

// Filtrar métodos permitidos
const metodosDisponibles = computed(() => {

    return metodos.filter(metodo =>
        props.servicio?.metodosPago?.includes(metodo.id)
    )

})

// Seleccionar método de pago
function seleccionarMetodo(metodo) {

    if (
        !metodosDisponibles.value.some(
            item => item.id === metodo
        )
    ) {
        return
    }

    emit('update:modelValue', metodo)

}

// Actualizar método cuando cambia el servicio
watch(

    () => props.servicio,

    servicio => {

        if (!servicio || servicio.precio === 0) {

            emit('update:modelValue', '')
            return

        }

        const permitidos = servicio.metodosPago || []

        if (!permitidos.includes(props.modelValue)) {

            emit(
                'update:modelValue',
                permitidos[0] || ''
            )

        }

    },

    { immediate: true }

)
</script>

<template>

    <section class="seccion-pago">

        <!-- Encabezado -->

        <div class="encabezado-seccion">

            <div class="icono-seccion">

                <Wallet :size="25" />

            </div>

            <div>

                <h2>Método de pago</h2>

                <p>

                    Selecciona cómo deseas pagar tu cita.

                </p>

            </div>

        </div>

        <!-- Sin servicio seleccionado -->

        <div
            v-if="!servicio"
            class="aviso-pago"
        >

            <Info :size="21" />

            <p>

                Selecciona primero un servicio veterinario
                para consultar los métodos de pago.

            </p>

        </div>

        <!-- Servicio gratuito -->

        <div
            v-else-if="esGratuito"
            class="servicio-gratuito"
        >

            <div class="icono-gratuito">

                <PhoneCall :size="30" />

            </div>

            <div class="informacion-gratuita">

                <h3>Orientación completamente gratuita</h3>

                <p>

                    No necesitas realizar ningún pago.
                    Podrás solicitar la llamada directamente.

                </p>

                <strong>Gratis — $0 COP</strong>

            </div>

            <CircleCheck
                :size="25"
                class="check-gratuito"
            />

        </div>

        <!-- Métodos de pago -->

        <template v-else>

            <div
                class="lista-metodos"
                role="group"
                aria-label="Métodos de pago"
            >

                <button
                    v-for="metodo in metodosDisponibles"
                    :key="metodo.id"
                    type="button"
                    class="metodo-pago"
                    :class="{
                        seleccionado: modelValue === metodo.id
                    }"
                    :aria-pressed="modelValue === metodo.id"
                    @click="seleccionarMetodo(metodo.id)"
                >

                    <div class="icono-metodo">

                        <component
                            :is="metodo.icono"
                            :size="28"
                            :stroke-width="1.7"
                        />

                    </div>

                    <div class="informacion-metodo">

                        <h3>{{ metodo.nombre }}</h3>

                        <p>{{ metodo.descripcion }}</p>

                    </div>

                    <CircleCheck
                        v-if="modelValue === metodo.id"
                        :size="23"
                        class="selector-metodo activo"
                    />

                    <Circle
                        v-else
                        :size="23"
                        class="selector-metodo"
                    />

                </button>

            </div>

            <!-- Información pago presencial -->

            <div
                v-if="modelValue === 'Presencial'"
                class="aviso-pago"
            >

                <Info :size="21" />

                <p>

                    No se realizará ningún cobro al solicitar
                    la cita. El pago quedará pendiente hasta
                    que asistas a la veterinaria.

                </p>

            </div>

            <!-- Información pago PSE -->

            <div
                v-if="modelValue === 'PSE'"
                class="aviso-pago"
            >

                <ShieldCheck :size="22" />

                <p>

                    El pago se realizará mediante una
                    plataforma de pagos externa cuando
                    esté habilitada. Por ahora esta opción
                    funciona únicamente como demostración.

                </p>

            </div>

            <p
                v-if="metodosDisponibles.length === 0"
                class="aviso-pago"
            >

                No existen métodos de pago habilitados
                para este servicio.

            </p>

        </template>

    </section>

</template>

<style scoped>

.seccion-pago {
    padding: 28px;
    background-color: var(--color-blanco);
    border: 1px solid var(--color-borde);
    border-radius: 17px;
    box-shadow: 0 4px 15px rgba(23, 59, 99, 0.035);
}

/* Encabezado */

.encabezado-seccion {
    display: flex;
    align-items: center;
    gap: 15px;
    padding-bottom: 20px;
    margin-bottom: 25px;
    border-bottom: 1px solid var(--color-borde);
}

.icono-seccion {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 52px;
    height: 52px;
    flex-shrink: 0;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 12px;
}

.encabezado-seccion h2 {
    color: var(--color-primario);
    font-size: 20px;
    margin-bottom: 6px;
}

.encabezado-seccion p {
    color: var(--color-texto-secundario);
    font-size: 13px;
    line-height: 1.6;
}

/* Métodos de pago */

.lista-metodos {
    display: flex;
    flex-direction: column;
    gap: 14px;
}

.metodo-pago {
    display: flex;
    align-items: center;
    gap: 16px;
    width: 100%;
    padding: 20px;
    background-color: white;
    border: 1px solid var(--color-borde);
    border-radius: 12px;
    font-family: inherit;
    text-align: left;
    cursor: pointer;
    transition: var(--transicion);
}

.metodo-pago:hover {
    border-color: var(--color-primario);
    background-color: #F8FAFC;
}

.metodo-pago.seleccionado {
    background-color: #F0F5FB;
    border-color: var(--color-primario);
    box-shadow: inset 0 0 0 1px var(--color-primario);
}

.metodo-pago:focus-visible {
    outline: 2px solid var(--color-primario);
    outline-offset: 4px;
}

.icono-metodo {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 57px;
    height: 57px;
    flex-shrink: 0;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 11px;
}

.informacion-metodo {
    flex: 1;
    min-width: 0;
}

.informacion-metodo h3 {
    margin-bottom: 8px;
    color: var(--color-primario);
    font-size: 15px;
    font-weight: 700;
}

.informacion-metodo p {
    color: var(--color-texto-secundario);
    font-size: 12px;
    line-height: 1.7;
}

.selector-metodo {
    color: #94A3B8;
    flex-shrink: 0;
}

.selector-metodo.activo {
    color: var(--color-primario);
}

/* Avisos */

.aviso-pago {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    padding: 16px;
    margin-top: 18px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 9px;
    font-size: 12px;
    line-height: 1.8;
}

.aviso-pago svg {
    flex-shrink: 0;
}

/* Servicio gratuito */

.servicio-gratuito {
    display: flex;
    align-items: flex-start;
    gap: 15px;
    padding: 20px;
    background-color: #F0FAF4;
    border: 1px solid #BFE4CE;
    border-radius: 12px;
    color: #21734F;
}

.icono-gratuito {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 55px;
    height: 55px;
    flex-shrink: 0;
    background-color: #D7F0E2;
    border-radius: 11px;
}

.informacion-gratuita {
    flex: 1;
}

.informacion-gratuita h3 {
    margin-bottom: 9px;
    font-size: 16px;
}

.informacion-gratuita p {
    font-size: 13px;
    line-height: 1.7;
    margin-bottom: 12px;
}

.informacion-gratuita strong {
    font-size: 19px;
}

.check-gratuito {
    flex-shrink: 0;
}

/* Responsive */

@media (max-width: 600px) {

    .seccion-pago {
        padding: 20px;
    }

    .encabezado-seccion h2 {
        font-size: 17px;
    }

    .metodo-pago,
    .servicio-gratuito {
        padding: 15px;
        gap: 10px;
    }

    .icono-metodo,
    .icono-gratuito {
        width: 43px;
        height: 43px;
    }

    .informacion-metodo h3 {
        font-size: 13px;
    }

    .informacion-metodo p {
        font-size: 11px;
    }

    .check-gratuito {
        display: none;
    }

}

@media (prefers-reduced-motion: reduce) {

    .metodo-pago {
        transition: none;
    }

}

</style>
