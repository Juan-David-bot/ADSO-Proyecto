
<script setup>
import {
    PawPrint,
    Stethoscope,
    CalendarDays,
    ClipboardCheck,
    PhoneCall,
    ArrowRight
} from 'lucide-vue-next'

// Eventos del componente
const emit = defineEmits([
    'agendar-cita',
    'contactar-telefono'
])

// Pasos para agendar
const pasos = [
    {
        id: 1,
        titulo: 'Selecciona tu mascota',
        descripcion: 'Elige una de las mascotas registradas en tu cuenta de PetZone.',
        icono: PawPrint
    },
    {
        id: 2,
        titulo: 'Elige el servicio',
        descripcion: 'Selecciona un servicio presencial o nuestra orientación telefónica gratuita.',
        icono: Stethoscope
    },
    {
        id: 3,
        titulo: 'Fecha y horario',
        descripcion: 'Escoge el día y horario que mejor se adapten a tus necesidades.',
        icono: CalendarDays
    },
    {
        id: 4,
        titulo: 'Confirma tu cita',
        descripcion: 'Revisa la información y selecciona tu método de pago si el servicio lo requiere.',
        icono: ClipboardCheck
    }
]
</script>

<template>

    <section class="pasos-veterinaria">

        <div class="contenedor">

            <!-- Encabezado -->

            <div class="encabezado-seccion">

                <span class="etiqueta">

                    FÁCIL, RÁPIDO Y CÓMODO

                </span>

                <h2>Agenda tu cita en 4 pasos</h2>

                <p>

                    Cuidar a tu mascota nunca había sido
                    tan sencillo. Programa su próxima
                    cita desde la comodidad de tu hogar.

                </p>

            </div>

            <!-- Pasos -->

            <div class="grid-pasos">

                <article
                    v-for="paso in pasos"
                    :key="paso.id"
                    class="tarjeta-paso"
                >

                    <div class="icono-paso">

                        <component
                            :is="paso.icono"
                            :size="40"
                            :stroke-width="1.7"
                        />

                        <span class="numero-paso">

                            {{ paso.id }}

                        </span>

                    </div>

                    <span class="etiqueta-paso">

                        PASO 0{{ paso.id }}

                    </span>

                    <h3>{{ paso.titulo }}</h3>

                    <p>{{ paso.descripcion }}</p>

                </article>

            </div>

            <!-- Botón principal -->

            <div class="acciones-pasos">

                <button
                    type="button"
                    class="btn-agendar"
                    @click="emit('agendar-cita')"
                >

                    <CalendarDays :size="20" />

                    Comenzar agendamiento

                    <ArrowRight :size="19" />

                </button>

            </div>

            <!-- Atención telefónica -->

            <div class="contacto-alternativo">

                <div class="icono-contacto">

                    <PhoneCall :size="28" />

                </div>

                <div class="informacion-contacto">

                    <h3>

                        ¿Prefieres agendar por teléfono?

                    </h3>

                    <p>

                        Nuestro equipo de atención
                        también puede ayudarte a
                        programar tu cita veterinaria.

                    </p>

                </div>

                <button
                    type="button"
                    class="btn-contacto"
                    @click="emit('contactar-telefono')"
                >

                    Contactarnos

                    <ArrowRight :size="18" />

                </button>

            </div>

        </div>

    </section>

</template>

<style scoped>

/* Sección principal */

.pasos-veterinaria {
    padding: 85px 0;
    background-color: var(--color-blanco);
}

/* Encabezado */

.encabezado-seccion {
    max-width: 700px;
    margin: 0 auto 55px;
    text-align: center;
}

.etiqueta {
    display: block;
    margin-bottom: 14px;
    color: #B85B20;
    font-size: 12px;
    font-weight: 700;
    letter-spacing: 1.2px;
}

.encabezado-seccion h2 {
    margin-bottom: 16px;
    color: var(--color-primario);
    font-family: var(--fuente-titulos);
    font-size: clamp(28px, 3vw, 40px);
    font-weight: 800;
}

.encabezado-seccion p {
    color: var(--color-texto-secundario);
    font-size: 15px;
    line-height: 1.8;
}

/* Distribución de los pasos */

.grid-pasos {
    position: relative;
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 30px;
}

/* Línea decorativa */

.grid-pasos::before {
    content: '';
    position: absolute;
    top: 50px;
    left: 12%;
    right: 12%;
    border-top: 2px dashed #C5D9EC;
}

/* Tarjeta individual */

.tarjeta-paso {
    position: relative;
    display: flex;
    flex-direction: column;
    align-items: center;
    text-align: center;
    padding: 0 10px;
}

/* Icono del paso */

.icono-paso {
    position: relative;
    display: flex;
    align-items: center;
    justify-content: center;
    width: 100px;
    height: 100px;
    margin-bottom: 25px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border: 7px solid white;
    border-radius: 50%;
    transition: var(--transicion);
}

.tarjeta-paso:hover .icono-paso {
    background-color: var(--color-primario);
    color: white;
    transform: translateY(-5px);
}

/* Número */

.numero-paso {
    position: absolute;
    top: -4px;
    right: -4px;
    display: flex;
    align-items: center;
    justify-content: center;
    width: 29px;
    height: 29px;
    background-color: var(--color-secundario);
    color: var(--color-primario);
    border: 3px solid white;
    border-radius: 50%;
    font-size: 12px;
    font-weight: 800;
}

.etiqueta-paso {
    margin-bottom: 12px;
    color: #B85B20;
    font-size: 11px;
    font-weight: 700;
    letter-spacing: 1px;
}

.tarjeta-paso h3 {
    margin-bottom: 12px;
    color: var(--color-primario);
    font-size: 19px;
    line-height: 1.4;
}

.tarjeta-paso p {
    color: var(--color-texto-secundario);
    font-size: 13px;
    line-height: 1.8;
}

/* Acciones */

.acciones-pasos {
    display: flex;
    justify-content: center;
    margin-top: 40px;
}

.btn-agendar {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    padding: 16px 24px;
    background-color: var(--color-primario);
    color: white;
    border: none;
    border-radius: 10px;
    font-size: 14px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-agendar:hover {
    background-color: #102D4D;
    transform: translateY(-2px);
}

/* Contacto alternativo */

.contacto-alternativo {
    display: flex;
    align-items: center;
    gap: 20px;
    max-width: 1000px;
    padding: 25px;
    margin: 50px auto 0;
    background-color: #F4F7FB;
    border: 1px solid #D7E5F3;
    border-radius: 15px;
}

.icono-contacto {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 65px;
    height: 65px;
    flex-shrink: 0;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 13px;
}

.informacion-contacto {
    flex: 1;
}

.informacion-contacto h3 {
    margin-bottom: 8px;
    color: var(--color-primario);
    font-size: 18px;
}

.informacion-contacto p {
    color: var(--color-texto-secundario);
    font-size: 13px;
    line-height: 1.7;
}

.btn-contacto {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 9px;
    padding: 13px 18px;
    background-color: transparent;
    color: var(--color-primario);
    border: 1px solid var(--color-primario);
    border-radius: 9px;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
    white-space: nowrap;
    transition: var(--transicion);
}

.btn-contacto:hover {
    background-color: var(--color-primario);
    color: white;
}

.btn-agendar:focus-visible,
.btn-contacto:focus-visible {
    outline: 2px solid var(--color-primario);
    outline-offset: 4px;
}

/* Diseño responsive */

@media (max-width: 950px) {

    .grid-pasos {
        grid-template-columns: repeat(2, minmax(0, 1fr));
        gap: 40px 25px;
    }

    .grid-pasos::before {
        display: none;
    }

    .contacto-alternativo {
        flex-wrap: wrap;
    }

}

@media (max-width: 550px) {

    .pasos-veterinaria {
        padding: 50px 0;
    }

    .grid-pasos {
        grid-template-columns: 1fr;
    }

    .encabezado-seccion {
        margin-bottom: 35px;
    }

    .tarjeta-paso {
        max-width: 330px;
        margin: 0 auto;
    }

    .contacto-alternativo {
        flex-direction: column;
        align-items: center;
        text-align: center;
        padding: 20px;
    }

    .btn-contacto,
    .btn-agendar {
        width: 100%;
    }

}

@media (prefers-reduced-motion: reduce) {

    .icono-paso,
    .btn-agendar,
    .btn-contacto {
        transition: none;
    }

    .tarjeta-paso:hover .icono-paso,
    .btn-agendar:hover {
        transform: none;
    }

}

</style>
