
<script setup>
import {
    PawPrint,
    ClipboardList,
    UserRoundCheck,
    House,
    HeartHandshake,
    ArrowRight,
    Info
} from 'lucide-vue-next'

const emit = defineEmits(['ver-mascotas'])

// Pasos del proceso de adopción
const pasos = [
    {
        numero: '01',
        titulo: 'Conoce a las mascotas',
        descripcion: 'Explora nuestro catálogo y encuentra una mascota que se adapte a tu hogar y estilo de vida.',
        icono: PawPrint
    },
    {
        numero: '02',
        titulo: 'Envía tu solicitud',
        descripcion: 'Inicia sesión y completa el formulario con la información necesaria para solicitar la adopción.',
        icono: ClipboardList
    },
    {
        numero: '03',
        titulo: 'Evaluamos tu solicitud',
        descripcion: 'Nuestro equipo revisará la información y podrá contactarte para realizar una entrevista.',
        icono: UserRoundCheck
    },
    {
        numero: '04',
        titulo: 'Dale un nuevo hogar',
        descripcion: 'Una vez aprobada y formalizada la adopción, podrás recibir a tu nuevo compañero.',
        icono: House
    }
]
</script>

<template>
    <section
        id="proceso-adopcion"
        class="adoption-steps"
    >

        <div class="contenedor">

            <!-- Encabezado -->

            <div class="encabezado-seccion">

                <span class="etiqueta">
                    <HeartHandshake :size="18" />
                    UN NUEVO COMIENZO
                </span>

                <h2>¿Cómo adoptar?</h2>

                <p>
                    Adoptar una mascota es una decisión
                    importante. Te acompañamos durante
                    cada etapa del proceso.
                </p>

            </div>

            <!-- Pasos -->

            <div class="grid-pasos">

                <article
                    v-for="paso in pasos"
                    :key="paso.numero"
                    class="tarjeta-paso"
                >

                    <span class="numero-paso">
                        {{ paso.numero }}
                    </span>

                    <div class="icono-paso">

                        <component
                            :is="paso.icono"
                            :size="35"
                            :stroke-width="1.7"
                        />

                    </div>

                    <h3>{{ paso.titulo }}</h3>

                    <p>{{ paso.descripcion }}</p>

                </article>

            </div>

            <!-- Información importante -->

            <div class="aviso-proceso">

                <Info :size="24" />

                <div>

                    <h3>Una adopción responsable</h3>

                    <p>
                        Enviar una solicitud no garantiza
                        la aprobación ni la reserva de una
                        mascota. Cada solicitud será evaluada
                        teniendo en cuenta su bienestar y
                        las condiciones del hogar.
                    </p>

                </div>

            </div>

            <!-- Acción -->

            <div class="acciones">

                <button
                    type="button"
                    class="btn-principal"
                    @click="emit('ver-mascotas')"
                >

                    <PawPrint :size="21" />

                    Encuentra a tu nuevo amigo

                    <ArrowRight :size="19" />

                </button>

            </div>

        </div>

    </section>
</template>

<style scoped>

/* Sección principal */

.adoption-steps {
    padding: 80px 0;
    background-color: var(--color-blanco);
    scroll-margin-top: 130px;
}

/* Encabezado */

.encabezado-seccion {
    max-width: 700px;
    margin: 0 auto 45px;
    text-align: center;
}

.etiqueta {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 16px;
    color: #B85B20;
    font-size: 12px;
    font-weight: 700;
    letter-spacing: 1px;
}

.encabezado-seccion h2 {
    margin-bottom: 16px;
    color: var(--color-primario);
    font-family: var(--fuente-titulos);
    font-size: clamp(30px, 4vw, 43px);
    font-weight: 800;
}

.encabezado-seccion p {
    color: var(--color-texto-secundario);
    font-size: 15px;
    line-height: 1.8;
}

/* Distribución */

.grid-pasos {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 22px;
}

/* Tarjetas */

.tarjeta-paso {
    position: relative;
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 35px 22px;
    background-color: #F8FAFC;
    border: 1px solid var(--color-borde);
    border-radius: 16px;
    text-align: center;
    transition: var(--transicion);
}

.tarjeta-paso:hover {
    transform: translateY(-5px);
    border-color: #C4D5E6;
    box-shadow: 0 10px 25px rgba(23, 59, 99, 0.08);
}

.numero-paso {
    position: absolute;
    top: 16px;
    right: 18px;
    color: #CCD9E6;
    font-size: 30px;
    font-weight: 800;
}

.icono-paso {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 80px;
    height: 80px;
    margin-bottom: 23px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 50%;
}

.tarjeta-paso h3 {
    margin-bottom: 13px;
    color: var(--color-primario);
    font-size: 17px;
    font-weight: 700;
    line-height: 1.5;
}

.tarjeta-paso p {
    color: var(--color-texto-secundario);
    font-size: 13px;
    line-height: 1.9;
}

/* Aviso */

.aviso-proceso {
    display: flex;
    align-items: flex-start;
    gap: 15px;
    padding: 23px;
    margin-top: 30px;
    background-color: #FFF3E8;
    border: 1px solid #F3D7BD;
    border-radius: 12px;
    color: #98501C;
}

.aviso-proceso svg {
    flex-shrink: 0;
}

.aviso-proceso h3 {
    margin-bottom: 8px;
    font-size: 16px;
}

.aviso-proceso p {
    font-size: 13px;
    line-height: 1.8;
}

/* Botón */

.acciones {
    display: flex;
    justify-content: center;
    margin-top: 35px;
}

.btn-principal {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    padding: 16px 25px;
    background-color: var(--color-primario);
    color: white;
    border: none;
    border-radius: 10px;
    font-family: inherit;
    font-size: 14px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-principal:hover {
    background-color: #102D4D;
    transform: translateY(-2px);
}

.btn-principal:focus-visible {
    outline: 2px solid var(--color-primario);
    outline-offset: 4px;
}

/* Responsive */

@media (max-width: 1050px) {
    .grid-pasos {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }
}

@media (max-width: 600px) {
    .adoption-steps {
        padding: 45px 0;
    }

    .grid-pasos {
        grid-template-columns: 1fr;
        gap: 15px;
    }

    .tarjeta-paso {
        padding: 28px 20px;
    }

    .encabezado-seccion p {
        font-size: 13px;
    }

    .btn-principal {
        width: 100%;
        font-size: 12px;
    }
}

@media (prefers-reduced-motion: reduce) {
    .tarjeta-paso,
    .btn-principal {
        transition: none;
    }

    .tarjeta-paso:hover,
    .btn-principal:hover {
        transform: none;
    }
}

</style>
