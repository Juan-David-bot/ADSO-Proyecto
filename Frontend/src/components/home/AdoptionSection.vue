
<script setup>
import {
    HeartHandshake,
    Heart,
    PawPrint,
    ArrowRight
} from 'lucide-vue-next'

// Cargar la imagen cuando esté disponible
const imagenes = import.meta.glob(
    '../../assets/img/banners/adopciones.png',
    {
        eager: true,
        query: '?url',
        import: 'default'
    }
)

const imagenAdopcion =
    imagenes['../../assets/img/banners/adopciones.png'] || null
</script>

<template>

    <section class="adopciones contenedor">

        <div class="adopciones-content">

            <!-- Información de adopciones -->

            <div class="adopciones-info">

                <span class="etiqueta">

                    <HeartHandshake :size="18" />

                    UNA SEGUNDA OPORTUNIDAD

                </span>

                <h2>
                    Un hogar puede cambiar
                    <span>una vida.</span>
                </h2>

                <p class="descripcion">
                    Hay mascotas esperando una familia que
                    les brinde amor, cuidado y una nueva
                    oportunidad. Anímate a conocerlas y
                    encuentra a tu próximo compañero de vida.
                </p>

                <button
                    class="btn-adopcion"
                    type="button"
                >

                    <Heart :size="20" />

                    Conoce a nuestras mascotas

                    <ArrowRight :size="19" />

                </button>

                <div class="mensaje">

                    <PawPrint :size="19" />

                    <span>
                        Adopta con amor y responsabilidad.
                    </span>

                </div>

            </div>

            <!-- Imagen de adopciones -->

            <div class="adopciones-imagen">

                <div class="circulo-decorativo"></div>

                <img
                    v-if="imagenAdopcion"
                    :src="imagenAdopcion"
                    alt="Perro y gato esperando un hogar"
                >

                <HeartHandshake
                    v-else
                    :size="110"
                    class="icono-provisional"
                />

            </div>

        </div>

    </section>

</template>

<style scoped>

/* Sección principal */

.adopciones {
    padding: 10px 0 70px;
}

.adopciones-content {
    position: relative;
    display: grid;
    grid-template-columns: 1.1fr 1fr;
    align-items: center;
    min-height: 420px;
    background: linear-gradient(
        120deg,
        #FFF0E5,
        #FFE2CB
    );
    border-radius: 24px;
    overflow: hidden;
}

/* Información */

.adopciones-info {
    padding: 55px;
    position: relative;
    z-index: 2;
}

.etiqueta {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    padding: 9px 16px;
    border-radius: 30px;
    background-color: #FFFFFF;
    color: #B85B20;
    font-size: 12px;
    font-weight: 700;
    letter-spacing: 0.8px;
    margin-bottom: 20px;
}

.adopciones-info h2 {
    font-size: clamp(32px, 4vw, 50px);
    line-height: 1.2;
    color: var(--color-primario);
    font-weight: 800;
    margin-bottom: 20px;
}

.adopciones-info h2 span {
    display: block;
    color: #D97732;
}

.descripcion {
    max-width: 490px;
    color: var(--color-texto-secundario);
    font-size: 16px;
    line-height: 1.8;
    margin-bottom: 28px;
}

/* Botón */

.btn-adopcion {
    display: inline-flex;
    justify-content: center;
    align-items: center;
    gap: 10px;
    padding: 16px 22px;
    background-color: var(--color-primario);
    color: var(--color-blanco);
    border: none;
    border-radius: 10px;
    font-size: 14px;
    font-weight: 600;
    transition: var(--transicion);
}

.btn-adopcion:hover {
    background-color: #102D4D;
    transform: translateY(-3px);
}

/* Mensaje inferior */

.mensaje {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-top: 25px;
    color: #B85B20;
    font-size: 13px;
    font-weight: 600;
}

/* Imagen */

.adopciones-imagen {
    position: relative;
    display: flex;
    align-items: flex-end;
    justify-content: center;
    align-self: stretch;
    min-height: 400px;
}

.adopciones-imagen img {
    position: relative;
    width: 95%;
    max-height: 440px;
    object-fit: contain;
    z-index: 1;
}

.circulo-decorativo {
    position: absolute;
    width: 80%;
    aspect-ratio: 1;
    background-color: #FFD1AE;
    border-radius: 50%;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
}

.icono-provisional {
    position: relative;
    align-self: center;
    color: #B85B20;
    z-index: 1;
}

/* Diseño responsive */

@media (max-width: 900px) {

    .adopciones-info {
        padding: 35px;
    }

}

@media (max-width: 768px) {

    .adopciones-content {
        grid-template-columns: 1fr;
    }

    .adopciones-info {
        padding: 35px 25px;
        text-align: center;
    }

    .descripcion {
        margin-left: auto;
        margin-right: auto;
    }

    .mensaje {
        justify-content: center;
    }

    .adopciones-imagen {
        min-height: 280px;
    }

    .adopciones-imagen img {
        max-height: 330px;
    }

    .circulo-decorativo {
        max-width: 280px;
    }

}

@media (max-width: 480px) {

    .btn-adopcion {
        width: 100%;
        font-size: 12px;
        padding: 15px 10px;
    }

}

</style>
