
<script setup>
import {
    ClipboardCheck,
    HeartHandshake,
    CircleCheck,
    Heart,
    ShieldCheck,
    Info
} from 'lucide-vue-next'

// Requisitos de adopción
const requisitos = [
    'Ser mayor de 18 años.',
    'Contar con un hogar seguro y adecuado para la mascota.',
    'Tener tiempo disponible para su alimentación, cuidado y compañía.',
    'Contar con los recursos necesarios para cubrir sus necesidades.',
    'Completar el formulario de solicitud con información verdadera.',
    'Participar en el proceso de evaluación y entrevista cuando sea necesario.'
]

// Compromisos del adoptante
const compromisos = [
    'Brindar amor, protección y un trato respetuoso.',
    'Garantizar una alimentación adecuada y agua limpia.',
    'Proporcionar atención veterinaria cuando sea necesaria.',
    'Mantener sus controles de salud y vacunación.',
    'No abandonar, maltratar ni utilizar la mascota con fines comerciales indebidos.',
    'Participar en el seguimiento acordado después de la adopción.'
]
</script>

<template>
    <section
        id="requisitos-adopcion"
        class="adoption-requirements"
    >

        <div class="contenedor">

            <!-- Encabezado -->

            <div class="encabezado-seccion">

                <span class="etiqueta">

                    <ShieldCheck :size="18" />

                    ADOPTA CON RESPONSABILIDAD

                </span>

                <h2>Antes de adoptar</h2>

                <p>
                    Una mascota es un compañero de vida.
                    Conoce los requisitos y compromisos
                    que hacen parte de nuestro programa
                    de adopción responsable.
                </p>

            </div>

            <!-- Requisitos y compromisos -->

            <div class="grid-requisitos">

                <!-- Requisitos -->

                <article class="tarjeta-requisitos">

                    <div class="icono-tarjeta">

                        <ClipboardCheck :size="31" />

                    </div>

                    <h3>Requisitos para adoptar</h3>

                    <p class="descripcion">
                        Condiciones básicas para iniciar
                        una solicitud de adopción.
                    </p>

                    <ul class="lista-requisitos">

                        <li
                            v-for="requisito in requisitos"
                            :key="requisito"
                        >

                            <CircleCheck :size="21" />

                            <span>{{ requisito }}</span>

                        </li>

                    </ul>

                </article>

                <!-- Compromisos -->

                <article class="tarjeta-compromisos">

                    <div class="icono-tarjeta compromiso">

                        <HeartHandshake :size="31" />

                    </div>

                    <h3>Tu compromiso como adoptante</h3>

                    <p class="descripcion">
                        Responsabilidades que asumirás
                        durante la vida de tu mascota.
                    </p>

                    <ul class="lista-compromisos">

                        <li
                            v-for="compromiso in compromisos"
                            :key="compromiso"
                        >

                            <Heart :size="20" />

                            <span>{{ compromiso }}</span>

                        </li>

                    </ul>

                </article>

            </div>

            <!-- Adopción gratuita -->

            <div class="aviso-gratuito">

                <div class="icono-gratuito">

                    <HeartHandshake :size="35" />

                </div>

                <div>

                    <h3>Adopción 100 % gratuita</h3>

                    <p>
                        PetZone no cobra por las solicitudes,
                        reservas ni entregas de mascotas en
                        adopción. Nuestro objetivo es encontrar
                        hogares responsables y brindar nuevas
                        oportunidades.
                    </p>

                </div>

            </div>

            <!-- Gastos de cuidado -->

            <div class="aviso-cuidado">

                <Info :size="20" />

                <p>
                    Recuerda que una adopción gratuita no
                    significa que el cuidado de una mascota
                    no tenga costos. Debes estar preparado
                    para asumir su alimentación, higiene,
                    salud y demás necesidades.
                </p>

            </div>

        </div>

    </section>
</template>

<style scoped>

/* Sección */

.adoption-requirements {
    padding: 80px 0;
    background-color: #F4F7FB;
    scroll-margin-top: 130px;
}

/* Encabezado */

.encabezado-seccion {
    max-width: 720px;
    margin: 0 auto 40px;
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
    margin-bottom: 17px;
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

.grid-requisitos {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 25px;
}

/* Tarjetas */

.tarjeta-requisitos,
.tarjeta-compromisos {
    padding: 35px;
    border-radius: 17px;
}

.tarjeta-requisitos {
    background-color: white;
    border: 1px solid var(--color-borde);
}

.tarjeta-compromisos {
    background: linear-gradient(
        135deg,
        #173B63,
        #244F7D
    );
    border: 1px solid #173B63;
}

/* Iconos */

.icono-tarjeta {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 65px;
    height: 65px;
    margin-bottom: 23px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 14px;
}

.icono-tarjeta.compromiso {
    background-color: rgba(255, 180, 119, 0.15);
    color: #FFB477;
}

/* Títulos */

.tarjeta-requisitos h3,
.tarjeta-compromisos h3 {
    margin-bottom: 12px;
    font-size: 22px;
    font-weight: 700;
    line-height: 1.4;
}

.tarjeta-requisitos h3 {
    color: var(--color-primario);
}

.tarjeta-compromisos h3 {
    color: white;
}

.descripcion {
    margin-bottom: 25px;
    font-size: 13px;
    line-height: 1.8;
}

.tarjeta-requisitos .descripcion {
    color: var(--color-texto-secundario);
}

.tarjeta-compromisos .descripcion {
    color: #D7E5F3;
}

/* Listas */

.lista-requisitos,
.lista-compromisos {
    display: flex;
    flex-direction: column;
    gap: 20px;
    padding: 0;
    margin: 0;
    list-style: none;
}

.lista-requisitos li,
.lista-compromisos li {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    font-size: 14px;
    line-height: 1.7;
}

.lista-requisitos li {
    color: var(--color-texto);
}

.lista-compromisos li {
    color: #F0F5FB;
}

.lista-requisitos svg {
    color: #21865C;
    flex-shrink: 0;
}

.lista-compromisos svg {
    color: #FFB477;
    flex-shrink: 0;
}

/* Adopción gratuita */

.aviso-gratuito {
    display: flex;
    align-items: center;
    gap: 23px;
    padding: 27px;
    margin-top: 28px;
    background-color: #E8F7EF;
    border: 1px solid #BFE4CE;
    border-radius: 13px;
    color: #21734F;
}

.icono-gratuito {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 65px;
    height: 65px;
    flex-shrink: 0;
    background-color: #D7F0E2;
    border-radius: 13px;
}

.aviso-gratuito h3 {
    margin-bottom: 9px;
    font-size: 19px;
}

.aviso-gratuito p {
    font-size: 13px;
    line-height: 1.8;
}

/* Gastos de cuidado */

.aviso-cuidado {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    padding: 18px;
    margin-top: 15px;
    color: var(--color-texto-secundario);
}

.aviso-cuidado svg {
    flex-shrink: 0;
    color: var(--color-primario);
}

.aviso-cuidado p {
    font-size: 12px;
    line-height: 1.8;
}

/* Responsive */

@media (max-width: 800px) {
    .grid-requisitos {
        grid-template-columns: 1fr;
    }
}

@media (max-width: 600px) {
    .adoption-requirements {
        padding: 45px 0;
    }

    .tarjeta-requisitos,
    .tarjeta-compromisos {
        padding: 25px;
    }

    .tarjeta-requisitos h3,
    .tarjeta-compromisos h3 {
        font-size: 19px;
    }

    .lista-requisitos li,
    .lista-compromisos li {
        font-size: 13px;
    }

    .aviso-gratuito {
        align-items: flex-start;
        gap: 14px;
        padding: 18px;
    }

    .icono-gratuito {
        width: 45px;
        height: 45px;
    }

    .encabezado-seccion p {
        font-size: 13px;
    }
}

</style>
