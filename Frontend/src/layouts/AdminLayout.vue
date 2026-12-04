<script setup>
import {
    ref,
    computed,
    onMounted,
    onUnmounted,
    watch
} from 'vue'

import {
    RouterView,
    useRoute,
    useRouter
} from 'vue-router'

import {
    LogOut,
    X,
    Info
} from 'lucide-vue-next'

// Componentes administrativos

import AdminSidebar from '../components/admin/common/AdminSidebar.vue'
import AdminHeader from '../components/admin/common/AdminHeader.vue'

// Store administrativo

import { useAdminAuthStore } from '../stores/adminAuth'

// Estilos administrativos

import '../assets/css/admin.css'

const route = useRoute()
const router = useRouter()
const adminAuth = useAdminAuthStore()

// Estados del menú

const colapsado = ref(false)
const abiertoMovil = ref(false)
const esMovil = ref(false)

// Confirmación de cierre de sesión

const mostrarConfirmacion = ref(false)
const cerrandoSesion = ref(false)

// Usuario autenticado

const usuarioAdmin = computed(() => {

    if (!adminAuth.usuario) {

        return {

            nombre: '',
            apellido: '',
            correo: '',
            rol: ''

        }

    }

    return {

        ...adminAuth.usuario,

        rol: adminAuth.nombreRol

    }

})

// Título de la página actual

const tituloActual = computed(() => {

    return route.meta.titulo || 'Dashboard'

})

// Estado del menú

const menuExpandido = computed(() => {

    return esMovil.value

        ? abiertoMovil.value

        : !colapsado.value

})

// Comprobar tamaño de pantalla

function comprobarPantalla() {

    esMovil.value = window.innerWidth <= 900

    if (!esMovil.value) {

        abiertoMovil.value = false

    }

}

// Expandir o contraer menú

function alternarMenu() {

    if (esMovil.value) {

        abiertoMovil.value = !abiertoMovil.value

    } else {

        colapsado.value = !colapsado.value

    }

}

// Cerrar menú móvil

function cerrarMenu() {

    abiertoMovil.value = false

}

// Solicitar cierre de sesión

function solicitarCerrarSesion() {

    cerrarMenu()

    mostrarConfirmacion.value = true

}

// Cancelar cierre de sesión

function cancelarCerrarSesion() {

    if (cerrandoSesion.value) {
        return
    }

    mostrarConfirmacion.value = false

}

// Confirmar cierre de sesión real

async function confirmarCerrarSesion() {

    if (cerrandoSesion.value) {
        return
    }

    cerrandoSesion.value = true

    try {

        const resultado =
            await adminAuth.cerrarSesion()

        if (!resultado.exito) {

            window.alert(resultado.mensaje)

            return

        }

        mostrarConfirmacion.value = false

        await router.replace({

            name: 'admin-login'

        })

    } catch {

        window.alert(
            'No fue posible completar el cierre de sesión.'
        )

    } finally {

        cerrandoSesion.value = false

    }

}

// Control del teclado

function manejarTeclado(evento) {

    if (evento.key === 'Escape') {

        if (mostrarConfirmacion.value) {

            cancelarCerrarSesion()

        } else {

            cerrarMenu()

        }

    }

}

// Cerrar menú al cambiar de ruta

watch(

    () => route.fullPath,

    () => {

        cerrarMenu()

    }

)

// Eventos del navegador

onMounted(() => {

    comprobarPantalla()

    window.addEventListener(

        'resize',

        comprobarPantalla

    )

    window.addEventListener(

        'keydown',

        manejarTeclado

    )

})

onUnmounted(() => {

    window.removeEventListener(

        'resize',

        comprobarPantalla

    )

    window.removeEventListener(

        'keydown',

        manejarTeclado

    )

})
</script>

<template>

    <div
        class="admin-layout"
        :class="{
            'menu-colapsado': colapsado,
            'menu-movil-abierto': abiertoMovil
        }"
    >

        <!-- Menú lateral -->

        <AdminSidebar
            :colapsado="colapsado"
            :abierto-movil="abiertoMovil"
            @cerrar-menu="cerrarMenu"
            @cerrar-sesion="solicitarCerrarSesion"
        />

        <!-- Fondo del menú móvil -->

        <Transition name="fondo">

            <button
                v-if="esMovil && abiertoMovil"
                type="button"
                class="admin-overlay"
                aria-label="Cerrar menú lateral"
                @click="cerrarMenu"
            ></button>

        </Transition>

        <!-- Área principal -->

        <div class="admin-area-principal">

            <!-- Barra superior -->

            <AdminHeader
                :titulo="tituloActual"
                :usuario="usuarioAdmin"
                :menu-expandido="menuExpandido"
                @alternar-menu="alternarMenu"
                @cerrar-sesion="solicitarCerrarSesion"
            />

            <!-- Contenido de cada módulo -->

            <main class="admin-contenido">

                <RouterView />

            </main>

            <!-- Pie de página -->

            <footer class="admin-footer">

                <p>
                    © {{ new Date().getFullYear() }}
                    PetZone · Panel administrativo
                </p>

                <span>
                    Versión de desarrollo
                </span>

            </footer>

        </div>

        <!-- Confirmación de cierre de sesión -->

        <Transition name="modal">

            <div
                v-if="mostrarConfirmacion"
                class="modal-fondo"
                @click.self="cancelarCerrarSesion"
            >

                <div
                    class="modal-contenido"
                    role="dialog"
                    aria-modal="true"
                    aria-labelledby="titulo-salida"
                >

                    <button
                        type="button"
                        class="btn-cerrar"
                        aria-label="Cerrar ventana"
                        :disabled="cerrandoSesion"
                        @click="cancelarCerrarSesion"
                    >

                        <X :size="23" />

                    </button>

                    <div class="icono-salida">

                        <LogOut :size="37" />

                    </div>

                    <h2 id="titulo-salida">
                        ¿Cerrar sesión?
                    </h2>

                    <p>
                        Tu sesión administrativa finalizará.
                        Para ingresar nuevamente deberás
                        introducir tus credenciales.
                    </p>

                    <div class="aviso-demo">

                        <Info :size="19" />

                        <span>
                            Se cerrará tu sesión activa
                            en PetZone de forma segura.
                        </span>

                    </div>

                    <div class="modal-acciones">

                        <button
                            type="button"
                            class="admin-btn admin-btn-secundario"
                            :disabled="cerrandoSesion"
                            @click="cancelarCerrarSesion"
                        >

                            Cancelar

                        </button>

                        <button
                            type="button"
                            class="admin-btn admin-btn-peligro"
                            :disabled="cerrandoSesion"
                            @click="confirmarCerrarSesion"
                        >

                            {{
                                cerrandoSesion
                                    ? 'Cerrando sesión...'
                                    : 'Cerrar sesión'
                            }}

                        </button>

                    </div>

                </div>

            </div>

        </Transition>

    </div>

</template>

<style scoped>

/* Distribución administrativa */

.admin-area-principal {
    display: flex;
    flex-direction: column;
    min-width: 0;
    min-height: 100vh;
    margin-left: var(--admin-sidebar-ancho);
    transition: margin-left var(--admin-transicion);
}

.menu-colapsado .admin-area-principal {
    margin-left: var(--admin-sidebar-colapsado);
}

/* Contenido */

.admin-contenido {
    flex: 1;
    min-width: 0;
    padding: 30px;
}

/* Pie de página */

.admin-footer {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 10px;
    padding: 20px 30px;
    background-color: var(--admin-blanco);
    border-top: 1px solid var(--admin-borde);
    color: var(--admin-texto-secundario);
    font-size: 12px;
}

.admin-footer span {
    font-size: 11px;
}

/* Fondo del menú móvil */

.admin-overlay {
    position: fixed;
    inset: 0;
    z-index: 1050;
    width: 100%;
    height: 100%;
    padding: 0;
    background-color: rgba(15, 23, 42, 0.55);
    border: none;
    backdrop-filter: blur(2px);
}

/* Ventana de confirmación */

.modal-fondo {
    position: fixed;
    inset: 0;
    z-index: 2000;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 20px;
    background-color: rgba(15, 23, 42, 0.6);
    backdrop-filter: blur(3px);
}

.modal-contenido {
    position: relative;
    width: 100%;
    max-width: 450px;
    max-height: 90vh;
    overflow-y: auto;
    padding: 30px;
    background-color: var(--admin-blanco);
    border-radius: 18px;
    box-shadow: 0 15px 50px rgba(0, 0, 0, 0.15);
    text-align: center;
}

.btn-cerrar {
    position: absolute;
    top: 15px;
    right: 15px;
    padding: 0;
    background: transparent;
    color: var(--admin-texto-secundario);
    border: none;
}

.icono-salida {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 78px;
    height: 78px;
    margin: 0 auto 20px;
    background-color: #FDECEC;
    color: var(--admin-error);
    border-radius: 50%;
}

.modal-contenido h2 {
    margin-bottom: 15px;
    font-size: 23px;
}

.modal-contenido p {
    color: var(--admin-texto-secundario);
    font-size: 14px;
    line-height: 1.8;
}

.aviso-demo {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    padding: 15px;
    margin-top: 22px;
    background-color: #E8EFF7;
    color: var(--admin-primario);
    border-radius: 9px;
    font-size: 12px;
    line-height: 1.7;
    text-align: left;
}

.aviso-demo svg {
    flex-shrink: 0;
}

.modal-acciones {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 12px;
    margin-top: 25px;
}

.modal-acciones button:disabled {
    opacity: 0.7;
    cursor: not-allowed;
}

/* Animaciones */

.fondo-enter-active,
.fondo-leave-active,
.modal-enter-active,
.modal-leave-active {
    transition: opacity 0.25s ease;
}

.fondo-enter-from,
.fondo-leave-to,
.modal-enter-from,
.modal-leave-to {
    opacity: 0;
}

/* Responsive */

@media (max-width: 1150px) {

    .admin-contenido {
        padding: 23px;
    }

}

@media (max-width: 900px) {

    .admin-area-principal,
    .menu-colapsado .admin-area-principal {
        margin-left: 0;
    }

}

@media (max-width: 600px) {

    .admin-contenido {
        padding: 18px 15px;
    }

    .admin-footer {
        padding: 18px 15px;
        justify-content: center;
        text-align: center;
    }

    .modal-contenido {
        padding: 23px;
    }

    .modal-acciones {
        grid-template-columns: 1fr;
    }

}

@media (prefers-reduced-motion: reduce) {

    .admin-area-principal,
    .fondo-enter-active,
    .fondo-leave-active,
    .modal-enter-active,
    .modal-leave-active {
        transition: none;
    }

}

</style>