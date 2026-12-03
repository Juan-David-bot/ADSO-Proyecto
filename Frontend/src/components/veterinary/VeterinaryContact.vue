
<script setup>
import { computed } from 'vue'

import {
    PhoneCall,
    Phone,
    Clock,
    X,
    Info
} from 'lucide-vue-next'

// Recibir estado y teléfono de contacto
const props = defineProps({

    abierto: {
        type: Boolean,
        default: false
    },

    telefono: {
        type: String,
        default: ''
    }

})

// Evento para cerrar la ventana
const emit = defineEmits(['cerrar'])

// Verificar disponibilidad del teléfono
const telefonoDisponible = computed(() => {

    return /^\+?\d{7,15}$/.test(
        props.telefono.replace(/[\s()-]/g, '')
    )

})

// Construir enlace telefónico
const enlaceTelefono = computed(() => {

    if (!telefonoDisponible.value) {
        return ''
    }

    return `tel:${props.telefono.replace(/[\s()-]/g, '')}`

})

// Cerrar ventana
function cerrarVentana() {

    emit('cerrar')

}
</script>

<template>

    <Teleport to="body">

        <Transition name="modal">

            <div
                v-if="abierto"
                class="modal-fondo"
                @click.self="cerrarVentana"
                @keydown.esc="cerrarVentana"
            >

                <div
                    class="modal-contacto"
                    role="dialog"
                    aria-modal="true"
                    aria-labelledby="titulo-contacto"
                >

                    <!-- Cerrar -->

                    <button
                        type="button"
                        class="btn-cerrar"
                        aria-label="Cerrar ventana"
                        @click="cerrarVentana"
                    >

                        <X :size="24" />

                    </button>

                    <!-- Encabezado -->

                    <div class="icono-contacto">

                        <PhoneCall
                            :size="42"
                            :stroke-width="1.5"
                        />

                    </div>

                    <h2 id="titulo-contacto">

                        Agenda por teléfono

                    </h2>

                    <p class="descripcion">

                        Comunícate con nuestro equipo y
                        te ayudaremos a programar la
                        próxima cita de tu mascota.

                    </p>

                    <!-- Información de contacto -->

                    <div class="informacion-contacto">

                        <div class="dato-contacto">

                            <Phone :size="24" />

                            <div>

                                <span>Línea de atención</span>

                                <strong>

                                    {{ telefonoDisponible
                                        ? telefono
                                        : 'Número por definir' }}

                                </strong>

                            </div>

                        </div>

                        <div class="dato-contacto">

                            <Clock :size="24" />

                            <div>

                                <span>
                                    Horario de atención propuesto
                                </span>

                                <strong>Lunes a sábado</strong>

                                <p>8:00 a. m. – 6:00 p. m.</p>

                            </div>

                        </div>

                    </div>

                    <!-- Aviso -->

                    <div
                        v-if="!telefonoDisponible"
                        class="aviso-contacto"
                    >

                        <Info :size="19" />

                        <p>

                            La línea telefónica estará disponible
                            cuando se configure el número oficial
                            de atención de PetZone.

                        </p>

                    </div>

                    <!-- Acciones -->

                    <div class="acciones-contacto">

                        <a
                            v-if="telefonoDisponible"
                            :href="enlaceTelefono"
                            class="btn-llamar"
                        >

                            <PhoneCall :size="20" />

                            Llamar ahora

                        </a>

                        <button
                            v-else
                            type="button"
                            class="btn-llamar"
                            disabled
                        >

                            <PhoneCall :size="20" />

                            Llamar ahora

                        </button>

                        <button
                            type="button"
                            class="btn-secundario"
                            @click="cerrarVentana"
                        >

                            Cerrar

                        </button>

                    </div>

                </div>

            </div>

        </Transition>

    </Teleport>

</template>

<style scoped>

.modal-fondo {
    position: fixed;
    inset: 0;
    z-index: 9999;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 20px;
    background-color: rgba(15, 23, 42, 0.55);
    backdrop-filter: blur(4px);
}

.modal-contacto {
    position: relative;
    width: 100%;
    max-width: 450px;
    max-height: 90vh;
    overflow-y: auto;
    padding: 35px;
    background-color: white;
    border-radius: 22px;
    text-align: center;
    box-shadow: 0 15px 50px rgba(0, 0, 0, 0.15);
}

.btn-cerrar {
    position: absolute;
    top: 15px;
    right: 15px;
    display: flex;
    align-items: center;
    justify-content: center;
    border: none;
    background: transparent;
    color: #64748B;
    cursor: pointer;
}

.icono-contacto {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 90px;
    height: 90px;
    margin: 0 auto 22px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 50%;
}

.modal-contacto h2 {
    margin-bottom: 12px;
    color: var(--color-primario);
    font-size: 26px;
}

.descripcion {
    margin-bottom: 25px;
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.8;
}

/* Información */

.informacion-contacto {
    display: flex;
    flex-direction: column;
    padding: 18px;
    background-color: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 12px;
    text-align: left;
}

.dato-contacto {
    display: flex;
    align-items: flex-start;
    gap: 14px;
    color: var(--color-primario);
}

.dato-contacto svg {
    flex-shrink: 0;
}

.dato-contacto + .dato-contacto {
    padding-top: 20px;
    margin-top: 20px;
    border-top: 1px solid var(--color-borde);
}

.dato-contacto div {
    display: flex;
    flex-direction: column;
    gap: 7px;
}

.dato-contacto span {
    font-size: 12px;
    color: var(--color-texto-secundario);
}

.dato-contacto strong {
    font-size: 15px;
    font-weight: 600;
}

.dato-contacto p {
    color: var(--color-texto-secundario);
    font-size: 13px;
}

/* Aviso */

.aviso-contacto {
    display: flex;
    align-items: flex-start;
    gap: 9px;
    margin-top: 20px;
    padding: 13px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 8px;
    text-align: left;
}

.aviso-contacto svg {
    flex-shrink: 0;
}

.aviso-contacto p {
    font-size: 11px;
    line-height: 1.7;
}

/* Botones */

.acciones-contacto {
    display: flex;
    flex-direction: column;
    gap: 12px;
    margin-top: 25px;
}

.btn-llamar,
.btn-secundario {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 9px;
    width: 100%;
    padding: 14px;
    border-radius: 9px;
    font-size: 14px;
    font-weight: 600;
    cursor: pointer;
    text-decoration: none;
    transition: var(--transicion);
}

.btn-llamar {
    background-color: var(--color-primario);
    color: white;
    border: none;
}

.btn-llamar:hover:not(:disabled) {
    background-color: #102D4D;
}

.btn-llamar:disabled {
    opacity: 0.5;
    cursor: not-allowed;
}

.btn-secundario {
    background-color: white;
    color: var(--color-primario);
    border: 1px solid var(--color-borde);
}

.btn-secundario:hover {
    background-color: #F4F7FB;
}

/* Animaciones */

.modal-enter-active,
.modal-leave-active {
    transition: opacity 0.25s ease;
}

.modal-enter-from,
.modal-leave-to {
    opacity: 0;
}

/* Responsive */

@media (max-width: 480px) {

    .modal-contacto {
        padding: 25px;
    }

    .modal-contacto h2 {
        font-size: 22px;
    }

}

@media (prefers-reduced-motion: reduce) {

    .modal-enter-active,
    .modal-leave-active {
        transition: none;
    }

}

</style>
