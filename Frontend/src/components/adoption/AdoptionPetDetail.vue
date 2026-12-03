
<script setup>
import { computed } from 'vue'

import {
    PawPrint,
    CalendarDays,
    Ruler,
    Weight,
    Palette,
    Heart,
    HeartHandshake,
    ShieldCheck,
    CircleCheck,
    CircleX,
    Clock,
    Info,
    ArrowRight,
    Dog,
    Cat,
    Users,
    Stethoscope
} from 'lucide-vue-next'

const props = defineProps({
    mascota: {
        type: Object,
        required: true
    }
})

const emit = defineEmits([
    'solicitar-adopcion',
    'ver-requisitos'
])

// Disponibilidad de la mascota
const disponible = computed(() => {
    return props.mascota.estado === 'Disponible'
})

// Formatear edad
const edadFormateada = computed(() => {

    const meses = props.mascota.edadMeses

    if (meses < 12) {
        return `${meses} ${meses === 1 ? 'mes' : 'meses'}`
    }

    const anios = Math.floor(meses / 12)
    const restantes = meses % 12

    let edad = `${anios} ${anios === 1 ? 'año' : 'años'}`

    if (restantes > 0) {
        edad += ` y ${restantes} ${
            restantes === 1 ? 'mes' : 'meses'
        }`
    }

    return edad

})

// Características principales
const caracteristicas = computed(() => [
    {
        nombre: 'Edad',
        valor: edadFormateada.value,
        icono: CalendarDays
    },
    {
        nombre: 'Sexo',
        valor: props.mascota.sexo,
        icono: PawPrint
    },
    {
        nombre: 'Tamaño',
        valor: props.mascota.tamano,
        icono: Ruler
    },
    {
        nombre: 'Peso',
        valor: `${props.mascota.peso} kg`,
        icono: Weight
    },
    {
        nombre: 'Color',
        valor: props.mascota.color,
        icono: Palette
    },
    {
        nombre: 'Especie',
        valor: props.mascota.especie,
        icono: props.mascota.especie === 'Perro'
            ? Dog
            : Cat
    }
])

// Información veterinaria
const informacionSalud = computed(() => [
    {
        nombre: 'Vacunación',
        estado: props.mascota.vacunado
    },
    {
        nombre: 'Desparasitación',
        estado: props.mascota.desparasitado
    },
    {
        nombre: 'Esterilización',
        estado: props.mascota.esterilizado
    }
])

// Compatibilidad
const compatibilidades = computed(() => [
    {
        nombre: 'Niños',
        estado: props.mascota.compatibleNinos,
        icono: Users
    },
    {
        nombre: 'Otros perros',
        estado: props.mascota.compatiblePerros,
        icono: Dog
    },
    {
        nombre: 'Otros gatos',
        estado: props.mascota.compatibleGatos,
        icono: Cat
    }
])

// Texto de estado veterinario
function textoSalud(estado) {

    if (estado === true) {
        return 'Realizada'
    }

    if (estado === false) {
        return 'Pendiente'
    }

    return 'Sin registrar'

}

// Texto de compatibilidad
function textoCompatibilidad(estado) {

    if (estado === true) {
        return 'Compatible'
    }

    if (estado === false) {
        return 'No compatible'
    }

    return 'Sin evaluar'

}

// Clase según estado
function claseEstado(estado) {

    if (estado === true) {
        return 'positivo'
    }

    if (estado === false) {
        return 'negativo'
    }

    return 'sin-evaluar'

}

// Solicitar adopción
function solicitarAdopcion() {

    if (!disponible.value) {
        return
    }

    emit('solicitar-adopcion', props.mascota.id)

}
</script>

<template>

    <div class="detalle-adopcion">

        <!-- Información principal -->

        <section class="grid-principal">

            <!-- Imagen -->

            <div class="imagen-contenedor">

                <img
                    :src="mascota.imagen"
                    :alt="`Fotografía de demostración de ${mascota.nombre}`"
                    class="imagen-mascota"
                >

                <span
                    class="estado-mascota"
                    :class="{
                        disponible,
                        'no-disponible': !disponible
                    }"
                >

                    <CircleCheck
                        v-if="disponible"
                        :size="17"
                    />

                    <Clock
                        v-else
                        :size="17"
                    />

                    {{ mascota.estado }}

                </span>

                <div class="etiqueta-imagen">

                    <Heart :size="20" />

                    Esperando un hogar

                </div>

            </div>

            <!-- Información de la mascota -->

            <div class="informacion-principal">

                <span class="subtitulo">

                    <PawPrint :size="18" />

                    CONOCE A TU NUEVO AMIGO

                </span>

                <h1>

                    ¡Hola, soy

                    <span>{{ mascota.nombre }}!</span>

                </h1>

                <p class="raza">

                    {{ mascota.especie }}

                    ·

                    {{ mascota.raza }}

                </p>

                <p class="descripcion">

                    {{ mascota.descripcion }}

                </p>

                <!-- Características -->

                <div class="grid-caracteristicas">

                    <div
                        v-for="dato in caracteristicas"
                        :key="dato.nombre"
                        class="caracteristica"
                    >

                        <div class="icono-caracteristica">

                            <component
                                :is="dato.icono"
                                :size="23"
                            />

                        </div>

                        <div>

                            <span>{{ dato.nombre }}</span>

                            <strong>{{ dato.valor }}</strong>

                        </div>

                    </div>

                </div>

                <!-- Adopción gratuita -->

                <div class="adopcion-gratuita">

                    <div class="icono-gratuito">

                        <HeartHandshake :size="32" />

                    </div>

                    <div>

                        <h3>Adopción 100 % gratuita</h3>

                        <p>

                            No tendrás que realizar ningún
                            pago para solicitar su adopción.

                        </p>

                    </div>

                </div>

                <!-- Acciones -->

                <div class="acciones-principales">

                    <button
                        type="button"
                        class="btn-adoptar"
                        :disabled="!disponible"
                        @click="solicitarAdopcion"
                    >

                        <HeartHandshake :size="23" />

                        {{ disponible
                            ? `Adoptar a ${mascota.nombre}`
                            : 'Adopción no disponible' }}

                        <ArrowRight
                            v-if="disponible"
                            :size="20"
                        />

                    </button>

                    <button
                        type="button"
                        class="btn-requisitos"
                        @click="emit('ver-requisitos')"
                    >

                        <ShieldCheck :size="20" />

                        Consultar requisitos

                    </button>

                </div>

                <div class="nota-solicitud">

                    <Info :size="18" />

                    <p>

                        La solicitud será evaluada por
                        nuestro equipo. Enviarla no
                        garantiza la aprobación de
                        la adopción.

                    </p>

                </div>

            </div>

        </section>

        <!-- Historia y personalidad -->

        <section class="tarjeta-informacion">

            <div class="encabezado-tarjeta">

                <div class="icono-tarjeta naranja">

                    <Heart :size="28" />

                </div>

                <div>

                    <h2>Mi historia</h2>

                    <p>

                        Conoce un poco más sobre
                        {{ mascota.nombre }}.

                    </p>

                </div>

            </div>

            <p class="texto-historia">

                {{ mascota.historia }}

            </p>

            <div class="personalidad">

                <h3>Mi personalidad</h3>

                <div class="lista-personalidad">

                    <span
                        v-for="caracteristica in mascota.personalidad"
                        :key="caracteristica"
                        class="etiqueta-personalidad"
                    >

                        <Heart :size="15" />

                        {{ caracteristica }}

                    </span>

                </div>

            </div>

        </section>

        <!-- Salud y compatibilidad -->

        <div class="grid-informacion">

            <!-- Información veterinaria -->

            <section class="tarjeta-informacion">

                <div class="encabezado-tarjeta">

                    <div class="icono-tarjeta verde">

                        <Stethoscope :size="28" />

                    </div>

                    <div>

                        <h2>Información veterinaria</h2>

                        <p>

                            Cuidados y procedimientos
                            registrados.

                        </p>

                    </div>

                </div>

                <div class="lista-estados">

                    <div
                        v-for="dato in informacionSalud"
                        :key="dato.nombre"
                        class="fila-estado"
                    >

                        <span>{{ dato.nombre }}</span>

                        <strong
                            class="estado"
                            :class="dato.estado === true
                                ? 'positivo'
                                : 'sin-evaluar'"
                        >

                            <CircleCheck
                                v-if="dato.estado === true"
                                :size="18"
                            />

                            <Clock
                                v-else
                                :size="18"
                            />

                            {{ textoSalud(dato.estado) }}

                        </strong>

                    </div>

                </div>

                <div class="aviso-tarjeta">

                    <Info :size="19" />

                    <p>

                        Los registros veterinarios reales
                        se conservarán en el historial
                        de la mascota.

                    </p>

                </div>

            </section>

            <!-- Compatibilidad -->

            <section class="tarjeta-informacion">

                <div class="encabezado-tarjeta">

                    <div class="icono-tarjeta azul">

                        <Users :size="28" />

                    </div>

                    <div>

                        <h2>Compatibilidad</h2>

                        <p>

                            Convivencia con personas
                            y otras mascotas.

                        </p>

                    </div>

                </div>

                <div class="lista-estados">

                    <div
                        v-for="dato in compatibilidades"
                        :key="dato.nombre"
                        class="fila-estado"
                    >

                        <span class="nombre-compatibilidad">

                            <component
                                :is="dato.icono"
                                :size="20"
                            />

                            {{ dato.nombre }}

                        </span>

                        <strong
                            class="estado"
                            :class="claseEstado(dato.estado)"
                        >

                            <CircleCheck
                                v-if="dato.estado === true"
                                :size="18"
                            />

                            <CircleX
                                v-else-if="dato.estado === false"
                                :size="18"
                            />

                            <Info
                                v-else
                                :size="18"
                            />

                            {{ textoCompatibilidad(dato.estado) }}

                        </strong>

                    </div>

                </div>

                <div class="aviso-tarjeta">

                    <Info :size="19" />

                    <p>

                        La convivencia debe realizarse
                        de manera gradual y teniendo
                        en cuenta el comportamiento
                        de cada mascota.

                    </p>

                </div>

            </section>

        </div>

        <!-- Invitación final -->

        <section class="banner-final">

            <div class="icono-final">

                <HeartHandshake :size="43" />

            </div>

            <div class="contenido-final">

                <h2>

                    ¿Te gustaría darle un hogar
                    a {{ mascota.nombre }}?

                </h2>

                <p>

                    Una adopción responsable puede
                    ser el comienzo de una gran historia.

                </p>

            </div>

            <button
                type="button"
                class="btn-final"
                :disabled="!disponible"
                @click="solicitarAdopcion"
            >

                Solicitar adopción

                <ArrowRight :size="20" />

            </button>

        </section>

        <!-- Aviso de demostración -->

        <div class="aviso-demo">

            <Info :size="19" />

            <p>

                Esta mascota y su información son
                ficticias y hacen parte de la demostración
                del módulo de Adopciones de PetZone.

            </p>

        </div>

    </div>

</template>

<style scoped>

/* Contenedor principal */

.detalle-adopcion {
    display: flex;
    flex-direction: column;
    gap: 28px;
}

/* Distribución principal */

.grid-principal {
    display: grid;
    grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
    align-items: start;
    gap: 35px;
}

/* Imagen */

.imagen-contenedor {
    position: relative;
    min-height: 540px;
    background-color: #E8EFF7;
    border-radius: 20px;
    overflow: hidden;
}

.imagen-mascota {
    display: block;
    width: 100%;
    height: 100%;
    min-height: 540px;
    max-height: 680px;
    object-fit: cover;
    object-position: center;
}

/* Estado de disponibilidad */

.estado-mascota {
    position: absolute;
    top: 20px;
    left: 20px;
    display: flex;
    align-items: center;
    gap: 7px;
    padding: 10px 15px;
    border-radius: 25px;
    font-size: 12px;
    font-weight: 700;
    box-shadow: 0 5px 15px rgba(0, 0, 0, 0.08);
}

.estado-mascota.disponible {
    background-color: #E8F7EF;
    color: #21865C;
}

.estado-mascota.no-disponible {
    background-color: #FFF3E8;
    color: #B85B20;
}

.etiqueta-imagen {
    position: absolute;
    bottom: 20px;
    left: 20px;
    display: flex;
    align-items: center;
    gap: 9px;
    padding: 12px 16px;
    background-color: rgba(255, 255, 255, 0.95);
    color: var(--color-primario);
    border-radius: 10px;
    font-size: 13px;
    font-weight: 700;
}

.etiqueta-imagen svg {
    color: #D97732;
}

/* Información principal */

.informacion-principal {
    padding: 30px;
    background-color: white;
    border: 1px solid var(--color-borde);
    border-radius: 20px;
}

.subtitulo {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 15px;
    color: #B85B20;
    font-size: 11px;
    font-weight: 700;
    letter-spacing: 1px;
}

.informacion-principal h1 {
    margin-bottom: 10px;
    color: var(--color-primario);
    font-family: var(--fuente-titulos);
    font-size: clamp(29px, 4vw, 47px);
    font-weight: 800;
    line-height: 1.2;
}

.informacion-principal h1 span {
    color: #D97732;
}

.raza {
    margin-bottom: 20px;
    color: var(--color-texto-secundario);
    font-size: 15px;
}

.descripcion {
    margin-bottom: 25px;
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.85;
}

/* Características */

.grid-caracteristicas {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 13px;
}

.caracteristica {
    display: flex;
    align-items: center;
    gap: 11px;
    min-width: 0;
    padding: 13px;
    background-color: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 11px;
}

.icono-caracteristica {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 42px;
    height: 42px;
    flex-shrink: 0;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 9px;
}

.caracteristica > div:last-child {
    display: flex;
    flex-direction: column;
    gap: 6px;
    min-width: 0;
}

.caracteristica span {
    color: var(--color-texto-secundario);
    font-size: 11px;
}

.caracteristica strong {
    color: var(--color-primario);
    font-size: 13px;
    font-weight: 700;
    overflow-wrap: anywhere;
}

/* Adopción gratuita */

.adopcion-gratuita {
    display: flex;
    align-items: center;
    gap: 15px;
    padding: 19px;
    margin-top: 24px;
    background-color: #E8F7EF;
    border: 1px solid #BFE4CE;
    border-radius: 12px;
    color: #21734F;
}

.icono-gratuito {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 54px;
    height: 54px;
    flex-shrink: 0;
    background-color: #D7F0E2;
    border-radius: 11px;
}

.adopcion-gratuita h3 {
    margin-bottom: 7px;
    font-size: 16px;
}

.adopcion-gratuita p {
    font-size: 12px;
    line-height: 1.7;
}

/* Botones */

.acciones-principales {
    display: flex;
    flex-direction: column;
    gap: 12px;
    margin-top: 24px;
}

.btn-adoptar,
.btn-requisitos,
.btn-final {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    min-height: 52px;
    padding: 14px 18px;
    border-radius: 10px;
    font-family: inherit;
    font-size: 14px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-adoptar {
    background-color: var(--color-primario);
    color: white;
    border: 1px solid var(--color-primario);
}

.btn-adoptar:hover:not(:disabled) {
    background-color: #102D4D;
    transform: translateY(-2px);
}

.btn-requisitos {
    background-color: white;
    color: var(--color-primario);
    border: 1px solid var(--color-primario);
}

.btn-requisitos:hover {
    background-color: #E8EFF7;
}

.btn-adoptar:disabled,
.btn-final:disabled {
    opacity: 0.5;
    cursor: not-allowed;
}

/* Aviso de solicitud */

.nota-solicitud {
    display: flex;
    align-items: flex-start;
    gap: 9px;
    margin-top: 18px;
    color: var(--color-texto-secundario);
}

.nota-solicitud svg {
    flex-shrink: 0;
    color: var(--color-primario);
}

.nota-solicitud p {
    font-size: 11px;
    line-height: 1.8;
}

/* Tarjetas de información */

.tarjeta-informacion {
    min-width: 0;
    padding: 28px;
    background-color: white;
    border: 1px solid var(--color-borde);
    border-radius: 17px;
}

.encabezado-tarjeta {
    display: flex;
    align-items: center;
    gap: 15px;
    padding-bottom: 20px;
    margin-bottom: 22px;
    border-bottom: 1px solid var(--color-borde);
}

.icono-tarjeta {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 54px;
    height: 54px;
    flex-shrink: 0;
    border-radius: 12px;
}

.icono-tarjeta.naranja {
    background-color: #FFF3E8;
    color: #B85B20;
}

.icono-tarjeta.verde {
    background-color: #E8F7EF;
    color: #21865C;
}

.icono-tarjeta.azul {
    background-color: #E8EFF7;
    color: var(--color-primario);
}

.encabezado-tarjeta h2 {
    margin-bottom: 7px;
    color: var(--color-primario);
    font-size: 20px;
    line-height: 1.4;
}

.encabezado-tarjeta p {
    color: var(--color-texto-secundario);
    font-size: 12px;
    line-height: 1.6;
}

/* Historia */

.texto-historia {
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.9;
}

.personalidad {
    padding-top: 25px;
    margin-top: 25px;
    border-top: 1px solid var(--color-borde);
}

.personalidad h3 {
    margin-bottom: 15px;
    color: var(--color-primario);
    font-size: 17px;
}

.lista-personalidad {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
}

.etiqueta-personalidad {
    display: inline-flex;
    align-items: center;
    gap: 7px;
    padding: 9px 14px;
    background-color: #FFF3E8;
    color: #B85B20;
    border-radius: 25px;
    font-size: 12px;
    font-weight: 600;
}

/* Salud y compatibilidad */

.grid-informacion {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 25px;
}

.lista-estados {
    display: flex;
    flex-direction: column;
    gap: 12px;
}

.fila-estado {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 12px;
    padding: 15px;
    background-color: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 9px;
    color: var(--color-primario);
    font-size: 13px;
}

.nombre-compatibilidad {
    display: flex;
    align-items: center;
    gap: 8px;
}

.estado {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
}

.estado.positivo {
    color: #21865C;
}

.estado.negativo {
    color: #DC2626;
}

.estado.sin-evaluar {
    color: #B85B20;
}

.aviso-tarjeta {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    padding: 15px;
    margin-top: 20px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 9px;
}

.aviso-tarjeta svg {
    flex-shrink: 0;
}

.aviso-tarjeta p {
    font-size: 12px;
    line-height: 1.8;
}

/* Banner final */

.banner-final {
    display: flex;
    align-items: center;
    gap: 23px;
    padding: 32px;
    background: linear-gradient(
        135deg,
        #173B63,
        #244F7D
    );
    border-radius: 17px;
}

.icono-final {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 80px;
    height: 80px;
    flex-shrink: 0;
    background-color: rgba(255, 180, 119, 0.15);
    color: #FFB477;
    border-radius: 17px;
}

.contenido-final {
    flex: 1;
}

.contenido-final h2 {
    margin-bottom: 12px;
    color: white;
    font-size: 22px;
    line-height: 1.5;
}

.contenido-final p {
    color: #D7E5F3;
    font-size: 13px;
    line-height: 1.8;
}

.btn-final {
    flex-shrink: 0;
    background-color: #FF914D;
    color: #173B63;
    border: none;
}

.btn-final:hover:not(:disabled) {
    background-color: #FFB477;
}

/* Aviso de demostración */

.aviso-demo {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    padding: 15px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 10px;
}

.aviso-demo svg {
    flex-shrink: 0;
}

.aviso-demo p {
    font-size: 12px;
    line-height: 1.8;
}

/* Accesibilidad */

.btn-adoptar:focus-visible,
.btn-requisitos:focus-visible,
.btn-final:focus-visible {
    outline: 2px solid #D97732;
    outline-offset: 4px;
}

/* Responsive */

@media (max-width: 1050px) {

    .grid-principal {
        gap: 22px;
    }

    .informacion-principal {
        padding: 23px;
    }

    .banner-final {
        flex-wrap: wrap;
    }

    .btn-final {
        margin-left: auto;
    }

}

@media (max-width: 850px) {

    .grid-principal,
    .grid-informacion {
        grid-template-columns: 1fr;
    }

    .imagen-contenedor,
    .imagen-mascota {
        min-height: 380px;
    }

    .imagen-mascota {
        max-height: 500px;
    }

}

@media (max-width: 500px) {

    .imagen-contenedor,
    .imagen-mascota {
        min-height: 300px;
    }

    .imagen-mascota {
        max-height: 400px;
    }

    .informacion-principal,
    .tarjeta-informacion {
        padding: 19px;
    }

    .grid-caracteristicas {
        gap: 9px;
    }

    .caracteristica {
        padding: 10px;
        gap: 8px;
    }

    .icono-caracteristica {
        width: 34px;
        height: 34px;
    }

    .caracteristica strong {
        font-size: 11px;
    }

    .encabezado-tarjeta h2 {
        font-size: 17px;
    }

    .banner-final {
        flex-direction: column;
        align-items: flex-start;
        padding: 23px;
    }

    .btn-final {
        width: 100%;
    }

    .contenido-final h2 {
        font-size: 19px;
    }

}

@media (prefers-reduced-motion: reduce) {

    .btn-adoptar,
    .btn-requisitos,
    .btn-final {
        transition: none;
    }

    .btn-adoptar:hover {
        transform: none;
    }

}

</style>
