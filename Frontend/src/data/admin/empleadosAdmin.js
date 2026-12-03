
export const rolesEmpleados = [
    { id: 'administrador', nombre: 'Administrador' },
    { id: 'vendedor', nombre: 'Vendedor' },
    { id: 'inventario', nombre: 'Encargado de inventario' },
    { id: 'veterinario', nombre: 'Veterinario' },
    { id: 'adopciones', nombre: 'Encargado de adopciones' }
]

export const empleadosAdmin = [
    {
        id: 1,
        tipoDocumento: 'CC',
        numeroDocumento: '1000000001',
        nombre: 'Administrador',
        apellido: 'PetZone',
        fechaNacimiento: '1995-05-15',
        telefono: '3000000001',
        correo: 'admin@petzone.example',
        contrasena: 'PetZone123',
        rol: 'administrador',
        estado: 'activo',
        fechaRegistro: '2026-11-01',
        tarjetaProfesional: '',
        especialidad: ''
    },
    {
        id: 2,
        tipoDocumento: 'CC',
        numeroDocumento: '1000000002',
        nombre: 'Daniel',
        apellido: 'García',
        fechaNacimiento: '1998-03-20',
        telefono: '3000000002',
        correo: 'ventas@petzone.example',
        contrasena: 'PetZone123',
        rol: 'vendedor',
        estado: 'activo',
        fechaRegistro: '2026-11-05',
        tarjetaProfesional: '',
        especialidad: ''
    },
    {
        id: 3,
        tipoDocumento: 'CC',
        numeroDocumento: '1000000003',
        nombre: 'Laura',
        apellido: 'Martínez',
        fechaNacimiento: '1997-08-12',
        telefono: '3000000003',
        correo: 'inventario@petzone.example',
        contrasena: 'PetZone123',
        rol: 'inventario',
        estado: 'activo',
        fechaRegistro: '2026-11-07',
        tarjetaProfesional: '',
        especialidad: ''
    },
    {
        id: 4,
        tipoDocumento: 'CC',
        numeroDocumento: '1000000004',
        nombre: 'Andrés',
        apellido: 'Ramírez',
        fechaNacimiento: '1994-06-23',
        telefono: '3000000004',
        correo: 'veterinaria@petzone.example',
        contrasena: 'PetZone123',
        rol: 'veterinario',
        estado: 'activo',
        fechaRegistro: '2026-11-10',
        tarjetaProfesional: 'DEMO-001',
        especialidad: 'Medicina veterinaria general'
    },
    {
        id: 5,
        tipoDocumento: 'CC',
        numeroDocumento: '1000000005',
        nombre: 'Valentina',
        apellido: 'Torres',
        fechaNacimiento: '1999-02-14',
        telefono: '3000000005',
        correo: 'adopciones@petzone.example',
        contrasena: 'PetZone123',
        rol: 'adopciones',
        estado: 'activo',
        fechaRegistro: '2026-11-12',
        tarjetaProfesional: '',
        especialidad: ''
    }
]
