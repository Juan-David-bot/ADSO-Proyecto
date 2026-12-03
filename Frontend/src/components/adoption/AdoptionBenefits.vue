
<script setup>
import {
    HeartHandshake,
    HeartPulse,
    ShieldCheck,
    House
} from 'lucide-vue-next'

// Beneficios del programa de adopción
const beneficios = [
    {
        id: 1,
        titulo: 'Adopción gratuita',
        descripcion: 'Encuentra a tu nuevo compañero sin costos de adopción.',
        icono: HeartHandshake,
        clase: 'verde'
    },
    {
        id: 2,
        titulo: 'Bienestar animal',
        descripcion: 'Promovemos el cuidado y la valoración veterinaria de las mascotas.',
        icono: HeartPulse,
        clase: 'azul'
    },
    {
        id: 3,
        titulo: 'Adopción responsable',
        descripcion: 'Evaluamos las solicitudes para encontrar hogares adecuados.',
        icono: ShieldCheck,
        clase: 'naranja'
    },
    {
        id: 4,
        titulo: 'Acompañamiento',
        descripcion: 'Te orientamos durante el proceso de adopción.',
        icono: House,
        clase: 'azul'
    }
]
</script>

<template>

    <section class="adoption-benefits">

        <div class="contenedor">

            <div class="grid-beneficios">

                <article
                    v-for="beneficio in beneficios"
                    :key="beneficio.id"
                    class="tarjeta-beneficio"
                >

                    <div
                        class="icono-beneficio"
                        :class="beneficio.clase"
                    >

                        <component
                            :is="beneficio.icono"
                            :size="28"
                            :stroke-width="1.8"
                        />

                    </div>

                    <div class="contenido-beneficio">

                        <h3>

                            {{ beneficio.titulo }}

                        </h3>

                        <p>

                            {{ beneficio.descripcion }}

                        </p>

                    </div>

                </article>

            </div>

        </div>

    </section>

</template>

<style scoped>

/* Sección principal */

.adoption-benefits {
    padding: 32px 0;
    background-color: #F8FAFC;
    border-bottom: 1px solid var(--color-borde);
}

/* Distribución */

.grid-beneficios {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 20px;
}

/* Tarjetas */

.tarjeta-beneficio {
    display: flex;
    align-items: flex-start;
    gap: 15px;
    padding: 22px 18px;
    background-color: white;
    border: 1px solid var(--color-borde);
    border-radius: 13px;
    transition: var(--transicion);
}

.tarjeta-beneficio:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 20px rgba(23, 59, 99, 0.07);
}

/* Iconos */

.icono-beneficio {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 53px;
    height: 53px;
    flex-shrink: 0;
    border-radius: 12px;
}

.icono-beneficio.verde {
    background-color: #E8F7EF;
    color: #21865C;
}

.icono-beneficio.azul {
    background-color: #E8EFF7;
    color: var(--color-primario);
}

.icono-beneficio.naranja {
    background-color: #FFF3E8;
    color: #B85B20;
}

/* Información */

.contenido-beneficio {
    flex: 1;
    min-width: 0;
}

.contenido-beneficio h3 {
    margin-bottom: 8px;
    color: var(--color-primario);
    font-size: 14px;
    font-weight: 700;
    line-height: 1.5;
}

.contenido-beneficio p {
    color: var(--color-texto-secundario);
    font-size: 12px;
    line-height: 1.8;
}

/* Responsive */

@media (max-width: 1100px) {

    .grid-beneficios {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

}

@media (max-width: 600px) {

    .adoption-benefits {
        padding: 25px 0;
    }

    .grid-beneficios {
        gap: 12px;
    }

    .tarjeta-beneficio {
        flex-direction: column;
        padding: 17px;
        gap: 12px;
    }

    .icono-beneficio {
        width: 45px;
        height: 45px;
    }

    .contenido-beneficio h3 {
        font-size: 13px;
    }

    .contenido-beneficio p {
        font-size: 11px;
    }

}

@media (max-width: 350px) {

    .grid-beneficios {
        grid-template-columns: 1fr;
    }

}

@media (prefers-reduced-motion: reduce) {

    .tarjeta-beneficio {
        transition: none;
    }

    .tarjeta-beneficio:hover {
        transform: none;
    }

}

</style>