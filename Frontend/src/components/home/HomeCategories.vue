
<script setup>
import {
    Dog,
    Cat,
    ShoppingBag,
    Stethoscope,
    HeartHandshake
} from 'lucide-vue-next'

import { useRouter } from 'vue-router'

const router = useRouter()

// Categorías principales de PetZone
const categorias = [
    {
        nombre: 'Perros',
        descripcion: 'Alimentos, juguetes y accesorios para perros.',
        icono: Dog,
        ruta: '/productos',
        query: { mascota: 'Perros' }
    },
    {
        nombre: 'Gatos',
        descripcion: 'Productos especiales para consentir a tu gato.',
        icono: Cat,
        ruta: '/productos',
        query: { mascota: 'Gatos' }
    },
    {
        nombre: 'Accesorios',
        descripcion: 'Collares, camas, correas y mucho más.',
        icono: ShoppingBag,
        ruta: '/productos',
        query: { categoria: 'Accesorios' }
    },
    {
        nombre: 'Veterinaria',
        descripcion: 'Servicios y cuidado profesional para tu mascota.',
        icono: Stethoscope,
        ruta: '/veterinaria'
    },
    {
        nombre: 'Adopciones',
        descripcion: 'Encuentra a tu nuevo compañero y dale una segunda oportunidad.',
        icono: HeartHandshake,
        ruta: '/adopciones'
    }
]

// Navegar a la categoría seleccionada
function irCategoria(categoria) {

    router.push({
        path: categoria.ruta,
        query: categoria.query || {}
    })

}
</script>

<template>

    <section class="categorias contenedor">

        <!-- Encabezado -->

        <div class="encabezado-seccion">

            <span class="subtitulo">

                CATEGORÍAS

            </span>

            <h2>

                Explora nuestras categorías principales

            </h2>

            <p>

                Descubre todo lo que tenemos preparado
                para el bienestar, la diversión y el
                cuidado de tus mascotas.

            </p>

        </div>

        <!-- Tarjetas de categorías -->

        <div class="grid-categorias">

            <article
                class="card-categoria"
                v-for="categoria in categorias"
                :key="categoria.nombre"
            >

                <div class="icono-categoria">

                    <component
                        :is="categoria.icono"
                        :size="34"
                    />

                </div>

                <h3>{{ categoria.nombre }}</h3>

                <p>{{ categoria.descripcion }}</p>

                <button
                    type="button"
                    class="btn-categoria"
                    @click="irCategoria(categoria)"
                >

                    Ver más

                </button>

            </article>

        </div>

    </section>

</template>

<style scoped>

.categorias {
    padding: 30px 0 70px;
}

.encabezado-seccion {
    text-align: center;
    max-width: 700px;
    margin: 0 auto 40px;
}

.subtitulo {
    display: inline-block;
    margin-bottom: 12px;
    color: var(--color-secundario);
    font-size: 13px;
    font-weight: 700;
    letter-spacing: 1px;
}

.encabezado-seccion h2 {
    font-size: clamp(28px, 3vw, 40px);
    color: var(--color-primario);
    margin-bottom: 14px;
}

.encabezado-seccion p {
    color: var(--color-texto-secundario);
    font-size: 16px;
    line-height: 1.8;
}

/* Distribución de las cinco categorías */

.grid-categorias {
    display: grid;
    grid-template-columns: repeat(5, minmax(0, 1fr));
    align-items: stretch;
    gap: 18px;
}

/* Tarjetas */

.card-categoria {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    min-width: 0;
    background-color: var(--color-blanco);
    border: 1px solid var(--color-borde);
    border-radius: 18px;
    padding: 28px 20px;
    box-shadow: var(--sombra);
    transition: var(--transicion);
}

.card-categoria:hover {
    transform: translateY(-6px);
}

/* Iconos */

.icono-categoria {
    width: 68px;
    height: 68px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 18px;
    border-radius: 16px;
    background-color: #eef4fb;
    color: var(--color-primario);
}

/* Información */

.card-categoria h3 {
    font-size: 20px;
    color: var(--color-primario);
    margin-bottom: 10px;
    overflow-wrap: anywhere;
}

.card-categoria p {
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.7;
    margin-bottom: 18px;
}

/* Botones */

.btn-categoria {
    margin-top: auto;
    padding: 12px 18px;
    border: none;
    border-radius: 10px;
    background-color: var(--color-secundario);
    color: var(--color-blanco);
    font-size: 14px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-categoria:hover {
    background-color: #e77d38;
}

.btn-categoria:focus-visible {
    outline: 2px solid var(--color-primario);
    outline-offset: 3px;
}

/* Diseño responsive para pantallas medianas */

@media (max-width: 1150px) {

    .grid-categorias {
        grid-template-columns: repeat(6, minmax(0, 1fr));
    }

    .card-categoria {
        grid-column: span 2;
    }

    .card-categoria:nth-child(4) {
        grid-column: 2 / 4;
    }

    .card-categoria:nth-child(5) {
        grid-column: 4 / 6;
    }

}

/* Diseño responsive para tablets */

@media (max-width: 800px) {

    .grid-categorias {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    .card-categoria,
    .card-categoria:nth-child(4) {
        grid-column: auto;
    }

    .card-categoria:nth-child(5) {
        grid-column: 1 / -1;
    }

}

/* Diseño responsive para celulares */

@media (max-width: 600px) {

    .grid-categorias {
        grid-template-columns: 1fr;
    }

    .card-categoria,
    .card-categoria:nth-child(4),
    .card-categoria:nth-child(5) {
        grid-column: auto;
        padding: 24px 18px;
    }

}

@media (prefers-reduced-motion: reduce) {

    .card-categoria,
    .btn-categoria {
        transition: none;
    }

    .card-categoria:hover {
        transform: none;
    }

}

</style>
