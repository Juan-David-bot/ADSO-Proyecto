
<script setup>
import { RouterView, RouterLink } from 'vue-router'

import {
    PawPrint,
    ShoppingBag,
    LayoutDashboard,
    Stethoscope,
    HeartHandshake,
    ShieldCheck
} from 'lucide-vue-next'

// Características del panel administrativo
const caracteristicas = [
    {
        nombre: 'Gestión comercial',
        descripcion: 'Productos, inventario, pedidos y ventas.',
        icono: ShoppingBag
    },
    {
        nombre: 'Control administrativo',
        descripcion: 'Clientes, empleados y reportes.',
        icono: LayoutDashboard
    },
    {
        nombre: 'Servicios veterinarios',
        descripcion: 'Citas, mascotas y atención veterinaria.',
        icono: Stethoscope
    },
    {
        nombre: 'Adopciones responsables',
        descripcion: 'Solicitudes, entrevistas y seguimiento.',
        icono: HeartHandshake
    }
]

const anioActual = new Date().getFullYear()
</script>

<template>

    <div class="admin-auth-layout">

        <!-- Panel informativo -->

        <aside class="panel-informativo">

            <!-- Decoración -->

            <div
                class="circulo-decorativo circulo-uno"
                aria-hidden="true"
            ></div>

            <div
                class="circulo-decorativo circulo-dos"
                aria-hidden="true"
            ></div>

            <!-- Identidad -->

            <RouterLink
                to="/"
                class="marca"
                aria-label="Regresar a PetZone"
            >

                <div class="marca-icono">

                    <PawPrint :size="34" />

                </div>

                <div class="marca-texto">

                    <strong>PetZone</strong>

                    <span>Panel administrativo</span>

                </div>

            </RouterLink>

            <!-- Información principal -->

            <div class="contenido-informativo">

                <span class="etiqueta">

                    <ShieldCheck :size="16" />

                    PLATAFORMA DE GESTIÓN INTERNA

                </span>

                <h1>
                    Gestiona PetZone desde un solo lugar.
                </h1>

                <p class="descripcion-principal">

                    Una plataforma diseñada para facilitar
                    la administración del negocio y brindar
                    un mejor servicio a nuestros clientes
                    y sus mascotas.

                </p>

                <!-- Características -->

                <div class="caracteristicas">

                    <article
                        v-for="item in caracteristicas"
                        :key="item.nombre"
                        class="caracteristica"
                    >

                        <div class="caracteristica-icono">

                            <component
                                :is="item.icono"
                                :size="23"
                            />

                        </div>

                        <div class="caracteristica-texto">

                            <h2>{{ item.nombre }}</h2>

                            <p>{{ item.descripcion }}</p>

                        </div>

                    </article>

                </div>

            </div>

            <!-- Pie de página -->

            <footer class="panel-footer">

                <p>
                    © {{ anioActual }} PetZone
                </p>

                <span>
                    Plataforma de uso interno
                </span>

            </footer>

        </aside>

        <!-- Área de autenticación -->

        <main class="panel-autenticacion">

            <div class="contenido-autenticacion">

                <RouterView />

            </div>

        </main>

    </div>

</template>

<style scoped>

/* Contenedor general */

.admin-auth-layout {
    display: grid;
    grid-template-columns: minmax(0, 45%) minmax(0, 55%);
    min-height: 100vh;
    min-height: 100dvh;
    background-color: #FFFFFF;
    color: #1E293B;
}

/* Panel informativo */

.panel-informativo {
    position: relative;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    gap: 45px;
    min-width: 0;
    padding: 45px 55px;
    background: linear-gradient(
        145deg,
        #173B63,
        #102B48
    );
    color: white;
    overflow: hidden;
}

.panel-informativo > *:not(.circulo-decorativo) {
    position: relative;
    z-index: 1;
}

/* Decoraciones */

.circulo-decorativo {
    position: absolute;
    border: 1px solid rgba(255, 255, 255, 0.07);
    border-radius: 50%;
    pointer-events: none;
}

.circulo-uno {
    width: 420px;
    height: 420px;
    top: -200px;
    right: -180px;
}

.circulo-dos {
    width: 550px;
    height: 550px;
    bottom: -350px;
    left: -220px;
}

/* Marca */

.marca {
    display: inline-flex;
    align-items: center;
    align-self: flex-start;
    gap: 15px;
    color: white;
    text-decoration: none;
}

.marca-icono {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 58px;
    height: 58px;
    background-color: rgba(255, 145, 77, 0.15);
    color: #FF914D;
    border-radius: 15px;
}

.marca-texto {
    display: flex;
    flex-direction: column;
    gap: 6px;
}

.marca-texto strong {
    color: white;
    font-size: 31px;
    font-weight: 800;
    letter-spacing: -0.5px;
}

.marca-texto span {
    color: #CBD5E1;
    font-size: 12px;
}

/* Información principal */

.contenido-informativo {
    max-width: 580px;
}

.etiqueta {
    display: inline-flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 8px;
    margin-bottom: 20px;
    color: #FFB477;
    font-size: 11px;
    font-weight: 700;
    letter-spacing: 0.7px;
}

.contenido-informativo h1 {
    margin-bottom: 22px;
    color: white;
    font-family: var(--fuente-titulos);
    font-size: clamp(30px, 3.5vw, 48px);
    font-weight: 800;
    line-height: 1.25;
}

.descripcion-principal {
    max-width: 490px;
    margin-bottom: 35px;
    color: #CBD5E1;
    font-size: 15px;
    line-height: 1.9;
}

/* Características */

.caracteristicas {
    display: flex;
    flex-direction: column;
    gap: 22px;
}

.caracteristica {
    display: flex;
    align-items: center;
    gap: 15px;
}

.caracteristica-icono {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 48px;
    height: 48px;
    flex-shrink: 0;
    background-color: rgba(255, 255, 255, 0.08);
    color: #FFB477;
    border: 1px solid rgba(255, 255, 255, 0.1);
    border-radius: 11px;
}

.caracteristica-texto h2 {
    margin-bottom: 6px;
    color: white;
    font-size: 14px;
    font-weight: 600;
}

.caracteristica-texto p {
    color: #B6C9DF;
    font-size: 12px;
    line-height: 1.6;
}

/* Pie de página */

.panel-footer {
    display: flex;
    flex-direction: column;
    gap: 8px;
    color: #B6C9DF;
    font-size: 12px;
}

.panel-footer span {
    font-size: 11px;
}

/* Panel de autenticación */

.panel-autenticacion {
    display: flex;
    align-items: center;
    justify-content: center;
    min-width: 0;
    padding: 45px;
    background-color: white;
}

.contenido-autenticacion {
    width: 100%;
    max-width: 450px;
}

/* Accesibilidad */

.marca:focus-visible {
    outline: 2px solid #FF914D;
    outline-offset: 5px;
    border-radius: 10px;
}

/* Responsive */

@media (max-width: 1100px) {

    .panel-informativo {
        padding: 35px;
    }

    .panel-autenticacion {
        padding: 35px;
    }

}

@media (max-width: 800px) {

    .admin-auth-layout {
        grid-template-columns: 1fr;
    }

    .panel-informativo {
        gap: 25px;
        padding: 30px;
    }

    .contenido-informativo h1 {
        margin-bottom: 0;
        font-size: 27px;
    }

    .etiqueta {
        margin-bottom: 12px;
    }

    .descripcion-principal,
    .caracteristicas,
    .panel-footer {
        display: none;
    }

    .panel-autenticacion {
        padding: 40px 25px;
    }

}

@media (max-width: 450px) {

    .panel-informativo {
        padding: 23px;
    }

    .marca-icono {
        width: 46px;
        height: 46px;
    }

    .marca-texto strong {
        font-size: 26px;
    }

    .contenido-informativo h1 {
        font-size: 24px;
    }

    .panel-autenticacion {
        padding: 30px 20px;
    }

}

</style>
