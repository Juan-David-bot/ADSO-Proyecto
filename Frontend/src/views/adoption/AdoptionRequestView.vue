
<script setup>
import { ref, computed, nextTick, watch } from 'vue'

import {
    RouterLink,
    useRoute
} from 'vue-router'

import {
    HeartHandshake,
    ChevronRight,
    ArrowLeft,
    UserRoundCheck,
    AlertCircle,
    SearchX,
    Info
} from 'lucide-vue-next'

// Componentes
import AdoptionForm from '../../components/adoption/AdoptionForm.vue'
import AdoptionSummary from '../../components/adoption/AdoptionSummary.vue'
import AdoptionConfirmation from '../../components/adoption/AdoptionConfirmation.vue'

// Datos y autenticación
import { mascotasAdopcion } from '../../data/mascotasAdopcion.js'
import { useAuthStore } from '../../stores/auth.js'

const route = useRoute()
const auth = useAuthStore()

// Recuperar mascota seleccionada
const mascota = computed(() => {
    return mascotasAdopcion.find(
        item => String(item.id) === route.params.id
    ) || null
})

// Comprobar disponibilidad
const disponible = computed(() => {
    return mascota.value?.estado === 'Disponible'
})

// Datos iniciales del formulario
function datosIniciales() {
    return {
        nombre: auth.usuario?.nombre || '',
        apellido: auth.usuario?.apellido || '',
        correo: auth.usuario?.correo || '',
        telefono: String(auth.usuario?.telefono || ''),
        fechaNacimiento: auth.usuario?.fechaNacimiento || '',

        ciudad: auth.usuario?.ciudad || '',
        barrio: '',
        direccion: '',
        tipoVivienda: '',
        condicionVivienda: '',
        permiteMascotas: '',
        acuerdoFamilia: '',

        experiencia: '',
        otrasMascotas: '',
        detalleMascotas: '',
        tiempoDisponible: '',
        recursos: '',

        motivo: '',
        planCuidado: '',

        aceptaCuidado: false,
        aceptaNoAbandono: false,
        aceptaSeguimiento: false,
        aceptaVeracidad: false,
        aceptaCondiciones: false
    }
}

const solicitud = ref(datosIniciales())

// Estados
const errores = ref([])
const procesando = ref(false)
const solicitudVerificada = ref(null)
const panelErrores = ref(null)

// Reiniciar formulario si cambia la mascota
watch(
    () => route.params.id,
    () => {
        solicitud.value = datosIniciales()
        solicitudVerificada.value = null
        errores.value = []
    }
)

// Limpiar detalles de mascotas cuando no aplica
watch(
    () => solicitud.value.otrasMascotas,
    valor => {
        if (valor !== 'Si') {
            solicitud.value.detalleMascotas = ''
        }
    }
)

// Validar correo
function correoValido(correo) {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(
        correo.trim()
    )
}

// Validar teléfono
function telefonoValido(telefono) {
    return /^\d{10}$/.test(telefono.trim())
}

// Validar campos de texto
function textoValido(texto, minimo, maximo) {
    if (typeof texto !== 'string') {
        return false
    }

    const longitud = texto.trim().length

    return longitud >= minimo && longitud <= maximo
}

// Validar fecha de nacimiento y mayoría de edad
function mayorDeEdad(fechaNacimiento) {

    if (
        !/^\d{4}-\d{2}-\d{2}$/.test(fechaNacimiento) ||
        fechaNacimiento < '1900-01-01'
    ) {
        return false
    }

    const [anio, mes, dia] =
        fechaNacimiento.split('-').map(Number)

    const nacimiento = new Date(anio, mes - 1, dia)

    // Verificar que la fecha realmente exista
    if (
        nacimiento.getFullYear() !== anio ||
        nacimiento.getMonth() !== mes - 1 ||
        nacimiento.getDate() !== dia
    ) {
        return false
    }

    const hoy = new Date()

    let edad = hoy.getFullYear() - anio

    const diferenciaMeses =
        hoy.getMonth() - nacimiento.getMonth()

    if (
        diferenciaMeses < 0 ||
        (
            diferenciaMeses === 0 &&
            hoy.getDate() < dia
        )
    ) {
        edad--
    }

    return edad >= 18
}

// Validar todos los datos
function validarSolicitud() {

    const datos = solicitud.value
    const mensajes = []

    if (!auth.autenticado) {
        mensajes.push(
            'Debes iniciar sesión para solicitar una adopción.'
        )
    }

    if (!mascota.value || !disponible.value) {
        mensajes.push(
            'La mascota seleccionada no está disponible.'
        )
    }

    // Información personal

    if (!textoValido(datos.nombre, 1, 60)) {
        mensajes.push('Ingresa un nombre válido.')
    }

    if (!textoValido(datos.apellido, 1, 60)) {
        mensajes.push('Ingresa un apellido válido.')
    }

    if (
        !correoValido(datos.correo) ||
        datos.correo.trim().length > 150
    ) {
        mensajes.push('Ingresa un correo electrónico válido.')
    }

    if (!telefonoValido(datos.telefono)) {
        mensajes.push(
            'Ingresa un número de teléfono de 10 dígitos.'
        )
    }

    if (!mayorDeEdad(datos.fechaNacimiento)) {
        mensajes.push(
            'Debes ingresar una fecha de nacimiento válida y tener al menos 18 años.'
        )
    }

    // Información de vivienda

    if (!textoValido(datos.ciudad, 1, 80)) {
        mensajes.push('Ingresa tu ciudad o municipio.')
    }

    if (!textoValido(datos.barrio, 1, 80)) {
        mensajes.push('Ingresa el nombre de tu barrio.')
    }

    if (!textoValido(datos.direccion, 1, 150)) {
        mensajes.push('Ingresa una dirección válida.')
    }

    if (
        !['Casa', 'Apartamento', 'Finca', 'Otro']
            .includes(datos.tipoVivienda)
    ) {
        mensajes.push('Selecciona el tipo de vivienda.')
    }

    if (
        !['Propia', 'Arrendada', 'Familiar', 'Otra']
            .includes(datos.condicionVivienda)
    ) {
        mensajes.push(
            'Selecciona la condición de tu vivienda.'
        )
    }

    if (!['Si', 'No'].includes(datos.permiteMascotas)) {
        mensajes.push(
            'Indica si está permitido tener mascotas en tu vivienda.'
        )
    }

    if (
        !['Si', 'No', 'Vivo solo']
            .includes(datos.acuerdoFamilia)
    ) {
        mensajes.push(
            'Responde la pregunta sobre el acuerdo de tu hogar.'
        )
    }

    // Experiencia con mascotas

    if (!['Si', 'No'].includes(datos.experiencia)) {
        mensajes.push(
            'Indica si has tenido mascotas anteriormente.'
        )
    }

    if (!['Si', 'No'].includes(datos.otrasMascotas)) {
        mensajes.push(
            'Indica si actualmente tienes otras mascotas.'
        )
    }

    if (
        datos.otrasMascotas === 'Si' &&
        !textoValido(datos.detalleMascotas, 1, 500)
    ) {
        mensajes.push(
            'Describe las mascotas que tienes actualmente.'
        )
    }

    const tiemposPermitidos = [
        'Menos de 2 horas',
        'Entre 2 y 4 horas',
        'Entre 4 y 8 horas',
        'Más de 8 horas'
    ]

    if (!tiemposPermitidos.includes(datos.tiempoDisponible)) {
        mensajes.push(
            'Selecciona el tiempo disponible para cuidar a la mascota.'
        )
    }

    if (!['Si', 'No'].includes(datos.recursos)) {
        mensajes.push(
            'Responde la pregunta sobre los gastos de cuidado.'
        )
    }

    // Motivo y plan de cuidado

    if (!textoValido(datos.motivo, 20, 1000)) {
        mensajes.push(
            'El motivo de adopción debe contener entre 20 y 1000 caracteres.'
        )
    }

    if (!textoValido(datos.planCuidado, 20, 1000)) {
        mensajes.push(
            'El plan de cuidado debe contener entre 20 y 1000 caracteres.'
        )
    }

    // Compromisos

    const compromisos = [
        'aceptaCuidado',
        'aceptaNoAbandono',
        'aceptaSeguimiento',
        'aceptaVeracidad',
        'aceptaCondiciones'
    ]

    if (
        !compromisos.every(
            campo => datos[campo] === true
        )
    ) {
        mensajes.push(
            'Debes aceptar todos los compromisos de adopción.'
        )
    }

    errores.value = mensajes

    return mensajes.length === 0
}

// Procesar solicitud de demostración
async function enviarSolicitud() {

    if (procesando.value) {
        return
    }

    if (!validarSolicitud()) {

        await nextTick()

        panelErrores.value?.focus()

        panelErrores.value?.scrollIntoView({
            behavior: 'smooth',
            block: 'center'
        })

        return
    }

    procesando.value = true

    try {

        // Preparar datos para futura integración
        const datos = Object.fromEntries(
            Object.entries(solicitud.value).map(
                ([campo, valor]) => [
                    campo,
                    typeof valor === 'string'
                        ? valor.trim()
                        : valor
                ]
            )
        )

        solicitudVerificada.value = {
            ...datos,
            idMascota: mascota.value.id,
            nombreMascota: mascota.value.nombre,
            costoAdopcion: 0,
            estado: 'Demostración',
            fechaSolicitud: new Date().toISOString()
        }

        errores.value = []

        await nextTick()

        window.scrollTo({
            top: 0,
            behavior: 'smooth'
        })

    } finally {

        procesando.value = false

    }

}

// Volver a editar sin perder los datos
async function editarSolicitud() {

    solicitudVerificada.value = null

    await nextTick()

    window.scrollTo({
        top: 0,
        behavior: 'smooth'
    })

}
</script>

<template>

    <div class="adoption-request-view">

        <div class="contenedor">

            <!-- Ruta de navegación -->

            <nav
                class="breadcrumb"
                aria-label="Ruta de navegación"
            >

                <RouterLink to="/">Inicio</RouterLink>

                <ChevronRight :size="15" />

                <RouterLink to="/adopciones">
                    Adopciones
                </RouterLink>

                <template v-if="mascota">

                    <ChevronRight :size="15" />

                    <RouterLink
                        :to="{
                            name: 'detalle-adopcion',
                            params: { id: mascota.id }
                        }"
                    >
                        {{ mascota.nombre }}
                    </RouterLink>

                </template>

                <ChevronRight :size="15" />

                <span>Solicitud de adopción</span>

            </nav>

            <!-- Mascota inexistente o no disponible -->

            <section
                v-if="!mascota || !disponible"
                class="estado-vacio"
            >

                <div class="icono-vacio">
                    <SearchX :size="60" />
                </div>

                <h1>Mascota no disponible</h1>

                <p>
                    No podemos iniciar esta solicitud.
                    Regresa al catálogo para consultar
                    las mascotas disponibles.
                </p>

                <RouterLink
                    to="/adopciones"
                    class="btn-principal"
                >
                    <ArrowLeft :size="19" />

                    Volver a Adopciones
                </RouterLink>

            </section>

            <!-- Confirmación -->

            <AdoptionConfirmation
                v-else-if="solicitudVerificada"
                :mascota="mascota"
                :solicitud="solicitudVerificada"
                @editar="editarSolicitud"
            />

            <!-- Formulario -->

            <template v-else>

                <RouterLink
                    :to="{
                        name: 'detalle-adopcion',
                        params: { id: mascota.id }
                    }"
                    class="btn-volver"
                >
                    <ArrowLeft :size="18" />

                    Volver a {{ mascota.nombre }}
                </RouterLink>

                <!-- Encabezado -->

                <div class="encabezado-principal">

                    <div class="icono-principal">

                        <HeartHandshake
                            :size="39"
                            :stroke-width="1.7"
                        />

                    </div>

                    <div>

                        <span class="etiqueta">
                            ADOPCIÓN RESPONSABLE
                        </span>

                        <h1>
                            Solicitud de adopción
                        </h1>

                        <p>
                            Completa la información para darle
                            una segunda oportunidad a
                            {{ mascota.nombre }}.
                        </p>

                    </div>

                </div>

                <!-- Usuario conectado -->

                <div class="usuario-conectado">

                    <div class="icono-usuario">
                        <UserRoundCheck :size="26" />
                    </div>

                    <div class="datos-usuario">

                        <strong>
                            Hola, {{ auth.nombreCompleto }}
                        </strong>

                        <span>
                            {{ auth.usuario?.correo }}
                        </span>

                    </div>

                    <span class="estado-sesion">
                        Sesión activa
                    </span>

                </div>

                <!-- Aviso -->

                <div class="aviso-demo">

                    <Info :size="21" />

                    <p>
                        Este formulario es de demostración.
                        Utiliza datos ficticios para realizar
                        las pruebas. No se registrarán ni
                        enviarán solicitudes reales.
                    </p>

                </div>

                <!-- Errores -->

                <div
                    v-if="errores.length"
                    ref="panelErrores"
                    class="panel-errores"
                    role="alert"
                    tabindex="-1"
                >

                    <div class="titulo-errores">

                        <AlertCircle :size="24" />

                        <h2>Revisa los siguientes datos</h2>

                    </div>

                    <ul>

                        <li
                            v-for="error in errores"
                            :key="error"
                        >
                            {{ error }}
                        </li>

                    </ul>

                </div>

                <!-- Componentes -->

                <form
                    class="grid-solicitud"
                    novalidate
                    @submit.prevent="enviarSolicitud"
                >

                    <div class="columna-formulario">

                        <AdoptionForm
                            v-model="solicitud"
                        />

                    </div>

                    <div class="columna-resumen">

                        <AdoptionSummary
                            :mascota="mascota"
                            :solicitud="solicitud"
                            :procesando="procesando"
                        />

                    </div>

                </form>

            </template>

        </div>

    </div>

</template>

<style scoped>

.adoption-request-view {
    min-height: 80vh;
    padding: 0 0 75px;
    background-color: var(--color-fondo);
}

/* Ruta de navegación */

.breadcrumb {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 8px;
    padding: 25px 0;
    color: var(--color-texto-secundario);
    font-size: 13px;
}

.breadcrumb a {
    color: var(--color-texto-secundario);
    text-decoration: none;
}

.breadcrumb a:hover {
    color: var(--color-primario);
}

.breadcrumb span {
    color: var(--color-primario);
    font-weight: 600;
}

/* Volver */

.btn-volver {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 25px;
    color: var(--color-primario);
    text-decoration: none;
    font-size: 13px;
    font-weight: 600;
}

.btn-volver:hover {
    color: var(--color-secundario);
}

/* Encabezado */

.encabezado-principal {
    display: flex;
    align-items: center;
    gap: 22px;
    margin-bottom: 30px;
}

.icono-principal {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 85px;
    height: 85px;
    flex-shrink: 0;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 18px;
}

.etiqueta {
    display: block;
    margin-bottom: 10px;
    color: #B85B20;
    font-size: 11px;
    font-weight: 700;
    letter-spacing: 1px;
}

.encabezado-principal h1 {
    margin-bottom: 12px;
    color: var(--color-primario);
    font-family: var(--fuente-titulos);
    font-size: clamp(28px, 4vw, 42px);
    font-weight: 800;
    line-height: 1.3;
}

.encabezado-principal p {
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.8;
}

/* Usuario conectado */

.usuario-conectado {
    display: flex;
    align-items: center;
    gap: 15px;
    padding: 20px;
    margin-bottom: 20px;
    background-color: white;
    border: 1px solid var(--color-borde);
    border-radius: 13px;
}

.icono-usuario {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 52px;
    height: 52px;
    flex-shrink: 0;
    background-color: #E8F7EF;
    color: #21865C;
    border-radius: 11px;
}

.datos-usuario {
    display: flex;
    flex-direction: column;
    gap: 7px;
    flex: 1;
    min-width: 0;
}

.datos-usuario strong {
    color: var(--color-primario);
    font-size: 15px;
}

.datos-usuario span {
    color: var(--color-texto-secundario);
    font-size: 12px;
    overflow-wrap: anywhere;
}

.estado-sesion {
    padding: 8px 13px;
    background-color: #E8F7EF;
    color: #21734F;
    border-radius: 25px;
    font-size: 11px;
    font-weight: 600;
    white-space: nowrap;
}

/* Aviso */

.aviso-demo {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    padding: 17px 20px;
    margin-bottom: 25px;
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

/* Distribución */

.grid-solicitud {
    display: grid;
    grid-template-columns: minmax(0, 1fr) minmax(300px, 370px);
    align-items: start;
    gap: 28px;
}

.columna-formulario,
.columna-resumen {
    min-width: 0;
}

.columna-resumen {
    position: sticky;
    top: 120px;
}

/* Errores */

.panel-errores {
    padding: 22px;
    margin-bottom: 25px;
    background-color: #FFF1F2;
    border: 1px solid #FECACA;
    color: #B91C1C;
    border-radius: 12px;
    scroll-margin-top: 130px;
}

.titulo-errores {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 15px;
}

.titulo-errores h2 {
    font-size: 17px;
}

.panel-errores ul {
    padding-left: 25px;
    list-style: disc;
}

.panel-errores li {
    margin-bottom: 5px;
    font-size: 13px;
    line-height: 1.9;
}

/* Estado vacío */

.estado-vacio {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 20px;
    min-height: 450px;
    padding: 35px 20px;
    background-color: white;
    border: 1px solid var(--color-borde);
    border-radius: 18px;
    text-align: center;
}

.icono-vacio {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 115px;
    height: 115px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 50%;
}

.estado-vacio h1 {
    color: var(--color-primario);
    font-size: 27px;
}

.estado-vacio p {
    max-width: 430px;
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.8;
}

.btn-principal {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 9px;
    padding: 15px 22px;
    background-color: var(--color-primario);
    color: white;
    border-radius: 9px;
    text-decoration: none;
    font-size: 13px;
    font-weight: 600;
}

.btn-principal:hover {
    background-color: #102D4D;
}

/* Responsive */

@media (max-width: 1050px) {

    .grid-solicitud {
        grid-template-columns: minmax(0, 1fr) 320px;
        gap: 18px;
    }

}

@media (max-width: 900px), (max-height: 950px) {

    .columna-resumen {
        position: static;
    }

}

@media (max-width: 900px) {

    .grid-solicitud {
        grid-template-columns: 1fr;
    }

}

@media (max-width: 600px) {

    .adoption-request-view {
        padding-bottom: 45px;
    }

    .encabezado-principal {
        align-items: flex-start;
        gap: 15px;
    }

    .icono-principal {
        width: 60px;
        height: 60px;
    }

    .icono-principal svg {
        width: 29px;
    }

    .encabezado-principal h1 {
        font-size: 26px;
    }

    .usuario-conectado {
        flex-wrap: wrap;
        padding: 15px;
    }

    .estado-sesion {
        margin-left: 67px;
    }

}

</style>
