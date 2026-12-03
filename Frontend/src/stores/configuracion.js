import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { useAdminAuthStore } from './adminAuth'

function valoresIniciales() {
    return {
        nombre: 'PetZone',
        descripcion: 'Tienda de mascotas, servicios veterinarios y adopciones.',
        nit: '',
        correo: '',
        telefono: '',
        whatsapp: '',
        direccion: '',
        ciudad: 'Cali',
        moneda: 'COP',
        zonaHoraria: 'America/Bogota',
        apertura: '08:00',
        cierre: '18:00',
        diasAtencion: [
            'Lunes',
            'Martes',
            'Miércoles',
            'Jueves',
            'Viernes',
            'Sábado'
        ],
        notificacionesCorreo: true,
        notificacionesWhatsapp: false,
        alertasInventario: true,
        recordatoriosCitas: true,
        horasRecordatorio: 24
    }
}

export const useConfiguracionStore = defineStore('configuracion', () => {
    const auth = useAdminAuthStore()

    const datos = ref(valoresIniciales())
    const ultimaActualizacion = ref(null)
    const responsable = ref('')

    const autorizado = computed(() =>
        auth.esAdministrador &&
        auth.tienePermiso('configuracion')
    )

    function guardar(formulario) {
        if (!autorizado.value) {
            return {
                exito: false,
                mensaje: 'No tienes permisos para modificar la configuración.'
            }
        }

        const nombre = String(formulario.nombre ?? '').trim()
        const ciudad = String(formulario.ciudad ?? '').trim()
        const correo = String(formulario.correo ?? '').trim()

        if (!nombre || !ciudad) {
            return {
                exito: false,
                mensaje: 'El nombre del negocio y la ciudad son obligatorios.'
            }
        }

        if (correo && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(correo)) {
            return {
                exito: false,
                mensaje: 'Ingresa un correo electrónico válido.'
            }
        }

        for (const campo of ['telefono', 'whatsapp']) {
            const numero = String(formulario[campo] ?? '').trim()

            if (numero && !/^\d{10}$/.test(numero)) {
                return {
                    exito: false,
                    mensaje: 'Los números de contacto deben tener 10 dígitos.'
                }
            }
        }

        const horarioValido = /^([01]\d|2[0-3]):[0-5]\d$/

        if (
            !horarioValido.test(formulario.apertura) ||
            !horarioValido.test(formulario.cierre) ||
            formulario.apertura >= formulario.cierre
        ) {
            return {
                exito: false,
                mensaje: 'El horario de apertura debe ser anterior al cierre.'
            }
        }

        const diasValidos = [
            'Lunes', 'Martes', 'Miércoles', 'Jueves',
            'Viernes', 'Sábado', 'Domingo'
        ]

        if (
            !Array.isArray(formulario.diasAtencion) ||
            !formulario.diasAtencion.length ||
            !formulario.diasAtencion.every(dia => diasValidos.includes(dia))
        ) {
            return {
                exito: false,
                mensaje: 'Selecciona al menos un día de atención válido.'
            }
        }

        const horas = Number(formulario.horasRecordatorio)

        if (![12, 24, 48].includes(horas)) {
            return {
                exito: false,
                mensaje: 'Selecciona un horario de recordatorio válido.'
            }
        }

        datos.value = {
            nombre,
            descripcion: String(formulario.descripcion ?? '').trim(),
            nit: String(formulario.nit ?? '').trim(),
            correo,
            telefono: String(formulario.telefono ?? '').trim(),
            whatsapp: String(formulario.whatsapp ?? '').trim(),
            direccion: String(formulario.direccion ?? '').trim(),
            ciudad,
            moneda: 'COP',
            zonaHoraria: 'America/Bogota',
            apertura: formulario.apertura,
            cierre: formulario.cierre,
            diasAtencion: [...new Set(formulario.diasAtencion)],
            notificacionesCorreo: Boolean(formulario.notificacionesCorreo),
            notificacionesWhatsapp: Boolean(formulario.notificacionesWhatsapp),
            alertasInventario: Boolean(formulario.alertasInventario),
            recordatoriosCitas: Boolean(formulario.recordatoriosCitas),
            horasRecordatorio: horas
        }

        ultimaActualizacion.value = new Date().toISOString()
        responsable.value = auth.nombreCompleto

        return {
            exito: true,
            mensaje: 'Configuración guardada en la demostración.'
        }
    }

    function restablecer() {
        if (!autorizado.value) {
            return {
                exito: false,
                mensaje: 'Acción no autorizada.'
            }
        }

        datos.value = valoresIniciales()
        ultimaActualizacion.value = new Date().toISOString()
        responsable.value = auth.nombreCompleto

        return {
            exito: true,
            mensaje: 'Configuración inicial restablecida.'
        }
    }

    return {
        datos,
        autorizado,
        ultimaActualizacion,
        responsable,
        guardar,
        restablecer
    }
})