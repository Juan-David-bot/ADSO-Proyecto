
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { useAdminAuthStore } from './adminAuth'
import { clientesAdmin } from '../data/admin/clientesAdmin'
import { serviciosVeterinarios } from '../data/serviciosVeterinarios'

import {
    mascotasAdmin,
    citasAdmin,
    historialesAdmin
} from '../data/admin/veterinariaAdmin'

export const useVeterinariaStore = defineStore('veterinaria', () => {

    const auth = useAdminAuthStore()

    const mascotas = ref(mascotasAdmin.map(item => ({ ...item })))
    const citas = ref(citasAdmin.map(item => ({ ...item })))
    const historiales = ref(historialesAdmin.map(item => ({ ...item })))

    const esAdmin = computed(() => auth.esAdministrador)

    const esVeterinario = computed(() =>
        auth.autenticado && auth.rol === 'veterinario'
    )

    const veterinarios = computed(() =>
        auth.listadoEmpleados.filter(item =>
            item.rol === 'veterinario' && item.estado === 'activo'
        )
    )

    const citasVisibles = computed(() => {
        if (esAdmin.value) return citas.value

        if (esVeterinario.value) {
            return citas.value.filter(
                item => item.idEmpleado === auth.usuario.id
            )
        }

        return []
    })

    const mascotasVisibles = computed(() => {
        if (esAdmin.value) return mascotas.value

        if (!esVeterinario.value) return []

        const ids = new Set(
            citasVisibles.value
                .filter(item => item.estado !== 'Cancelada')
                .map(item => item.idMascota)
        )

        return mascotas.value.filter(item => ids.has(item.id))
    })

    function obtenerMascota(id) {
        return mascotasVisibles.value.find(
            item => item.id === Number(id)
        )
    }

    function obtenerCliente(id) {
        return clientesAdmin.find(item => item.id === Number(id))
    }

    function nombreCliente(id) {
        const cliente = obtenerCliente(id)

        return cliente
            ? `${cliente.nombre} ${cliente.apellido}`
            : 'Sin información'
    }

    function nombreVeterinario(id) {
        if (!id) return 'Sin asignar'

        if (id === auth.usuario?.id) {
            return auth.nombreCompleto
        }

        return auth.listadoEmpleados
            .filter(item => item.id === id)
            .map(item => `${item.nombre} ${item.apellido}`)[0]
            || `Empleado #${id}`
    }

    function obtenerServicio(id) {
        return serviciosVeterinarios.find(
            item => item.id === Number(id)
        )
    }

    function obtenerHistorial(idMascota) {
        if (
            !esVeterinario.value ||
            !auth.tienePermiso('historial_clinico') ||
            !obtenerMascota(idMascota)
        ) {
            return []
        }

        return historiales.value
            .filter(item => item.idMascota === Number(idMascota))
            .sort((a, b) => b.fecha.localeCompare(a.fecha))
            .map(item => ({ ...item }))
    }

    function asignarVeterinario(idCita, idEmpleado) {
        if (!esAdmin.value) {
            return { exito: false, mensaje: 'Acción no autorizada.' }
        }

        const cita = citas.value.find(item => item.id === idCita)

        const veterinario = veterinarios.value.find(
            item => item.id === Number(idEmpleado)
        )

        if (
            !cita ||
            !veterinario ||
            !['Pendiente', 'Confirmada'].includes(cita.estado)
        ) {
            return {
                exito: false,
                mensaje: 'Selecciona una cita y un veterinario activo.'
            }
        }

        const duracion = Number(
            obtenerServicio(cita.idServicio)?.duracion || 30
        )

        function minutos(hora) {
            const [h, m] = hora.split(':').map(Number)
            return h * 60 + m
        }

        const inicio = minutos(cita.hora)
        const fin = inicio + duracion

        const ocupada = citas.value.some(item => {

            if (
                item.id === cita.id ||
                item.idEmpleado !== veterinario.id ||
                item.fecha !== cita.fecha ||
                item.estado === 'Cancelada'
            ) {
                return false
            }

            const otroInicio = minutos(item.hora)

            const otroFin = otroInicio + Number(
                obtenerServicio(item.idServicio)?.duracion || 30
            )

            return inicio < otroFin && fin > otroInicio
        })

        if (ocupada) {
            return {
                exito: false,
                mensaje: 'El veterinario tiene otra cita en ese horario.'
            }
        }

        cita.idEmpleado = veterinario.id

        return {
            exito: true,
            mensaje: 'Veterinario asignado correctamente.'
        }
    }

    function cambiarEstadoCita(id, estado) {
        if (!esAdmin.value) {
            return { exito: false, mensaje: 'Acción no autorizada.' }
        }

        const cita = citas.value.find(item => item.id === id)

        if (!cita || !['Pendiente', 'Confirmada'].includes(cita.estado)) {
            return { exito: false, mensaje: 'La cita no admite cambios.' }
        }

        if (estado === 'Confirmada') {

            if (cita.estado !== 'Pendiente') {
                return { exito: false, mensaje: 'La cita ya está confirmada.' }
            }

            if (!veterinarios.value.some(item => item.id === cita.idEmpleado)) {
                return {
                    exito: false,
                    mensaje: 'Primero asigna un veterinario activo.'
                }
            }

        } else if (estado !== 'Cancelada') {
            return { exito: false, mensaje: 'Estado no permitido.' }
        }

        cita.estado = estado

        return {
            exito: true,
            mensaje: `Cita actualizada a ${estado}.`
        }
    }

    function registrarAtencion(idCita, datos) {

        if (
            !esVeterinario.value ||
            !auth.tienePermiso('historial_clinico')
        ) {
            return { exito: false, mensaje: 'Acción no autorizada.' }
        }

        const cita = citas.value.find(item =>
            item.id === idCita &&
            item.idEmpleado === auth.usuario.id
        )

        if (!cita || cita.estado !== 'Confirmada') {
            return {
                exito: false,
                mensaje: 'Solo puedes atender tus citas confirmadas.'
            }
        }

        const fechaCita = new Date(
            `${cita.fecha}T${cita.hora}:00-05:00`
        )

        if (fechaCita > new Date()) {
            return {
                exito: false,
                mensaje: 'No puedes registrar una atención antes de la cita.'
            }
        }

        if (historiales.value.some(item => item.idCita === idCita)) {
            return {
                exito: false,
                mensaje: 'Esta atención ya fue registrada.'
            }
        }

        const campos = [
            'valoracion',
            'diagnostico',
            'tratamiento',
            'recomendaciones'
        ]

        const registro = {}

        for (const campo of campos) {
            const texto = String(datos[campo] ?? '').trim()

            if (!texto || texto.length > 2000) {
                return {
                    exito: false,
                    mensaje: 'Completa todos los campos clínicos.'
                }
            }

            registro[campo] = texto
        }

        const peso = Number(datos.peso)

        if (!Number.isFinite(peso) || peso <= 0 || peso > 500) {
            return { exito: false, mensaje: 'Ingresa un peso válido.' }
        }

        const proximoControl = String(datos.proximoControl || '')

        if (proximoControl) {
            const hoy = new Intl.DateTimeFormat('en-CA', {
                timeZone: 'America/Bogota',
                year: 'numeric',
                month: '2-digit',
                day: '2-digit'
            }).format(new Date())

            if (
                !/^\d{4}-\d{2}-\d{2}$/.test(proximoControl) ||
                proximoControl < hoy
            ) {
                return {
                    exito: false,
                    mensaje: 'El próximo control debe ser una fecha válida y no pasada.'
                }
            }
        }

        const mascota = mascotas.value.find(
            item => item.id === cita.idMascota
        )

        if (!mascota) {
            return { exito: false, mensaje: 'La mascota no existe.' }
        }

        historiales.value.push({
            id: Math.max(0, ...historiales.value.map(item => item.id)) + 1,
            idCita: cita.id,
            idMascota: cita.idMascota,
            idEmpleado: auth.usuario.id,
            veterinario: auth.nombreCompleto,
            fecha: new Date().toISOString(),
            peso,
            ...registro,
            proximoControl
        })

        mascota.peso = peso
        cita.estado = 'Realizada'

        return {
            exito: true,
            mensaje: 'Atención registrada e historial actualizado.'
        }
    }

    function guardarMascota(datos, id = null) {

        if (!esAdmin.value) {
            return { exito: false, mensaje: 'Acción no autorizada.' }
        }

        const cliente = obtenerCliente(datos.idCliente)
        const nombre = String(datos.nombre ?? '').trim()
        const raza = String(datos.raza ?? '').trim()
        const peso = Number(datos.peso)
        const fechaNacimiento = String(datos.fechaNacimiento || '')

        if (
            !cliente || !nombre || !raza ||
            !['Perro', 'Gato', 'Otro'].includes(datos.especie) ||
            !['Macho', 'Hembra'].includes(datos.sexo) ||
            !fechaNacimiento ||
            !Number.isFinite(peso) || peso <= 0 || peso > 500
        ) {
            return {
                exito: false,
                mensaje: 'Completa correctamente los datos de la mascota.'
            }
        }

        const nacimiento = new Date(
            `${fechaNacimiento}T12:00:00-05:00`
        )

        if (
            Number.isNaN(nacimiento.getTime()) ||
            nacimiento > new Date()
        ) {
            return {
                exito: false,
                mensaje: 'La fecha de nacimiento no es válida.'
            }
        }

        const registro = {
            nombre,
            raza,
            especie: datos.especie,
            sexo: datos.sexo,
            fechaNacimiento,
            esterilizado: Boolean(datos.esterilizado)
        }

        if (id === null) {

            if (cliente.estado !== 'activo') {
                return {
                    exito: false,
                    mensaje: 'Selecciona un cliente activo.'
                }
            }

            mascotas.value.push({
                id: Math.max(0, ...mascotas.value.map(item => item.id)) + 1,
                idCliente: cliente.id,
                peso,
                ...registro
            })

        } else {

            const mascota = mascotas.value.find(item => item.id === id)

            if (!mascota) {
                return { exito: false, mensaje: 'Mascota no encontrada.' }
            }

            // El propietario y el peso clínico no se modifican aquí.
            Object.assign(mascota, registro)
        }

        return {
            exito: true,
            mensaje: 'Información de la mascota guardada.'
        }
    }

    return {
        esAdmin,
        esVeterinario,
        veterinarios,
        citasVisibles,
        mascotasVisibles,
        obtenerMascota,
        nombreCliente,
        nombreVeterinario,
        obtenerServicio,
        obtenerHistorial,
        asignarVeterinario,
        cambiarEstadoCita,
        registrarAtencion,
        guardarMascota
    }
})
