
<script setup>
import { ref, computed } from 'vue'

import {
    Save,
    X,
    Eye,
    EyeOff,
    ShieldCheck,
    Stethoscope,
    AlertCircle
} from 'lucide-vue-next'

import { rolesEmpleados } from '../../../data/admin/empleadosAdmin'

const props = defineProps({
    empleado: {
        type: Object,
        default: null
    },
    errores: {
        type: Object,
        default: () => ({})
    },
    mensajeError: {
        type: String,
        default: ''
    },
    bloquearRol: {
        type: Boolean,
        default: false
    }
})

const emit = defineEmits([
    'guardar',
    'cancelar'
])

const editando = computed(() => {
    return props.empleado !== null
})

const mostrarContrasena = ref(false)

const formulario = ref({
    tipoDocumento: props.empleado?.tipoDocumento || 'CC',
    numeroDocumento: props.empleado?.numeroDocumento || '',
    nombre: props.empleado?.nombre || '',
    apellido: props.empleado?.apellido || '',
    fechaNacimiento: props.empleado?.fechaNacimiento || '',
    telefono: props.empleado?.telefono || '',
    correo: props.empleado?.correo || '',
    rol: props.empleado?.rol || '',
    contrasena: '',
    tarjetaProfesional: props.empleado?.tarjetaProfesional || '',
    especialidad: props.empleado?.especialidad || ''
})

const fechaMaxima = computed(() => {
    const fecha = new Date()

    fecha.setFullYear(fecha.getFullYear() - 18)

    return [
        fecha.getFullYear(),
        String(fecha.getMonth() + 1).padStart(2, '0'),
        String(fecha.getDate()).padStart(2, '0')
    ].join('-')
})

const descripcionRoles = {
    administrador: 'Gestión general del sistema y de los empleados.',
    vendedor: 'Acceso a clientes, productos, pedidos y pagos.',
    inventario: 'Gestión de productos, categorías y existencias.',
    veterinario: 'Acceso a citas asignadas, pacientes e historiales autorizados.',
    adopciones: 'Gestión y seguimiento de solicitudes asignadas.'
}

function guardar() {
    emit('guardar', { ...formulario.value })
}
</script>

<template>

    <form
        class="formulario-empleado"
        novalidate
        @submit.prevent="guardar"
    >

        <div
            v-if="mensajeError"
            class="alerta-error"
            role="alert"
        >
            <AlertCircle :size="20" />
            {{ mensajeError }}
        </div>

        <section class="seccion-formulario">

            <h3>Información personal</h3>

            <div class="grid-formulario">

                <div class="admin-campo">
                    <label for="tipo-documento">
                        Tipo de documento *
                    </label>

                    <select
                        id="tipo-documento"
                        v-model="formulario.tipoDocumento"
                    >
                        <option value="CC">Cédula de ciudadanía</option>
                        <option value="CE">Cédula de extranjería</option>
                        <option value="PAS">Pasaporte</option>
                    </select>

                    <small class="error">
                        {{ errores.tipoDocumento }}
                    </small>
                </div>

                <div class="admin-campo">
                    <label for="numero-documento">
                        Número de documento *
                    </label>

                    <input
                        id="numero-documento"
                        v-model.trim="formulario.numeroDocumento"
                        maxlength="20"
                        placeholder="Número de identificación"
                    />

                    <small class="error">
                        {{ errores.numeroDocumento }}
                    </small>
                </div>

                <div class="admin-campo">
                    <label for="nombre-empleado">Nombre *</label>

                    <input
                        id="nombre-empleado"
                        v-model.trim="formulario.nombre"
                        maxlength="80"
                        placeholder="Nombre del empleado"
                    />

                    <small class="error">{{ errores.nombre }}</small>
                </div>

                <div class="admin-campo">
                    <label for="apellido-empleado">Apellido *</label>

                    <input
                        id="apellido-empleado"
                        v-model.trim="formulario.apellido"
                        maxlength="80"
                        placeholder="Apellido del empleado"
                    />

                    <small class="error">{{ errores.apellido }}</small>
                </div>

                <div class="admin-campo">
                    <label for="nacimiento-empleado">
                        Fecha de nacimiento *
                    </label>

                    <input
                        id="nacimiento-empleado"
                        v-model="formulario.fechaNacimiento"
                        type="date"
                        min="1900-01-01"
                        :max="fechaMaxima"
                    />

                    <small class="error">
                        {{ errores.fechaNacimiento }}
                    </small>
                </div>

                <div class="admin-campo">
                    <label for="telefono-empleado">Teléfono *</label>

                    <input
                        id="telefono-empleado"
                        v-model.trim="formulario.telefono"
                        type="tel"
                        maxlength="10"
                        placeholder="3000000000"
                    />

                    <small class="error">{{ errores.telefono }}</small>
                </div>

            </div>

        </section>

        <section class="seccion-formulario">

            <h3>Información laboral y acceso</h3>

            <div class="grid-formulario">

                <div class="admin-campo">
                    <label for="correo-empleado">
                        Correo electrónico *
                    </label>

                    <input
                        id="correo-empleado"
                        v-model.trim="formulario.correo"
                        type="email"
                        maxlength="120"
                        placeholder="empleado@petzone.example"
                        autocomplete="off"
                    />

                    <small class="error">{{ errores.correo }}</small>
                </div>

                <div class="admin-campo">
                    <label for="rol-empleado">Rol *</label>

                    <select
                        id="rol-empleado"
                        v-model="formulario.rol"
                        :disabled="bloquearRol"
                    >
                        <option value="" disabled>
                            Selecciona un rol
                        </option>

                        <option
                            v-for="rol in rolesEmpleados"
                            :key="rol.id"
                            :value="rol.id"
                        >
                            {{ rol.nombre }}
                        </option>
                    </select>

                    <small class="error">{{ errores.rol }}</small>
                </div>

                <div class="admin-campo campo-completo">

                    <label for="contrasena-empleado">
                        {{ editando
                            ? 'Nueva contraseña (opcional)'
                            : 'Contraseña inicial *' }}
                    </label>

                    <div class="campo-contrasena">

                        <input
                            id="contrasena-empleado"
                            v-model="formulario.contrasena"
                            :type="mostrarContrasena ? 'text' : 'password'"
                            autocomplete="new-password"
                            maxlength="128"
                            :placeholder="editando
                                ? 'Dejar vacío para conservar la contraseña'
                                : 'Mínimo 8 caracteres'"
                        />

                        <button
                            type="button"
                            :aria-label="mostrarContrasena
                                ? 'Ocultar contraseña'
                                : 'Mostrar contraseña'"
                            @click="mostrarContrasena = !mostrarContrasena"
                        >
                            <EyeOff
                                v-if="mostrarContrasena"
                                :size="20"
                            />
                            <Eye v-else :size="20" />
                        </button>

                    </div>

                    <small class="error">
                        {{ errores.contrasena }}
                    </small>

                </div>

            </div>

            <div
                v-if="formulario.rol"
                class="aviso-rol"
            >
                <ShieldCheck :size="22" />

                <div>
                    <strong>Permisos asignados según el rol</strong>
                    <p>{{ descripcionRoles[formulario.rol] }}</p>
                </div>
            </div>

        </section>

        <!-- Campos veterinarios -->

        <section
            v-if="formulario.rol === 'veterinario'"
            class="seccion-formulario"
        >

            <h3 class="titulo-veterinario">
                <Stethoscope :size="21" />
                Información profesional
            </h3>

            <div class="grid-formulario">

                <div class="admin-campo">
                    <label for="tarjeta-profesional">
                        Tarjeta profesional *
                    </label>

                    <input
                        id="tarjeta-profesional"
                        v-model.trim="formulario.tarjetaProfesional"
                        maxlength="50"
                        placeholder="Número de tarjeta"
                    />

                    <small class="error">
                        {{ errores.tarjetaProfesional }}
                    </small>
                </div>

                <div class="admin-campo">
                    <label for="especialidad">
                        Especialidad *
                    </label>

                    <input
                        id="especialidad"
                        v-model.trim="formulario.especialidad"
                        maxlength="120"
                        placeholder="Medicina veterinaria general"
                    />

                    <small class="error">
                        {{ errores.especialidad }}
                    </small>
                </div>

            </div>

        </section>

        <div class="acciones-formulario">

            <button
                type="button"
                class="admin-btn admin-btn-secundario"
                @click="emit('cancelar')"
            >
                <X :size="18" />
                Cancelar
            </button>

            <button
                type="submit"
                class="admin-btn admin-btn-primario"
            >
                <Save :size="18" />

                {{ editando
                    ? 'Guardar cambios'
                    : 'Registrar empleado' }}
            </button>

        </div>

    </form>

</template>

<style scoped>

.formulario-empleado {
    display: flex;
    flex-direction: column;
    gap: 25px;
}

.seccion-formulario h3 {
    margin-bottom: 20px;
    padding-bottom: 12px;
    border-bottom: 1px solid var(--admin-borde);
    font-size: 16px;
}

.grid-formulario {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 18px;
}

.campo-completo {
    grid-column: 1 / -1;
}

.error {
    color: var(--admin-error);
    font-size: 11px;
    line-height: 1.6;
}

.error:empty {
    display: none;
}

.campo-contrasena {
    position: relative;
}

.campo-contrasena input {
    padding-right: 45px;
}

.campo-contrasena button {
    position: absolute;
    top: 50%;
    right: 12px;
    display: flex;
    align-items: center;
    background: transparent;
    color: var(--admin-texto-secundario);
    border: none;
    transform: translateY(-50%);
}

.aviso-rol,
.alerta-error {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    padding: 15px;
    border-radius: 9px;
    font-size: 12px;
    line-height: 1.8;
}

.aviso-rol {
    margin-top: 18px;
    background: #E8EFF7;
    color: var(--admin-primario);
}

.aviso-rol svg,
.alerta-error svg {
    flex-shrink: 0;
}

.aviso-rol strong {
    display: block;
    margin-bottom: 5px;
}

.alerta-error {
    background: #FDECEC;
    color: #B91C1C;
    border: 1px solid #FECACA;
}

.titulo-veterinario {
    display: flex;
    align-items: center;
    gap: 10px;
}

.acciones-formulario {
    display: flex;
    justify-content: flex-end;
    flex-wrap: wrap;
    gap: 12px;
    padding-top: 20px;
    border-top: 1px solid var(--admin-borde);
}

@media (max-width: 600px) {
    .grid-formulario {
        grid-template-columns: 1fr;
    }

    .acciones-formulario button {
        flex: 1;
    }
}

</style>
