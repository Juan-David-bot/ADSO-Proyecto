
<script setup>
import {
    Dog,
    Cat,
    ShoppingBag,
    Stethoscope
} from 'lucide-vue-next'

import { useRouter } from 'vue-router'

const router = useRouter()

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

.grid-categorias {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 22px;
}

.card-categoria {
    background-color: var(--color-blanco);
    border: 1px solid var(--color-borde);
    border-radius: 18px;
    padding: 28px 22px;
    box-shadow: var(--sombra);
    transition: var(--transicion);
}

.card-categoria:hover {
    transform: translateY(-6px);
}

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

.card-categoria h3 {
    font-size: 22px;
    color: var(--color-primario);
    margin-bottom: 10px;
}

.card-categoria p {
    color: var(--color-texto-secundario);
    font-size: 15px;
    line-height: 1.7;
    margin-bottom: 18px;
}

.btn-categoria {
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

/* Diseño responsive */

@media (max-width: 1024px) {

    .grid-categorias {
        grid-template-columns: repeat(2, 1fr);
    }

}

@media (max-width: 600px) {

    .grid-categorias {
        grid-template-columns: 1fr;
    }

    .card-categoria {
        padding: 24px 18px;
    }

}

</style>
