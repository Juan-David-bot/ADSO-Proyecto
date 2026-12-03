
<script setup>
import { ref, computed } from 'vue'

import {
    Settings,
    Store,
    Clock,
    Bell,
    ShieldCheck,
    Save,
    RotateCcw,
    Info,
    CheckCircle
} from 'lucide-vue-next'

import { useConfiguracionStore } from '../../stores/configuracion'
import '../../assets/css/ventas-admin.css'

const configuracion = useConfiguracionStore()

function copiarConfiguracion() {
    return {
        ...configuracion.datos,
        diasAtencion: [...configuracion.datos.diasAtencion]
    }
}

const formulario = ref(copiarConfiguracion())
const mensaje = ref('')
const error = ref('')

const dias = [
    'Lunes', 'Martes', 'Miércoles', 'Jueves',
    'Viernes', 'Sábado', 'Domingo'
]

const permisos = [
    {
        rol: 'Administrador',
        descripcion: 'Gestión general del sistema, sin acceso a diagnósticos clínicos.'
    },
    {
        rol: 'Vendedor',
        descripcion: 'Clientes, consulta de productos, pedidos y pagos.'
    },
    {
        rol: 'Inventario',
        descripcion: 'Categorías, productos, existencias y movimientos.'
    },
    {
        rol: 'Veterinario',
        descripcion: 'Citas asignadas, pacientes e historiales clínicos autorizados.'
    },
    {
        rol: 'Adopciones',
        descripcion: 'Solicitudes de adopción asignadas y consulta del catálogo.'
    }
]

const cambiosPendientes = computed(() =>
    JSON.stringify(formulario.value) !==
    JSON.stringify(configuracion.datos)
)

const fechaActualizacion = computed(() => {
    if (!configuracion.ultimaActualizacion) {
        return 'Sin modificaciones'
    }

    return new Intl.DateTimeFormat('es-CO', {
        dateStyle: 'medium',
        timeStyle: 'short',
        timeZone: 'America/Bogota'
    }).format(new Date(configuracion.ultimaActualizacion))
})

function procesar(resultado) {
    mensaje.value = ''
    error.value = ''

    if (!resultado.exito) {
        error.value = resultado.mensaje
        return
    }

    mensaje.value = resultado.mensaje
    formulario.value = copiarConfiguracion()
}

function guardar() {
    procesar(configuracion.guardar(formulario.value))
}

function descartar() {
    formulario.value = copiarConfiguracion()
    mensaje.value = ''
    error.value = ''
}

function restablecer() {
    if (!window.confirm('¿Restablecer la configuración inicial de PetZone?')) {
        return
    }

    procesar(configuracion.restablecer())
}
</script>

<template>
    <section
        v-if="configuracion.autorizado"
        class="admin-pagina ventas-pagina"
    >
        <div class="admin-encabezado-pagina">
            <div>
                <h1>Configuración del sistema</h1>
                <p>Administra los datos y preferencias generales de PetZone.</p>
            </div>

            <Settings :size="28" />
        </div>

        <div class="aviso">
            <Info :size="20" />
            <span>
                Configuración de demostración. Los cambios permanecen en memoria.
                Las notificaciones y horarios todavía no controlan los servicios reales.
            </span>
        </div>

        <div v-if="mensaje" class="mensaje" role="status">
            <CheckCircle :size="20" />
            {{ mensaje }}
        </div>

        <div v-if="error" class="error" role="alert">
            {{ error }}
        </div>

        <form class="formulario" @submit.prevent="guardar">

            <!-- Información del negocio -->

            <section class="admin-tarjeta">
                <div class="encabezado-seccion">
                    <div class="icono">
                        <Store :size="25" />
                    </div>

                    <div>
                        <h2>Información del establecimiento</h2>
                        <p>Datos generales y canales de contacto.</p>
                    </div>
                </div>

                <div class="grid-formulario">

                    <div class="admin-campo">
                        <label for="nombre-negocio">Nombre del negocio *</label>
                        <input
                            id="nombre-negocio"
                            v-model.trim="formulario.nombre"
                            maxlength="100"
                            required
                        />
                    </div>

                    <div class="admin-campo">
                        <label for="nit">NIT</label>
                        <input
                            id="nit"
                            v-model.trim="formulario.nit"
                            maxlength="20"
                            placeholder="NIT del establecimiento"
                        />
                    </div>

                    <div class="admin-campo completo">
                        <label for="descripcion">Descripción</label>
                        <textarea
                            id="descripcion"
                            v-model.trim="formulario.descripcion"
                            rows="3"
                            maxlength="500"
                        ></textarea>
                    </div>

                    <div class="admin-campo">
                        <label for="correo-negocio">Correo electrónico</label>
                        <input
                            id="correo-negocio"
                            v-model.trim="formulario.correo"
                            type="email"
                            maxlength="120"
                            placeholder="contacto@petzone.example"
                        />
                    </div>

                    <div class="admin-campo">
                        <label for="telefono-negocio">Teléfono</label>
                        <input
                            id="telefono-negocio"
                            v-model.trim="formulario.telefono"
                            type="tel"
                            maxlength="10"
                            placeholder="3000000000"
                        />
                    </div>

                    <div class="admin-campo">
                        <label for="whatsapp-negocio">WhatsApp</label>
                        <input
                            id="whatsapp-negocio"
                            v-model.trim="formulario.whatsapp"
                            type="tel"
                            maxlength="10"
                            placeholder="3000000000"
                        />
                    </div>

                    <div class="admin-campo">
                        <label for="ciudad-negocio">Ciudad *</label>
                        <input
                            id="ciudad-negocio"
                            v-model.trim="formulario.ciudad"
                            maxlength="80"
                            required
                        />
                    </div>

                    <div class="admin-campo completo">
                        <label for="direccion-negocio">Dirección</label>
                        <input
                            id="direccion-negocio"
                            v-model.trim="formulario.direccion"
                            maxlength="200"
                            placeholder="Dirección del establecimiento"
                        />
                    </div>

                    <div class="admin-campo">
                        <label for="moneda-negocio">Moneda</label>
                        <input
                            id="moneda-negocio"
                            value="COP - Peso colombiano"
                            disabled
                        />
                    </div>

                    <div class="admin-campo">
                        <label for="zona-horaria">Zona horaria</label>
                        <input
                            id="zona-horaria"
                            value="America/Bogota"
                            disabled
                        />
                    </div>

                </div>
            </section>

            <!-- Horarios -->

            <section class="admin-tarjeta">
                <div class="encabezado-seccion">
                    <div class="icono">
                        <Clock :size="25" />
                    </div>

                    <div>
                        <h2>Horarios de atención</h2>
                        <p>Define los días y horarios del establecimiento.</p>
                    </div>
                </div>

                <div class="grid-formulario">
                    <div class="admin-campo">
                        <label for="apertura">Hora de apertura</label>
                        <input
                            id="apertura"
                            v-model="formulario.apertura"
                            type="time"
                            required
                        />
                    </div>

                    <div class="admin-campo">
                        <label for="cierre">Hora de cierre</label>
                        <input
                            id="cierre"
                            v-model="formulario.cierre"
                            type="time"
                            required
                        />
                    </div>

                    <div class="completo">
                        <h3 class="subtitulo">Días de atención</h3>

                        <div class="dias">
                            <label
                                v-for="dia in dias"
                                :key="dia"
                                class="dia"
                                :class="{
                                    seleccionado: formulario.diasAtencion.includes(dia)
                                }"
                            >
                                <input
                                    v-model="formulario.diasAtencion"
                                    type="checkbox"
                                    :value="dia"
                                />
                                {{ dia }}
                            </label>
                        </div>
                    </div>
                </div>
            </section>

            <!-- Notificaciones -->

            <section class="admin-tarjeta">
                <div class="encabezado-seccion">
                    <div class="icono">
                        <Bell :size="25" />
                    </div>

                    <div>
                        <h2>Preferencias de notificaciones</h2>
                        <p>Configura las opciones previstas para la integración.</p>
                    </div>
                </div>

                <div class="preferencias">

                    <label
                        v-for="item in [
                            {
                                campo: 'notificacionesCorreo',
                                titulo: 'Notificaciones por correo',
                                descripcion: 'Confirmaciones y actualizaciones del sistema.'
                            },
                            {
                                campo: 'notificacionesWhatsapp',
                                titulo: 'Notificaciones por WhatsApp',
                                descripcion: 'Información de citas y solicitudes.'
                            },
                            {
                                campo: 'alertasInventario',
                                titulo: 'Alertas de inventario',
                                descripcion: 'Avisos sobre productos agotados o con stock bajo.'
                            },
                            {
                                campo: 'recordatoriosCitas',
                                titulo: 'Recordatorios de citas',
                                descripcion: 'Recordar al cliente su próxima cita veterinaria.'
                            }
                        ]"
                        :key="item.campo"
                        class="preferencia"
                    >
                        <div>
                            <strong>{{ item.titulo }}</strong>
                            <p>{{ item.descripcion }}</p>
                        </div>

                        <span class="interruptor">
                            <input
                                v-model="formulario[item.campo]"
                                type="checkbox"
                            />
                            <span class="interruptor-fondo"></span>
                        </span>
                    </label>

                </div>

                <div
                    v-if="formulario.recordatoriosCitas"
                    class="admin-campo recordatorio"
                >
                    <label for="recordatorio">
                        Anticipación del recordatorio
                    </label>

                    <select
                        id="recordatorio"
                        v-model.number="formulario.horasRecordatorio"
                    >
                        <option :value="12">12 horas antes</option>
                        <option :value="24">24 horas antes</option>
                        <option :value="48">48 horas antes</option>
                    </select>
                </div>
            </section>

            <!-- Roles y seguridad -->

            <section class="admin-tarjeta">
                <div class="encabezado-seccion">
                    <div class="icono">
                        <ShieldCheck :size="25" />
                    </div>

                    <div>
                        <h2>Roles y permisos</h2>
                        <p>Consulta las responsabilidades de cada perfil.</p>
                    </div>
                </div>

                <div class="lista-roles">
                    <article
                        v-for="item in permisos"
                        :key="item.rol"
                        class="rol"
                    >
                        <strong>{{ item.rol }}</strong>
                        <p>{{ item.descripcion }}</p>
                    </article>
                </div>

                <p class="nota">
                    Los roles individuales se asignan desde Gestión de empleados.
                    La autenticación y autorización definitivas se implementarán
                    en Spring Boot.
                </p>
            </section>

            <!-- Guardar configuración -->

            <section class="admin-tarjeta pie-configuracion">
                <div class="actualizacion">
                    <strong>Última actualización</strong>
                    <span>{{ fechaActualizacion }}</span>

                    <span v-if="configuracion.responsable">
                        Responsable: {{ configuracion.responsable }}
                    </span>

                    <small v-if="cambiosPendientes" class="pendientes">
                        Tienes cambios sin guardar.
                    </small>
                </div>

                <div class="acciones">
                    <button
                        type="button"
                        class="admin-btn admin-btn-secundario"
                        @click="restablecer"
                    >
                        <RotateCcw :size="17" />
                        Restablecer
                    </button>

                    <button
                        type="button"
                        class="admin-btn admin-btn-secundario"
                        :disabled="!cambiosPendientes"
                        @click="descartar"
                    >
                        Descartar cambios
                    </button>

                    <button
                        type="submit"
                        class="admin-btn admin-btn-primario"
                        :disabled="!cambiosPendientes"
                    >
                        <Save :size="18" />
                        Guardar configuración
                    </button>
                </div>
            </section>
        </form>
    </section>

    <section v-else class="admin-pagina">
        <div class="admin-tarjeta">
            <h2>Acceso no autorizado</h2>
        </div>
    </section>
</template>

<style scoped>
.formulario {
    display: flex;
    flex-direction: column;
    gap: 23px;
}

.encabezado-seccion {
    display: flex;
    align-items: center;
    gap: 15px;
    padding-bottom: 20px;
    margin-bottom: 23px;
    border-bottom: 1px solid var(--admin-borde);
}

.encabezado-seccion h2 {
    font-size: 19px;
    margin-bottom: 7px;
}

.encabezado-seccion p,
.preferencia p,
.rol p,
.nota {
    color: var(--admin-texto-secundario);
    font-size: 12px;
    line-height: 1.8;
}

.grid-formulario {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 20px;
}

.completo {
    grid-column: 1 / -1;
}

textarea {
    resize: vertical;
}

.subtitulo {
    font-size: 14px;
    margin-bottom: 15px;
}

.dias {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
}

.dia {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 12px;
    background: white;
    color: var(--admin-texto);
    border: 1px solid var(--admin-borde);
    border-radius: 8px;
    font-size: 12px;
    cursor: pointer;
}

.dia.seleccionado {
    background: #E8EFF7;
    border-color: var(--admin-primario);
    color: var(--admin-primario);
}

.dia input {
    accent-color: var(--admin-primario);
}

.preferencias {
    display: flex;
    flex-direction: column;
}

.preferencia {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 20px;
    padding: 18px 0;
    border-bottom: 1px solid var(--admin-borde);
    cursor: pointer;
}

.preferencia strong,
.rol strong {
    display: block;
    color: var(--admin-primario);
    font-size: 13px;
    margin-bottom: 6px;
}

.interruptor {
    position: relative;
    display: inline-block;
    width: 45px;
    height: 25px;
    flex-shrink: 0;
}

.interruptor input {
    position: absolute;
    inset: 0;
    width: 100%;
    height: 100%;
    opacity: 0;
    cursor: pointer;
}

.interruptor-fondo {
    display: block;
    width: 100%;
    height: 100%;
    background: #CBD5E1;
    border-radius: 30px;
    pointer-events: none;
    transition: 0.2s;
}

.interruptor-fondo::before {
    content: '';
    position: absolute;
    top: 3px;
    left: 3px;
    width: 19px;
    height: 19px;
    background: white;
    border-radius: 50%;
    transition: 0.2s;
}

.interruptor input:checked + .interruptor-fondo {
    background: var(--admin-primario);
}

.interruptor input:checked + .interruptor-fondo::before {
    transform: translateX(20px);
}

.interruptor input:focus-visible + .interruptor-fondo {
    outline: 2px solid var(--admin-primario);
    outline-offset: 3px;
}

.recordatorio {
    max-width: 300px;
    margin-top: 20px;
}

.lista-roles {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 15px;
}

.rol {
    padding: 17px;
    background: #F8FAFC;
    border: 1px solid var(--admin-borde);
    border-radius: 9px;
}

.nota {
    margin-top: 20px;
}

.pie-configuracion {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 20px;
}

.actualizacion {
    display: flex;
    flex-direction: column;
    gap: 8px;
    font-size: 12px;
    color: var(--admin-texto-secundario);
}

.actualizacion strong {
    color: var(--admin-primario);
}

.pendientes {
    color: #B85B20;
}

.acciones {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
}

@media (max-width: 650px) {
    .grid-formulario,
    .lista-roles {
        grid-template-columns: 1fr;
    }

    .acciones {
        width: 100%;
        flex-direction: column;
    }
}
</style>
