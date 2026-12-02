
<script setup>
import { ArrowRight } from 'lucide-vue-next'
import ProductCard from '../products/ProductCard.vue'
import royalCanin from '../../assets/img/productos/royal-canin.png'
import proPlan from '../../assets/img/productos/pro-plan.png'
import camaMascota from '../../assets/img/productos/cama-mascota.png'
import juguetePerro from '../../assets/img/productos/juguete-perro.png'

const productos = [
    {
        id: 1,
        nombre: 'Royal Canin Medium Adult',
        categoria: 'Alimentos para perros',
        precio: 89900,
        precioAnterior: 105000,
        descuento: 14,
        calificacion: 5,
        imagen: royalCanin
    },
    {
        id: 2,
        nombre: 'Pro Plan Adult Cat',
        categoria: 'Alimentos para gatos',
        precio: 65900,
        calificacion: 5,
        imagen: proPlan
    },
    {
        id: 3,
        nombre: 'Cama confortable para mascotas',
        categoria: 'Accesorios',
        precio: 79900,
        calificacion: 4,
        imagen: camaMascota
    },
    {
        id: 4,
        nombre: 'Juguete interactivo para perros',
        categoria: 'Juguetes',
        precio: 24900,
        calificacion: 5,
        imagen: juguetePerro
    }
]
</script>

<template>

    <section class="destacados contenedor">

        <div class="encabezado">

            <div>
                <span class="subtitulo">
                    LOS FAVORITOS DE TODOS
                </span>

                <h2>Productos destacados</h2>

                <p>
                    Todo lo que necesitas para consentir
                    a tu mascota.
                </p>
            </div>

            <button type="button" class="btn-ver-todos">

                Ver todos los productos

                <ArrowRight :size="18" />

            </button>

        </div>

        <div class="grid-productos">

            <ProductCard
                v-for="producto in productos"
                :key="producto.id"
                :producto="producto"
            />

        </div>

    </section>

</template>

<style scoped>

.destacados {
    padding: 35px 0 70px;
}

.encabezado {
    display: flex;
    justify-content: space-between;
    align-items: flex-end;
    gap: 20px;
    margin-bottom: 30px;
}

.subtitulo {
    display: block;
    color: #C65F20;
    font-size: 12px;
    font-weight: 700;
    letter-spacing: 1px;
    margin-bottom: 8px;
}

.encabezado h2 {
    color: var(--color-primario);
    font-size: clamp(27px, 3vw, 38px);
    margin-bottom: 8px;
}

.encabezado p {
    color: var(--color-texto-secundario);
    font-size: 15px;
}

.btn-ver-todos {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 12px 0;
    border: none;
    background: transparent;
    color: var(--color-primario);
    font-size: 14px;
    font-weight: 600;
}

.btn-ver-todos:hover {
    color: #C65F20;
}

.grid-productos {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 22px;
}

@media (max-width: 1100px) {

    .grid-productos {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

}

@media (max-width: 600px) {

    .encabezado {
        flex-direction: column;
        align-items: flex-start;
    }

    .grid-productos {
        grid-template-columns: 1fr;
    }

}

</style>
