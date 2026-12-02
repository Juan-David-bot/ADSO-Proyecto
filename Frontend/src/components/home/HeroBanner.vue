
<script setup>
import { ArrowRight, PawPrint } from 'lucide-vue-next'

const imagenBanner = new URL(
    '../../assets/img/banners/hero-petzone.png',
    import.meta.url
).href
</script>

<template>

    <section class="hero contenedor">

        <div class="hero-content">

            <!-- Información del banner -->
            <div class="hero-texto">

                <span class="etiqueta">
                    <PawPrint :size="17" />
                    EL MUNDO DE TU MASCOTA
                </span>

                <h1>
                    Porque ellos merecen
                    <span>lo mejor.</span>
                </h1>

                <p>
                    Encuentra alimentos, accesorios y servicios
                    para cuidar a quienes más quieres.
                    Todo en un solo lugar.
                </p>

                <div class="hero-botones">

                    <button class="btn-principal" type="button">
                        Ver productos
                        <ArrowRight :size="20" />
                    </button>

                    <button class="btn-secundario" type="button">
                        Conócenos
                    </button>

                </div>

            </div>

            <!-- Imagen del banner -->
            <div class="hero-imagen">

                <div class="circulo-decorativo"></div>

                <img
                    :src="imagenBanner"
                    alt="Perro y gato de PetZone"
                    @error="$event.target.style.display = 'none'"
                >

            </div>

        </div>

    </section>

</template>

<style scoped>

.hero {
    margin-top: 30px;
    margin-bottom: 40px;
}

.hero-content {
    position: relative;
    display: grid;
    grid-template-columns: 1.1fr 1fr;
    align-items: center;
    min-height: 460px;
    background: linear-gradient(
        120deg,
        #E8EFF7,
        #D7E5F3
    );
    border-radius: 24px;
    overflow: hidden;
}

/* Información del banner */

.hero-texto {
    padding: 55px;
    z-index: 2;
}

.etiqueta {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    background-color: #FFF0E5;
    color: #B85B20;
    padding: 8px 16px;
    border-radius: 30px;
    font-size: 12px;
    font-weight: 700;
    letter-spacing: 1px;
    margin-bottom: 20px;
}

.hero-texto h1 {
    font-size: clamp(36px, 4vw, 58px);
    font-weight: 800;
    line-height: 1.15;
    color: var(--color-primario);
    margin-bottom: 22px;
    letter-spacing: -1.5px;
}

.hero-texto h1 span {
    display: block;
    color: #D97732;
}

.hero-texto p {
    max-width: 480px;
    font-size: 16px;
    color: var(--color-texto-secundario);
    line-height: 1.8;
    margin-bottom: 30px;
}

/* Botones */

.hero-botones {
    display: flex;
    flex-wrap: wrap;
    gap: 15px;
}

.btn-principal,
.btn-secundario {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    padding: 15px 24px;
    border-radius: 10px;
    font-size: 14px;
    font-weight: 600;
    transition: var(--transicion);
}

.btn-principal {
    background-color: var(--color-primario);
    color: var(--color-blanco);
    border: 1px solid var(--color-primario);
}

.btn-principal:hover {
    background-color: #102D4D;
    transform: translateY(-3px);
}

.btn-secundario {
    background-color: transparent;
    color: var(--color-primario);
    border: 1px solid var(--color-primario);
}

.btn-secundario:hover {
    background-color: var(--color-primario);
    color: var(--color-blanco);
}

/* Imagen y decoración */

.hero-imagen {
    position: relative;
    display: flex;
    align-items: flex-end;
    justify-content: center;
    align-self: stretch;
    min-height: 400px;
}

.hero-imagen img {
    position: relative;
    width: 95%;
    max-height: 460px;
    object-fit: contain;
    z-index: 1;
}

.circulo-decorativo {
    position: absolute;
    width: 85%;
    aspect-ratio: 1;
    border-radius: 50%;
    background-color: #BCD3EA;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
}

/* Diseño responsive */

@media (max-width: 900px) {

    .hero-texto {
        padding: 35px;
    }

    .hero-content {
        grid-template-columns: 1fr 1fr;
    }

}

@media (max-width: 768px) {

    .hero-content {
        grid-template-columns: 1fr;
    }

    .hero-texto {
        padding: 35px 25px;
        text-align: center;
    }

    .hero-texto p {
        margin-left: auto;
        margin-right: auto;
    }

    .hero-botones {
        justify-content: center;
    }

    .hero-imagen {
        min-height: 280px;
    }

    .hero-imagen img {
        max-height: 330px;
    }

    .circulo-decorativo {
        max-width: 280px;
    }

}

</style>
