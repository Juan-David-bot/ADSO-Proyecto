<script setup>
import { ref, computed } from 'vue'
import { RouterLink } from 'vue-router'

import {
    PanelLeft,
    Bell,
    ChevronDown,
    ChevronRight,
    UserRound,
    LogOut,
    Store,
    ShieldCheck,
    Info
} from 'lucide-vue-next'

const props = defineProps({

    titulo: {
        type: String,
        default: 'Dashboard'
    },

    usuario: {
        type: Object,
        default: () => ({
            nombre: '',
            apellido: '',
            correo: '',
            rol: ''
        })
    },

    menuExpandido: {
        type: Boolean,
        default: true
    }

})

const emit = defineEmits([
    'alternar-menu',
    'cerrar-sesion'
])

// Menús desplegables

const mostrarPerfil = ref(false)
const menuUsuario = ref(false)
const menuNotificaciones = ref(false)

// Nombre completo

const nombreCompleto = computed(() => {

    return [
        props.usuario.nombre,
        props.usuario.apellido
    ].filter(Boolean).join(' ')

})

// Iniciales

const iniciales = computed(() => {

    const nombre = props.usuario.nombre || ''
    const apellido = props.usuario.apellido || ''

    if (apellido) {

        return (
            nombre.charAt(0) +
            apellido.charAt(0)
        ).toUpperCase()

    }

    return nombre.slice(0, 2).toUpperCase() || 'AD'

})

// Alternar menú de usuario

function alternarUsuario() {

    menuNotificaciones.value = false

    menuUsuario.value = !menuUsuario.value

}

// Alternar notificaciones

function alternarNotificaciones() {

    menuUsuario.value = false

    menuNotificaciones.value = !menuNotificaciones.value

}

// Cerrar menús

function cerrarMenus() {

    menuUsuario.value = false

    menuNotificaciones.value = false

}

// Solicitar cierre de sesión

function cerrarSesion() {

    cerrarMenus()

    emit('cerrar-sesion')

}
</script>

<template>

    <header
        class="admin-header"
        @keydown.esc="cerrarMenus"
    >

        <!-- Sección izquierda -->

        <div class="header-izquierda">

            <button
                type="button"
                class="btn-icono btn-menu"
                aria-label="Alternar menú administrativo"
                :aria-expanded="menuExpandido"
                @click="emit('alternar-menu')"
            >

                <PanelLeft :size="23" />

            </button>

            <div class="informacion-pagina">

                <strong>Panel administrativo</strong>

                <div class="breadcrumb">

                    <span>Administración</span>

                    <ChevronRight :size="13" />

                    <span class="pagina-actual">
                        {{ titulo }}
                    </span>

                </div>

            </div>

        </div>

        <!-- Sección derecha -->

        <div class="header-derecha">

            <div class="indicador-demo">

                <ShieldCheck :size="16" />

                Sesión administrativa

            </div>

            <!-- Notificaciones -->

            <div class="contenedor-desplegable">

                <button
                    type="button"
                    class="btn-icono"
                    aria-label="Notificaciones"
                    :aria-expanded="menuNotificaciones"
                    @click="alternarNotificaciones"
                >

                    <Bell :size="23" />

                </button>

                <Transition name="desplegable">

                    <div
                        v-if="menuNotificaciones"
                        class="panel-desplegable notificaciones"
                    >

                        <div class="panel-encabezado">

                            <h3>Notificaciones</h3>

                        </div>

                        <div class="estado-notificaciones">

                            <div class="icono-notificacion">

                                <Bell :size="30" />

                            </div>

                            <strong>
                                Notificaciones no disponibles
                            </strong>

                            <p>
                                Este módulo estará disponible
                                en una próxima actualización.
                            </p>

                        </div>

                    </div>

                </Transition>

            </div>

            <div class="separador"></div>

            <!-- Usuario -->

            <div class="contenedor-desplegable">

                <button
                    type="button"
                    class="btn-usuario"
                    aria-label="Opciones de la cuenta administrativa"
                    :aria-expanded="menuUsuario"
                    @click="alternarUsuario"
                >

                    <div class="avatar">
                        {{ iniciales }}
                    </div>

                    <div class="datos-usuario">

                        <strong>
                            {{ nombreCompleto }}
                        </strong>

                        <span>
                            {{ usuario.rol }}
                        </span>

                    </div>

                    <ChevronDown
                        :size="17"
                        class="flecha-usuario"
                        :class="{ abierta: menuUsuario }"
                    />

                </button>

                <Transition name="desplegable">

                    <div
                        v-if="menuUsuario"
                        class="panel-desplegable menu-usuario"
                    >

                        <div class="perfil-resumen">

                            <div class="avatar">
                                {{ iniciales }}
                            </div>

                            <div>

                                <strong>
                                    {{ nombreCompleto }}
                                </strong>

                                <span>
                                    {{ usuario.correo }}
                                </span>

                            </div>

                        </div>

                        <div class="opciones-usuario">

                            <button
                                type="button"
                                class="opcion-usuario"
                                @click="mostrarPerfil = !mostrarPerfil"
                            >

                                <UserRound :size="19" />

                                Mi perfil administrativo

                            </button>

                            <RouterLink
                                to="/"
                                class="opcion-usuario"
                                @click="cerrarMenus"
                            >

                                <Store :size="19" />

                                Ir a la tienda

                            </RouterLink>

                            <button
                                type="button"
                                class="opcion-usuario salir"
                                @click="cerrarSesion"
                            >

                                <LogOut :size="19" />

                                Cerrar sesión

                            </button>

                        </div>

                        <!-- Datos reales del empleado -->

                        <div
                            v-if="mostrarPerfil"
                            class="perfil-administrativo"
                        >

                            <strong>
                                Datos de mi cuenta
                            </strong>

                            <p>
                                <b>Nombre:</b>
                                {{ nombreCompleto }}
                            </p>

                            <p>
                                <b>Correo:</b>
                                {{ usuario.correo }}
                            </p>

                            <p>
                                <b>Teléfono:</b>
                                {{ usuario.telefono || 'Sin registrar' }}
                            </p>

                            <p>
                                <b>Rol:</b>
                                {{ usuario.rol }}
                            </p>

                            <p>
                                <b>ID empleado:</b>
                                {{ usuario.idEmpleado ?? 'No asociado' }}
                            </p>

                        </div>

                        <div class="nota-demo">

                            <Info :size="16" />

                            <span>
                                Cuenta del personal autorizado
                            </span>

                        </div>

                    </div>

                </Transition>

            </div>

        </div>

        <!-- Cerrar desplegables al pulsar fuera -->

        <div
            v-if="menuUsuario || menuNotificaciones"
            class="fondo-desplegable"
            aria-hidden="true"
            @click="cerrarMenus"
        ></div>

    </header>

</template>

<style scoped>

/* Barra superior */

.admin-header {
    position: sticky;
    top: 0;
    z-index: 1000;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 18px;
    min-height: var(--admin-header-alto);
    padding: 12px 26px;
    background-color: var(--admin-blanco);
    border-bottom: 1px solid var(--admin-borde);
    box-shadow: var(--admin-sombra);
}

/* Distribución */

.header-izquierda,
.header-derecha {
    display: flex;
    align-items: center;
    gap: 17px;
    min-width: 0;
}

/* Botones de iconos */

.btn-icono {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 42px;
    height: 42px;
    flex-shrink: 0;
    background-color: transparent;
    color: var(--admin-primario);
    border: none;
    border-radius: 9px;
    transition: var(--admin-transicion);
}

.btn-icono:hover {
    background-color: var(--admin-fondo);
}

.btn-menu {
    background-color: var(--admin-fondo);
}

/* Información de página */

.informacion-pagina {
    display: flex;
    flex-direction: column;
    gap: 7px;
    min-width: 0;
}

.informacion-pagina > strong {
    color: var(--admin-primario);
    font-size: 15px;
    font-weight: 700;
}

.breadcrumb {
    display: flex;
    align-items: center;
    gap: 5px;
    color: var(--admin-texto-secundario);
    font-size: 11px;
}

.pagina-actual {
    color: var(--admin-primario);
    font-weight: 600;
}

/* Indicador de sesión */

.indicador-demo {
    display: inline-flex;
    align-items: center;
    gap: 7px;
    padding: 8px 12px;
    background-color: #ECFDF5;
    color: #15803D;
    border-radius: 20px;
    font-size: 11px;
    font-weight: 600;
    white-space: nowrap;
}

.separador {
    width: 1px;
    height: 35px;
    background-color: var(--admin-borde);
}

/* Usuario */

.btn-usuario {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 4px;
    background-color: transparent;
    border: none;
    color: var(--admin-primario);
    text-align: left;
    border-radius: 9px;
}

.avatar {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 42px;
    height: 42px;
    flex-shrink: 0;
    background: linear-gradient(
        135deg,
        var(--admin-primario),
        var(--admin-primario-claro)
    );
    color: white;
    border-radius: 50%;
    font-size: 14px;
    font-weight: 700;
}

.datos-usuario {
    display: flex;
    flex-direction: column;
    gap: 6px;
    min-width: 0;
}

.datos-usuario strong {
    max-width: 160px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    font-size: 13px;
}

.datos-usuario span {
    color: var(--admin-texto-secundario);
    font-size: 11px;
}

.flecha-usuario {
    color: var(--admin-texto-secundario);
    transition: var(--admin-transicion);
}

.flecha-usuario.abierta {
    transform: rotate(180deg);
}

/* Desplegables */

.contenedor-desplegable {
    position: relative;
    z-index: 2;
}

.panel-desplegable {
    position: absolute;
    top: calc(100% + 15px);
    right: 0;
    width: min(320px, calc(100vw - 32px));
    background-color: white;
    border: 1px solid var(--admin-borde);
    border-radius: 12px;
    box-shadow: 0 10px 35px rgba(15, 23, 42, 0.13);
    overflow: hidden;
}

.fondo-desplegable {
    position: fixed;
    inset: 0;
    z-index: 1;
    background-color: transparent;
}

/* Notificaciones */

.panel-encabezado {
    display: flex;
    flex-direction: column;
    gap: 7px;
    padding: 18px;
    border-bottom: 1px solid var(--admin-borde);
}

.panel-encabezado h3 {
    font-size: 16px;
}

.panel-encabezado span {
    color: var(--admin-texto-secundario);
    font-size: 11px;
}

.estado-notificaciones {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12px;
    padding: 25px 20px;
    text-align: center;
}

.icono-notificacion {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 65px;
    height: 65px;
    background-color: #E8EFF7;
    color: var(--admin-primario);
    border-radius: 50%;
}

.estado-notificaciones strong {
    color: var(--admin-primario);
    font-size: 13px;
}

.estado-notificaciones p {
    color: var(--admin-texto-secundario);
    font-size: 12px;
    line-height: 1.8;
}

/* Menú del usuario */

.perfil-resumen {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 18px;
    border-bottom: 1px solid var(--admin-borde);
}

.perfil-resumen > div:last-child {
    display: flex;
    flex-direction: column;
    gap: 7px;
    min-width: 0;
}

.perfil-resumen strong {
    color: var(--admin-primario);
    font-size: 14px;
}

.perfil-resumen span {
    color: var(--admin-texto-secundario);
    font-size: 11px;
    overflow-wrap: anywhere;
}

.opciones-usuario {
    display: flex;
    flex-direction: column;
    gap: 4px;
    padding: 10px;
}

.opcion-usuario {
    display: flex;
    align-items: center;
    gap: 11px;
    width: 100%;
    padding: 12px 10px;
    background-color: transparent;
    border: none;
    border-radius: 7px;
    color: var(--admin-texto);
    font-size: 12px;
    text-align: left;
    text-decoration: none;
}

.opcion-usuario:hover:not(:disabled) {
    background-color: var(--admin-fondo);
}

.opcion-usuario.salir {
    color: var(--admin-error);
}

.opcion-usuario.salir:hover {
    background-color: #FDECEC;
}

/* Perfil administrativo */

.perfil-administrativo {
    display: flex;
    flex-direction: column;
    gap: 9px;
    padding: 18px;
    background-color: #F8FAFC;
    border-top: 1px solid var(--admin-borde);
    font-size: 12px;
    overflow-wrap: anywhere;
}

.perfil-administrativo > strong {
    margin-bottom: 5px;
    color: var(--admin-primario);
    font-size: 13px;
}

.perfil-administrativo p {
    margin: 0;
    color: var(--admin-texto-secundario);
    line-height: 1.6;
}

.nota-demo {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 14px 18px;
    background-color: var(--admin-fondo-suave);
    color: var(--admin-texto-secundario);
    font-size: 11px;
    border-top: 1px solid var(--admin-borde);
}

/* Animaciones */

.desplegable-enter-active,
.desplegable-leave-active {
    transition:
        opacity 0.2s ease,
        transform 0.2s ease;
}

.desplegable-enter-from,
.desplegable-leave-to {
    opacity: 0;
    transform: translateY(-7px);
}

/* Responsive */

@media (max-width: 1150px) {

    .indicador-demo {
        display: none;
    }

}

@media (max-width: 700px) {

    .admin-header {
        padding: 10px 15px;
    }

    .header-izquierda,
    .header-derecha {
        gap: 10px;
    }

    .datos-usuario,
    .flecha-usuario,
    .separador {
        display: none;
    }

    .informacion-pagina > strong {
        font-size: 13px;
    }

    .breadcrumb {
        font-size: 10px;
    }

}

@media (max-width: 450px) {

    .breadcrumb {
        display: none;
    }

    .informacion-pagina > strong {
        font-size: 11px;
    }

    .btn-icono,
    .avatar {
        width: 36px;
        height: 36px;
    }

    .notificaciones {
        position: fixed;
        top: var(--admin-header-alto);
        right: 15px;
    }

}

</style>