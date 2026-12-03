
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { useAdminAuthStore } from './adminAuth'
import { mascotasAdopcion } from '../data/mascotasAdopcion'
import { clientesAdmin } from '../data/admin/clientesAdmin'
import { solicitudesAdopcionAdmin } from '../data/admin/adopcionesAdmin'

export const useAdopcionesStore = defineStore('adopciones', () => {
    const auth = useAdminAuthStore()

    const mascotas = ref(
        mascotasAdopcion.map(item => ({
            ...item,
            estado: item.id === 6
                ? 'Adoptada'
                : item.id === 2
                    ? 'En proceso de adopción'
                    : item.estado
        }))
    )

    const solicitudes = ref(
        solicitudesAdopcionAdmin.map(item => ({
            ...item,
            historial: [{
                estado: item.estado,
                fecha: `${item.fecha}T08:00:00-05:00`,
                responsable: 'Sistema demo',
                observaciones: item.observaciones
            }]
        }))
    )

    const esAdmin = computed(() => auth.esAdministrador)

    const autorizado = computed(() =>
        auth.tienePermiso('adopciones')
    )

    const encargados = computed(() =>
        auth.listadoEmpleados.filter(item =>
            item.rol === 'adopciones' &&
            item.estado === 'activo'
        )
    )

    const solicitudesVisibles = computed(() => {
        if (!autorizado.value) return []

        if (esAdmin.value) return solicitudes.value

        return solicitudes.value.filter(
            item => item.idEmpleado === auth.usuario?.id
        )
    })

    const mascotasVisibles = computed(() =>
        autorizado.value ? mascotas.value : []
    )

    function obtenerMascota(id) {
        return mascotasVisibles.value.find(
            item => item.id === Number(id)
        )
    }

    function nombreCliente(id) {
        const cliente = clientesAdmin.find(
            item => item.id === Number(id)
        )

        return cliente
            ? `${cliente.nombre} ${cliente.apellido}`
            : 'Sin información'
    }

    function nombreEmpleado(id) {
        if (!id) return 'Sin asignar'

        if (id === auth.usuario?.id) {
            return auth.nombreCompleto
        }

        const empleado = auth.listadoEmpleados.find(
            item => item.id === id
        )

        return empleado
            ? `${empleado.nombre} ${empleado.apellido}`
            : `Empleado #${id}`
    }

    function obtenerSolicitud(id) {
        return solicitudesVisibles.value.find(
            item => item.id === Number(id)
        )
    }

    function esFinal(estado) {
        return ['Finalizada', 'Rechazada', 'Cancelada'].includes(estado)
    }

    function sincronizarMascota(idMascota) {
        const mascota = mascotas.value.find(
            item => item.id === idMascota
        )

        if (!mascota) return

        const relacionadas = solicitudes.value.filter(
            item => item.idMascota === idMascota
        )

        if (relacionadas.some(item => item.estado === 'Finalizada')) {
            mascota.estado = 'Adoptada'
            return
        }

        if (mascota.estado === 'No disponible') return

        const enProceso = relacionadas.some(item =>
            ['Entrevista programada', 'Aprobada'].includes(item.estado)
        )

        mascota.estado = enProceso
            ? 'En proceso de adopción'
            : 'Disponible'
    }

    function asignarEncargado(id, idEmpleado) {
        if (!esAdmin.value) {
            return {
                exito: false,
                mensaje: 'Solo el administrador puede asignar solicitudes.'
            }
        }

        const solicitud = obtenerSolicitud(id)

        const empleado = encargados.value.find(
            item => item.id === Number(idEmpleado)
        )

        if (!solicitud || !empleado || esFinal(solicitud.estado)) {
            return {
                exito: false,
                mensaje: 'Selecciona una solicitud activa y un empleado válido.'
            }
        }

        solicitud.idEmpleado = empleado.id

        solicitud.historial.push({
            estado: solicitud.estado,
            fecha: new Date().toISOString(),
            responsable: auth.nombreCompleto,
            observaciones:
                `Solicitud asignada a ${empleado.nombre} ${empleado.apellido}.`
        })

        return {
            exito: true,
            mensaje: 'Solicitud asignada correctamente.'
        }
    }

    function accionesSolicitud(solicitud) {
        if (!autorizado.value || !solicitud) return []

        if (!obtenerSolicitud(solicitud.id)) return []

        if (!solicitud.idEmpleado) {
            return esAdmin.value ? ['Cancelada'] : []
        }

        const acciones = {
            Pendiente: ['En revisión', 'Cancelada'],
            'En revisión': [
                'Entrevista programada',
                'Rechazada',
                'Cancelada'
            ],
            'Entrevista programada': [
                'Aprobada',
                'Rechazada',
                'Cancelada'
            ],
            Aprobada: ['Finalizada', 'Cancelada']
        }

        return acciones[solicitud.estado] || []
    }

    function registrarEstado(solicitud, estado, observaciones) {
        solicitud.estado = estado
        solicitud.observaciones = observaciones

        solicitud.historial.push({
            estado,
            fecha: new Date().toISOString(),
            responsable: auth.nombreCompleto,
            observaciones
        })
    }

    function cambiarEstado(id, estado, datos = {}) {
        const solicitud = obtenerSolicitud(id)

        if (
            !solicitud ||
            !accionesSolicitud(solicitud).includes(estado)
        ) {
            return {
                exito: false,
                mensaje: 'El cambio de estado no está autorizado.'
            }
        }

        const mascota = obtenerMascota(solicitud.idMascota)
        const observaciones = String(datos.observaciones ?? '').trim()

        if (!mascota || observaciones.length > 1000) {
            return {
                exito: false,
                mensaje: 'Revisa los datos de la solicitud.'
            }
        }

        if (
            ['Rechazada', 'Cancelada', 'Aprobada', 'Finalizada'].includes(estado) &&
            !observaciones
        ) {
            return {
                exito: false,
                mensaje: 'Registra una observación que justifique la decisión.'
            }
        }

        if (
            ['Entrevista programada', 'Aprobada', 'Finalizada'].includes(estado) &&
            ['Adoptada', 'No disponible'].includes(mascota.estado)
        ) {
            return {
                exito: false,
                mensaje: 'La mascota no está disponible para esta solicitud.'
            }
        }

        if (estado === 'Entrevista programada') {
            const entrevista = String(datos.entrevista ?? '')
            const fecha = new Date(`${entrevista}:00-05:00`)

            if (
                !/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}$/.test(entrevista) ||
                Number.isNaN(fecha.getTime()) ||
                fecha <= new Date()
            ) {
                return {
                    exito: false,
                    mensaje: 'Selecciona una fecha y hora futura.'
                }
            }

            solicitud.entrevista = entrevista
        }

        if (estado === 'Aprobada') {
            const entrevista = new Date(
                `${solicitud.entrevista}:00-05:00`
            )

            if (
                Number.isNaN(entrevista.getTime()) ||
                entrevista > new Date()
            ) {
                return {
                    exito: false,
                    mensaje: 'La entrevista debe haberse realizado antes de aprobar.'
                }
            }

            if (!datos.entrevistaRealizada) {
                return {
                    exito: false,
                    mensaje: 'Confirma que la entrevista fue realizada.'
                }
            }
        }

        if (['Aprobada', 'Finalizada'].includes(estado)) {
            const otraAprobada = solicitudes.value.some(item =>
                item.id !== solicitud.id &&
                item.idMascota === solicitud.idMascota &&
                ['Aprobada', 'Finalizada'].includes(item.estado)
            )

            if (otraAprobada) {
                return {
                    exito: false,
                    mensaje: 'La mascota ya tiene otra solicitud aprobada o finalizada.'
                }
            }
        }

        if (estado === 'Finalizada' && !datos.entregaConfirmada) {
            return {
                exito: false,
                mensaje: 'Confirma la formalización y entrega de la mascota.'
            }
        }

        registrarEstado(solicitud, estado, observaciones)

        if (estado === 'Finalizada') {
            solicitudes.value
                .filter(item =>
                    item.id !== solicitud.id &&
                    item.idMascota === solicitud.idMascota &&
                    !esFinal(item.estado)
                )
                .forEach(item => {
                    registrarEstado(
                        item,
                        'Cancelada',
                        'La mascota fue adoptada mediante otra solicitud.'
                    )
                })
        }

        sincronizarMascota(solicitud.idMascota)

        return {
            exito: true,
            mensaje: `Solicitud actualizada a ${estado}.`
        }
    }

    function cambiarDisponibilidad(id) {
        if (!esAdmin.value) {
            return {
                exito: false,
                mensaje: 'Acción exclusiva del administrador.'
            }
        }

        const mascota = obtenerMascota(id)

        if (
            !mascota ||
            !['Disponible', 'No disponible'].includes(mascota.estado)
        ) {
            return {
                exito: false,
                mensaje: 'No se puede modificar la disponibilidad en este estado.'
            }
        }

        if (
            mascota.estado === 'Disponible' &&
            solicitudes.value.some(item =>
                item.idMascota === mascota.id &&
                !esFinal(item.estado)
            )
        ) {
            return {
                exito: false,
                mensaje: 'La mascota tiene solicitudes activas.'
            }
        }

        mascota.estado = mascota.estado === 'Disponible'
            ? 'No disponible'
            : 'Disponible'

        return {
            exito: true,
            mensaje: 'Disponibilidad actualizada.'
        }
    }

    return {
        esAdmin,
        autorizado,
        encargados,
        solicitudesVisibles,
        mascotasVisibles,
        obtenerMascota,
        obtenerSolicitud,
        nombreCliente,
        nombreEmpleado,
        asignarEncargado,
        accionesSolicitud,
        cambiarEstado,
        cambiarDisponibilidad
    }
})
