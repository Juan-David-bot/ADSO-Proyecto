<script setup>
import { ref, onMounted, computed } from 'vue'
import { RouterLink } from 'vue-router'

import {
    Users,
    UserRound,
    UserRoundCheck,
    ShieldCheck,
    ArrowRight,
    RefreshCw
} from 'lucide-vue-next'

import { useAdminAuthStore } from '../../stores/adminAuth'

import empleadoService from '../../services/empleadoService'
import clienteService from '../../services/clienteService'

const adminAuth = useAdminAuthStore()

const empleados = ref([])
const clientes = ref([])
const errores = ref({})
const cargando = ref(false)

const puedeVerEmpleados = computed(() =>
    adminAuth.tienePermiso('empleados.ver')
)

const puedeVerClientes = computed(() =>
    adminAuth.tienePermiso('clientes.ver')
)

const empleadosActivos = computed(() =>

    empleados.value.filter(
        item => item.estado?.toLowerCase() === 'activo'
    ).length

)

const clientesActivos = computed(() =>

    clientes.value.filter(
        item => item.estado?.toLowerCase() === 'activo'
    ).length

)

function obtenerLista(datos) {

    const lista = Array.isArray(datos)
        ? datos
        : datos?.content

    if (!Array.isArray(lista)) {
        throw new Error('Respuesta no válida.')
    }

    return lista

}

async function cargarDatos() {

    if (cargando.value) {
        return
    }

    cargando.value = true
    errores.value = {}

    const tareas = []

    if (puedeVerEmpleados.value) {

        tareas.push(

            empleadoService.listar()

                .then(datos => {

                    empleados.value = obtenerLista(datos)

                })

                .catch(() => {

                    errores.value.empleados =
                        'No se pudieron consultar los empleados.'

                })

        )

    }

    if (puedeVerClientes.value) {

        tareas.push(

            clienteService.listar()

                .then(datos => {

                    clientes.value = obtenerLista(datos)

                })

                .catch(() => {

                    errores.value.clientes =
                        'No se pudieron consultar los clientes.'

                })

        )

    }

    await Promise.all(tareas)

    cargando.value = false

}

onMounted(cargarDatos)
</script>

<template>

    <section class="dashboard">

        <div class="bienvenida">

            <div>

                <span>PANEL ADMINISTRATIVO</span>

                <h1>
                    ¡Bienvenido, {{ adminAuth.usuario?.nombre }}!
                </h1>

                <p>

                    Desde aquí puedes administrar
                    las cuentas de PetZone de acuerdo
                    con tus permisos.

                </p>

            </div>

            <ShieldCheck
                :size="65"
                :stroke-width="1.4"
            />

        </div>

        <div class="encabezado">

            <h2>Resumen general</h2>

            <button
                :disabled="cargando"
                @click="cargarDatos"
            >

                <RefreshCw :size="17" />

                {{ cargando ? 'Cargando...' : 'Actualizar' }}

            </button>

        </div>

        <div
            v-if="errores.empleados || errores.clientes"
            class="alerta"
            role="alert"
        >

            {{ errores.empleados }}

            {{ errores.clientes }}

        </div>

        <!-- Estadísticas -->

        <div class="estadisticas">

            <article v-if="puedeVerEmpleados">

                <Users :size="27" />

                <span>Total empleados</span>

                <strong>

                    {{
                        errores.empleados
                            ? '—'
                            : empleados.length
                    }}

                </strong>

            </article>

            <article v-if="puedeVerEmpleados">

                <UserRoundCheck :size="27" />

                <span>Empleados activos</span>

                <strong>

                    {{
                        errores.empleados
                            ? '—'
                            : empleadosActivos
                    }}

                </strong>

            </article>

            <article v-if="puedeVerClientes">

                <UserRound :size="27" />

                <span>Total clientes</span>

                <strong>

                    {{
                        errores.clientes
                            ? '—'
                            : clientes.length
                    }}

                </strong>

            </article>

            <article v-if="puedeVerClientes">

                <UserRoundCheck :size="27" />

                <span>Clientes activos</span>

                <strong>

                    {{
                        errores.clientes
                            ? '—'
                            : clientesActivos
                    }}

                </strong>

            </article>

        </div>

        <!-- Accesos rápidos -->

        <h2 class="titulo-accesos">
            Accesos rápidos
        </h2>

        <div class="accesos">

            <RouterLink
                v-if="puedeVerEmpleados"
                to="/admin/empleados"
                class="acceso"
            >

                <Users :size="29" />

                <div>

                    <strong>Gestionar empleados</strong>

                    <p>

                        Registrar, consultar y actualizar
                        información del personal.

                    </p>

                </div>

                <ArrowRight :size="20" />

            </RouterLink>

            <RouterLink
                v-if="puedeVerClientes"
                to="/admin/clientes"
                class="acceso"
            >

                <UserRound :size="29" />

                <div>

                    <strong>Gestionar clientes</strong>

                    <p>

                        Administrar las cuentas
                        registradas en PetZone.

                    </p>

                </div>

                <ArrowRight :size="20" />

            </RouterLink>

            <p
                v-if="
                    !puedeVerClientes &&
                    !puedeVerEmpleados
                "
            >

                No tienes módulos habilitados
                en esta versión.

            </p>

        </div>

        <div class="informacion">

            <ShieldCheck :size="23" />

            <div>

                <strong>
                    PetZone — Primera versión
                </strong>

                <p>

                    Esta versión incluye la autenticación
                    de usuarios y la gestión de empleados
                    y clientes. Los demás módulos se
                    incorporarán progresivamente.

                </p>

            </div>

        </div>

    </section>

</template>

<style scoped>

.dashboard {
    color: #173B63;
}

.bienvenida {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 25px;
    padding: 32px;
    margin-bottom: 30px;
    background: linear-gradient(
        135deg,
        #173B63,
        #285783
    );
    color: white;
    border-radius: 15px;
}

.bienvenida span {
    font-size: 11px;
    letter-spacing: 1px;
    opacity: 0.85;
}

.bienvenida h1 {
    font-size: 29px;
    margin: 14px 0;
    color: white;
}

.bienvenida p {
    max-width: 600px;
    font-size: 14px;
    line-height: 1.8;
    opacity: 0.9;
}

.bienvenida svg {
    flex-shrink: 0;
    opacity: 0.8;
}

.encabezado {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 15px;
    margin-bottom: 20px;
}

.encabezado h2,
.titulo-accesos {
    font-size: 20px;
}

.encabezado button {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 10px 14px;
    background-color: white;
    color: #173B63;
    border: 1px solid #E2E8F0;
    border-radius: 8px;
    cursor: pointer;
}

.encabezado button:disabled {
    opacity: 0.5;
}

.estadisticas {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 18px;
}

.estadisticas article {
    display: flex;
    flex-direction: column;
    gap: 13px;
    padding: 23px;
    background-color: white;
    border: 1px solid #E2E8F0;
    border-radius: 12px;
    box-shadow: 0 4px 15px rgba(15, 23, 42, 0.04);
}

.estadisticas svg {
    color: #285783;
}

.estadisticas span {
    color: #64748B;
    font-size: 13px;
}

.estadisticas strong {
    font-size: 32px;
}

.titulo-accesos {
    margin: 30px 0 20px;
}

.accesos {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 18px;
}

.acceso {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 23px;
    background-color: white;
    color: #173B63;
    border: 1px solid #E2E8F0;
    border-radius: 12px;
    text-decoration: none;
    transition: 0.2s;
}

.acceso:hover {
    border-color: #173B63;
    transform: translateY(-2px);
}

.acceso > div {
    flex: 1;
}

.acceso > svg {
    flex-shrink: 0;
}

.acceso p {
    font-size: 12px;
    line-height: 1.7;
    color: #64748B;
    margin-top: 8px;
}

.informacion {
    display: flex;
    align-items: flex-start;
    gap: 15px;
    margin-top: 30px;
    padding: 22px;
    background-color: #E8EFF7;
    border-radius: 10px;
}

.informacion > svg {
    flex-shrink: 0;
}

.informacion p {
    margin-top: 9px;
    line-height: 1.8;
    font-size: 13px;
}

.alerta {
    padding: 15px;
    margin-bottom: 20px;
    background-color: #FEF2F2;
    color: #B91C1C;
    border-radius: 8px;
    font-size: 13px;
}

@media (max-width: 1150px) {

    .estadisticas {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

}

@media (max-width: 600px) {

    .estadisticas,
    .accesos {
        grid-template-columns: 1fr;
    }

    .bienvenida {
        padding: 22px;
    }

    .bienvenida h1 {
        font-size: 23px;
    }

    .bienvenida > svg {
        display: none;
    }

}

</style>