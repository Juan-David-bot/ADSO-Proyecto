<script setup>
import {
    PawPrint,
    Facebook,
    Instagram,
    MessageCircle,
    MapPin,
    Mail,
    Phone,
    Clock,
    Heart
} from 'lucide-vue-next'

const anioActual = new Date().getFullYear()

const enlaces = [
    'Inicio',
    'Productos',
    'Veterinaria',
    'Adopciones',
    'Ofertas'
]

const servicios = [
    'Mi cuenta',
    'Mis pedidos',
    'Preguntas frecuentes',
    'Políticas de privacidad',
    'Términos y condiciones'
]
</script>

<template>

    <footer class="footer">

        <div class="contenedor">

            <div class="footer-grid">

                <!-- Información de PetZone -->

                <div class="footer-columna">

                    <div class="logo">

                        <PawPrint :size="35" />

                        <h2>Pet<span>Zone</span></h2>

                    </div>

                    <p class="descripcion">
                        Todo lo que tu mascota necesita, en un
                        solo lugar. Trabajamos por su bienestar
                        y felicidad.
                    </p>

                    <div class="redes-sociales">

                        <button type="button" aria-label="Facebook">
                            <Facebook :size="20" />
                        </button>

                        <button type="button" aria-label="Instagram">
                            <Instagram :size="20" />
                        </button>

                        <button type="button" aria-label="WhatsApp">
                            <MessageCircle :size="20" />
                        </button>

                    </div>

                </div>

                <!-- Enlaces principales -->

                <div class="footer-columna">

                    <h3>Explora PetZone</h3>

                    <ul class="enlaces">

                        <li
                            v-for="enlace in enlaces"
                            :key="enlace"
                        >
                            <span>{{ enlace }}</span>
                        </li>

                    </ul>

                </div>

                <!-- Servicio al cliente -->

                <div class="footer-columna">

                    <h3>Servicio al cliente</h3>

                    <ul class="enlaces">

                        <li
                            v-for="servicio in servicios"
                            :key="servicio"
                        >
                            <span>{{ servicio }}</span>
                        </li>

                    </ul>

                </div>

                <!-- Información de contacto -->

                <div class="footer-columna">

                    <h3>Contáctanos</h3>

                    <ul class="contacto">

                        <li>
                            <MapPin :size="19" />
                            <span>Cali, Colombia</span>
                        </li>

                        <li>
                            <Mail :size="19" />
                            <span>servicliente01@petzone.com</span>
                        </li>

                        <li>
                            <Phone :size="19" />
                            <span>WhatsApp: +57 312-278-1133</span>
                        </li>

                        <li>
                            <Clock :size="19" />
                            <span>Lunes a sábado</span>
                        </li>

                    </ul>

                </div>

            </div>

            <!-- Parte inferior -->

            <div class="footer-inferior">

                <p>
                    © {{ anioActual }} PetZone.
                    Todos los derechos reservados.
                </p>

                <div class="mensaje">

                    Hecho con

                    <Heart :size="16" fill="currentColor" />

                    por el bienestar animal.

                </div>

            </div>

        </div>

    </footer>

</template>

<style scoped>

/* Footer principal */

.footer {
    background-color: var(--color-primario);
    color: var(--color-blanco);
    padding: 60px 0 0;
}

.footer-grid {
    display: grid;
    grid-template-columns: 1.4fr 1fr 1.2fr 1fr;
    gap: 40px;
    padding-bottom: 45px;
}

/* Logo */

.logo {
    display: flex;
    align-items: center;
    gap: 10px;
    color: var(--color-secundario);
    margin-bottom: 20px;
}

.logo h2 {
    font-size: 32px;
    font-weight: 800;
    color: var(--color-blanco);
    letter-spacing: -1px;
}

.logo h2 span {
    color: var(--color-secundario);
}

.descripcion {
    color: #CBD5E1;
    font-size: 14px;
    line-height: 1.8;
    margin-bottom: 25px;
}

/* Redes sociales */

.redes-sociales {
    display: flex;
    gap: 12px;
}

.redes-sociales button {
    width: 40px;
    height: 40px;
    display: flex;
    align-items: center;
    justify-content: center;
    border: 1px solid rgba(255, 255, 255, 0.15);
    border-radius: 50%;
    background-color: rgba(255, 255, 255, 0.08);
    color: var(--color-blanco);
    transition: var(--transicion);
}

.redes-sociales button:hover {
    background-color: var(--color-secundario);
    color: var(--color-primario);
    transform: translateY(-4px);
}

/* Columnas */

.footer-columna h3 {
    font-size: 17px;
    font-weight: 600;
    margin-bottom: 22px;
}

/* Enlaces */

.enlaces {
    display: flex;
    flex-direction: column;
    gap: 13px;
}

.enlaces li {
    font-size: 14px;
    color: #CBD5E1;
}

/* Contacto */

.contacto {
    display: flex;
    flex-direction: column;
    gap: 18px;
}

.contacto li {
    display: flex;
    align-items: center;
    gap: 12px;
    color: #CBD5E1;
    font-size: 14px;
}

.contacto li svg {
    color: var(--color-secundario);
    flex-shrink: 0;
}

/* Parte inferior del footer */

.footer-inferior {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 15px;
    padding: 23px 0;
    border-top: 1px solid rgba(255, 255, 255, 0.15);
    color: #CBD5E1;
    font-size: 13px;
}

.mensaje {
    display: flex;
    align-items: center;
    gap: 7px;
}

.mensaje svg {
    color: var(--color-secundario);
}

/* Diseño responsive */

@media (max-width: 1000px) {

    .footer-grid {
        grid-template-columns: repeat(2, 1fr);
        gap: 35px;
    }

}

@media (max-width: 600px) {

    .footer {
        padding-top: 40px;
    }

    .footer-grid {
        grid-template-columns: 1fr;
        gap: 30px;
    }

    .footer-inferior {
        flex-direction: column;
        text-align: center;
    }

}

</style>
