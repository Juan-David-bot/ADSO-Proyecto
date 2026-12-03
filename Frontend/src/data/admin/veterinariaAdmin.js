
export const mascotasAdmin = [
    { id: 1, idCliente: 1, nombre: 'Max', especie: 'Perro', raza: 'Labrador', sexo: 'Macho', fechaNacimiento: '2022-05-10', peso: 25, esterilizado: true },
    { id: 2, idCliente: 1, nombre: 'Luna', especie: 'Gato', raza: 'Mestiza', sexo: 'Hembra', fechaNacimiento: '2023-08-15', peso: 4, esterilizado: true },
    { id: 3, idCliente: 2, nombre: 'Toby', especie: 'Perro', raza: 'Mestizo', sexo: 'Macho', fechaNacimiento: '2024-03-20', peso: 12, esterilizado: false },
    { id: 4, idCliente: 3, nombre: 'Nala', especie: 'Perro', raza: 'Mestiza', sexo: 'Hembra', fechaNacimiento: '2025-01-12', peso: 8, esterilizado: false },
    { id: 5, idCliente: 3, nombre: 'Simba', especie: 'Gato', raza: 'Mestizo', sexo: 'Macho', fechaNacimiento: '2023-06-18', peso: 5, esterilizado: true }
]

export const citasAdmin = [
    {
        id: 1001,
        idMascota: 1,
        idEmpleado: 4,
        idServicio: 1,
        fecha: '2026-12-03',
        hora: '08:00',
        motivo: 'Consulta de control',
        estado: 'Realizada'
    },
    {
        id: 1002,
        idMascota: 2,
        idEmpleado: 4,
        idServicio: 2,
        fecha: '2026-12-10',
        hora: '10:00',
        motivo: 'Control de vacunación',
        estado: 'Confirmada'
    },
    {
        id: 1003,
        idMascota: 3,
        idEmpleado: 4,
        idServicio: 6,
        fecha: '2026-12-10',
        hora: '11:00',
        motivo: 'Chequeo preventivo',
        estado: 'Pendiente'
    },
    {
        id: 1004,
        idMascota: 4,
        idEmpleado: 4,
        idServicio: 4,
        fecha: '2026-12-10',
        hora: '14:00',
        motivo: 'Control de alimentación',
        estado: 'Confirmada'
    },
    {
        id: 1005,
        idMascota: 5,
        idEmpleado: 4,
        idServicio: 3,
        fecha: '2026-12-03',
        hora: '09:00',
        motivo: 'Control preventivo',
        estado: 'Realizada'
    },
    {
        id: 1006,
        idMascota: 1,
        idEmpleado: null,
        idServicio: 1,
        fecha: '2026-12-15',
        hora: '09:00',
        motivo: 'Solicitud de consulta',
        estado: 'Pendiente'
    }
]

export const historialesAdmin = [
    {
        id: 1,
        idCita: 1001,
        idMascota: 1,
        idEmpleado: 4,
        veterinario: 'Andrés Ramírez',
        fecha: '2026-12-03T08:30:00-05:00',
        peso: 25,
        valoracion: 'Valoración general ficticia.',
        diagnostico: 'Registro de demostración, sin diagnóstico real.',
        tratamiento: 'Sin tratamiento real.',
        recomendaciones: 'Seguimiento según valoración profesional.',
        proximoControl: ''
    },
    {
        id: 2,
        idCita: 1005,
        idMascota: 5,
        idEmpleado: 4,
        veterinario: 'Andrés Ramírez',
        fecha: '2026-12-03T09:30:00-05:00',
        peso: 5,
        valoracion: 'Control preventivo ficticio.',
        diagnostico: 'Registro de demostración, sin diagnóstico real.',
        tratamiento: 'Sin tratamiento real.',
        recomendaciones: 'Seguimiento veterinario.',
        proximoControl: ''
    }
]
