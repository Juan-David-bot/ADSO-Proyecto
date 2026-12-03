
<script setup>
import { ref, watch } from 'vue'
import { RouterLink } from 'vue-router'

import {
    ChevronRight,
    Heart,
    Trash2,
    ArrowRight,
    ArrowLeft,
    AlertTriangle,
    X
} from 'lucide-vue-next'

import ProductCard from '../../components/products/ProductCard.vue'
import { useFavoritosStore } from '../../stores/favoritos'

// Conectar con Pinia
const favoritos = useFavoritosStore()

// Controlar la ventana de confirmación
const mostrarConfirmacion = ref(false)

// Limpiar todos los favoritos
function confirmarLimpieza() {

    favoritos.limpiarFavoritos()

    mostrarConfirmacion.value = false

}

// Cerrar la confirmación si la lista queda vacía
watch(
    () => favoritos.favoritosVacios,
    (vacios) => {

        if (vacios) {
            mostrarConfirmacion.value = false
        }

    }
)
</script>

<template>

    <section class="favoritos contenedor">

        <!-- Ruta de navegación -->

        <div class="breadcrumb">

            <RouterLink to="/">Inicio</RouterLink>

            <ChevronRight :size="15" />

            <span>Favoritos</span>

        </div>

        <!-- Banner de favoritos -->

        <div class="favoritos-banner">

            <div class="banner-informacion">

                <span class="etiqueta">
                    TUS PRODUCTOS PREFERIDOS
                </span>

                <h1>Mis favoritos</h1>

                <p>
                    Guarda todo lo que te gusta para tu mascota
                    en un solo lugar.
                </p>

            </div>

            <div class="banner-icono">

                <Heart
                    :size="65"
                    :stroke-width="1.5"
                />

            </div>

        </div>

        <!-- Favoritos disponibles -->

        <div
            v-if="!favoritos.favoritosVacios"
            class="favoritos-contenido"
        >

            <!-- Encabezado de resultados -->

            <div class="encabezado-favoritos">

                <div class="informacion-resultados">

                    <h2>Productos guardados</h2>

                    <p>

                        Tienes

                        <strong>
                            {{ favoritos.totalFavoritos }}
                        </strong>

                        {{ favoritos.totalFavoritos === 1
                            ? 'producto guardado'
                            : 'productos guardados' }}

                        en tus favoritos.

                    </p>

                </div>

                <button
                    type="button"
                    class="btn-limpiar"
                    @click="mostrarConfirmacion = true"
                >

                    <Trash2 :size="18" />

                    Limpiar favoritos

                </button>

            </div>

            <!-- Tarjetas de productos favoritos -->

            <TransitionGroup
                name="lista"
                tag="div"
                class="grid-favoritos"
            >

                <ProductCard
                    v-for="producto in favoritos.productosFavoritos"
                    :key="producto.id"
                    :producto="producto"
                />

            </TransitionGroup>

            <!-- Regresar al catálogo -->

            <div class="acciones-inferiores">

                <RouterLink
                    to="/productos"
                    class="btn-seguir"
                >

                    <ArrowLeft :size="19" />

                    Seguir explorando productos

                </RouterLink>

            </div>

        </div>

        <!-- Lista de favoritos vacía -->

        <div v-else class="favoritos-vacios">

            <div class="icono-vacio">

                <Heart
                    :size="75"
                    :stroke-width="1.5"
                />

            </div>

            <h2>Todavía no tienes favoritos</h2>

            <p>

                Explora nuestro catálogo y presiona el corazón
                de los productos que más te gusten.

                Aquí podrás encontrarlos cuando quieras.

            </p>

            <RouterLink
                to="/productos"
                class="btn-explorar"
            >

                Explorar productos

                <ArrowRight :size="20" />

            </RouterLink>

        </div>

        <!-- Ventana de confirmación -->

        <Teleport to="body">

            <Transition name="modal">

                <div
                    v-if="mostrarConfirmacion"
                    class="modal-fondo"
                    @click.self="mostrarConfirmacion = false"
                    @keydown.esc="mostrarConfirmacion = false"
                >

                    <div
                        class="modal-contenido"
                        role="dialog"
                        aria-modal="true"
                        aria-labelledby="titulo-confirmacion"
                    >

                        <button
                            type="button"
                            class="btn-cerrar"
                            aria-label="Cerrar confirmación"
                            @click="mostrarConfirmacion = false"
                        >

                            <X :size="22" />

                        </button>

                        <div class="icono-alerta">

                            <AlertTriangle :size="38" />

                        </div>

                        <h2 id="titulo-confirmacion">

                            ¿Limpiar tus favoritos?

                        </h2>

                        <p>

                            Se eliminarán todos los productos
                            guardados en tus favoritos.

                            Los productos de tu carrito no se
                            verán afectados.

                        </p>

                        <div class="modal-acciones">

                            <button
                                type="button"
                                class="btn-cancelar"
                                @click="mostrarConfirmacion = false"
                            >

                                Cancelar

                            </button>

                            <button
                                type="button"
                                class="btn-confirmar"
                                @click="confirmarLimpieza"
                            >

                                Eliminar favoritos

                            </button>

                        </div>

                    </div>

                </div>

            </Transition>

        </Teleport>

    </section>

</template>

<style scoped>

/* Sección principal */

.favoritos {
    padding-top: 25px;
    padding-bottom: 70px;
}

/* Ruta de navegación */

.breadcrumb {
    display: flex;
    align-items: center;
    gap: 8px;
    color: var(--color-texto-secundario);
    font-size: 13px;
    margin-bottom: 22px;
}

.breadcrumb a:hover {
    color: var(--color-primario);
}

.breadcrumb span {
    color: var(--color-primario);
    font-weight: 600;
}

/* Banner de favoritos */

.favoritos-banner {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 25px;
    background: linear-gradient(
        120deg,
        #E8EFF7,
        #D7E5F3
    );
    padding: 40px;
    border-radius: 22px;
    margin-bottom: 35px;
}

.etiqueta {
    display: block;
    color: #B85B20;
    font-size: 12px;
    font-weight: 700;
    letter-spacing: 1px;
    margin-bottom: 8px;
}

.banner-informacion h1 {
    color: var(--color-primario);
    font-size: clamp(30px, 4vw, 45px);
    margin-bottom: 12px;
}

.banner-informacion p {
    color: var(--color-texto-secundario);
    font-size: 15px;
    line-height: 1.7;
}

.banner-icono {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 115px;
    height: 115px;
    flex-shrink: 0;
    background-color: rgba(255, 255, 255, 0.65);
    border-radius: 50%;
    color: #E53935;
}

/* Encabezado de resultados */

.encabezado-favoritos {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 20px;
    margin-bottom: 25px;
}

.informacion-resultados h2 {
    color: var(--color-primario);
    font-size: 24px;
    margin-bottom: 7px;
}

.informacion-resultados p {
    color: var(--color-texto-secundario);
    font-size: 14px;
}

.informacion-resultados strong {
    color: var(--color-primario);
}

/* Botón limpiar favoritos */

.btn-limpiar {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    padding: 12px 16px;
    border: 1px solid #F5B9B9;
    border-radius: 10px;
    color: #DC2626;
    background-color: transparent;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-limpiar:hover {
    background-color: #FFF1F1;
    border-color: #DC2626;
}

/* Distribución de productos */

.grid-favoritos {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 22px;
}

/* Animaciones de las tarjetas */

.lista-move,
.lista-enter-active,
.lista-leave-active {
    transition: all 0.3s ease;
}

.lista-enter-from,
.lista-leave-to {
    opacity: 0;
    transform: scale(0.95);
}

/* Acciones inferiores */

.acciones-inferiores {
    display: flex;
    justify-content: flex-start;
    margin-top: 35px;
}

.btn-seguir {
    display: inline-flex;
    align-items: center;
    gap: 9px;
    color: var(--color-primario);
    font-size: 14px;
    font-weight: 600;
    text-decoration: none;
    transition: var(--transicion);
}

.btn-seguir:hover {
    color: #C65F20;
}

/* Favoritos vacíos */

.favoritos-vacios {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    min-height: 430px;
    padding: 45px 25px;
    background-color: var(--color-blanco);
    border: 1px solid var(--color-borde);
    border-radius: 22px;
    text-align: center;
}

.icono-vacio {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 145px;
    height: 145px;
    background-color: #FFF1F1;
    color: #E53935;
    border-radius: 50%;
    margin-bottom: 25px;
}

.favoritos-vacios h2 {
    color: var(--color-primario);
    font-size: 28px;
    margin-bottom: 15px;
}

.favoritos-vacios p {
    max-width: 480px;
    color: var(--color-texto-secundario);
    font-size: 15px;
    line-height: 1.8;
    margin-bottom: 28px;
}

/* Botón explorar */

.btn-explorar {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    padding: 15px 25px;
    background-color: var(--color-primario);
    color: white;
    border-radius: 10px;
    font-size: 14px;
    font-weight: 600;
    text-decoration: none;
    transition: var(--transicion);
}

.btn-explorar:hover {
    background-color: #102D4D;
}

/* Ventana de confirmación */

.modal-fondo {
    position: fixed;
    inset: 0;
    z-index: 9999;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 20px;
    background-color: rgba(15, 23, 42, 0.55);
    backdrop-filter: blur(3px);
}

.modal-contenido {
    position: relative;
    width: 100%;
    max-width: 430px;
    padding: 35px;
    background-color: white;
    border-radius: 20px;
    text-align: center;
    box-shadow: 0 15px 50px rgba(0, 0, 0, 0.15);
}

.btn-cerrar {
    position: absolute;
    top: 15px;
    right: 15px;
    display: flex;
    align-items: center;
    justify-content: center;
    border: none;
    background-color: transparent;
    color: #64748B;
    cursor: pointer;
}

.icono-alerta {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 75px;
    height: 75px;
    background-color: #FDECEC;
    color: #DC2626;
    border-radius: 50%;
    margin: 0 auto 20px;
}

.modal-contenido h2 {
    color: var(--color-primario);
    font-size: 23px;
    margin-bottom: 12px;
}

.modal-contenido p {
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.7;
    margin-bottom: 25px;
}

.modal-acciones {
    display: flex;
    gap: 12px;
}

.btn-cancelar,
.btn-confirmar {
    flex: 1;
    padding: 13px 10px;
    border-radius: 9px;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-cancelar {
    border: 1px solid var(--color-borde);
    background-color: white;
    color: var(--color-primario);
}

.btn-cancelar:hover {
    background-color: #F4F7FB;
}

.btn-confirmar {
    border: none;
    background-color: #DC2626;
    color: white;
}

.btn-confirmar:hover {
    background-color: #B91C1C;
}

/* Animación de la ventana */

.modal-enter-active,
.modal-leave-active {
    transition: opacity 0.25s ease;
}

.modal-enter-from,
.modal-leave-to {
    opacity: 0;
}

/* Diseño responsive */

@media (max-width: 1200px) {

    .grid-favoritos {
        grid-template-columns: repeat(3, minmax(0, 1fr));
    }

}

@media (max-width: 900px) {

    .grid-favoritos {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

}

@media (max-width: 650px) {

    .favoritos-banner {
        padding: 25px;
    }

    .banner-icono {
        width: 75px;
        height: 75px;
    }

    .banner-icono svg {
        width: 42px;
        height: 42px;
    }

    .encabezado-favoritos {
        align-items: flex-start;
        flex-direction: column;
    }

    .informacion-resultados h2 {
        font-size: 21px;
    }

    .favoritos-vacios h2 {
        font-size: 24px;
    }

}

@media (max-width: 500px) {

    .grid-favoritos {
        grid-template-columns: 1fr;
    }

    .banner-icono {
        display: none;
    }

    .modal-contenido {
        padding: 25px;
    }

    .modal-acciones {
        flex-direction: column;
    }

}

</style>
