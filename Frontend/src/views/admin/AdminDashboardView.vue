
<script setup>
import { computed } from 'vue'

import {
    PawPrint,
    CalendarDays,
    ShieldCheck,
    Info
} from 'lucide-vue-next'

// Componentes del Dashboard
import DashboardIndicators from '../../components/admin/dashboard/DashboardIndicators.vue'
import DashboardChart from '../../components/admin/dashboard/DashboardChart.vue'
import DashboardActivity from '../../components/admin/dashboard/DashboardActivity.vue'

// Store administrativo
import { useAdminAuthStore } from '../../stores/adminAuth'

// Datos de demostración
import { obtenerDashboard } from '../../data/dashboardAdmin'

const adminAuth = useAdminAuthStore()

// Dashboard según el empleado autenticado
const dashboard = computed(() => {
    return obtenerDashboard(adminAuth.usuario)
})

// Fecha actual
const fechaActual = new Intl.DateTimeFormat('es-CO', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
    year: 'numeric'
}).format(new Date())
</script>

<template>

    <section
        v-if="dashboard && adminAuth.autenticado"
        class="admin-pagina dashboard"
    >

        <!-- Encabezado -->

        <div class="admin-encabezado-pagina">

            <div>

                <h1>Dashboard</h1>

                <p>{{ dashboard.descripcion }}</p>

            </div>

            <div class="fecha-actual">

                <CalendarDays :size="19" />

                {{ fechaActual }}

            </div>

        </div>

        <!-- Banner de bienvenida -->

        <section class="banner-bienvenida">

            <div class="contenido-banner">

                <span class="etiqueta-banner">

                    PANEL DE TRABAJO PETZONE

                </span>

                <h2>

                    ¡Bienvenido, {{ adminAuth.usuario.nombre }}!

                </h2>

                <p>

                    {{ dashboard.descripcion }}

                </p>

                <div class="rol-usuario">

                    <ShieldCheck :size="17" />

                    {{ adminAuth.nombreRol }}

                </div>

            </div>

            <div class="icono-banner">

                <PawPrint
                    :size="95"
                    :stroke-width="1.3"
                />

            </div>

        </section>

        <!-- Aviso de demostración -->

        <div class="aviso-demo">

            <Info :size="20" />

            <p>
                Los datos presentados son ficticios.
                La información se adapta al rol y, cuando
                corresponde, al empleado autenticado.
                La conexión real se realizará mediante Spring Boot.
            </p>

        </div>

        <!-- Indicadores -->

        <DashboardIndicators
            :indicadores="dashboard.indicadores"
        />

        <!-- Gráficas y actividades -->

        <div class="grid-resumen">

            <DashboardChart
                :grafica="dashboard.grafica"
            />

            <DashboardActivity
                :titulo="dashboard.tituloActividad"
                :actividades="dashboard.actividades"
            />

        </div>

    </section>

    <section
        v-else
        class="admin-pagina"
    >

        <div class="admin-tarjeta estado-vacio">

            <ShieldCheck :size="42" />

            <h2>Dashboard no disponible</h2>

            <p>
                No se encontró información para
                la sesión administrativa actual.
            </p>

        </div>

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

/* Fecha */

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

/* Banner */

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
    overflow-wrap: anywhere;
}

.banner-bienvenida p {
    max-width: 650px;
    color: #D6E3F2;
    font-size: 14px;
    line-height: 1.8;
}

.rol-usuario {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    padding: 9px 13px;
    margin-top: 20px;
    background-color: rgba(255, 255, 255, 0.12);
    color: white;
    border-radius: 8px;
    font-size: 12px;
    font-weight: 600;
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
    padding: 16px 20px;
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

/* Resumen */

.grid-resumen {
    display: grid;
    grid-template-columns: minmax(0, 1.4fr) minmax(0, 1fr);
    align-items: start;
    gap: 22px;
}

/* Estado vacío */

.estado-vacio {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 15px;
    padding: 45px 25px;
    color: var(--admin-primario);
    text-align: center;
}

.estado-vacio p {
    color: var(--admin-texto-secundario);
    font-size: 13px;
    line-height: 1.8;
}

/* Responsive */

@media (max-width: 1200px) {

    .grid-resumen {
        grid-template-columns: 1fr;
    }

}

@media (max-width: 600px) {

    .banner-bienvenida {
        padding: 24px;
    }

    .icono-banner {
        display: none;
    }

    .aviso-demo {
        padding: 14px;
    }

    .dashboard {
        gap: 18px;
    }

}

</style>
