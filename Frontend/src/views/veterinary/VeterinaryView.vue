
<script setup>
import { ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { ChevronRight } from 'lucide-vue-next'

// Componentes de veterinaria
import VeterinaryHero from '../../components/veterinary/VeterinaryHero.vue'
import VeterinaryServices from '../../components/veterinary/VeterinaryServices.vue'
import VeterinarySteps from '../../components/veterinary/VeterinarySteps.vue'
import VeterinaryCTA from '../../components/veterinary/VeterinaryCTA.vue'
import VeterinaryContact from '../../components/veterinary/VeterinaryContact.vue'

// Datos de los servicios
import { serviciosVeterinarios } from '../../data/serviciosVeterinarios.js'

const router = useRouter()

// Ventana de contacto telefónico
const mostrarContacto = ref(false)

// Número oficial pendiente de configuración
const telefonoVeterinaria = ''

// Navegar al formulario de agendamiento
function agendarCita(idServicio = null) {

    const servicio = serviciosVeterinarios.find(
        item =>
            item.id === idServicio &&
            item.disponible
    )

    router.push({

        name: 'agendar-cita',

        query: servicio
            ? { servicio: servicio.id }
            : {}

    })

}

// Abrir ventana de contacto
function contactarTelefono() {

    mostrarContacto.value = true

}

// Cerrar ventana de contacto
function cerrarContacto() {

    mostrarContacto.value = false

}
</script>

<template>

    <div class="veterinary-view">

        <!-- Ruta de navegación -->

        <div class="contenedor">

            <div class="breadcrumb">

                <RouterLink to="/">
                    Inicio
                </RouterLink>

                <ChevronRight :size="15" />

                <span>Veterinaria</span>

            </div>

        </div>

        <!-- Banner principal -->

        <VeterinaryHero
            @agendar-cita="agendarCita"
            @contactar-telefono="contactarTelefono"
        />

        <!-- Servicios veterinarios -->

        <VeterinaryServices
            @agendar-cita="agendarCita"
        />

        <!-- Pasos de agendamiento -->

        <VeterinarySteps
            @agendar-cita="agendarCita"
            @contactar-telefono="contactarTelefono"
        />

        <!-- Banner final -->

        <VeterinaryCTA
            @agendar-cita="agendarCita"
            @contactar-telefono="contactarTelefono"
        />

        <!-- Ventana telefónica -->

        <VeterinaryContact
            :abierto="mostrarContacto"
            :telefono="telefonoVeterinaria"
            @cerrar="cerrarContacto"
        />

    </div>

</template>

<style scoped>

.veterinary-view {
    min-height: 60vh;
    background-color: var(--color-blanco);
}

/* Ruta de navegación */

.breadcrumb {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 20px 0;
    color: var(--color-texto-secundario);
    font-size: 13px;
}

.breadcrumb a:hover {
    color: var(--color-primario);
}

.breadcrumb span {
    color: var(--color-primario);
    font-weight: 600;
}

</style>
