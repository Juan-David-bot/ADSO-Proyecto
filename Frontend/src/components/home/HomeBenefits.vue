
<script setup>
import {
    Truck,
    ShieldCheck,
    BadgeCheck,
    Headset
} from 'lucide-vue-next'

const beneficios = [
    {
        id: 1,
        titulo: 'Envíos a domicilio',
        descripcion: 'Recibe tus productos sin salir de casa.',
        icono: Truck
    },
    {
        id: 2,
        titulo: 'Compras seguras',
        descripcion: 'Protegemos tus datos y tus compras.',
        icono: ShieldCheck
    },
    {
        id: 3,
        titulo: 'Productos de calidad',
        descripcion: 'Seleccionamos lo mejor para tu mascota.',
        icono: BadgeCheck
    },
    {
        id: 4,
        titulo: 'Atención personalizada',
        descripcion: 'Estamos para ayudarte cuando lo necesites.',
        icono: Headset
    }
]
</script>

<template>

    <section class="beneficios">

        <div class="contenedor">

            <!-- Encabezado de la sección -->

            <div class="encabezado">

                <span class="subtitulo">
                    TU CONFIANZA ES NUESTRA PRIORIDAD
                </span>

                <h2>¿Por qué elegir PetZone?</h2>

                <p>
                    Pensamos en ti y en el bienestar
                    de tu mascota.
                </p>

            </div>

            <!-- Lista de beneficios -->

            <div class="grid-beneficios">

                <article
                    v-for="beneficio in beneficios"
                    :key="beneficio.id"
                    class="beneficio"
                >

                    <div class="icono">

                        <component
                            :is="beneficio.icono"
                            :size="32"
                        />

                    </div>

                    <h3>{{ beneficio.titulo }}</h3>

                    <p>{{ beneficio.descripcion }}</p>

                </article>

            </div>

        </div>

    </section>

</template>

<style scoped>

/* Sección principal */

.beneficios {
    padding: 65px 0;
    background-color: var(--color-blanco);
    border-top: 1px solid var(--color-borde);
    border-bottom: 1px solid var(--color-borde);
}

/* Encabezado */

.encabezado {
    text-align: center;
    margin-bottom: 40px;
}

.subtitulo {
    display: block;
    color: #C65F20;
    font-size: 12px;
    font-weight: 700;
    letter-spacing: 1px;
    margin-bottom: 10px;
}

.encabezado h2 {
    font-size: clamp(28px, 3vw, 38px);
    color: var(--color-primario);
    margin-bottom: 12px;
}

.encabezado p {
    font-size: 16px;
    color: var(--color-texto-secundario);
}

/* Distribución de beneficios */

.grid-beneficios {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 25px;
}

/* Tarjetas */

.beneficio {
    display: flex;
    flex-direction: column;
    align-items: center;
    text-align: center;
    padding: 30px 20px;
    background-color: var(--color-fondo);
    border: 1px solid transparent;
    border-radius: 18px;
    transition: var(--transicion);
}

.beneficio:hover {
    transform: translateY(-5px);
    border-color: var(--color-borde);
    box-shadow: var(--sombra);
}

/* Iconos */

.icono {
    width: 72px;
    height: 72px;
    display: flex;
    align-items: center;
    justify-content: center;
    background-color: #E3ECF6;
    color: var(--color-primario);
    border-radius: 50%;
    margin-bottom: 20px;
    transition: var(--transicion);
}

.beneficio:hover .icono {
    background-color: var(--color-primario);
    color: var(--color-blanco);
}

/* Textos */

.beneficio h3 {
    font-size: 17px;
    color: var(--color-primario);
    margin-bottom: 10px;
}

.beneficio p {
    font-size: 14px;
    color: var(--color-texto-secundario);
    line-height: 1.7;
}

/* Diseño responsive */

@media (max-width: 1000px) {

    .grid-beneficios {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

}

@media (max-width: 550px) {

    .grid-beneficios {
        grid-template-columns: 1fr;
    }

    .beneficios {
        padding: 40px 0;
    }

}

</style>
