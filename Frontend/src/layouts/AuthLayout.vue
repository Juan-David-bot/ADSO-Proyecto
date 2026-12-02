
<script setup>
import { RouterView, RouterLink } from 'vue-router'
import {
    PawPrint,
    ArrowLeft,
    Heart
} from 'lucide-vue-next'

// Cargar imagen cuando esté disponible
const imagenes = import.meta.glob(
    '../assets/img/auth/auth-petzone.png',
    {
        eager: true,
        query: '?url',
        import: 'default'
    }
)

const imagenAuth =
    imagenes['../assets/img/auth/auth-petzone.png'] || null
</script>

<template>

    <div class="auth-layout">

        <!-- Panel izquierdo -->

        <aside class="panel-visual">

            <RouterLink to="/" class="logo">

                <PawPrint :size="40" />

                <span>
                    Pet<span class="logo-zone">Zone</span>
                </span>

            </RouterLink>

            <div class="contenido-visual">

                <span class="etiqueta">

                    <Heart :size="16" />

                    BIENVENIDO A NUESTRA FAMILIA

                </span>

                <h2>
                    El amor por ellos
                    <span>nos une.</span>
                </h2>

                <p>
                    Una comunidad creada para quienes
                    aman a sus mascotas. Descubre todo
                    lo que tenemos preparado para ti.
                </p>

            </div>

            <!-- Imagen de las mascotas -->

            <div class="imagen-auth">

                <div class="circulo-decorativo"></div>

                <img
                    v-if="imagenAuth"
                    :src="imagenAuth"
                    alt="Mascotas de PetZone"
                >

                <PawPrint
                    v-else
                    :size="140"
                    class="icono-provisional"
                />

            </div>

            <div class="mensaje-inferior">

                <Heart :size="16" />

                Cuidamos a quienes más quieres.

            </div>

        </aside>

        <!-- Panel derecho -->

        <main class="panel-formulario">

            <RouterLink to="/" class="volver-inicio">

                <ArrowLeft :size="18" />

                Volver al inicio

            </RouterLink>

            <div class="formulario-contenedor">

                <RouterView />

            </div>

        </main>

    </div>

</template>

<style scoped>

/* Estructura principal */

.auth-layout {
    display: grid;
    grid-template-columns: 45% 55%;
    min-height: 100vh;
}

/* Panel izquierdo */

.panel-visual {
    position: relative;
    display: flex;
    flex-direction: column;
    min-height: 100vh;
    padding: 40px 50px;
    background: linear-gradient(
        145deg,
        #173B63,
        #102D4D
    );
    color: white;
    overflow: hidden;
}

/* Logo */

.logo {
    display: inline-flex;
    align-items: center;
    align-self: flex-start;
    gap: 10px;
    color: var(--color-secundario);
    font-family: var(--fuente-titulos);
    font-size: 34px;
    font-weight: 800;
}

.logo > span {
    color: white;
}

.logo-zone {
    color: var(--color-secundario);
}

/* Información */

.contenido-visual {
    position: relative;
    z-index: 2;
    margin-top: 55px;
}

.etiqueta {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    padding: 8px 13px;
    background-color: rgba(255, 255, 255, 0.1);
    border-radius: 30px;
    color: #FFC69F;
    font-size: 11px;
    font-weight: 600;
    letter-spacing: 0.5px;
    margin-bottom: 22px;
}

.contenido-visual h2 {
    font-size: clamp(34px, 4vw, 56px);
    font-weight: 800;
    line-height: 1.2;
    margin-bottom: 20px;
}

.contenido-visual h2 span {
    display: block;
    color: var(--color-secundario);
}

.contenido-visual p {
    max-width: 430px;
    color: #DCE6F1;
    font-size: 15px;
    line-height: 1.8;
}

/* Imagen */

.imagen-auth {
    position: relative;
    display: flex;
    justify-content: center;
    align-items: flex-end;
    flex: 1;
    min-height: 310px;
    margin-top: 25px;
}

.imagen-auth img {
    position: relative;
    z-index: 1;
    width: 100%;
    max-height: 390px;
    object-fit: contain;
}

.circulo-decorativo {
    position: absolute;
    width: 85%;
    max-width: 360px;
    aspect-ratio: 1;
    border-radius: 50%;
    background-color: rgba(255, 255, 255, 0.08);
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
}

.icono-provisional {
    position: relative;
    z-index: 1;
    align-self: center;
    color: #FFB584;
}

/* Mensaje inferior */

.mensaje-inferior {
    display: flex;
    align-items: center;
    gap: 8px;
    color: #CBD5E1;
    font-size: 13px;
    margin-top: 25px;
}

.mensaje-inferior svg {
    color: var(--color-secundario);
}

/* Panel derecho */

.panel-formulario {
    position: relative;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    background-color: var(--color-blanco);
    padding: 85px 50px 45px;
}

.volver-inicio {
    position: absolute;
    top: 30px;
    right: 40px;
    display: flex;
    align-items: center;
    gap: 8px;
    color: var(--color-texto-secundario);
    font-size: 14px;
    font-weight: 500;
    transition: var(--transicion);
}

.volver-inicio:hover {
    color: var(--color-primario);
}

.formulario-contenedor {
    width: 100%;
    max-width: 490px;
}

/* Diseño responsive */

@media (max-width: 1000px) {

    .panel-visual {
        padding: 35px;
    }

    .panel-formulario {
        padding: 85px 30px 40px;
    }

}

@media (max-width: 768px) {

    .auth-layout {
        grid-template-columns: 1fr;
    }

    .panel-visual {
        min-height: auto;
        padding: 30px 25px;
    }

    .contenido-visual {
        margin-top: 25px;
    }

    .contenido-visual h2 {
        font-size: 32px;
    }

    .imagen-auth,
    .mensaje-inferior {
        display: none;
    }

    .panel-formulario {
        padding: 80px 25px 40px;
    }

    .volver-inicio {
        top: 25px;
        right: 25px;
    }

}

</style>
