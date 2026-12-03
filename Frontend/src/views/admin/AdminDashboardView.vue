
<script setup>
import {
    PawPrint,
    CalendarDays,
    DollarSign,
    ShoppingCart,
    HeartHandshake,
    Package,
    Users,
    Contact,
    ShoppingBag,
    Stethoscope,
    ArrowRight,
    Info
} from 'lucide-vue-next'

// Fecha actual
const fechaActual = new Intl.DateTimeFormat('es-CO', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
    year: 'numeric'
}).format(new Date())

// Indicadores ficticios
const indicadores = [
    {
        titulo: 'Ventas del mes',
        valor: '$8.450.000',
        icono: DollarSign,
        clase: 'verde'
    },
    {
        titulo: 'Pedidos',
        valor: '124',
        icono: ShoppingCart,
        clase: 'azul'
    },
    {
        titulo: 'Citas veterinarias',
        valor: '38',
        icono: CalendarDays,
        clase: 'morado'
    },
    {
        titulo: 'Solicitudes de adopción',
        valor: '16',
        icono: HeartHandshake,
        clase: 'naranja'
    }
]

// Módulos pendientes de desarrollo
const modulos = [
    {
        nombre: 'Productos',
        descripcion: 'Gestiona los productos de la tienda.',
        icono: Package
    },
    {
        nombre: 'Clientes',
        descripcion: 'Consulta y administra los clientes.',
        icono: Users
    },
    {
        nombre: 'Empleados',
        descripcion: 'Administra el personal de PetZone.',
        icono: Contact
    },
    {
        nombre: 'Pedidos',
        descripcion: 'Consulta y gestiona las compras.',
        icono: ShoppingBag
    },
    {
        nombre: 'Veterinaria',
        descripcion: 'Gestiona servicios y citas veterinarias.',
        icono: Stethoscope
    },
    {
        nombre: 'Adopciones',
        descripcion: 'Administra las solicitudes de adopción.',
        icono: HeartHandshake
    }
]
</script>

<template>

    <section class="admin-pagina dashboard">

        <!-- Encabezado -->

        <div class="admin-encabezado-pagina">

            <div>

                <h1>Dashboard</h1>

                <p>
                    Resumen general de PetZone.
                </p>

            </div>

            <div class="fecha-actual">

                <CalendarDays :size="19" />

                {{ fechaActual }}

            </div>

        </div>

        <!-- Bienvenida -->

        <section class="banner-bienvenida">

            <div class="contenido-banner">

                <span class="etiqueta-banner">
                    PANEL ADMINISTRATIVO
                </span>

                <h2>
                    ¡Bienvenido a PetZone!
                </h2>

                <p>
                    Gestiona los productos, pedidos, clientes,
                    servicios veterinarios y adopciones
                    desde un solo lugar.
                </p>

            </div>

            <div class="icono-banner">

                <PawPrint
                    :size="100"
                    :stroke-width="1.3"
                />

            </div>

        </section>

        <!-- Aviso de demostración -->

        <div class="aviso-demo">

            <Info :size="21" />

            <p>
                El panel se encuentra en desarrollo.
                Los indicadores presentados son ficticios
                y todavía no están conectados a la base
                de datos.
            </p>

        </div>

        <!-- Indicadores -->

        <div class="grid-indicadores">

            <article
                v-for="indicador in indicadores"
                :key="indicador.titulo"
                class="admin-tarjeta tarjeta-indicador"
            >

                <div
                    class="icono-indicador"
                    :class="indicador.clase"
                >

                    <component
                        :is="indicador.icono"
                        :size="27"
                    />

                </div>

                <div class="datos-indicador">

                    <span>
                        {{ indicador.titulo }}
                    </span>

                    <strong>
                        {{ indicador.valor }}
                    </strong>

                    <p>
                        Datos de demostración
                    </p>

                </div>

            </article>

        </div>

        <!-- Módulos administrativos -->

        <section class="admin-tarjeta seccion-modulos">

            <div class="encabezado-modulos">

                <h2>Módulos administrativos</h2>

                <p>
                    Accede a las herramientas de gestión
                    del sistema.
                </p>

            </div>

            <div class="grid-modulos">

                <article
                    v-for="modulo in modulos"
                    :key="modulo.nombre"
                    class="tarjeta-modulo"
                >

                    <div class="icono-modulo">

                        <component
                            :is="modulo.icono"
                            :size="28"
                        />

                    </div>

                    <h3>
                        {{ modulo.nombre }}
                    </h3>

                    <p>
                        {{ modulo.descripcion }}
                    </p>

                    <button
                        type="button"
                        class="btn-modulo"
                        disabled
                    >

                        Próximamente

                        <ArrowRight :size="17" />

                    </button>

                </article>

            </div>

        </section>

    </section>

</template>

<style scoped>

.dashboard {
    display: flex;
    flex-direction: column;
    gap: 25px;
}

.dashboard .admin-encabezado-pagina {
    margin-bottom: 0;
}

/* Fecha actual */

.fecha-actual {
    display: flex;
    align-items: center;
    gap: 9px;
    padding: 12px 16px;
    background-color: var(--admin-blanco);
    color: var(--admin-primario);
    border: 1px solid var(--admin-borde);
    border-radius: 9px;
    font-size: 12px;
    font-weight: 600;
    text-transform: capitalize;
}

/* Banner de bienvenida */

.banner-bienvenida {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 25px;
    padding: 35px;
    background: linear-gradient(
        120deg,
        #173B63,
        #315D89
    );
    border-radius: 15px;
    overflow: hidden;
}

.contenido-banner {
    min-width: 0;
}

.etiqueta-banner {
    display: inline-block;
    margin-bottom: 13px;
    color: #FFB477;
    font-size: 11px;
    font-weight: 700;
    letter-spacing: 1px;
}

.banner-bienvenida h2 {
    margin-bottom: 13px;
    color: white;
    font-size: clamp(25px, 3vw, 35px);
    font-weight: 800;
}

.banner-bienvenida p {
    max-width: 650px;
    color: #D6E3F2;
    font-size: 14px;
    line-height: 1.8;
}

.icono-banner {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 145px;
    height: 145px;
    flex-shrink: 0;
    background-color: rgba(255, 255, 255, 0.08);
    color: #FFB477;
    border-radius: 25px;
}

/* Aviso */

.aviso-demo {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    padding: 17px 20px;
    background-color: #E8EFF7;
    color: var(--admin-primario);
    border: 1px solid #D6E3F2;
    border-radius: 10px;
}

.aviso-demo svg {
    flex-shrink: 0;
}

.aviso-demo p {
    font-size: 12px;
    line-height: 1.8;
}

/* Indicadores */

.grid-indicadores {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 18px;
}

.tarjeta-indicador {
    display: flex;
    flex-direction: column;
    gap: 18px;
    padding: 22px;
}

.icono-indicador {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 54px;
    height: 54px;
    border-radius: 12px;
}

.icono-indicador.verde {
    background-color: #E8F7EF;
    color: #21865C;
}

.icono-indicador.azul {
    background-color: #E8EFF7;
    color: #173B63;
}

.icono-indicador.morado {
    background-color: #F0EAFE;
    color: #7546B8;
}

.icono-indicador.naranja {
    background-color: #FFF3E8;
    color: #B85B20;
}

.datos-indicador {
    display: flex;
    flex-direction: column;
    gap: 10px;
}

.datos-indicador span {
    color: var(--admin-texto-secundario);
    font-size: 12px;
    font-weight: 600;
}

.datos-indicador strong {
    color: var(--admin-primario);
    font-size: clamp(21px, 2vw, 29px);
    font-weight: 800;
    overflow-wrap: anywhere;
}

.datos-indicador p {
    color: var(--admin-texto-secundario);
    font-size: 11px;
}

/* Módulos administrativos */

.encabezado-modulos {
    padding-bottom: 22px;
    margin-bottom: 25px;
    border-bottom: 1px solid var(--admin-borde);
}

.encabezado-modulos h2 {
    margin-bottom: 8px;
    font-size: 21px;
}

.encabezado-modulos p {
    color: var(--admin-texto-secundario);
    font-size: 13px;
    line-height: 1.7;
}

.grid-modulos {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 18px;
}

.tarjeta-modulo {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    gap: 14px;
    min-width: 0;
    padding: 22px;
    background-color: var(--admin-fondo-suave);
    border: 1px solid var(--admin-borde);
    border-radius: 12px;
    transition: var(--admin-transicion);
}

.tarjeta-modulo:hover {
    border-color: #B6C9DF;
}

.icono-modulo {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 50px;
    height: 50px;
    background-color: #E8EFF7;
    color: var(--admin-primario);
    border-radius: 10px;
}

.tarjeta-modulo h3 {
    font-size: 17px;
}

.tarjeta-modulo p {
    color: var(--admin-texto-secundario);
    font-size: 12px;
    line-height: 1.8;
}

.btn-modulo {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 10px 14px;
    margin-top: auto;
    background-color: white;
    color: var(--admin-primario);
    border: 1px solid var(--admin-borde);
    border-radius: 8px;
    font-size: 12px;
    font-weight: 600;
}

/* Responsive */

@media (max-width: 1350px) {

    .grid-indicadores {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

}

@media (max-width: 1100px) {

    .grid-modulos {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

}

@media (max-width: 600px) {

    .banner-bienvenida {
        padding: 24px;
    }

    .icono-banner {
        display: none;
    }

    .grid-indicadores {
        gap: 12px;
    }

    .tarjeta-indicador {
        padding: 16px;
    }

    .datos-indicador strong {
        font-size: 21px;
    }

    .grid-modulos {
        grid-template-columns: 1fr;
    }

}

@media (max-width: 380px) {

    .grid-indicadores {
        grid-template-columns: 1fr;
    }

}

</style>
