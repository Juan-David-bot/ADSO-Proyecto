
<script setup>
import { ref, reactive } from 'vue'

import {
    MapPin,
    House,
    Plus,
    Pencil,
    Trash2,
    Phone,
    Star,
    X,
    Save,
    CircleCheck,
    AlertTriangle,
    Info
} from 'lucide-vue-next'

// Direcciones temporales
const direcciones = ref([])

// Identificador provisional
let siguienteId = 1

// Control de ventanas
const mostrarFormulario = ref(false)
const mostrarConfirmacion = ref(false)

// Identificadores
const idEdicion = ref(null)
const idEliminar = ref(null)

// Mensajes
const errores = ref({})
const mensaje = ref('')

// Datos del formulario
const formulario = reactive({
    nombre: '',
    destinatario: '',
    telefono: '',
    departamento: '',
    ciudad: '',
    direccion: '',
    barrio: '',
    referencias: '',
    principal: false
})

// Limpiar formulario
function limpiarFormulario() {

    Object.assign(formulario, {
        nombre: '',
        destinatario: '',
        telefono: '',
        departamento: '',
        ciudad: '',
        direccion: '',
        barrio: '',
        referencias: '',
        principal: false
    })

    errores.value = {}
    idEdicion.value = null

}

// Abrir formulario de registro
function nuevaDireccion() {

    limpiarFormulario()

    mensaje.value = ''

    formulario.principal =
        direcciones.value.length === 0

    mostrarFormulario.value = true

}

// Abrir formulario de edición
function editarDireccion(direccion) {

    limpiarFormulario()

    mensaje.value = ''

    idEdicion.value = direccion.id

    Object.assign(formulario, {
        nombre: direccion.nombre,
        destinatario: direccion.destinatario,
        telefono: direccion.telefono,
        departamento: direccion.departamento,
        ciudad: direccion.ciudad,
        direccion: direccion.direccion,
        barrio: direccion.barrio,
        referencias: direccion.referencias,
        principal: direccion.principal
    })

    mostrarFormulario.value = true

}

// Cerrar formulario
function cerrarFormulario() {

    mostrarFormulario.value = false

    limpiarFormulario()

}

// Validar los datos
function validarFormulario() {

    errores.value = {}

    const camposObligatorios = {
        nombre: 'Ingresa un nombre para la dirección.',
        destinatario: 'Ingresa el nombre del destinatario.',
        departamento: 'Ingresa el departamento.',
        ciudad: 'Ingresa la ciudad.',
        direccion: 'Ingresa la dirección.',
        barrio: 'Ingresa el barrio.'
    }

    for (const campo in camposObligatorios) {

        if (!formulario[campo].trim()) {

            errores.value[campo] =
                camposObligatorios[campo]

        }

    }

    if (!/^\d{10}$/.test(formulario.telefono.trim())) {

        errores.value.telefono =
            'Ingresa un teléfono de 10 dígitos.'

    }

    return Object.keys(errores.value).length === 0

}

// Registrar o actualizar dirección
function guardarDireccion() {

    if (!validarFormulario()) {
        return
    }

    const esEdicion = idEdicion.value !== null

    const datos = {

        id: esEdicion
            ? idEdicion.value
            : siguienteId++,

        nombre: formulario.nombre.trim(),
        destinatario: formulario.destinatario.trim(),
        telefono: formulario.telefono.trim(),
        departamento: formulario.departamento.trim(),
        ciudad: formulario.ciudad.trim(),
        direccion: formulario.direccion.trim(),
        barrio: formulario.barrio.trim(),
        referencias: formulario.referencias.trim(),

        principal:
            formulario.principal ||
            direcciones.value.length === 0

    }

    // Si es principal, desmarcar las demás
    if (datos.principal) {

        direcciones.value.forEach(item => {

            item.principal = false

        })

    }

    // Actualizar dirección existente
    if (esEdicion) {

        const indice = direcciones.value.findIndex(
            item => item.id === datos.id
        )

        if (indice === -1) {
            return
        }

        direcciones.value[indice] = datos

        mensaje.value =
            'Dirección actualizada correctamente.'

    } else {

        // Registrar nueva dirección

        direcciones.value.push(datos)

        mensaje.value =
            'Dirección registrada correctamente.'

    }

    // Garantizar que exista una dirección principal
    garantizarPrincipal()

    cerrarFormulario()

}

// Verificar dirección principal
function garantizarPrincipal() {

    if (
        direcciones.value.length > 0 &&
        !direcciones.value.some(item => item.principal)
    ) {

        direcciones.value[0].principal = true

    }

}

// Cambiar dirección principal
function establecerPrincipal(id) {

    direcciones.value.forEach(item => {

        item.principal = item.id === id

    })

    mensaje.value =
        'Dirección principal actualizada.'

}

// Solicitar eliminación
function solicitarEliminar(id) {

    idEliminar.value = id

    mostrarConfirmacion.value = true

    mensaje.value = ''

}

// Cancelar eliminación
function cancelarEliminar() {

    mostrarConfirmacion.value = false

    idEliminar.value = null

}

// Confirmar eliminación
function eliminarDireccion() {

    direcciones.value = direcciones.value.filter(
        item => item.id !== idEliminar.value
    )

    garantizarPrincipal()

    cancelarEliminar()

    mensaje.value =
        'Dirección eliminada correctamente.'

}
</script>

<template>

    <div class="mis-direcciones">

        <!-- Encabezado -->

        <div class="encabezado-direcciones">

            <div>

                <h3>Direcciones registradas</h3>

                <p>

                    Tienes {{ direcciones.length }}

                    {{ direcciones.length === 1
                        ? 'dirección registrada'
                        : 'direcciones registradas' }}.

                </p>

            </div>

            <button
                type="button"
                class="btn-nueva"
                @click="nuevaDireccion"
            >

                <Plus :size="19" />

                Nueva dirección

            </button>

        </div>

        <!-- Mensaje de confirmación -->

        <Transition name="mensaje">

            <div
                v-if="mensaje"
                class="mensaje-exito"
                role="status"
            >

                <CircleCheck :size="20" />

                {{ mensaje }}

            </div>

        </Transition>

        <!-- Direcciones registradas -->

        <div
            v-if="direcciones.length > 0"
            class="grid-direcciones"
        >

            <article
                v-for="item in direcciones"
                :key="item.id"
                class="tarjeta-direccion"
                :class="{ principal: item.principal }"
            >

                <!-- Nombre de la dirección -->

                <div class="tarjeta-encabezado">

                    <div class="nombre-direccion">

                        <House :size="21" />

                        <h3>{{ item.nombre }}</h3>

                    </div>

                    <span
                        v-if="item.principal"
                        class="etiqueta-principal"
                    >

                        <Star :size="12" />

                        Principal

                    </span>

                </div>

                <!-- Información -->

                <div class="informacion-direccion">

                    <strong>{{ item.destinatario }}</strong>

                    <p>{{ item.direccion }}</p>

                    <p>Barrio {{ item.barrio }}</p>

                    <p>

                        {{ item.ciudad }},
                        {{ item.departamento }}

                    </p>

                    <p>Colombia</p>

                    <div class="telefono">

                        <Phone :size="16" />

                        {{ item.telefono }}

                    </div>

                    <div
                        v-if="item.referencias"
                        class="referencias"
                    >

                        <strong>Referencias:</strong>

                        <p>{{ item.referencias }}</p>

                    </div>

                </div>

                <!-- Acciones -->

                <div class="acciones-direccion">

                    <button
                        type="button"
                        class="btn-editar"
                        @click="editarDireccion(item)"
                    >

                        <Pencil :size="16" />

                        Editar

                    </button>

                    <button
                        type="button"
                        class="btn-eliminar"
                        @click="solicitarEliminar(item.id)"
                    >

                        <Trash2 :size="16" />

                        Eliminar

                    </button>

                </div>

                <!-- Establecer principal -->

                <button
                    v-if="!item.principal"
                    type="button"
                    class="btn-principal"
                    @click="establecerPrincipal(item.id)"
                >

                    <Star :size="15" />

                    Establecer como principal

                </button>

            </article>

        </div>

        <!-- Estado vacío -->

        <div v-else class="direcciones-vacias">

            <div class="icono-vacio">

                <MapPin
                    :size="65"
                    :stroke-width="1.5"
                />

            </div>

            <h3>No tienes direcciones registradas</h3>

            <p>

                Agrega una dirección para recibir
                los productos que compres en PetZone.

            </p>

            <button
                type="button"
                class="btn-nueva"
                @click="nuevaDireccion"
            >

                <Plus :size="19" />

                Agregar mi primera dirección

            </button>

        </div>

        <!-- Información provisional -->

        <div class="aviso-demo">

            <Info :size="19" />

            <p>

                Las direcciones registradas en esta etapa
                son temporales. Su almacenamiento definitivo
                se realizará mediante la base de datos.

            </p>

        </div>

        <!-- Formulario de registro y edición -->

        <Teleport to="body">

            <Transition name="modal">

                <div
                    v-if="mostrarFormulario"
                    class="modal-fondo"
                    @click.self="cerrarFormulario"
                    @keydown.esc="cerrarFormulario"
                >

                    <div
                        class="modal-formulario"
                        role="dialog"
                        aria-modal="true"
                        aria-labelledby="titulo-direccion"
                    >

                        <div class="modal-encabezado">

                            <div>

                                <h2 id="titulo-direccion">

                                    {{ idEdicion !== null
                                        ? 'Editar dirección'
                                        : 'Nueva dirección' }}

                                </h2>

                                <p>

                                    Completa los datos
                                    de tu dirección de entrega.

                                </p>

                            </div>

                            <button
                                type="button"
                                class="btn-cerrar"
                                aria-label="Cerrar formulario"
                                @click="cerrarFormulario"
                            >

                                <X :size="24" />

                            </button>

                        </div>

                        <form
                            class="formulario-direccion"
                            @submit.prevent="guardarDireccion"
                            novalidate
                        >

                            <div class="grid-formulario">

                                <!-- Nombre -->

                                <div class="campo">

                                    <label for="nombre-direccion">

                                        Nombre de la dirección

                                    </label>

                                    <input
                                        id="nombre-direccion"
                                        v-model="formulario.nombre"
                                        type="text"
                                        maxlength="40"
                                        placeholder="Casa, Trabajo..."
                                        :class="{ error: errores.nombre }"
                                    >

                                    <span
                                        v-if="errores.nombre"
                                        class="mensaje-error"
                                    >

                                        {{ errores.nombre }}

                                    </span>

                                </div>

                                <!-- Destinatario -->

                                <div class="campo">

                                    <label for="destinatario">

                                        Nombre del destinatario

                                    </label>

                                    <input
                                        id="destinatario"
                                        v-model="formulario.destinatario"
                                        type="text"
                                        maxlength="120"
                                        placeholder="Nombre completo"
                                        :class="{
                                            error: errores.destinatario
                                        }"
                                    >

                                    <span
                                        v-if="errores.destinatario"
                                        class="mensaje-error"
                                    >

                                        {{ errores.destinatario }}

                                    </span>

                                </div>

                                <!-- Teléfono -->

                                <div class="campo">

                                    <label for="telefono-direccion">

                                        Teléfono de contacto

                                    </label>

                                    <input
                                        id="telefono-direccion"
                                        v-model="formulario.telefono"
                                        type="tel"
                                        inputmode="numeric"
                                        maxlength="10"
                                        placeholder="3001234567"
                                        :class="{
                                            error: errores.telefono
                                        }"
                                    >

                                    <span
                                        v-if="errores.telefono"
                                        class="mensaje-error"
                                    >

                                        {{ errores.telefono }}

                                    </span>

                                </div>

                                <!-- País -->

                                <div class="campo">

                                    <label for="pais">
                                        País
                                    </label>

                                    <input
                                        id="pais"
                                        type="text"
                                        value="Colombia"
                                        readonly
                                    >

                                </div>

                                <!-- Departamento -->

                                <div class="campo">

                                    <label for="departamento">

                                        Departamento

                                    </label>

                                    <input
                                        id="departamento"
                                        v-model="formulario.departamento"
                                        type="text"
                                        maxlength="80"
                                        placeholder="Valle del Cauca"
                                        :class="{
                                            error: errores.departamento
                                        }"
                                    >

                                    <span
                                        v-if="errores.departamento"
                                        class="mensaje-error"
                                    >

                                        {{ errores.departamento }}

                                    </span>

                                </div>

                                <!-- Ciudad -->

                                <div class="campo">

                                    <label for="ciudad-direccion">

                                        Ciudad o municipio

                                    </label>

                                    <input
                                        id="ciudad-direccion"
                                        v-model="formulario.ciudad"
                                        type="text"
                                        maxlength="80"
                                        placeholder="Cali"
                                        :class="{
                                            error: errores.ciudad
                                        }"
                                    >

                                    <span
                                        v-if="errores.ciudad"
                                        class="mensaje-error"
                                    >

                                        {{ errores.ciudad }}

                                    </span>

                                </div>

                                <!-- Dirección -->

                                <div class="campo">

                                    <label for="direccion">
                                        Dirección
                                    </label>

                                    <input
                                        id="direccion"
                                        v-model="formulario.direccion"
                                        type="text"
                                        maxlength="150"
                                        placeholder="Calle 10 # 25-30"
                                        :class="{
                                            error: errores.direccion
                                        }"
                                    >

                                    <span
                                        v-if="errores.direccion"
                                        class="mensaje-error"
                                    >

                                        {{ errores.direccion }}

                                    </span>

                                </div>

                                <!-- Barrio -->

                                <div class="campo">

                                    <label for="barrio">
                                        Barrio
                                    </label>

                                    <input
                                        id="barrio"
                                        v-model="formulario.barrio"
                                        type="text"
                                        maxlength="80"
                                        placeholder="Nombre del barrio"
                                        :class="{
                                            error: errores.barrio
                                        }"
                                    >

                                    <span
                                        v-if="errores.barrio"
                                        class="mensaje-error"
                                    >

                                        {{ errores.barrio }}

                                    </span>

                                </div>

                                <!-- Referencias -->

                                <div class="campo campo-completo">

                                    <label for="referencias">

                                        Referencias adicionales
                                        (opcional)

                                    </label>

                                    <textarea
                                        id="referencias"
                                        v-model="formulario.referencias"
                                        rows="3"
                                        maxlength="250"
                                        placeholder="Apartamento, torre, indicaciones de entrega..."
                                    ></textarea>

                                </div>

                            </div>

                            <!-- Dirección principal -->

                            <label class="opcion-principal">

                                <input
                                    v-model="formulario.principal"
                                    type="checkbox"
                                >

                                Establecer como dirección principal

                            </label>

                            <!-- Botones -->

                            <div class="modal-acciones">

                                <button
                                    type="button"
                                    class="btn-cancelar"
                                    @click="cerrarFormulario"
                                >

                                    Cancelar

                                </button>

                                <button
                                    type="submit"
                                    class="btn-guardar"
                                >

                                    <Save :size="18" />

                                    {{ idEdicion !== null
                                        ? 'Guardar cambios'
                                        : 'Guardar dirección' }}

                                </button>

                            </div>

                        </form>

                    </div>

                </div>

            </Transition>

        </Teleport>

        <!-- Confirmación de eliminación -->

        <Teleport to="body">

            <Transition name="modal">

                <div
                    v-if="mostrarConfirmacion"
                    class="modal-fondo"
                    @click.self="cancelarEliminar"
                    @keydown.esc="cancelarEliminar"
                >

                    <div
                        class="modal-confirmacion"
                        role="dialog"
                        aria-modal="true"
                        aria-labelledby="titulo-eliminar"
                    >

                        <div class="icono-alerta">

                            <AlertTriangle :size="38" />

                        </div>

                        <h2 id="titulo-eliminar">

                            ¿Eliminar dirección?

                        </h2>

                        <p>

                            Esta dirección se eliminará
                            de tu lista de direcciones.

                        </p>

                        <div class="modal-acciones">

                            <button
                                type="button"
                                class="btn-cancelar"
                                @click="cancelarEliminar"
                            >

                                Cancelar

                            </button>

                            <button
                                type="button"
                                class="btn-confirmar"
                                @click="eliminarDireccion"
                            >

                                Eliminar

                            </button>

                        </div>

                    </div>

                </div>

            </Transition>

        </Teleport>

    </div>

</template>

<style scoped>

/* Contenedor principal */

.mis-direcciones {
    display: flex;
    flex-direction: column;
    gap: 25px;
}

/* Encabezado */

.encabezado-direcciones {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 15px;
}

.encabezado-direcciones h3 {
    color: var(--color-primario);
    font-size: 18px;
    margin-bottom: 7px;
}

.encabezado-direcciones p {
    color: var(--color-texto-secundario);
    font-size: 13px;
}

/* Botones principales */

.btn-nueva,
.btn-guardar {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    padding: 13px 18px;
    border: none;
    border-radius: 9px;
    background-color: var(--color-primario);
    color: white;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
    transition: var(--transicion);
}

.btn-nueva:hover,
.btn-guardar:hover {
    background-color: #102D4D;
}

/* Distribución de las tarjetas */

.grid-direcciones {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 20px;
}

/* Tarjetas */

.tarjeta-direccion {
    display: flex;
    flex-direction: column;
    gap: 16px;
    padding: 20px;
    border: 1px solid var(--color-borde);
    border-radius: 13px;
    background-color: white;
    transition: var(--transicion);
    overflow-wrap: anywhere;
}

.tarjeta-direccion.principal {
    border-color: #9BB5D1;
    box-shadow: 0 0 0 2px rgba(23, 59, 99, 0.04);
}

.tarjeta-encabezado {
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
    gap: 10px;
    padding-bottom: 15px;
    border-bottom: 1px solid var(--color-borde);
}

.nombre-direccion {
    display: flex;
    align-items: center;
    gap: 8px;
    color: var(--color-primario);
}

.nombre-direccion h3 {
    font-size: 16px;
}

.etiqueta-principal {
    display: inline-flex;
    align-items: center;
    gap: 5px;
    padding: 5px 9px;
    border-radius: 20px;
    background-color: #E8F7EF;
    color: #21865C;
    font-size: 10px;
    font-weight: 700;
}

/* Información de la dirección */

.informacion-direccion {
    display: flex;
    flex-direction: column;
    gap: 7px;
    flex: 1;
}

.informacion-direccion strong {
    color: var(--color-primario);
    font-size: 14px;
}

.informacion-direccion p {
    color: var(--color-texto-secundario);
    font-size: 13px;
    line-height: 1.6;
}

.telefono {
    display: flex;
    align-items: center;
    gap: 7px;
    margin-top: 6px;
    color: var(--color-texto-secundario);
    font-size: 13px;
}

.referencias {
    margin-top: 8px;
    padding: 10px;
    border-radius: 7px;
    background-color: #F4F7FB;
}

.referencias strong {
    font-size: 12px;
}

/* Acciones de las tarjetas */

.acciones-direccion {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 15px;
    padding-top: 15px;
    border-top: 1px solid var(--color-borde);
}

.btn-editar,
.btn-eliminar,
.btn-principal {
    display: inline-flex;
    align-items: center;
    gap: 7px;
    border: none;
    background: transparent;
    font-size: 12px;
    font-weight: 600;
    cursor: pointer;
}

.btn-editar {
    color: var(--color-primario);
}

.btn-eliminar {
    color: #DC2626;
}

.btn-editar:hover,
.btn-eliminar:hover {
    text-decoration: underline;
}

.btn-principal {
    justify-content: center;
    padding: 10px;
    border: 1px solid var(--color-borde);
    border-radius: 7px;
    color: var(--color-primario);
}

.btn-principal:hover {
    background-color: #E8EFF7;
}

/* Estado vacío */

.direcciones-vacias {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 18px;
    min-height: 330px;
    padding: 30px 15px;
    text-align: center;
}

.icono-vacio {
    display: flex;
    justify-content: center;
    align-items: center;
    width: 125px;
    height: 125px;
    background-color: #E8EFF7;
    color: var(--color-primario);
    border-radius: 50%;
}

.direcciones-vacias h3 {
    color: var(--color-primario);
    font-size: 21px;
}

.direcciones-vacias p {
    color: var(--color-texto-secundario);
    font-size: 14px;
    max-width: 400px;
    line-height: 1.7;
}

/* Mensajes */

.mensaje-exito,
.aviso-demo {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    padding: 15px;
    border-radius: 9px;
    font-size: 13px;
    line-height: 1.6;
}

.mensaje-exito {
    background-color: #E8F7EF;
    color: #21865C;
}

.aviso-demo {
    background-color: #E8EFF7;
    color: var(--color-primario);
}

.aviso-demo p {
    font-size: 12px;
}

.mensaje-exito svg,
.aviso-demo svg {
    flex-shrink: 0;
}

/* Fondo de las ventanas */

.modal-fondo {
    position: fixed;
    inset: 0;
    z-index: 9999;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 20px;
    background-color: rgba(15, 23, 42, 0.55);
    backdrop-filter: blur(3px);
}

/* Formulario modal */

.modal-formulario {
    width: 100%;
    max-width: 720px;
    max-height: 90vh;
    overflow-y: auto;
    background-color: white;
    border-radius: 20px;
    padding: 30px;
    box-shadow: 0 15px 50px rgba(0, 0, 0, 0.15);
}

.modal-encabezado {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 15px;
    padding-bottom: 20px;
    margin-bottom: 25px;
    border-bottom: 1px solid var(--color-borde);
}

.modal-encabezado h2 {
    color: var(--color-primario);
    font-size: 24px;
    margin-bottom: 7px;
}

.modal-encabezado p {
    color: var(--color-texto-secundario);
    font-size: 13px;
}

.btn-cerrar {
    background: transparent;
    border: none;
    color: #64748B;
    cursor: pointer;
}

/* Campos del formulario */

.grid-formulario {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 20px;
}

.campo {
    display: flex;
    flex-direction: column;
    gap: 8px;
    min-width: 0;
}

.campo-completo {
    grid-column: 1 / -1;
}

.campo label {
    color: var(--color-primario);
    font-size: 13px;
    font-weight: 600;
}

.campo input,
.campo textarea {
    width: 100%;
    padding: 13px;
    border: 1px solid var(--color-borde);
    border-radius: 9px;
    background-color: #F8FAFC;
    color: var(--color-texto);
    font-size: 14px;
    font-family: inherit;
    outline: none;
    transition: var(--transicion);
}

.campo input:focus,
.campo textarea:focus {
    border-color: var(--color-primario);
    background-color: white;
    box-shadow: 0 0 0 3px rgba(23, 59, 99, 0.08);
}

.campo input[readonly] {
    background-color: #F1F5F9;
    cursor: not-allowed;
}

.campo textarea {
    resize: vertical;
}

.campo input.error {
    border-color: #DC2626;
    background-color: #FFF8F8;
}

.mensaje-error {
    color: #DC2626;
    font-size: 11px;
}

/* Dirección principal */

.opcion-principal {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-top: 24px;
    color: var(--color-primario);
    font-size: 13px;
    font-weight: 500;
}

.opcion-principal input {
    width: 17px;
    height: 17px;
    accent-color: var(--color-primario);
}

/* Botones de las ventanas */

.modal-acciones {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    padding-top: 22px;
    margin-top: 22px;
    border-top: 1px solid var(--color-borde);
}

.btn-cancelar,
.btn-confirmar {
    padding: 13px 20px;
    border-radius: 9px;
    font-size: 13px;
    font-weight: 600;
    cursor: pointer;
}

.btn-cancelar {
    color: var(--color-primario);
    background-color: white;
    border: 1px solid var(--color-borde);
}

.btn-cancelar:hover {
    background-color: #F4F7FB;
}

.btn-confirmar {
    border: none;
    background-color: #DC2626;
    color: white;
}

.btn-confirmar:hover {
    background-color: #B91C1C;
}

/* Confirmación de eliminación */

.modal-confirmacion {
    width: 100%;
    max-width: 420px;
    padding: 30px;
    background-color: white;
    border-radius: 20px;
    text-align: center;
}

.icono-alerta {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 75px;
    height: 75px;
    margin: 0 auto 20px;
    border-radius: 50%;
    background-color: #FDECEC;
    color: #DC2626;
}

.modal-confirmacion h2 {
    color: var(--color-primario);
    font-size: 23px;
    margin-bottom: 12px;
}

.modal-confirmacion p {
    color: var(--color-texto-secundario);
    font-size: 14px;
    line-height: 1.7;
}

.modal-confirmacion .modal-acciones button {
    flex: 1;
}

/* Animaciones */

.modal-enter-active,
.modal-leave-active,
.mensaje-enter-active,
.mensaje-leave-active {
    transition: opacity 0.25s ease;
}

.modal-enter-from,
.modal-leave-to,
.mensaje-enter-from,
.mensaje-leave-to {
    opacity: 0;
}

/* Diseño responsive */

@media (max-width: 1100px) {

    .grid-direcciones {
        grid-template-columns: 1fr;
    }

}

@media (max-width: 550px) {

    .encabezado-direcciones {
        flex-direction: column;
        align-items: stretch;
    }

    .grid-formulario {
        grid-template-columns: 1fr;
    }

    .modal-formulario {
        padding: 20px;
    }

    .modal-acciones {
        flex-direction: column;
    }

    .tarjeta-direccion {
        padding: 16px;
    }

    .direcciones-vacias h3 {
        font-size: 19px;
    }

}

</style>
