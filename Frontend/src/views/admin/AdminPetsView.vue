
<script setup>
import { ref, computed } from 'vue'

import {
    PawPrint,
    Dog,
    Cat,
    ClipboardList,
    Search,
    Eye,
    Plus,
    Pencil,
    X,
    Info,
    CheckCircle
} from 'lucide-vue-next'

import { useVeterinariaStore } from '../../stores/veterinaria'
import { clientesAdmin } from '../../data/admin/clientesAdmin'
import '../../assets/css/ventas-admin.css'

const veterinaria = useVeterinariaStore()

const busqueda = ref('')
const especie = ref('todos')
const modal = ref('')
const seleccionado = ref(null)
const mensaje = ref('')
const error = ref('')

const formulario = ref({})

const mascotas = computed(() => veterinaria.mascotasVisibles)

const estadisticas = computed(() => [
    {
        titulo: veterinaria.esAdmin ? 'Mascotas registradas' : 'Mis pacientes',
        valor: mascotas.value.length,
        icono: PawPrint,
        clase: 'azul'
    },
    {
        titulo: 'Perros',
        valor: mascotas.value.filter(item => item.especie === 'Perro').length,
        icono: Dog,
        clase: 'verde'
    },
    {
        titulo: 'Gatos',
        valor: mascotas.value.filter(item => item.especie === 'Gato').length,
        icono: Cat,
        clase: 'morado'
    },
    {
        titulo: 'Esterilizadas',
        valor: mascotas.value.filter(item => item.esterilizado).length,
        icono: CheckCircle,
        clase: 'naranja'
    }
])

const filtradas = computed(() => {

    const termino = busqueda.value.trim().toLowerCase()

    return mascotas.value.filter(item => {

        const texto = [
            item.nombre,
            item.raza,
            veterinaria.nombreCliente(item.idCliente)
        ].join(' ').toLowerCase()

        return texto.includes(termino) &&
            (especie.value === 'todos' || item.especie === especie.value)
    })
})

const mascota = computed(() =>
    veterinaria.obtenerMascota(seleccionado.value)
)

const historial = computed(() =>
    mascota.value
        ? veterinaria.obtenerHistorial(mascota.value.id)
        : []
)

function abrirDetalles(item) {
    seleccionado.value = item.id
    modal.value = 'detalles'
    error.value = ''
    mensaje.value = ''
}

function abrirFormulario(item = null) {

    if (!veterinaria.esAdmin) return

    seleccionado.value = item?.id ?? null

    formulario.value = item
        ? { ...item }
        : {
            idCliente: '',
            nombre: '',
            especie: 'Perro',
            raza: '',
            sexo: 'Macho',
            fechaNacimiento: '',
            peso: '',
            esterilizado: false
        }

    error.value = ''
    mensaje.value = ''
    modal.value = 'formulario'
}

function cerrarModal() {
    modal.value = ''
    seleccionado.value = null
    error.value = ''
}

function guardar() {

    const resultado = veterinaria.guardarMascota(
        formulario.value,
        seleccionado.value
    )

    if (!resultado.exito) {
        error.value = resultado.mensaje
        return
    }

    mensaje.value = resultado.mensaje
    cerrarModal()
}

function formatearFecha(fecha) {
    return new Intl.DateTimeFormat('es-CO', {
        dateStyle: 'medium',
        timeStyle: 'short',
        timeZone: 'America/Bogota'
    }).format(new Date(fecha))
}
</script>

<template>

    <section
        v-if="veterinaria.esAdmin || veterinaria.esVeterinario"
        class="admin-pagina ventas-pagina"
        @keydown.esc="cerrarModal"
    >

        <div class="admin-encabezado-pagina">

            <div>
                <h1>
                    {{ veterinaria.esAdmin
                        ? 'Gestión de mascotas'
                        : 'Mis pacientes' }}
                </h1>
                <p>Consulta la información de las mascotas registradas.</p>
            </div>

            <button
                v-if="veterinaria.esAdmin"
                class="admin-btn admin-btn-primario"
                @click="abrirFormulario()"
            >
                <Plus :size="20" />
                Nueva mascota
            </button>

        </div>

        <div class="estadisticas">

            <article
                v-for="item in estadisticas"
                :key="item.titulo"
                class="admin-tarjeta estadistica"
            >
                <div class="icono" :class="item.clase">
                    <component :is="item.icono" :size="25" />
                </div>

                <div>
                    <span>{{ item.titulo }}</span>
                    <strong>{{ item.valor }}</strong>
                </div>
            </article>

        </div>

        <div class="aviso">
            <Info :size="20" />
            <span>
                Registros de demostración. El acceso al historial clínico
                está limitado al veterinario autorizado.
            </span>
        </div>

        <div v-if="mensaje" class="mensaje" role="status">
            <CheckCircle :size="20" />
            {{ mensaje }}
        </div>

        <section class="admin-tarjeta filtros">

            <div class="buscador">
                <Search :size="20" />
                <input
                    v-model="busqueda"
                    type="search"
                    placeholder="Buscar mascota, raza o propietario..."
                    aria-label="Buscar mascotas"
                />
            </div>

            <select v-model="especie" aria-label="Filtrar por especie">
                <option value="todos">Todas las especies</option>
                <option>Perro</option>
                <option>Gato</option>
                <option>Otro</option>
            </select>

            <button
                class="admin-btn admin-btn-secundario"
                @click="busqueda = ''; especie = 'todos'"
            >
                Limpiar
            </button>

        </section>

        <div v-if="filtradas.length" class="grid-mascotas">

            <article
                v-for="item in filtradas"
                :key="item.id"
                class="admin-tarjeta mascota"
            >

                <div class="mascota-encabezado">

                    <div class="mascota-icono">

                        <Dog v-if="item.especie === 'Perro'" :size="34" />
                        <Cat v-else-if="item.especie === 'Gato'" :size="34" />
                        <PawPrint v-else :size="34" />

                    </div>

                    <div>
                        <h2>{{ item.nombre }}</h2>
                        <p>{{ item.especie }} · {{ item.raza }}</p>
                    </div>

                </div>

                <div class="grid-detalles">

                    <div class="detalle">
                        <span>Sexo</span>
                        <strong>{{ item.sexo }}</strong>
                    </div>

                    <div class="detalle">
                        <span>Peso registrado</span>
                        <strong>{{ item.peso }} kg</strong>
                    </div>

                    <div class="detalle">
                        <span>Propietario</span>
                        <strong>{{ veterinaria.nombreCliente(item.idCliente) }}</strong>
                    </div>

                    <div class="detalle">
                        <span>Esterilización</span>
                        <strong>{{ item.esterilizado ? 'Sí' : 'No' }}</strong>
                    </div>

                </div>

                <div class="acciones-mascota">

                    <button class="admin-btn admin-btn-secundario" @click="abrirDetalles(item)">
                        <Eye :size="18" />
                        {{ veterinaria.esVeterinario ? 'Ver historial' : 'Consultar' }}
                    </button>

                    <button
                        v-if="veterinaria.esAdmin"
                        class="admin-btn admin-btn-primario"
                        @click="abrirFormulario(item)"
                    >
                        <Pencil :size="17" />
                        Editar
                    </button>

                </div>

            </article>

        </div>

        <div v-else class="admin-tarjeta vacio">
            <PawPrint :size="45" />
            <h3>No se encontraron mascotas</h3>
            <p>Los pacientes autorizados aparecerán aquí.</p>
        </div>

        <Transition name="modal">

            <div v-if="modal" class="modal-fondo" @click.self="cerrarModal">

                <div
                    class="modal-contenido"
                    role="dialog"
                    aria-modal="true"
                    aria-labelledby="titulo-mascota"
                >

                    <div class="modal-encabezado">

                        <h2 id="titulo-mascota">
                            {{ modal === 'detalles'
                                ? mascota?.nombre
                                : seleccionado
                                    ? 'Editar mascota'
                                    : 'Registrar mascota' }}
                        </h2>

                        <button aria-label="Cerrar ventana" @click="cerrarModal">
                            <X :size="23" />
                        </button>

                    </div>

                    <!-- Formulario de información general -->

                    <form
                        v-if="modal === 'formulario'"
                        class="formulario-mascota"
                        @submit.prevent="guardar"
                    >

                        <div class="admin-campo">
                            <label for="propietario">Propietario *</label>

                            <select
                                id="propietario"
                                v-model="formulario.idCliente"
                                :disabled="seleccionado !== null"
                                required
                            >
                                <option value="">Seleccionar cliente</option>

                                <option
                                    v-for="cliente in clientesAdmin"
                                    :key="cliente.id"
                                    :value="cliente.id"
                                    :disabled="cliente.estado !== 'activo'"
                                >
                                    {{ cliente.nombre }} {{ cliente.apellido }}
                                </option>
                            </select>
                        </div>

                        <div class="grid-formulario">

                            <div class="admin-campo">
                                <label for="nombre-mascota">Nombre *</label>
                                <input
                                    id="nombre-mascota"
                                    v-model.trim="formulario.nombre"
                                    maxlength="80"
                                    required
                                />
                            </div>

                            <div class="admin-campo">
                                <label for="raza-mascota">Raza *</label>
                                <input
                                    id="raza-mascota"
                                    v-model.trim="formulario.raza"
                                    maxlength="80"
                                    required
                                />
                            </div>

                            <div class="admin-campo">
                                <label for="especie-mascota">Especie *</label>
                                <select id="especie-mascota" v-model="formulario.especie">
                                    <option>Perro</option>
                                    <option>Gato</option>
                                    <option>Otro</option>
                                </select>
                            </div>

                            <div class="admin-campo">
                                <label for="sexo-mascota">Sexo *</label>
                                <select id="sexo-mascota" v-model="formulario.sexo">
                                    <option>Macho</option>
                                    <option>Hembra</option>
                                </select>
                            </div>

                            <div class="admin-campo">
                                <label for="nacimiento-mascota">Fecha de nacimiento *</label>
                                <input
                                    id="nacimiento-mascota"
                                    v-model="formulario.fechaNacimiento"
                                    type="date"
                                    required
                                />
                            </div>

                            <div class="admin-campo">
                                <label for="peso-mascota">Peso (kg) *</label>
                                <input
                                    id="peso-mascota"
                                    v-model.number="formulario.peso"
                                    type="number"
                                    min="0.01"
                                    max="500"
                                    step="0.01"
                                    :disabled="seleccionado !== null"
                                    required
                                />
                            </div>

                        </div>

                        <label class="check">
                            <input
                                v-model="formulario.esterilizado"
                                type="checkbox"
                            />
                            Mascota esterilizada
                        </label>

                        <div v-if="error" class="error" role="alert">
                            {{ error }}
                        </div>

                        <div class="modal-pie">
                            <button
                                type="button"
                                class="admin-btn admin-btn-secundario"
                                @click="cerrarModal"
                            >
                                Cancelar
                            </button>

                            <button type="submit" class="admin-btn admin-btn-primario">
                                Guardar mascota
                            </button>
                        </div>

                    </form>

                    <!-- Consulta de la mascota -->

                    <template v-else-if="mascota">

                        <div class="grid-detalles">

                            <div
                                v-for="dato in [
                                    ['Especie', mascota.especie],
                                    ['Raza', mascota.raza],
                                    ['Sexo', mascota.sexo],
                                    ['Nacimiento', mascota.fechaNacimiento],
                                    ['Peso registrado', mascota.peso + ' kg'],
                                    ['Propietario', veterinaria.nombreCliente(mascota.idCliente)],
                                    ['Esterilización', mascota.esterilizado ? 'Sí' : 'No']
                                ]"
                                :key="dato[0]"
                                class="detalle"
                            >
                                <span>{{ dato[0] }}</span>
                                <strong>{{ dato[1] }}</strong>
                            </div>

                        </div>

                        <!-- Historial clínico -->

                        <section
                            v-if="veterinaria.esVeterinario"
                            class="seccion-modal"
                        >

                            <h3>Historial clínico</h3>

                            <article
                                v-for="registro in historial"
                                :key="registro.id"
                                class="registro-clinico"
                            >

                                <div class="registro-encabezado">
                                    <ClipboardList :size="24" />

                                    <div>
                                        <strong>Atención CIT-{{ registro.idCita }}</strong>
                                        <small>{{ formatearFecha(registro.fecha) }}</small>
                                        <small>{{ registro.veterinario }}</small>
                                    </div>
                                </div>

                                <div
                                    v-for="campo in [
                                        ['Peso', registro.peso + ' kg'],
                                        ['Valoración', registro.valoracion],
                                        ['Diagnóstico', registro.diagnostico],
                                        ['Tratamiento', registro.tratamiento],
                                        ['Recomendaciones', registro.recomendaciones],
                                        ['Próximo control', registro.proximoControl || 'Sin programar']
                                    ]"
                                    :key="campo[0]"
                                    class="campo-clinico"
                                >
                                    <strong>{{ campo[0] }}</strong>
                                    <p>{{ campo[1] }}</p>
                                </div>

                            </article>

                            <div v-if="!historial.length" class="vacio">
                                <ClipboardList :size="35" />
                                <p>No hay registros clínicos disponibles.</p>
                            </div>

                        </section>

                        <div v-else class="aviso aviso-clinico">
                            <Info :size="20" />
                            Los diagnósticos y tratamientos son de acceso veterinario restringido.
                        </div>

                        <div class="modal-pie">
                            <button class="admin-btn admin-btn-secundario" @click="cerrarModal">
                                Cerrar
                            </button>
                        </div>

                    </template>

                </div>

            </div>

        </Transition>

    </section>

</template>

<style scoped>
.grid-mascotas {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 20px;
}

.mascota {
    display: flex;
    flex-direction: column;
    gap: 20px;
}

.mascota-encabezado {
    display: flex;
    align-items: center;
    gap: 15px;
}

.mascota-encabezado h2 {
    font-size: 21px;
    margin-bottom: 7px;
}

.mascota-encabezado p {
    font-size: 12px;
    color: var(--admin-texto-secundario);
}

.mascota-icono {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 65px;
    height: 65px;
    flex-shrink: 0;
    border-radius: 14px;
    background: #E8EFF7;
    color: var(--admin-primario);
}

.acciones-mascota {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
    margin-top: auto;
}

.acciones-mascota button {
    flex: 1;
}

.formulario-mascota {
    display: flex;
    flex-direction: column;
    gap: 18px;
}

.grid-formulario {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 18px;
}

.check {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 13px;
}

.registro-clinico {
    padding: 20px;
    border: 1px solid var(--admin-borde);
    border-radius: 12px;
    background: #F8FAFC;
}

.registro-encabezado {
    display: flex;
    align-items: center;
    gap: 12px;
    color: var(--admin-primario);
    padding-bottom: 15px;
    margin-bottom: 15px;
    border-bottom: 1px solid var(--admin-borde);
}

.registro-encabezado div {
    display: flex;
    flex-direction: column;
    gap: 6px;
}

.registro-encabezado small {
    font-size: 11px;
    color: var(--admin-texto-secundario);
}

.campo-clinico {
    margin-bottom: 15px;
    font-size: 13px;
    line-height: 1.8;
}

.campo-clinico strong {
    color: var(--admin-primario);
}

.campo-clinico p {
    color: var(--admin-texto-secundario);
    white-space: pre-wrap;
    overflow-wrap: anywhere;
}

.aviso-clinico {
    margin-top: 20px;
}

@media (max-width: 1350px) {
    .grid-mascotas {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }
}

@media (max-width: 700px) {
    .grid-mascotas,
    .grid-formulario {
        grid-template-columns: 1fr;
    }
}
</style>
